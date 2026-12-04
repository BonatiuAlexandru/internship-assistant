package ro.bonatiu.internship.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

// Vorbește cu Ollama, care rulează local pe calculator (http://localhost:11434)
@Component
@ConditionalOnProperty(name = "ai.provider", havingValue = "ollama") // activ doar dacă ai.provider=ollama
public class OllamaClient implements AiClient {

    private final RestClient restClient;
    private final String model;
    private final ObjectMapper objectMapper;

    public OllamaClient(@Value("${ai.ollama.url:http://localhost:11434}") String url,
                        @Value("${ai.ollama.model:llama3.2:3b}") String model,
                        ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setReadTimeout(180_000); // modelele locale pot răspunde lent
        this.restClient = RestClient.builder().baseUrl(url).requestFactory(factory).build();
        this.model = model;
    }

    @Override
    public String askForJson(String systemPrompt, String userPrompt) {
        Map<String, Object> request = Map.of(
                "model", model,
                "stream", false,
                "format", "json", // îi cerem lui Ollama să răspundă DOAR cu JSON valid
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                )
        );
        try {
            OllamaResponse response = restClient.post()
                    .uri("/api/chat")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(objectMapper.writeValueAsString(request))
                    .retrieve()
                    .body(OllamaResponse.class);
            return response.message().content();
        } catch (Exception e) {
            throw new IllegalStateException("AI-ul nu răspunde. Este Ollama pornit? (" + e.getMessage() + ")");
        }
    }

    record OllamaResponse(Message message) {
        record Message(String role, String content) {
        }
    }
}
