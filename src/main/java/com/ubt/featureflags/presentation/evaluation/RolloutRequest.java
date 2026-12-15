package com.ubt.featureflags.presentation.evaluation;

import jakarta.validation.constraints.NotNull;

/**
 * Trupi i kerkeses per ndryshimin e rollout-it: {"percentage": 50}.
 * Kufiri 0–100 kontrollohet nga RuleService (INVALID_PERCENTAGE).
 */
public class RolloutRequest {

    @NotNull
    private Integer percentage;

    public Integer getPercentage() {
        return percentage;
    }

    public void setPercentage(Integer percentage) {
        this.percentage = percentage;
    }
}
