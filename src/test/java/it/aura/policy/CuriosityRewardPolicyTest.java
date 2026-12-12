package it.aura.policy;

import it.aura.environment.map.Cell;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class CuriosityRewardPolicyTest {

    private static final double DELTA = 1e-9;
    private static final double BETA = 2.0;

    // ==========================================
    // CONSTRUCTION
    // ==========================================

    @ParameterizedTest
    @ValueSource(doubles = {0.0, 0.5, 2.0})
    void shouldAcceptNonNegativeCuriosity(double beta) {
        assertDoesNotThrow(() -> new CuriosityRewardPolicy(beta));
    }

    @ParameterizedTest
    @ValueSource(doubles = {-0.1, -1.0})
    void shouldRejectNegativeCuriosity(double beta) {
        assertThrows(IllegalArgumentException.class, () -> new CuriosityRewardPolicy(beta));
    }

    /**
     * NaN is not less than zero (every comparison with NaN is false), and an infinite β would
     * make every bonus infinite: both would silently corrupt the Q-table.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY})
    void shouldRejectNonFiniteCuriosity(double beta) {
        assertThrows(IllegalArgumentException.class, () -> new CuriosityRewardPolicy(beta));
    }

    // ==========================================
    // BONUS DECAY
    // ==========================================

    @Test
    void shouldDecayBonusWithSquareRootOfVisits() {
        IRewardPolicy policy = new CuriosityRewardPolicy(BETA);

        assertEquals(BETA, visit(policy, 7), DELTA);
        assertEquals(BETA / Math.sqrt(2), visit(policy, 7), DELTA);
        assertEquals(BETA / Math.sqrt(3), visit(policy, 7), DELTA);
    }

    @Test
    void shouldKeepBonusBetweenZeroAndBeta() {
        IRewardPolicy policy = new CuriosityRewardPolicy(BETA);
        double previous = Double.MAX_VALUE;

        for (int i = 0; i < 100; i++) {
            double bonus = visit(policy, 3);
            assertTrue(bonus > 0 && bonus <= BETA);
            assertTrue(bonus < previous, "Bonus must strictly decrease with each visit");
            previous = bonus;
        }
    }

    @Test
    void shouldCountEachStateSeparately() {
        IRewardPolicy policy = new CuriosityRewardPolicy(BETA);

        visit(policy, 1);
        visit(policy, 1);

        assertEquals(BETA, visit(policy, 2), DELTA);
        assertEquals(BETA / Math.sqrt(3), visit(policy, 1), DELTA);
    }

    @Test
    void shouldIgnoreEverythingButTheArrivalState() {
        IRewardPolicy policy = new CuriosityRewardPolicy(BETA);

        assertEquals(BETA, policy.calculateReward(new StepOutcome(false, false, Cell.EMPTY, 4)), DELTA);
        assertEquals(BETA / Math.sqrt(2), policy.calculateReward(new StepOutcome(true, true, Cell.SMALL_REWARD, 4)), DELTA);
    }

    @Test
    void shouldGiveNoBonusWhenCuriosityIsOff() {
        IRewardPolicy policy = new CuriosityRewardPolicy(0.0);

        for (int i = 0; i < 5; i++) {
            assertEquals(0.0, visit(policy, i % 2), DELTA);
        }
    }

    @Test
    void shouldNotShareVisitCountsBetweenInstances() {
        IRewardPolicy first = new CuriosityRewardPolicy(BETA);
        IRewardPolicy second = new CuriosityRewardPolicy(BETA);

        visit(first, 5);
        visit(first, 5);

        assertEquals(BETA, visit(second, 5), DELTA);
    }

    private static double visit(IRewardPolicy policy, int nextState) {
        return policy.calculateReward(new StepOutcome(true, false, Cell.EMPTY, nextState));
    }
}
