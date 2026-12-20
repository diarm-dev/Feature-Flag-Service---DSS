package com.ubt.featureflags.business.evaluation;

import com.ubt.featureflags.business.flags.FeatureFlag;
import com.ubt.featureflags.business.flags.FlagService;
import com.ubt.featureflags.business.flags.FlagState;
import com.ubt.featureflags.data.evaluation.SegmentEntity;
import com.ubt.featureflags.data.evaluation.SegmentRepository;
import com.ubt.featureflags.data.evaluation.TargetingRuleEntity;
import com.ubt.featureflags.data.evaluation.TargetingRuleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Testet per RuleService: changeRollout (DDD 3.2.4) dhe kalimet e gjendjes se rregulles. */
class RuleServiceTest {

    private static final String FLAG = "new-checkout";
    private static final String ENV = "production";

    private FlagService flagService;
    private TargetingRuleRepository ruleRepository;
    private SegmentRepository segmentRepository;
    private RuleService service;
    private FlagState state;

    @BeforeEach
    void setUp() {
        flagService = mock(FlagService.class);
        ruleRepository = mock(TargetingRuleRepository.class);
        segmentRepository = mock(SegmentRepository.class);
        service = new RuleService(flagService, ruleRepository, segmentRepository, new RuleFactory(segmentRepository));

        state = mock(FlagState.class);
        when(state.getName()).thenReturn("Active");
        FeatureFlag flag = mock(FeatureFlag.class);
        when(flag.getState()).thenReturn(state);
        when(flagService.getFlag(FLAG)).thenReturn(flag);
        when(ruleRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private void givenRollout(int percentage) {
        when(ruleRepository.findByFlagKeyAndEnvironmentKeyOrderByPriority(FLAG, ENV)).thenReturn(List.of(
                new TargetingRuleEntity(5L, FLAG, ENV, "PERCENTAGE", 1, true, "on", percentage, null)));
    }

    @Test
    void changeRolloutSavesAndRecordsTheChange() {
        givenRollout(20);

        PercentageRule rule = service.changeRollout(FLAG, ENV, 50, "admin");

        assertEquals(50, rule.getPercentage());
        verify(ruleRepository).save(any(TargetingRuleEntity.class));
        verify(flagService).recordRuleChange(FLAG, ENV, "percentage=20", "percentage=50", "admin");
    }

    @Test
    void changeRolloutRejectsInvalidPercentage() {
        givenRollout(20);

        InvalidRuleException e = assertThrows(InvalidRuleException.class,
                () -> service.changeRollout(FLAG, ENV, 150, "admin"));

        assertEquals(InvalidRuleException.INVALID_PERCENTAGE, e.getReason());
        verify(ruleRepository, never()).save(any());
        verify(flagService, never()).recordRuleChange(anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void changeRolloutRejectsArchivedFlag() {
        givenRollout(20);
        when(state.getName()).thenReturn("Archived");

        InvalidRuleException e = assertThrows(InvalidRuleException.class,
                () -> service.changeRollout(FLAG, ENV, 50, "admin"));

        assertEquals(InvalidRuleException.FLAG_ARCHIVED, e.getReason());
        verify(ruleRepository, never()).save(any());
    }

    @Test
    void changeRolloutWithoutPercentageRuleIsRejected() {
        when(ruleRepository.findByFlagKeyAndEnvironmentKeyOrderByPriority(FLAG, ENV)).thenReturn(List.of());

        InvalidRuleException e = assertThrows(InvalidRuleException.class,
                () -> service.changeRollout(FLAG, ENV, 50, "admin"));

        assertEquals(InvalidRuleException.NO_PERCENTAGE_RULE, e.getReason());
    }

    @Test
    void deactivateThenActivateAgain() {
        when(ruleRepository.findById(5L)).thenReturn(Optional.of(
                new TargetingRuleEntity(5L, FLAG, ENV, "PERCENTAGE", 1, true, "on", 20, null)));

        TargetingRule rule = service.deactivateRule(5L, "admin");

        assertFalse(rule.isActive());
        verify(flagService).recordRuleChange(FLAG, ENV, "rule 5 active=true", "rule 5 active=false", "admin");
    }

    @Test
    void activatingAnActiveRuleIsRejected() {
        when(ruleRepository.findById(5L)).thenReturn(Optional.of(
                new TargetingRuleEntity(5L, FLAG, ENV, "PERCENTAGE", 1, true, "on", 20, null)));

        InvalidRuleException e = assertThrows(InvalidRuleException.class, () -> service.activateRule(5L, "admin"));

        assertEquals(InvalidRuleException.RULE_ALREADY_ACTIVE, e.getReason());
        verify(ruleRepository, never()).save(any());
    }

    @Test
    void unknownRuleIsRejected() {
        when(ruleRepository.findById(9L)).thenReturn(Optional.empty());

        InvalidRuleException e = assertThrows(InvalidRuleException.class, () -> service.activateRule(9L, "admin"));

        assertEquals(InvalidRuleException.RULE_NOT_FOUND, e.getReason());
    }

    @Test
    void getRulesReturnsTheRulesInPriorityOrder() {
        when(segmentRepository.findByKey("kosova")).thenReturn(Optional.of(
                new SegmentEntity(1L, "kosova", "Kosova", "country", "IN", "XK")));
        when(ruleRepository.findByFlagKeyAndEnvironmentKeyOrderByPriority(FLAG, ENV)).thenReturn(List.of(
                new TargetingRuleEntity(4L, FLAG, ENV, "SEGMENT", 1, true, "on", null, "kosova"),
                new TargetingRuleEntity(5L, FLAG, ENV, "PERCENTAGE", 2, false, "on", 30, null)));

        List<TargetingRule> rules = service.getRules(FLAG, ENV);

        assertEquals(2, rules.size());
        assertEquals("kosova", ((SegmentRule) rules.get(0)).getSegment().getKey());
        assertEquals(30, ((PercentageRule) rules.get(1)).getPercentage());
        assertFalse(rules.get(1).isActive());
    }

    @Test
    void getSegmentsReadsTheValuesOfEachSegment() {
        when(segmentRepository.findAllByOrderByKey()).thenReturn(List.of(
                new SegmentEntity(1L, "ballkani", "Ballkani", "country", "IN", "XK,AL,MK")));

        List<Segment> segments = service.getSegments();

        assertEquals(1, segments.size());
        assertEquals(List.of("XK", "AL", "MK"), segments.get(0).getValues());
        assertEquals(Operator.IN, segments.get(0).getOperator());
    }
}
