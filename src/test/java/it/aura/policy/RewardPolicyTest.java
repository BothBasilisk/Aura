package it.aura.policy;

import it.aura.environment.map.Cell;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class RewardPolicyTest {

    private final IRewardPolicy policy = new RewardPolicy();

    @ParameterizedTest(name = "moved={0}, goal={1}, bonus={2} -> {3}")
    @CsvSource({
            // moved, goalReached, collectedCell, expected
            "true,  false, EMPTY, -1",
            "false, false, EMPTY, -2",
            "true,  true,  EMPTY, 10",
            "true,  false, SMALL_REWARD,   7",
            "true,  true,  SMALL_REWARD,  18"
    })
    void shouldKeepTheOriginalRewardValues(boolean moved, boolean goalReached, Cell bonus, double expected) {
        assertEquals(expected, policy.calculateReward(new StepOutcome(moved, goalReached, bonus, 0)), 1e-9);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 10, 125})
    void shouldIgnoreArrivalState(int arrivalState) {
        assertEquals(-1.0, policy.calculateReward(new StepOutcome(true, false, Cell.EMPTY, arrivalState)), 1e-9);
    }
}
