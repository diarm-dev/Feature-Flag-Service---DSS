package com.ubt.featureflags.business.evaluation;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Testet per PercentageRule.matches (DDD 3.2.4). */
class PercentageRuleTest {

    private static PercentageRule rule(int percentage) {
        return new PercentageRule(1L, "new-checkout", "production", 1, true, "on", percentage);
    }

    private static EvaluationContext user(int i) {
        return new EvaluationContext("user-" + i, Map.of());
    }

    @Test
    void zeroPercentMatchesNobody() {
        PercentageRule rule = rule(0);
        for (int i = 0; i < 1000; i++) {
            assertFalse(rule.matches(user(i)));
        }
    }

    @Test
    void hundredPercentMatchesEverybody() {
        PercentageRule rule = rule(100);
        for (int i = 0; i < 1000; i++) {
            assertTrue(rule.matches(user(i)));
        }
    }

    @Test
    void sameUserAlwaysGetsSameResult() {
        PercentageRule rule = rule(30);
        boolean first = rule.matches(user(7));
        for (int i = 0; i < 100; i++) {
            assertEquals(first, rule.matches(user(7)));
        }
    }

    @Test
    void usersKeepTheFlagWhenPercentageIncreases() {
        PercentageRule rule = rule(20);
        boolean[] before = new boolean[1000];
        for (int i = 0; i < 1000; i++) {
            before[i] = rule.matches(user(i));
        }
        rule.setPercentage(50);
        for (int i = 0; i < 1000; i++) {
            if (before[i]) {
                assertTrue(rule.matches(user(i)), "user-" + i + " lost the flag");
            }
        }
    }

    @Test
    void roughlyThePercentageOfUsersMatch() {
        PercentageRule rule = rule(30);
        int matched = 0;
        for (int i = 0; i < 10000; i++) {
            if (rule.matches(user(i))) {
                matched++;
            }
        }
        assertTrue(matched > 2500 && matched < 3500, "matched " + matched + " of 10000");
    }

    @Test
    void percentageOutsideZeroToHundredIsRejected() {
        InvalidRuleException e = assertThrows(InvalidRuleException.class, () -> rule(101));
        assertEquals(InvalidRuleException.INVALID_PERCENTAGE, e.getReason());
        assertThrows(InvalidRuleException.class, () -> rule(-1));
    }

    @Test
    void userWithoutIdDoesNotMatch() {
        assertFalse(rule(100).matches(new EvaluationContext(" ", Map.of())));
    }
}
