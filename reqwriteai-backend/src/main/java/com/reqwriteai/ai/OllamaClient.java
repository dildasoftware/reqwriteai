package com.reqwriteai.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class OllamaClient {

    private final WebClient.Builder webClientBuilder;
    private final ObjectMapper objectMapper;

    @Value("${app.ollama.base-url}")
    private String ollamaBaseUrl;

    @Value("${app.ollama.timeout-seconds:120}")
    private int timeoutSeconds;

    /**
     * Ollama API'ye istek gönderir ve yanıt alır.
     */
    public String generate(String modelName, String prompt, Map<String, Object> options) {
        log.debug("Ollama isteği — model: {}, prompt uzunluğu: {}", modelName, prompt.length());

        WebClient client = webClientBuilder
                .baseUrl(ollamaBaseUrl)
                .build();

        Map<String, Object> requestBody = Map.of(
                "model", modelName,
                "prompt", prompt,
                "stream", false,
                "options", options != null ? options
                        : Map.of(
                                "temperature", 0.3,
                                "num_predict", 4096));

        String response = client.post()
                .uri("/api/generate")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .doOnError(err -> log.error("Ollama hatası: {}", err.getMessage()))
                .onErrorResume(err -> Mono.error(
                        new RuntimeException("LLM servisi yanıt vermedi: " + err.getMessage())))
                .block();

        return extractResponseText(response);
    }

    private String extractResponseText(String jsonResponse) {
        try {
            JsonNode root = objectMapper.readTree(jsonResponse);
            return root.path("response").asText();
        } catch (Exception e) {
            log.error("Ollama yanıtı parse edilemedi: {}", e.getMessage());
            throw new RuntimeException("AI yanıtı işlenemedi");
        }
    }

    /**
     * Modelin erişilebilir olup olmadığını kontrol eder.
     */
    public boolean isModelAvailable(String modelName) {
        try {
            WebClient client = webClientBuilder.baseUrl(ollamaBaseUrl).build();
            String response = client.get()
                    .uri("/api/tags")
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(5))
                    .block();

            JsonNode root = objectMapper.readTree(response);
            JsonNode models = root.path("models");
            for (JsonNode model : models) {
                if (model.path("name").asText().equals(modelName)) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            log.warn("Ollama model kontrolü başarısız: {}", e.getMessage());
            return false;
        }
    }
}
