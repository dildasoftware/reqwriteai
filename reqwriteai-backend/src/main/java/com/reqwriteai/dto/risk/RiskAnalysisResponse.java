package com.reqwriteai.dto.risk;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record RiskAnalysisResponse(
        List<RiskItem> risks,
        @JsonProperty("overall_risk_level") String overallRiskLevel,
        List<String> recommendations) {
    public record RiskItem(
            String title,
            String description,
            String impact,
            String probability,
            @JsonProperty("risk_score") Integer riskScore,
            String mitigation,
            String category) {
    }
}
