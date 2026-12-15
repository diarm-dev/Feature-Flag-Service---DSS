package com.ubt.featureflags.business.evaluation;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Testet per Segment.contains dhe SegmentRule.matches (DDD 3.2.4). */
class SegmentTest {

    private static EvaluationContext country(String country) {
        return new EvaluationContext("u1", Map.of("country", country));
    }

    @Test
    void equalsAndNotEquals() {
        Segment kosovo = new Segment("kosovo", "Kosova", "country", Operator.EQUALS, List.of("XK"));
        assertTrue(kosovo.contains(country("XK")));
        assertFalse(kosovo.contains(country("AL")));

        Segment notKosovo = new Segment("not-kosovo", "Jo Kosova", "country", Operator.NOT_EQUALS, List.of("XK"));
        assertTrue(notKosovo.contains(country("AL")));
        assertFalse(notKosovo.contains(country("XK")));
    }

    @Test
    void inAndNotIn() {
        Segment region = new Segment("region", "Rajoni", "country", Operator.IN, List.of("XK", "AL"));
        assertTrue(region.contains(country("AL")));
        assertFalse(region.contains(country("DE")));

        Segment outside = new Segment("outside", "Jashte rajonit", "country", Operator.NOT_IN, List.of("XK", "AL"));
        assertTrue(outside.contains(country("DE")));
        assertFalse(outside.contains(country("XK")));
    }

    @Test
    void userWithoutTheAttributeIsNotInTheSegment() {
        Segment notKosovo = new Segment("not-kosovo", "Jo Kosova", "country", Operator.NOT_EQUALS, List.of("XK"));
        assertFalse(notKosovo.contains(new EvaluationContext("u1", Map.of())));
    }

    @Test
    void comparisonIsCaseSensitive() {
        Segment kosovo = new Segment("kosovo", "Kosova", "country", Operator.EQUALS, List.of("XK"));
        assertFalse(kosovo.contains(country("xk")));
    }

    @Test
    void segmentWithoutValuesIsRejected() {
        assertThrows(InvalidRuleException.class,
                () -> new Segment("empty", "Bosh", "country", Operator.IN, List.of()));
    }

    @Test
    void segmentRuleDelegatesToSegment() {
        Segment testers = new Segment("testers", "Testuesit", "role", Operator.EQUALS, List.of("tester"));
        SegmentRule rule = new SegmentRule(1L, "new-checkout", "production", 1, true, "on", testers);
        assertTrue(rule.matches(new EvaluationContext("u1", Map.of("role", "tester"))));
        assertFalse(rule.matches(new EvaluationContext("u2", Map.of("role", "admin"))));
    }
}
