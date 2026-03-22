package com.reqwriteai.dto.analysis;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * AI Gereksinim Analizi — istek DTO.
 * Kullanıcıdan ham metin ve opsiyonel proje ID alır.
 */
public record AnalysisRequest(

        @NotBlank(message = "Analiz edilecek metin boş olamaz") @Size(min = 20, max = 10000, message = "Metin 20 ile 10000 karakter arasında olmalıdır") String rawText,

        String projectId, // opsiyonel — projeye bağlamak için

        String language // "tr" veya "en", default: "tr"
) {
    // Compact constructor — default değer ata
    public AnalysisRequest {
        language = (language == null || language.isBlank()) ? "tr" : language;
    }
}
