package it.aura.policy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class RewardPolicyTest {

    private final IRewardPolicy policy = new RewardPolicy();

    @ParameterizedTest(name = "moved={0}, goal={1}, bonus={2} -> {3}")
    @CsvSource({
            // moved, goalReached, bonusJustCollected, expected
            "true,  false, false, -1",
            "false, false, false, -2",
            "true,  true,  false, 10",
            "true,  false, true,   7",
            "true,  true,  true,  18"
    })
    void shouldKeepTheOriginalRewardValues(boolean moved, boolean goalReached, boolean bonus, int expected) {
        assertEquals(expected, policy.calculateReward(new StepOutcome(moved, goalReached, bonus, 0)));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 10, 125})
    void shouldIgnoreArrivalState(int arrivalState) {
        assertEquals(-1, policy.calculateReward(new StepOutcome(true, false, false, arrivalState)));
    }
}
