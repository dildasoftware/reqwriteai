package com.reqwriteai.dto.writing;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.List;

public record WritingResponse(
        String originalText,

        String improvedText,

        List<String> changesMade, // AI neler değiştirdi?

        String summary, // Opsiyonel özet

        WritingMetadata metadata) {
    public record WritingMetadata(
            String modelUsed,
            Long processingTimeMs,
            String tone,
            LocalDateTime createdAt) {
    }

    // AI'dan gelen JSON'u map etmek için iç DTO
    public record AiWritingJson(
            @JsonProperty("improved_text") String improvedText,
            @JsonProperty("changes_made") List<String> changesMade,
            @JsonProperty("summary") String summary,
            @JsonProperty("tone") String tone) {
    }
}
