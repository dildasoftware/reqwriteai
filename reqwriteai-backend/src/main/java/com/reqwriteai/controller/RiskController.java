package com.reqwriteai.controller;

import com.reqwriteai.entity.Risk;
import com.reqwriteai.service.RiskService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/risks")
@RequiredArgsConstructor
public class RiskController {

    private final RiskService riskService;

    @PostMapping("/analyze/{projectId}")
    public ResponseEntity<List<Risk>> analyzeRisks(@PathVariable UUID projectId) {
        return ResponseEntity.ok(riskService.analyzeRisks(projectId));
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<Risk>> getRisks(@PathVariable UUID projectId) {
        return ResponseEntity.ok(riskService.getRisksByProject(projectId));
    }
}
