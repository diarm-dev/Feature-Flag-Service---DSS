package com.ubt.featureflags.presentation.evaluation;

import com.ubt.featureflags.business.evaluation.RuleFactory;
import com.ubt.featureflags.business.evaluation.RuleType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.HashMap;
import java.util.Map;

/**
 * Trupi i kerkeses per nje rregull te re. Per PERCENTAGE jepet percentage, per SEGMENT jepet segmentKey.
 * Shembull: {"type": "PERCENTAGE", "priority": 1, "variationKey": "on", "percentage": 20}
 */
public class RuleRequest {

    @NotNull
    private RuleType type;

    @Min(0)
    private int priority;

    @NotBlank
    private String variationKey;

    private Integer percentage;

    private String segmentKey;

    /** Parametrat e rregulles ne formen qe pret RuleFactory. */
    public Map<String, String> toParams() {
        Map<String, String> params = new HashMap<>();
        if (percentage != null) {
            params.put(RuleFactory.PERCENTAGE, String.valueOf(percentage));
        }
        if (segmentKey != null) {
            params.put(RuleFactory.SEGMENT_KEY, segmentKey);
        }
        return params;
    }

    public RuleType getType() {
        return type;
    }

    public void setType(RuleType type) {
        this.type = type;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public String getVariationKey() {
        return variationKey;
    }

    public void setVariationKey(String variationKey) {
        this.variationKey = variationKey;
    }

    public Integer getPercentage() {
        return percentage;
    }

    public void setPercentage(Integer percentage) {
        this.percentage = percentage;
    }

    public String getSegmentKey() {
        return segmentKey;
    }

    public void setSegmentKey(String segmentKey) {
        this.segmentKey = segmentKey;
    }
}
