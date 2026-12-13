package com.ubt.featureflags.business.evaluation;

/**
 * Strategy konkrete: rregulla perputhet kur perdoruesi i perket segmentit
 * (DDD 3.2.4, op-spec e SegmentRule.matches).
 */
public class SegmentRule extends TargetingRule {

    private final Segment segment;

    public SegmentRule(Long id, String flagKey, String environmentKey, int priority,
                       boolean active, String variationKey, Segment segment) {
        super(id, flagKey, environmentKey, priority, active, variationKey);
        if (segment == null) {
            throw new InvalidRuleException(InvalidRuleException.SEGMENT_NOT_FOUND, "Segment must not be null");
        }
        this.segment = segment;
    }

    @Override
    public boolean matches(EvaluationContext context) {
        if (context == null) {
            return false;
        }
        return segment.contains(context);
    }

    @Override
    public RuleType getType() {
        return RuleType.SEGMENT;
    }

    public Segment getSegment() {
        return segment;
    }
}
