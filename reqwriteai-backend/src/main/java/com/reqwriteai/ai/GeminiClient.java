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
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class GeminiClient {

    private final WebClient.Builder webClientBuilder;
    private final ObjectMapper objectMapper;

    @Value("${app.gemini.api-key}")
    private String apiKey;

    @Value("${app.gemini.base-url:https://generativelanguage.googleapis.com/v1beta/models/}")
    private String baseUrl;

    @Value("${app.gemini.timeout-seconds:60}")
    private int timeoutSeconds;

    /**
     * Gemini API'ye istek gönderir ve yanıt alır.
     */
    public String generate(String modelName, String prompt, Map<String, Object> options) {
        if (apiKey == null || apiKey.isBlank() || apiKey.equals("your-gemini-api-key")) {
            throw new RuntimeException("Gemini API anahtarı yapılandırılmamış. Lütfen çevre değişkenini ayarlayın.");
        }

        log.debug("Gemini isteği — model: {}, prompt uzunluğu: {}", modelName, prompt.length());

        WebClient client = webClientBuilder
                .baseUrl(baseUrl)
                .defaultHeader("Content-Type", "application/json")
                .build();

        // Gemini payload formatı
        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt)
                        ))
                ),
                "generationConfig", Map.of(
                        "temperature", options != null && options.containsKey("temperature") ? options.get("temperature") : 0.3,
                        "responseMimeType", "application/json"
                )
        );

        String uri = modelName + ":generateContent?key=" + apiKey;

        String response = client.post()
                .uri(uri)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .doOnError(err -> log.error("Gemini hatası: {}", err.getMessage()))
                .onErrorResume(err -> Mono.error(
                        new RuntimeException("Gemini servisi yanıt vermedi: " + err.getMessage())))
                .block();

        return extractResponseText(response);
    }

    private String extractResponseText(String jsonResponse) {
        try {
            JsonNode root = objectMapper.readTree(jsonResponse);
            JsonNode candidates = root.path("candidates");
            if (candidates.isArray() && candidates.size() > 0) {
                JsonNode parts = candidates.get(0).path("content").path("parts");
                if (parts.isArray() && parts.size() > 0) {
                    return parts.get(0).path("text").asText();
                }
            }
            log.warn("Gemini yanıtından metin çıkarılamadı: {}", jsonResponse);
            throw new RuntimeException("Gemini yanıt formatı beklenen gibi değil");
        } catch (Exception e) {
            log.error("Gemini yanıtı parse edilemedi: {}", e.getMessage());
            throw new RuntimeException("AI yanıtı işlenemedi", e);
        }
    }
}
