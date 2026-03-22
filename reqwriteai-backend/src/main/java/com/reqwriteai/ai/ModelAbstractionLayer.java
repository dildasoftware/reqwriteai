package com.reqwriteai.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reqwriteai.entity.AiModelConfig;
import com.reqwriteai.repository.AiModelConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Model Abstraction Layer
 * Admin panelden seçilen modeli kullanarak AI isteği gönderir.
 * LLaMA, Mistral, DeepSeek arasında geçiş yapar.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ModelAbstractionLayer {

    private final OllamaClient ollamaClient;
    private final GeminiClient geminiClient;
    private final AiModelConfigRepository modelConfigRepository;
    private final ObjectMapper objectMapper;

    private static final int MAX_RETRY = 3;

    /**
     * Aktif modeli alır ve prompt'u çalıştırır.
     * JSON parse edilene kadar MAX_RETRY kez dener.
     */
    public <T> T execute(String prompt, Class<T> responseType) {
        AiModelConfig activeModel = getActiveModel();
        String modelName = activeModel.getModelName();
        Map<String, Object> params = activeModel.getParameters();

        log.info("AI isteği başlatılıyor — model: {}", modelName);

        for (int attempt = 1; attempt <= MAX_RETRY; attempt++) {
            try {
                String rawResponse;
                if (modelName.toLowerCase().startsWith("gemini")) {
                    rawResponse = geminiClient.generate(modelName, prompt, params);
                } else {
                    rawResponse = ollamaClient.generate(modelName, prompt, params);
                }
                
                log.debug("Ham AI yanıtı: {}", rawResponse.substring(0, Math.min(200, rawResponse.length())));

                // JSON parse dene
                String cleanJson = extractJson(rawResponse);
                T result = objectMapper.readValue(cleanJson, responseType);
                log.info("AI yanıtı başarıyla parse edildi — deneme: {}", attempt);
                return result;

            } catch (Exception e) {
                log.warn("AI yanıtı parse edilemedi (deneme {}/{}): {}", attempt, MAX_RETRY, e.getMessage());
                if (attempt == MAX_RETRY) {
                    throw new RuntimeException("AI yanıtı " + MAX_RETRY + " denemede işlenemedi: " + e.getMessage());
                }
            }
        }
        throw new RuntimeException("AI işlemi başarısız");
    }

    /**
     * Aktif AI modelini veritabanından alır.
     */
    private AiModelConfig getActiveModel() {
        return modelConfigRepository.findByIsActiveTrue()
                .orElseThrow(() -> new RuntimeException(
                        "Aktif AI modeli bulunamadı. Admin panelden model seçin."));
    }

    /**
     * AI yanıtından JSON bloğunu çıkarır.
     * Bazen model ```json ... ``` blokları ekler.
     */
    private String extractJson(String raw) {
        String cleaned = raw.trim();
        // Markdown JSON bloğu varsa temizle
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7);
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3);
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3);
        }
        // İlk { ile başlayan yeri bul
        int startIdx = cleaned.indexOf('{');
        if (startIdx > 0) {
            cleaned = cleaned.substring(startIdx);
        }
        return cleaned.trim();
    }
}
