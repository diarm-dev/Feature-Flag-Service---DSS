package com.ubt.featureflags.presentation.evaluation;

import com.ubt.featureflags.business.evaluation.EvaluationResult;

/** Paraqitja e EvaluationResult ne pergjigjen JSON. */
public class EvaluationResponse {

    private final String flagKey;
    private final String variationKey;
    private final String value;
    private final String reason;

    private EvaluationResponse(EvaluationResult result) {
        this.flagKey = result.getFlagKey();
        this.variationKey = result.getVariationKey();
        this.value = result.getValue();
        this.reason = result.getReason();
    }

    public static EvaluationResponse from(EvaluationResult result) {
        return new EvaluationResponse(result);
    }

    public String getFlagKey() {
        return flagKey;
    }

    public String getVariationKey() {
        return variationKey;
    }

    public String getValue() {
        return value;
    }

    public String getReason() {
        return reason;
    }
}
