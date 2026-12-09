package ro.bonatiu.internship.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

// Vorbește cu Gemini (Google), un model mare care rulează în cloud, prin API-ul REST.
// Cheia API stă în secrets.properties (ai.gemini.api-key), nu în cod și nu pe GitHub.
// Dacă Google e supraîncărcat (503) sau am depășit limita (429), reîncercăm de câteva ori.
@Component
@ConditionalOnProperty(name = "ai.provider", havingValue = "gemini", matchIfMissing = true)
public class GeminiClient implements AiClient {

    private static final int MAX_ATTEMPTS = 3;

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String model;
    private final String apiKey;

    public GeminiClient(@Value("${ai.gemini.url:https://generativelanguage.googleapis.com}") String url,
                        @Value("${ai.gemini.model:gemini-2.5-flash}") String model,
                        @Value("${ai.gemini.api-key:}") String apiKey,
                        ObjectMapper objectMapper) {
        this.restClient = RestClient.builder().baseUrl(url).build();
        this.objectMapper = objectMapper;
        this.model = model;
        this.apiKey = apiKey;
    }

    @Override
    public String askForJson(String systemPrompt, String userPrompt) {
        if (apiKey.isBlank()) {
            throw new IllegalStateException("Lipsește cheia Gemini: pune ai.gemini.api-key în secrets.properties");
        }
        Map<String, Object> request = Map.of(
                "systemInstruction", Map.of("parts", List.of(Map.of("text", systemPrompt))),
                "contents", List.of(Map.of("role", "user", "parts", List.of(Map.of("text", userPrompt)))),
                // îi cerem modelului să răspundă DOAR cu JSON valid
                "generationConfig", Map.of("responseMimeType", "application/json")
        );
        String requestJson = objectMapper.writeValueAsString(request);

        for (int attempt = 1; ; attempt++) {
            try {
                return send(requestJson);
            } catch (RestClientResponseException e) {
                int status = e.getStatusCode().value();
                boolean temporary = status == 429 || status >= 500;
                if (temporary && attempt < MAX_ATTEMPTS) {
                    pause(2000L * attempt); // 2 secunde, apoi 4 secunde
                    continue;
                }
                if (temporary) {
                    throw new IllegalStateException(
                            "AI-ul (Gemini) e momentan supraîncărcat (HTTP " + status + "). Încearcă din nou peste câteva secunde.");
                }
                throw new IllegalStateException("AI-ul (Gemini) a refuzat cererea (HTTP " + status + ")");
            } catch (Exception e) {
                throw new IllegalStateException("AI-ul (Gemini) nu răspunde: " + e.getMessage());
            }
        }
    }

    // O singură cerere către Gemini
    private String send(String requestJson) {
        String body = restClient.post()
                .uri("/v1beta/models/{model}:generateContent", model)
                .header("x-goog-api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestJson)
                .retrieve()
                .body(String.class);
        // Răspunsul arată așa: {"candidates":[{"content":{"parts":[{"text":"<JSON-ul nostru>"}]}}]}
        JsonNode root = objectMapper.readTree(body);
        return root.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText();
    }

    private void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Cererea către AI a fost întreruptă");
        }
    }
}
