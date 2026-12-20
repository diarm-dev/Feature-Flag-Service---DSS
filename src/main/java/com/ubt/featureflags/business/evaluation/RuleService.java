package com.ubt.featureflags.business.evaluation;

import com.ubt.featureflags.business.flags.FeatureFlag;
import com.ubt.featureflags.business.flags.FlagService;
import com.ubt.featureflags.data.evaluation.SegmentEntity;
import com.ubt.featureflags.data.evaluation.SegmentRepository;
import com.ubt.featureflags.data.evaluation.TargetingRuleEntity;
import com.ubt.featureflags.data.evaluation.TargetingRuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * Menaxhimi i rregullave, segmenteve dhe i rollout-it (DDD 3.1.2).
 * <p>
 * Çdo ndryshim i nje rregulle regjistrohet te Flag Lifecycle me FlagService.recordRuleChange, ne te
 * njejtin transaksion me ruajtjen: keshtu versioni i konfigurimit rritet dhe ndryshimi del ne historik
 * (Audit &amp; History). Kur nje para-kusht nuk plotesohet hidhet InvalidRuleException dhe asgje nuk ndryshon.
 * Operacionet i therret vetem administratori (kontrolli behet nga common.auth).
 */
@Service
public class RuleService {

    private static final String ARCHIVED = "Archived";

    private final FlagService flagService;
    private final TargetingRuleRepository ruleRepository;
    private final SegmentRepository segmentRepository;
    private final RuleFactory ruleFactory;

    public RuleService(FlagService flagService, TargetingRuleRepository ruleRepository,
                       SegmentRepository segmentRepository, RuleFactory ruleFactory) {
        this.flagService = flagService;
        this.ruleRepository = ruleRepository;
        this.segmentRepository = segmentRepository;
        this.ruleFactory = ruleFactory;
    }

    /** Shton nje rregull te re targetimi; rregulla krijohet ne gjendjen Aktive. */
    @Transactional
    public TargetingRule addRule(String flagKey, String envKey, RuleType type, int priority,
                                 String variationKey, Map<String, String> params, String actor) {
        requireText(flagKey, "flagKey");
        requireText(envKey, "envKey");
        requireText(actor, "actor");
        FeatureFlag flag = requireNotArchived(flagKey);
        if (variationKey == null || flag.getVariation(variationKey) == null) {
            throw new InvalidRuleException(InvalidRuleException.INVALID_RULE,
                    "Flag '" + flagKey + "' has no variation '" + variationKey + "'");
        }
        TargetingRule rule = ruleFactory.create(flagKey, envKey, type, priority, variationKey, params);
        TargetingRule saved = ruleFactory.fromEntity(ruleRepository.save(ruleFactory.toEntity(rule)));
        flagService.recordRuleChange(flagKey, envKey, null, describe(saved), actor);
        return saved;
    }

    /**
     * Ndryshon perqindjen e publikimit gradual (DDD 3.2.4, op-spec e changeRollout).
     * Bucket i perdoruesve nuk ndryshon, prandaj kur perqindja rritet perdoruesit qe e kishin
     * flag-un te ndezur e mbajne ate.
     */
    @Transactional
    public PercentageRule changeRollout(String flagKey, String envKey, int percentage, String actor) {
        requireText(flagKey, "flagKey");
        requireText(envKey, "envKey");
        requireText(actor, "actor");
        if (percentage < 0 || percentage > 100) {
            throw new InvalidRuleException(InvalidRuleException.INVALID_PERCENTAGE,
                    "Percentage must be between 0 and 100, was " + percentage);
        }
        requireNotArchived(flagKey);

        PercentageRule rule = findPercentageRule(flagKey, envKey);
        int old = rule.getPercentage();
        rule.setPercentage(percentage);
        ruleRepository.save(ruleFactory.toEntity(rule));
        flagService.recordRuleChange(flagKey, envKey, "percentage=" + old, "percentage=" + percentage, actor);
        return rule;
    }

