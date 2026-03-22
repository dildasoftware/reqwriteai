package com.reqwriteai.dto.analysis;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.UUID;

/**
 * AI Gereksinim Analizi — yanıt DTO sınıfları.
 * Ollama'dan gelen JSON ile eşleşir ve API'ye dönülür.
 */
public class AnalysisResponse {

    // ──────────────────────────────────────────────────────────
    // Dış sarmalayıcı — API'den dönen tam nesne
    // ──────────────────────────────────────────────────────────
    public record RequirementAnalysisResult(
            UUID requirementId,
            String status,

            @JsonProperty("functional_requirements") List<String> functionalRequirements,

            @JsonProperty("non_functional_requirements") List<String> nonFunctionalRequirements,

            @JsonProperty("user_stories") List<UserStoryResult> userStories,

            List<String> risks,

            @JsonProperty("suggested_sprint_duration_weeks") Integer suggestedSprintDurationWeeks,

            String summary,

            AnalysisMetadata metadata) {
    }

    // ──────────────────────────────────────────────────────────
    // User Story — AI çıktısı
    // ──────────────────────────────────────────────────────────
    public record UserStoryResult(
            String title,

            @JsonProperty("as_a") String asA,

            @JsonProperty("i_want") String iWant,

            @JsonProperty("so_that") String soThat,

            @JsonProperty("acceptance_criteria") List<String> acceptanceCriteria,

            String priority, // MUST / SHOULD / COULD / WONT

            @JsonProperty("story_points") Integer storyPoints,

            String complexity // LOW / MEDIUM / HIGH
    ) {
    }

    // ──────────────────────────────────────────────────────────
    // AI'dan gelen ham JSON şeması — ObjectMapper için
    // ──────────────────────────────────────────────────────────
    public record AiAnalysisJson(
            @JsonProperty("functional_requirements") List<String> functionalRequirements,

            @JsonProperty("non_functional_requirements") List<String> nonFunctionalRequirements,

            @JsonProperty("user_stories") List<UserStoryJson> userStories,

            List<String> risks,

            @JsonProperty("suggested_sprint_duration_weeks") Integer suggestedSprintDurationWeeks,

            String summary) {
    }

    public record UserStoryJson(
            String title,

            @JsonProperty("as_a") String asA,

            @JsonProperty("i_want") String iWant,

            @JsonProperty("so_that") String soThat,

            @JsonProperty("acceptance_criteria") List<String> acceptanceCriteria,

            String priority,

            @JsonProperty("story_points") Integer storyPoints,

            String complexity) {
    }

    // ──────────────────────────────────────────────────────────
    // Meta bilgiler — işlem süresi, model adı vs.
    // ──────────────────────────────────────────────────────────
    public record AnalysisMetadata(
            String modelUsed,
            Long processingTimeMs,
            Integer storiesSaved,
            String analyzedAt) {
    }

    // ──────────────────────────────────────────────────────────
    // Hata durumu
    // ──────────────────────────────────────────────────────────
    public record AnalysisError(
            String error,
            String detail,
            String suggestion) {
    }
}
