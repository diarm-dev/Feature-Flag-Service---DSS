package com.ubt.featureflags.presentation.evaluation;

import com.ubt.featureflags.business.evaluation.PercentageRule;
import com.ubt.featureflags.business.evaluation.SegmentRule;
import com.ubt.featureflags.business.evaluation.TargetingRule;

/** Paraqitja e nje TargetingRule ne pergjigjen JSON. */
public class RuleResponse {

    private final Long id;
    private final String flagKey;
    private final String environment;
    private final String type;
    private final int priority;
    private final boolean active;
    private final String variationKey;
    private final Integer percentage;
    private final String segmentKey;

    private RuleResponse(TargetingRule rule) {
        this.id = rule.getId();
        this.flagKey = rule.getFlagKey();
        this.environment = rule.getEnvironmentKey();
        this.type = rule.getType().name();
        this.priority = rule.getPriority();
        this.active = rule.isActive();
        this.variationKey = rule.getVariationKey();
        this.percentage = rule instanceof PercentageRule ? ((PercentageRule) rule).getPercentage() : null;
        this.segmentKey = rule instanceof SegmentRule ? ((SegmentRule) rule).getSegment().getKey() : null;
    }

    public static RuleResponse from(TargetingRule rule) {
        return new RuleResponse(rule);
    }

    public Long getId() {
        return id;
    }

    public String getFlagKey() {
        return flagKey;
    }

    public String getEnvironment() {
        return environment;
    }

    public String getType() {
        return type;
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

    public Integer getPercentage() {
        return percentage;
    }

    public String getSegmentKey() {
        return segmentKey;
    }
}
