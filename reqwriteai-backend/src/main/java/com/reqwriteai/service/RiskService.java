package com.reqwriteai.service;

import com.reqwriteai.ai.ModelAbstractionLayer;
import com.reqwriteai.ai.PromptTemplate;
import com.reqwriteai.dto.risk.RiskAnalysisResponse;
import com.reqwriteai.entity.Project;
import com.reqwriteai.entity.Risk;
import com.reqwriteai.entity.UserStory;
import com.reqwriteai.exception.ResourceNotFoundException;
import com.reqwriteai.repository.ProjectRepository;
import com.reqwriteai.repository.RiskRepository;
import com.reqwriteai.repository.UserStoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RiskService {

    private final RiskRepository riskRepository;
    private final ProjectRepository projectRepository;
    private final UserStoryRepository userStoryRepository;
    private final ModelAbstractionLayer aiEngine;

    @Transactional
    public List<Risk> analyzeRisks(UUID projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));

        List<UserStory> stories = userStoryRepository.findByRequirement_Project_Id(projectId);

        if (stories.isEmpty()) {
            throw new RuntimeException("Projede analiz edilecek user story bulunamadı.");
        }

        // Requirements metnini oluştur
        StringBuilder requirementsText = new StringBuilder();
        for (UserStory story : stories) {
            requirementsText.append("Story ID: ").append(story.getId()).append("\n");
            requirementsText.append("Title: ").append(story.getTitle()).append("\n");
            requirementsText.append("Description: As a ").append(story.getAsA())
                    .append(", I want ").append(story.getIWant())
                    .append(", so that ").append(story.getSoThat()).append("\n");
            if (story.getAcceptanceCriteria() != null) {
                requirementsText.append("Acceptance Criteria: ")
                        .append(String.join(", ", story.getAcceptanceCriteria())).append("\n");
            }
            requirementsText.append("---\n");
        }

        // AI Prompt Hazırla
        String prompt = PromptTemplate.RISK_ANALYSIS.fill(
                "REQUIREMENTS", requirementsText.toString());

        // AI Çağır
        try {
            RiskAnalysisResponse response = aiEngine.execute(prompt, RiskAnalysisResponse.class);

            // Mevcut riskleri temizle veya güncelle (şimdilik ekliyoruz, belki duplicate
            // check yapılabilir)
            // riskRepository.deleteAll(riskRepository.findByProjectId(projectId)); //
            // İsteğe bağlı

            List<Risk> newRisks = response.risks().stream().map(riskItem -> Risk.builder()
                    .project(project)
                    .title(riskItem.title())
                    .description(riskItem.description())
                    .mitigationPlan(riskItem.mitigation())
                    .probability(mapLevel(riskItem.probability()))
                    .impact(mapLevel(riskItem.impact()))
                    .build()).collect(Collectors.toList());

            return riskRepository.saveAll(newRisks);

        } catch (Exception e) {
            log.error("Risk analizi sırasında hata: ", e);
            throw new RuntimeException("Risk analizi başarısız oldu: " + e.getMessage());
        }
    }

    public List<Risk> getRisksByProject(UUID projectId) {
        return riskRepository.findByProjectId(projectId);
    }

    private Risk.RiskLevel mapLevel(String level) {
        if (level == null)
            return Risk.RiskLevel.MEDIUM;
        try {
            return Risk.RiskLevel.valueOf(level.toUpperCase());
        } catch (IllegalArgumentException e) {
            return Risk.RiskLevel.MEDIUM;
        }
    }
}
