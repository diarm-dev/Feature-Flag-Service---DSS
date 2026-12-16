package com.ubt.featureflags.business.evaluation;

import com.ubt.featureflags.business.flags.FeatureFlag;
import com.ubt.featureflags.business.flags.FlagConfiguration;
import com.ubt.featureflags.business.flags.FlagService;
import com.ubt.featureflags.business.flags.Variation;
import com.ubt.featureflags.data.evaluation.TargetingRuleRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Vleresimi i flag-ut per nje perdorues (DDD 3.2.4, op-spec e evaluate).
 * <p>
 * Lexon flag-un dhe konfigurimin nga FlagService (Flag Lifecycle), pastaj kontrollon rregullat aktive
 * sipas prioritetit. Rregullat i krijon RuleFactory dhe i thirren vetem me matches(context), pa e ditur
 * llojin e tyre (Strategy). Vleresimi nuk ndryshon asnje te dhene dhe nuk hedh perjashtim kur ndodh
 * nje gabim: kthen variacionin default me reason ERROR, keshtu aplikacioni klient vazhdon te punoje.
 */
@Service
public class EvaluationService {

    private final FlagService flagService;
    private final TargetingRuleRepository ruleRepository;
    private final RuleFactory ruleFactory;

    public EvaluationService(FlagService flagService, TargetingRuleRepository ruleRepository,
                             RuleFactory ruleFactory) {
        this.flagService = flagService;
        this.ruleRepository = ruleRepository;
        this.ruleFactory = ruleFactory;
    }

    /**
     * Nuk ka @Transactional: gabimi i FlagService do ta anulonte transaksionin e perbashket dhe
     * kerkesa do te deshtonte, ne vend qe te kthehej rezultati me reason ERROR.
     */
    public EvaluationResult evaluate(String flagKey, String envKey, EvaluationContext context) {
        requireText(flagKey, "flagKey");
        requireText(envKey, "envKey");
        if (context == null || context.getUserId() == null || context.getUserId().isBlank()) {
            throw new IllegalArgumentException("userId must not be empty");
        }

        FeatureFlag flag;
        FlagConfiguration config;
        try {
            flag = flagService.getFlag(flagKey);
            config = flagService.getConfiguration(flagKey, envKey);
        } catch (RuntimeException e) {
            // (4) flag-u ose konfigurimi nuk gjenden
            return new EvaluationResult(flagKey, null, null, EvaluationResult.ERROR);
        }
        if (flag == null || config == null) {
            return new EvaluationResult(flagKey, null, null, EvaluationResult.ERROR);
        }

        // (1) flag-u nuk eshte Active ose eshte i fikur ne kete ambient
        if (!flag.isEvaluable() || !config.isEnabled()) {
            return defaultResult(flag, config, EvaluationResult.FLAG_OFF);
        }

        try {
            // (2) rregulla e pare aktive qe perputhet jep variacionin
            for (TargetingRule rule : loadRules(flagKey, envKey)) {
                if (rule.isActive() && rule.matches(context)) {
                    return result(flag, rule.getVariationKey(), EvaluationResult.RULE_MATCH);
                }
            }
        } catch (RuntimeException e) {
            // (4) gabim gjate leximit te rregullave
            return defaultResult(flag, config, EvaluationResult.ERROR);
        }

        // (3) asnje rregull nuk u perputh
        return defaultResult(flag, config, EvaluationResult.DEFAULT);
    }

    /** Rregullat e flag-ut ne ambient, te renditura sipas prioritetit, me nje pyetje te vetme. */
    private List<TargetingRule> loadRules(String flagKey, String envKey) {
        List<TargetingRule> rules = new ArrayList<>();
        ruleRepository.findByFlagKeyAndEnvironmentKeyOrderByPriority(flagKey, envKey)
                .forEach(entity -> rules.add(ruleFactory.fromEntity(entity)));
        return rules;
    }

    private EvaluationResult defaultResult(FeatureFlag flag, FlagConfiguration config, String reason) {
        return result(flag, config.getDefaultVariationKey(), reason);
    }

    private static EvaluationResult result(FeatureFlag flag, String variationKey, String reason) {
        Variation variation = variationKey == null ? null : flag.getVariation(variationKey);
        String value = variation == null ? null : variation.getValue();
        return new EvaluationResult(flag.getKey(), variationKey, value, reason);
    }

    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be empty");
        }
    }
}
