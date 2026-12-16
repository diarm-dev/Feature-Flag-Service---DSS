package com.ubt.featureflags.business.evaluation;

import com.ubt.featureflags.business.flags.FeatureFlag;
import com.ubt.featureflags.business.flags.FlagConfiguration;
import com.ubt.featureflags.business.flags.FlagService;
import com.ubt.featureflags.business.flags.Variation;
import com.ubt.featureflags.data.evaluation.SegmentEntity;
import com.ubt.featureflags.data.evaluation.SegmentRepository;
import com.ubt.featureflags.data.evaluation.TargetingRuleEntity;
import com.ubt.featureflags.data.evaluation.TargetingRuleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Testet per EvaluationService.evaluate: rastet FLAG_OFF, RULE_MATCH, DEFAULT dhe ERROR (DDD 3.2.4). */
class EvaluationServiceTest {

    private static final String FLAG = "new-checkout";
    private static final String ENV = "production";

    private FlagService flagService;
    private TargetingRuleRepository ruleRepository;
    private SegmentRepository segmentRepository;
    private EvaluationService service;
    private FeatureFlag flag;
    private FlagConfiguration config;

    @BeforeEach
    void setUp() {
        flagService = mock(FlagService.class);
        ruleRepository = mock(TargetingRuleRepository.class);
        segmentRepository = mock(SegmentRepository.class);
        service = new EvaluationService(flagService, ruleRepository, new RuleFactory(segmentRepository));

        Variation on = variation("on", "true");
        Variation off = variation("off", "false");
        flag = mock(FeatureFlag.class);
        when(flag.getKey()).thenReturn(FLAG);
        when(flag.isEvaluable()).thenReturn(true);
        when(flag.getVariation("on")).thenReturn(on);
        when(flag.getVariation("off")).thenReturn(off);

        config = mock(FlagConfiguration.class);
        when(config.isEnabled()).thenReturn(true);
        when(config.getDefaultVariationKey()).thenReturn("off");

        when(flagService.getFlag(FLAG)).thenReturn(flag);
        when(flagService.getConfiguration(FLAG, ENV)).thenReturn(config);
        when(segmentRepository.findByKey("kosovo")).thenReturn(Optional.of(
                new SegmentEntity(1L, "kosovo", "Kosova", "country", "IN", "XK")));
    }

    private static Variation variation(String key, String value) {
        Variation v = mock(Variation.class);
        when(v.getKey()).thenReturn(key);
        when(v.getValue()).thenReturn(value);
        return v;
    }

    private static TargetingRuleEntity segmentRule(long id, int priority, boolean active, String variationKey) {
        return new TargetingRuleEntity(id, FLAG, ENV, "SEGMENT", priority, active, variationKey, null, "kosovo");
    }

    private static TargetingRuleEntity percentageRule(long id, int priority, int percentage, String variationKey) {
        return new TargetingRuleEntity(id, FLAG, ENV, "PERCENTAGE", priority, true, variationKey, percentage, null);
    }

    private static EvaluationContext userFrom(String country) {
        return new EvaluationContext("u1", Map.of("country", country));
    }

    @Test
    void flagNotActiveReturnsDefaultWithFlagOff() {
        when(flag.isEvaluable()).thenReturn(false);

        EvaluationResult result = service.evaluate(FLAG, ENV, userFrom("XK"));

        assertEquals("off", result.getVariationKey());
        assertEquals("false", result.getValue());
        assertEquals(EvaluationResult.FLAG_OFF, result.getReason());
        verify(ruleRepository, never()).findByFlagKeyAndEnvironmentKeyOrderByPriority(FLAG, ENV);
    }

    @Test
    void flagDisabledInEnvironmentReturnsFlagOff() {
        when(config.isEnabled()).thenReturn(false);

        assertEquals(EvaluationResult.FLAG_OFF, service.evaluate(FLAG, ENV, userFrom("XK")).getReason());
    }

    @Test
    void firstMatchingRuleGivesTheVariation() {
        when(ruleRepository.findByFlagKeyAndEnvironmentKeyOrderByPriority(FLAG, ENV))
                .thenReturn(List.of(segmentRule(1, 1, true, "on"), percentageRule(2, 2, 100, "off")));

        EvaluationResult result = service.evaluate(FLAG, ENV, userFrom("XK"));

        assertEquals("on", result.getVariationKey());
        assertEquals("true", result.getValue());
        assertEquals(EvaluationResult.RULE_MATCH, result.getReason());
    }

    @Test
    void inactiveRulesAreSkipped() {
        when(ruleRepository.findByFlagKeyAndEnvironmentKeyOrderByPriority(FLAG, ENV))
                .thenReturn(List.of(segmentRule(1, 1, false, "on")));

        EvaluationResult result = service.evaluate(FLAG, ENV, userFrom("XK"));

        assertEquals("off", result.getVariationKey());
        assertEquals(EvaluationResult.DEFAULT, result.getReason());
    }

    @Test
    void noMatchingRuleReturnsDefault() {
        when(ruleRepository.findByFlagKeyAndEnvironmentKeyOrderByPriority(FLAG, ENV))
                .thenReturn(List.of(segmentRule(1, 1, true, "on")));

        EvaluationResult result = service.evaluate(FLAG, ENV, userFrom("AL"));

        assertEquals("off", result.getVariationKey());
        assertEquals(EvaluationResult.DEFAULT, result.getReason());
    }

    @Test
    void unknownFlagReturnsErrorWithoutException() {
        when(flagService.getFlag("missing")).thenThrow(new IllegalArgumentException("not found"));

        EvaluationResult result = service.evaluate("missing", ENV, userFrom("XK"));

        assertNull(result.getVariationKey());
        assertEquals(EvaluationResult.ERROR, result.getReason());
    }

    @Test
    void errorWhileReadingRulesReturnsDefaultWithError() {
        when(ruleRepository.findByFlagKeyAndEnvironmentKeyOrderByPriority(FLAG, ENV))
                .thenThrow(new RuntimeException("database down"));

        EvaluationResult result = service.evaluate(FLAG, ENV, userFrom("XK"));

        assertEquals("off", result.getVariationKey());
        assertEquals(EvaluationResult.ERROR, result.getReason());
    }

    @Test
    void missingUserIdIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.evaluate(FLAG, ENV, new EvaluationContext("", Map.of())));
    }
}
