package com.reqwriteai.service;

import com.reqwriteai.ai.ModelAbstractionLayer;
import com.reqwriteai.ai.PromptTemplate;
import com.reqwriteai.audit.AuditLogService;
import com.reqwriteai.dto.analysis.AnalysisRequest;
import com.reqwriteai.dto.analysis.AnalysisResponse.*;
import com.reqwriteai.entity.*;
import com.reqwriteai.exception.ResourceNotFoundException;
import com.reqwriteai.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Gereksinim Analizi Servisi — Phase 2 Core Engine
 *
 * Akış:
 * Ham Metin → Prompt Oluştur → Ollama/Mistral → JSON Parse
 * → UserStory Kaydet → AcceptanceCriteria Kaydet → Metadata Dön
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RequirementService {

    private final ModelAbstractionLayer aiEngine;
    private final RequirementRepository requirementRepository;
    private final UserStoryRepository userStoryRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    // ─────────────────────────────────────────────────────────────
    // Ana Analiz Metodu
    // ─────────────────────────────────────────────────────────────

    /**
     * Ham metni alır, Mistral ile analiz eder, DB'ye kaydeder ve sonucu döner.
     */
    @Transactional
    public RequirementAnalysisResult analyze(AnalysisRequest request) {
        long startMs = Instant.now().toEpochMilli();
        User currentUser = getCurrentUser();

        log.info("Gereksinim analizi başlatılıyor — kullanıcı: {}, metin uzunluğu: {}",
                currentUser.getEmail(), request.rawText().length());

        // 1. Opsiyonel proje bağlantısı
        Project project = resolveProject(request.projectId());

        // 2. Ham metni DB'ye kaydet (analiz öncesi)
        Requirement requirement = saveRequirement(request.rawText(), project, currentUser);

        // 3. Prompt oluştur ve AI'a gönder
        String prompt = buildPrompt(request.rawText(), request.language());
        AiAnalysisJson aiResult = runAiAnalysis(prompt);

        // 4. User Story'leri ve Acceptance Criteria'yı kaydet
        List<UserStoryResult> savedStories = persistUserStories(aiResult, requirement);

        // 5. İşlem süresini hesapla
        long processingMs = Instant.now().toEpochMilli() - startMs;

        // 6. Audit log yaz
        auditLogService.log(currentUser, "REQUIREMENT_ANALYZED",
                "Requirement", requirement.getId(),
                Map.of("stories_count", savedStories.size(), "processing_ms", processingMs));

        log.info("Analiz tamamlandı — {} story, {} ms", savedStories.size(), processingMs);

        // 7. Sonucu dön
        return buildResult(requirement.getId(), aiResult, savedStories, processingMs);
    }

    // ─────────────────────────────────────────────────────────────
    // Sorgu Metodları
    // ─────────────────────────────────────────────────────────────

    /**
     * Belirli bir analiz için kaydedilen user story'leri getirir.
     */
    @Transactional(readOnly = true)
    public List<UserStoryResult> getStoriesByRequirement(UUID requirementId) {
        Requirement req = requirementRepository.findById(requirementId)
                .orElseThrow(() -> new ResourceNotFoundException("Requirement", requirementId.toString()));

        List<UserStory> stories = userStoryRepository.findByRequirementOrderByPriorityAsc(req);

        // Transaction içinde iken map et — session açık
        log.info("DB'den {} story çekildi. İlk story: {} (As A: {})", stories.size(),
                stories.isEmpty() ? "YOK" : stories.get(0).getTitle(),
                stories.isEmpty() ? "YOK" : stories.get(0).getAsA());

        List<UserStoryResult> results = stories.stream()
                .map(story -> new UserStoryResult(
                        story.getTitle(),
                        story.getAsA(),
                        story.getIWant(),
                        story.getSoThat(),
                        story.getAcceptanceCriteria() != null
                                ? List.copyOf(story.getAcceptanceCriteria())
                                : List.of(),
                        story.getPriority() != null ? story.getPriority().name() : null,
                        story.getStoryPoints(),
                        null))
                .toList();

        log.info("Mapping tamamlandı. İlk DTO As A: {}", results.isEmpty() ? "YOK" : results.get(0).asA());
        return results;
    }

    /**
     * Bir projeye ait tüm gereksinimleri listeler.
     */
    @Transactional(readOnly = true)
    public List<Requirement> getRequirementsByProject(UUID projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId.toString()));
        return requirementRepository.findByProjectOrderByCreatedAtDesc(project);
    }

    // ─────────────────────────────────────────────────────────────
    // Private — Yardımcı Metodlar
    // ─────────────────────────────────────────────────────────────

    private String buildPrompt(String rawText, String language) {
        String langInstruction = "tr".equals(language)
                ? "Yanıtını Türkçe oluştur. User story başlıkları ve açıklamalar Türkçe olsun."
                : "Generate your response in English.";

        return PromptTemplate.REQUIREMENT_ANALYSIS.fill(
                "RAW_TEXT", rawText + "\n\n" + langInstruction);
    }

    private AiAnalysisJson runAiAnalysis(String prompt) {
        try {
            return aiEngine.execute(prompt, AiAnalysisJson.class);
        } catch (Exception e) {
            log.error("AI analizi başarısız: {}", e.getMessage());
            throw new RuntimeException("AI analizi şu an kullanılamıyor. Lütfen tekrar deneyin.", e);
        }
    }

    private Requirement saveRequirement(String rawText, Project project, User user) {
        Requirement req = Requirement.builder()
                .rawText(rawText)
                .project(project)
                .createdBy(user)
                .version(1)
                .build();
        return requirementRepository.save(req);
    }

    private List<UserStoryResult> persistUserStories(AiAnalysisJson aiResult, Requirement requirement) {
        if (aiResult.userStories() == null || aiResult.userStories().isEmpty()) {
            log.warn("AI analizi user story üretmedi");
            return List.of();
        }

        return aiResult.userStories().stream()
                .map(storyJson -> saveUserStory(storyJson, requirement))
                .map(this::toUserStoryResult)
                .toList();
    }

    private UserStory saveUserStory(UserStoryJson json, Requirement requirement) {
        UserStory story = UserStory.builder()
                .requirement(requirement)
                .title(json.title())
                .asA(json.asA())
                .iWant(json.iWant())
                .soThat(json.soThat())
                .acceptanceCriteria(json.acceptanceCriteria())
                .priority(parsePriority(json.priority()))
                .storyPoints(json.storyPoints())
                .status(UserStory.StoryStatus.BACKLOG)
                .build();
        return userStoryRepository.save(story);
    }

    private UserStoryResult toUserStoryResult(UserStory story) {
        return new UserStoryResult(
                story.getTitle(),
                story.getAsA(),
                story.getIWant(),
                story.getSoThat(),
                story.getAcceptanceCriteria(),
                story.getPriority() != null ? story.getPriority().name() : null,
                story.getStoryPoints(),
                null // complexity entity'de yok — ileride eklenebilir
        );
    }

    private Project resolveProject(String projectId) {
        if (projectId == null || projectId.isBlank())
            return null;
        try {
            return projectRepository.findById(UUID.fromString(projectId))
                    .orElse(null);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Oturum kullanıcısı bulunamadı"));
    }

    private UserStory.Priority parsePriority(String priority) {
        if (priority == null)
            return UserStory.Priority.SHOULD;
        try {
            return UserStory.Priority.valueOf(priority.toUpperCase());
        } catch (IllegalArgumentException e) {
            return UserStory.Priority.SHOULD;
        }
    }

    private RequirementAnalysisResult buildResult(
            UUID requirementId,
            AiAnalysisJson ai,
            List<UserStoryResult> stories,
            long processingMs) {

        return new RequirementAnalysisResult(
                requirementId,
                "COMPLETED",
                ai.functionalRequirements(),
                ai.nonFunctionalRequirements(),
                stories,
                ai.risks(),
                ai.suggestedSprintDurationWeeks(),
                ai.summary(),
                new AnalysisMetadata(
                        "mistral",
                        processingMs,
                        stories.size(),
                        LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)));
    }
}
