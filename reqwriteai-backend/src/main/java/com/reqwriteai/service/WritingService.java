package com.reqwriteai.service;

import com.reqwriteai.ai.ModelAbstractionLayer;
import com.reqwriteai.ai.PromptTemplate;
import com.reqwriteai.audit.AuditLogService;
import com.reqwriteai.dto.writing.WritingRequest;
import com.reqwriteai.dto.writing.WritingResponse;
import com.reqwriteai.entity.User;
import com.reqwriteai.exception.ResourceNotFoundException;
import com.reqwriteai.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class WritingService {

    private final ModelAbstractionLayer aiEngine;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    /**
     * Metin iyileştirme (Düzeltme, Grammar, Ton Ayarı)
     */
    public WritingResponse improveText(WritingRequest request) {
        User user = getCurrentUser();
        log.info("Metin iyileştirme isteği alındı — kullanıcı: {}, uzunluk: {}", user.getEmail(),
                request.text().length());

        long startTime = System.currentTimeMillis();

        String instruction = request.instruction() != null ? request.instruction() : "";
        String prompt = PromptTemplate.WRITING_IMPROVEMENT.fill(
                "INSTRUCTION", instruction,
                "ORIGINAL_TEXT", request.text());

        return executeAiTask(prompt, request.text(), user, "WRITING_IMPROVEMENT", startTime);
    }

    /**
     * Metin özetleme
     */
    public WritingResponse summarizeText(WritingRequest request) {
        User user = getCurrentUser();
        log.info("Metin özetleme isteği alındı — kullanıcı: {}, uzunluk: {}", user.getEmail(), request.text().length());

        long startTime = System.currentTimeMillis();

        String prompt = PromptTemplate.CONTENT_SUMMARIZATION.fill(
                "ORIGINAL_TEXT", request.text());

        return executeAiTask(prompt, request.text(), user, "CONTENT_SUMMARIZATION", startTime);
    }

    // ─────────────────────────────────────────────────────────────
    // Yardımcı Metodlar
    // ─────────────────────────────────────────────────────────────

    private WritingResponse executeAiTask(String prompt, String originalText, User user, String actionType,
            long startTime) {
        // AI Çalıştır
        var jsonResult = aiEngine.execute(prompt, WritingResponse.AiWritingJson.class);

        long duration = System.currentTimeMillis() - startTime;

        // Yanıt Oluştur
        WritingResponse response = new WritingResponse(
                originalText,
                jsonResult.improvedText(),
                jsonResult.changesMade(),
                jsonResult.summary(),
                new WritingResponse.WritingMetadata(
                        "mistral", // İleride dinamik alınabilir
                        duration,
                        jsonResult.tone(),
                        LocalDateTime.now()));

        // Audit Log
        auditLogService.log(
                user,
                actionType,
                "WRITING",
                null,
                java.util.Map.of("original_length", originalText.length(), "model", "mistral"));

        return response;
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", email));
    }
}