    /** Joaktive -> Aktive. */
    @Transactional
    public TargetingRule activateRule(Long ruleId, String actor) {
        requireText(actor, "actor");
        TargetingRule rule = findRule(ruleId);
        rule.activate();
        ruleRepository.save(ruleFactory.toEntity(rule));
        flagService.recordRuleChange(rule.getFlagKey(), rule.getEnvironmentKey(),
                "rule " + ruleId + " active=false", "rule " + ruleId + " active=true", actor);
        return rule;
    }

    /** Aktive -> Joaktive. */
    @Transactional
    public TargetingRule deactivateRule(Long ruleId, String actor) {
        requireText(actor, "actor");
        TargetingRule rule = findRule(ruleId);
        rule.deactivate();
        ruleRepository.save(ruleFactory.toEntity(rule));
        flagService.recordRuleChange(rule.getFlagKey(), rule.getEnvironmentKey(),
                "rule " + ruleId + " active=true", "rule " + ruleId + " active=false", actor);
        return rule;
    }

    /** Krijon nje segment perdoruesish; çelesi i segmentit duhet te jete unik. */
    @Transactional
    public Segment createSegment(String key, String name, String attribute, Operator operator,
                                 List<String> values, String actor) {
        requireText(actor, "actor");
        Segment segment = new Segment(key, name, attribute, operator, values);
        if (segmentRepository.existsByKey(key)) {
            throw new InvalidRuleException(InvalidRuleException.SEGMENT_EXISTS,
                    "Segment '" + key + "' already exists");
        }
        segmentRepository.save(new SegmentEntity(null, segment.getKey(), segment.getName(),
                segment.getAttribute(), segment.getOperator().name(), String.join(",", segment.getValues())));
        return segment;
    }

    /** Rregullat e nje flag-u ne nje ambient, te renditura sipas prioritetit (per panelin e administrimit). */
    @Transactional(readOnly = true)
    public List<TargetingRule> getRules(String flagKey, String envKey) {
        requireText(flagKey, "flagKey");
        requireText(envKey, "envKey");
        return ruleRepository.findByFlagKeyAndEnvironmentKeyOrderByPriority(flagKey, envKey).stream()
                .map(ruleFactory::fromEntity)
                .toList();
    }

    /** Te gjitha segmentet, te renditura sipas çelesit. */
    @Transactional(readOnly = true)
    public List<Segment> getSegments() {
        return segmentRepository.findAllByOrderByKey().stream()
                .map(ruleFactory::toSegment)
                .toList();
    }

    private FeatureFlag requireNotArchived(String flagKey) {
        FeatureFlag flag = flagService.getFlag(flagKey);
        if (flag.getState() != null && ARCHIVED.equalsIgnoreCase(flag.getState().getName())) {
            throw new InvalidRuleException(InvalidRuleException.FLAG_ARCHIVED,
                    "Flag '" + flagKey + "' is archived");
        }
        return flag;
    }

    private PercentageRule findPercentageRule(String flagKey, String envKey) {
        for (TargetingRuleEntity entity : ruleRepository.findByFlagKeyAndEnvironmentKeyOrderByPriority(flagKey, envKey)) {
            if (RuleType.PERCENTAGE.name().equals(entity.getType())) {
                return (PercentageRule) ruleFactory.fromEntity(entity);
            }
        }
        throw new InvalidRuleException(InvalidRuleException.NO_PERCENTAGE_RULE,
                "Flag '" + flagKey + "' has no percentage rule in '" + envKey + "'");
    }

    private TargetingRule findRule(Long ruleId) {
        if (ruleId == null) {
            throw new IllegalArgumentException("ruleId must not be empty");
        }
        return ruleRepository.findById(ruleId)
                .map(ruleFactory::fromEntity)
                .orElseThrow(() -> new InvalidRuleException(InvalidRuleException.RULE_NOT_FOUND,
                        "Rule " + ruleId + " was not found"));
    }

    private static String describe(TargetingRule rule) {
        String detail = rule instanceof PercentageRule
                ? "percentage=" + ((PercentageRule) rule).getPercentage()
                : "segment=" + ((SegmentRule) rule).getSegment().getKey();
        return "rule " + rule.getId() + " " + rule.getType() + " " + detail + " -> " + rule.getVariationKey();
    }

    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be empty");
        }
    }
}
