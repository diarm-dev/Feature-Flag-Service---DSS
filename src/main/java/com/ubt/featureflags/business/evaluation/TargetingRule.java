package com.ubt.featureflags.business.evaluation;

/**
 * «abstract» Modeli Strategy: klasa baze e rregullave te targetimit.
 * <p>
 * Çdo lloj rregulle (PercentageRule, SegmentRule) e realizon matches(context) ne menyren e vet.
 * EvaluationService i kontrollon rregullat sipas prioritetit pa e ditur llojin e tyre,
 * keshtu nje lloj i ri rregulle shtohet pa ndryshuar EvaluationService (DDD 3.1.2).
 * <p>
 * Gjendjet e rregulles jane Aktive dhe Joaktive (atributi active). Vetem rregullat aktive
 * merren parasysh ne vleresim.
 */
public abstract class TargetingRule {

    private final Long id;
    private final String flagKey;
    private final String environmentKey;
    private final int priority;
    private boolean active;
    private final String variationKey;

    protected TargetingRule(Long id, String flagKey, String environmentKey, int priority,
                            boolean active, String variationKey) {
        this.id = id;
        this.flagKey = flagKey;
        this.environmentKey = environmentKey;
        this.priority = priority;
        this.active = active;
        this.variationKey = variationKey;
    }

    /** Strategy: secila rregull vendos vete nese perdoruesi perputhet. */
    public abstract boolean matches(EvaluationContext context);

    public abstract RuleType getType();

    /** Joaktive -> Aktive. Mbi nje rregull aktive hedh InvalidRuleException (DeSCRIPTR, Kalimet). */
    public void activate() {
        if (active) {
            throw new InvalidRuleException(InvalidRuleException.RULE_ALREADY_ACTIVE,
                    "Rule " + id + " is already active");
        }
        active = true;
    }

    /** Aktive -> Joaktive. Mbi nje rregull joaktive hedh InvalidRuleException. */
    public void deactivate() {
        if (!active) {
            throw new InvalidRuleException(InvalidRuleException.RULE_ALREADY_INACTIVE,
                    "Rule " + id + " is already inactive");
        }
        active = false;
    }

    public Long getId() {
        return id;
    }

    public String getFlagKey() {
        return flagKey;
    }

    public String getEnvironmentKey() {
        return environmentKey;
    }

    public int getPriority() {
        return priority;
    }

    public boolean isActive() {
        return active;
    }

    public String getVariationKey() {
        return variationKey;
    }
}
