package com.reqwriteai.controller;

import com.reqwriteai.dto.writing.WritingRequest;
import com.reqwriteai.dto.writing.WritingResponse;
import com.reqwriteai.service.WritingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/writing")
@RequiredArgsConstructor
@Tag(name = "Writing Intelligence", description = "AI destekli yazım iyileştirme ve özetleme araçları")
public class WritingController {

    private final WritingService writingService;

    @PostMapping("/improve")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    @Operation(summary = "Metin İyileştirme", description = "Verilen metni dilbilgisi, ton ve akıcılık açısından iyileştirir.")
    public ResponseEntity<WritingResponse> improveText(@Valid @RequestBody WritingRequest request) {
        WritingResponse result = writingService.improveText(request);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/summarize")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    @Operation(summary = "Metin Özetleme", description = "Verilen uzun metni analiz ederek en önemli noktaları özetler.")
    public ResponseEntity<WritingResponse> summarizeText(@Valid @RequestBody WritingRequest request) {
        WritingResponse result = writingService.summarizeText(request);
        return ResponseEntity.ok(result);
    }
}
