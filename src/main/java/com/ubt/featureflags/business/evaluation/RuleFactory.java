package com.ubt.featureflags.business.evaluation;

import com.ubt.featureflags.data.evaluation.SegmentEntity;
import com.ubt.featureflags.data.evaluation.SegmentRepository;
import com.ubt.featureflags.data.evaluation.TargetingRuleEntity;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Map;

/**
 * «Factory» Modeli Factory: vendi i vetem ku krijohen rregullat e targetimit.
 * <p>
 * Rregulla krijohet sipas tipit (RuleType), si nga kerkesa e administratorit (create) ashtu edhe nga
 * te dhenat e ruajtura ne baze (fromEntity). Keshtu as EvaluationService as RuleService nuk kane
 * switch sipas llojit te rregulles (DDD 3.1.2 dhe 3.4.2).
 */
@Component
public class RuleFactory {

    /** Parametri i PercentageRule ne params. */
    public static final String PERCENTAGE = "percentage";
    /** Parametri i SegmentRule ne params. */
    public static final String SEGMENT_KEY = "segmentKey";

    private final SegmentRepository segmentRepository;

    public RuleFactory(SegmentRepository segmentRepository) {
        this.segmentRepository = segmentRepository;
    }

    /** Krijon nje rregull te re, aktive, nga kerkesa e administratorit. */
    public TargetingRule create(String flagKey, String environmentKey, RuleType type, int priority,
                               String variationKey, Map<String, String> params) {
        if (type == null) {
            throw new InvalidRuleException(InvalidRuleException.INVALID_RULE, "Rule type must not be empty");
        }
        if (variationKey == null || variationKey.isBlank()) {
            throw new InvalidRuleException(InvalidRuleException.INVALID_RULE, "Variation key must not be empty");
        }
        if (priority < 0) {
            throw new InvalidRuleException(InvalidRuleException.INVALID_RULE, "Priority must be >= 0");
        }
        switch (type) {
            case PERCENTAGE:
                return new PercentageRule(null, flagKey, environmentKey, priority, true, variationKey,
                        parsePercentage(param(params, PERCENTAGE)));
            case SEGMENT:
                return new SegmentRule(null, flagKey, environmentKey, priority, true, variationKey,
                        loadSegment(param(params, SEGMENT_KEY)));
            default:
                throw new InvalidRuleException(InvalidRuleException.INVALID_RULE, "Unknown rule type " + type);
        }
    }

    /** Kthen rreshtin e tabeles targeting_rule ne objektin TargetingRule perkates. */
    public TargetingRule fromEntity(TargetingRuleEntity e) {
        RuleType type = RuleType.valueOf(e.getType());
        switch (type) {
            case PERCENTAGE:
                return new PercentageRule(e.getId(), e.getFlagKey(), e.getEnvironmentKey(), e.getPriority(),
                        e.isActive(), e.getVariationKey(), e.getPercentage() == null ? 0 : e.getPercentage());
            case SEGMENT:
                return new SegmentRule(e.getId(), e.getFlagKey(), e.getEnvironmentKey(), e.getPriority(),
                        e.isActive(), e.getVariationKey(), loadSegment(e.getSegmentKey()));
            default:
                throw new IllegalStateException("Unknown rule type " + type);
        }
    }

    /** Kthen rregullen ne rresht te tabeles targeting_rule per ruajtje. */
    public TargetingRuleEntity toEntity(TargetingRule rule) {
        Integer percentage = null;
        String segmentKey = null;
        if (rule instanceof PercentageRule) {
            percentage = ((PercentageRule) rule).getPercentage();
        } else if (rule instanceof SegmentRule) {
            segmentKey = ((SegmentRule) rule).getSegment().getKey();
        }
        return new TargetingRuleEntity(rule.getId(), rule.getFlagKey(), rule.getEnvironmentKey(),
                rule.getType().name(), rule.getPriority(), rule.isActive(), rule.getVariationKey(),
                percentage, segmentKey);
    }

    private Segment loadSegment(String segmentKey) {
        if (segmentKey == null || segmentKey.isBlank()) {
            throw new InvalidRuleException(InvalidRuleException.INVALID_RULE, "segmentKey must not be empty");
        }
        SegmentEntity e = segmentRepository.findByKey(segmentKey)
                .orElseThrow(() -> new InvalidRuleException(InvalidRuleException.SEGMENT_NOT_FOUND,
                        "Segment '" + segmentKey + "' was not found"));
        return toSegment(e);
    }

    /** Kthen rreshtin e tabeles segment ne objektin Segment. */
    public Segment toSegment(SegmentEntity e) {
        return new Segment(e.getKey(), e.getName(), e.getAttribute(), Operator.valueOf(e.getOperator()),
                Arrays.asList(e.getValues().split(",")));
    }

    private static int parsePercentage(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (RuntimeException e) {
            throw new InvalidRuleException(InvalidRuleException.INVALID_PERCENTAGE,
                    "Percentage must be a number between 0 and 100");
        }
    }

    private static String param(Map<String, String> params, String name) {
        String value = params == null ? null : params.get(name);
        if (value == null || value.isBlank()) {
            throw new InvalidRuleException(InvalidRuleException.INVALID_RULE, "Parameter '" + name + "' is required");
        }
        return value;
    }
}
