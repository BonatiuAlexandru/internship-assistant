package ro.bonatiu.internship.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

// Vorbește cu Gemini (Google), un model mare care rulează în cloud, prin API-ul REST.
// Cheia API stă în secrets.properties (ai.gemini.api-key), nu în cod și nu pe GitHub.
@Component
@ConditionalOnProperty(name = "ai.provider", havingValue = "gemini", matchIfMissing = true)
public class GeminiClient implements AiClient {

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
        try {
            String body = restClient.post()
                    .uri("/v1beta/models/{model}:generateContent", model)
                    .header("x-goog-api-key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(objectMapper.writeValueAsString(request))
                    .retrieve()
                    .body(String.class);
            // Răspunsul arată așa: {"candidates":[{"content":{"parts":[{"text":"<JSON-ul nostru>"}]}}]}
            JsonNode root = objectMapper.readTree(body);
            return root.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText();
        } catch (Exception e) {
            throw new IllegalStateException("AI-ul (Gemini) nu răspunde: " + e.getMessage());
        }
    }
}
