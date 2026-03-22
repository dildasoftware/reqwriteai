package com.reqwriteai.controller;

import com.reqwriteai.dto.analysis.AnalysisRequest;
import com.reqwriteai.dto.analysis.AnalysisResponse.RequirementAnalysisResult;
import com.reqwriteai.dto.analysis.AnalysisResponse.UserStoryResult;
import com.reqwriteai.entity.Requirement;
import com.reqwriteai.service.RequirementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Gereksinim Analizi REST Controller
 *
 * POST /api/v1/analysis/requirements → Ham metin gönder, AI analiz et
 * GET /api/v1/analysis/requirements/{id}/stories → Analiz sonuçlarını getir
 * GET /api/v1/analysis/projects/{id}/requirements → Projenin tüm analizleri
 */
@RestController
@RequestMapping("/api/v1/analysis")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Requirement Analysis", description = "AI destekli gereksinim analizi ve user story üretimi")
@SecurityRequirement(name = "bearerAuth")
public class AnalysisController {

    private final RequirementService requirementService;

    // ─────────────────────────────────────────────────────────────
    // Ana Analiz Endpoint'i
    // ─────────────────────────────────────────────────────────────

    @PostMapping("/requirements")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    @Operation(summary = "Ham metin analiz et", description = "Girilen ham metni Mistral AI ile analiz eder. " +
            "Functional/non-functional gereksinimler, user story'ler, " +
            "risk tespiti ve sprint tahmini döner. Ortalama 30-90 sn sürer.")
    public ResponseEntity<RequirementAnalysisResult> analyze(
            @Valid @RequestBody AnalysisRequest request) {

        log.info("Analiz isteği alındı — metin uzunluğu: {} karakter", request.rawText().length());
        RequirementAnalysisResult result = requirementService.analyze(request);
        return ResponseEntity.ok(result);
    }

    // ─────────────────────────────────────────────────────────────
    // Sorgu Endpoint'leri
    // ─────────────────────────────────────────────────────────────

    @GetMapping("/requirements/{requirementId}/stories")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'VIEWER')")
    @Operation(summary = "Analiz user story'lerini getir", description = "Belirli bir gereksinim analizinin user story sonuçlarını listeler")
    public ResponseEntity<List<UserStoryResult>> getStories(
            @PathVariable UUID requirementId) {

        return ResponseEntity.ok(requirementService.getStoriesByRequirement(requirementId));
    }

    @GetMapping("/projects/{projectId}/requirements")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'VIEWER')")
    @Operation(summary = "Projenin gereksinim analizlerini listele", description = "Bir projeye ait tüm gereksinim analizlerini tarihe göre listeler")
    public ResponseEntity<List<Requirement>> getProjectRequirements(
            @PathVariable UUID projectId) {

        return ResponseEntity.ok(requirementService.getRequirementsByProject(projectId));
    }
}
