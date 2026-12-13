package com.ubt.featureflags.business.evaluation;

/**
 * «exception» Hidhet kur nje para-kusht i RuleService nuk plotesohet. Kur hidhet, asgje nuk ndryshon.
 * Fusha reason tregon arsyen, qe RuleController e kthen ne pergjigjen REST.
 */
public class InvalidRuleException extends RuntimeException {

    public static final String INVALID_PERCENTAGE = "INVALID_PERCENTAGE";
    public static final String FLAG_ARCHIVED = "FLAG_ARCHIVED";
    public static final String NO_PERCENTAGE_RULE = "NO_PERCENTAGE_RULE";
    public static final String INVALID_RULE = "INVALID_RULE";
    public static final String RULE_NOT_FOUND = "RULE_NOT_FOUND";
    public static final String RULE_ALREADY_ACTIVE = "RULE_ALREADY_ACTIVE";
    public static final String RULE_ALREADY_INACTIVE = "RULE_ALREADY_INACTIVE";
    public static final String SEGMENT_NOT_FOUND = "SEGMENT_NOT_FOUND";
    public static final String SEGMENT_EXISTS = "SEGMENT_EXISTS";

    private final String reason;

    public InvalidRuleException(String reason, String message) {
        super(message);
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }
}
