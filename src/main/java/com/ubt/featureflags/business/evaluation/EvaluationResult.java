package com.ubt.featureflags.business.evaluation;

/**
 * «value» Rezultati i vleresimit: variacioni qe merr perdoruesi dhe arsyeja (reason).
 * Arsyeja tregon pse u zgjodh ky variacion (DDD 3.2.4, op-spec e evaluate).
 */
public final class EvaluationResult {

    /** U perputh nje rregull targetimi. */
    public static final String RULE_MATCH = "RULE_MATCH";
    /** Asnje rregull nuk u perputh: kthehet variacioni default. */
    public static final String DEFAULT = "DEFAULT";
    /** Flag-u nuk eshte aktiv ose eshte i fikur ne kete ambient. */
    public static final String FLAG_OFF = "FLAG_OFF";
    /** Ndodhi nje gabim; aplikacioni klient merr variacionin default dhe vazhdon te punoje. */
    public static final String ERROR = "ERROR";

    private final String flagKey;
    private final String variationKey;
    private final String value;
    private final String reason;

    public EvaluationResult(String flagKey, String variationKey, String value, String reason) {
        this.flagKey = flagKey;
        this.variationKey = variationKey;
        this.value = value;
        this.reason = reason;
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
