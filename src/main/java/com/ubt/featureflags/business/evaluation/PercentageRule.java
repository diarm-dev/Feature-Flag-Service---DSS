package com.ubt.featureflags.business.evaluation;

/**
 * Strategy konkrete: publikimi gradual (rollout) per nje perqindje te perdoruesve.
 * <p>
 * Çdo perdoruesi i caktohet nje bucket nga 0 deri ne 99: hash(flagKey + userId) mod 100.
 * Perdoruesi e merr variacionin kur bucket &lt; percentage. Bucket nuk varet nga koha,
 * prandaj i njejti perdorues merr gjithmone te njejtin rezultat, dhe kur perqindja rritet
 * perdoruesit qe e kishin flag-un e mbajne ate (DDD 3.2.4, op-spec e PercentageRule.matches).
 */
public class PercentageRule extends TargetingRule {

    private int percentage;

    public PercentageRule(Long id, String flagKey, String environmentKey, int priority,
                          boolean active, String variationKey, int percentage) {
        super(id, flagKey, environmentKey, priority, active, variationKey);
        setPercentage(percentage);
    }

    @Override
    public boolean matches(EvaluationContext context) {
        if (context == null || context.getUserId() == null || context.getUserId().isBlank()) {
            return false;
        }
        return bucket(context.getUserId()) < percentage;
    }

    @Override
    public RuleType getType() {
        return RuleType.PERCENTAGE;
    }

    public void setPercentage(int percentage) {
        if (percentage < 0 || percentage > 100) {
            throw new InvalidRuleException(InvalidRuleException.INVALID_PERCENTAGE,
                    "Percentage must be between 0 and 100, was " + percentage);
        }
        this.percentage = percentage;
    }

    public int getPercentage() {
        return percentage;
    }

    /** Vlere nga 0 deri ne 99; String.hashCode jep te njejtin rezultat ne çdo nisje te aplikacionit. */
    private int bucket(String userId) {
        return Math.floorMod((getFlagKey() + userId).hashCode(), 100);
    }
}
