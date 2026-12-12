package it.aura.policy;

import it.aura.environment.map.Cell;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class RewardPolicyTest {

    private static final double SMALL_BONUS = 8.0;
    private static final double DELTA = 1e-9;

    private final IRewardPolicy policy = new RewardPolicy(SMALL_BONUS);

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void shouldRejectInvalidSmallBonus(double smallBonus) {
        assertThrows(IllegalArgumentException.class, () -> new RewardPolicy(smallBonus));
    }

    @Test
    void shouldUseTheConfiguredSmallBonus() {
        IRewardPolicy custom = new RewardPolicy(2.0);

        assertEquals(-1.0 + 2.0, custom.calculateReward(new StepOutcome(true, false, Cell.SMALL_REWARD, 0)), DELTA);
    }

    @Test
    void shouldNotAddTheSmallBonusWhenNothingIsCollected() {
        IRewardPolicy custom = new RewardPolicy(2.0);

        assertEquals(-1.0, custom.calculateReward(new StepOutcome(true, false, Cell.EMPTY, 0)), DELTA);
    }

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
        assertEquals(expected, policy.calculateReward(new StepOutcome(moved, goalReached, bonus, 0)), DELTA);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 10, 125})
    void shouldIgnoreArrivalState(int arrivalState) {
        assertEquals(-1.0, policy.calculateReward(new StepOutcome(true, false, Cell.EMPTY, arrivalState)), DELTA);
    }
}
