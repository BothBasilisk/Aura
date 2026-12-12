package it.aura.policy;

import it.aura.agent.QLearningAgent;
import it.aura.environment.GridWorld;
import it.aura.environment.TestMaps;
import it.aura.environment.map.Cell;
import it.aura.experiment.ExperimentRunner;
import it.aura.experiment.ExperimentScore;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CompositeRewardPolicyTest {

    private static final double DELTA = 1e-9;

    private static final double SMALL_BONUS = 8.0;
    private static final StepOutcome OUTCOME = new StepOutcome(true, false, Cell.EMPTY, 12);

    // ==========================================
    // CONSTRUCTION
    // ==========================================

    @Test
    void shouldRejectNullList() {
        assertThrows(NullPointerException.class, () -> new CompositeRewardPolicy(null));
    }

    @Test
    void shouldRejectNullPolicyInList() {
        List<IRewardPolicy> policies = Arrays.asList(new RewardPolicy(SMALL_BONUS), null);

        assertThrows(NullPointerException.class, () -> new CompositeRewardPolicy(policies));
    }

    @Test
    void shouldBeUsableWhereverARewardPolicyIsExpected() {
        IRewardPolicy policy = new CompositeRewardPolicy(List.of(new RewardPolicy(SMALL_BONUS)));

        assertNotNull(policy);
    }

    // ==========================================
    // SUM
    // ==========================================

    @Test
    void shouldReturnZeroWhenEmpty() {
        IRewardPolicy policy = new CompositeRewardPolicy(List.of());

        assertEquals(0.0, policy.calculateReward(OUTCOME), DELTA);
    }

    @Test
    void shouldSumAllPolicies() {
        IRewardPolicy policy = new CompositeRewardPolicy(List.of(fixed(1.5), fixed(-4.0), fixed(0.25)));

        assertEquals(-2.25, policy.calculateReward(OUTCOME), DELTA);
    }

    @Test
    void shouldPassSameOutcomeToEveryPolicy() {
        RecordingPolicy first = new RecordingPolicy();
        RecordingPolicy second = new RecordingPolicy();
        IRewardPolicy policy = new CompositeRewardPolicy(List.of(first, second));

        policy.calculateReward(OUTCOME);

        assertEquals(List.of(OUTCOME), first.outcomes());
        assertEquals(List.of(OUTCOME), second.outcomes());
    }

    @Test
    void shouldNotBeAffectedByChangesToTheOriginalList() {
        List<IRewardPolicy> policies = new ArrayList<>(List.of(fixed(1.0)));
        IRewardPolicy policy = new CompositeRewardPolicy(policies);

        policies.add(fixed(100.0));

        assertEquals(1.0, policy.calculateReward(OUTCOME), DELTA);
    }

    @Test
    void shouldSumCuriosityOnTopOfBaseReward() {
        IRewardPolicy policy = new CompositeRewardPolicy(List.of(new RewardPolicy(SMALL_BONUS), new CuriosityRewardPolicy(2.0)));

        assertEquals(-1.0 + 2.0, policy.calculateReward(OUTCOME), DELTA);
        assertEquals(-1.0 + 2.0 / Math.sqrt(2), policy.calculateReward(OUTCOME), DELTA);
    }

    // ==========================================
    // EQUIVALENCE WITH THE BASE REWARD
    // ==========================================

    @ParameterizedTest(name = "moved={0}, goal={1}, bonus={2}")
    @CsvSource({
            "true,  false, EMPTY",
            "false, false, EMPTY",
            "true,  true,  EMPTY",
            "true,  false, SMALL_REWARD",
            "true,  true,  SMALL_REWARD"
    })
    void shouldMatchBaseRewardWhenCuriosityIsOff(boolean moved, boolean goal, Cell bonus) {
        StepOutcome outcome = new StepOutcome(moved, goal, bonus, 3);
        IRewardPolicy base = new RewardPolicy(SMALL_BONUS);
        IRewardPolicy composite = new CompositeRewardPolicy(List.of(new RewardPolicy(SMALL_BONUS), new CuriosityRewardPolicy(0.0)));

        assertEquals(base.calculateReward(outcome), composite.calculateReward(outcome), DELTA);
    }

    /** Regression check: same total score as the base reward alone (-266 with the position-only state, -260 before step 3). */
    @Test
    void shouldKeepOriginalTrainingScoresWithBaseRewardOnly() {
        GridWorld grid = TestMaps.legacyGrid();
        QLearningAgent agent = new QLearningAgent(grid.getTotalStates(), grid.getTotalActions(), 0.5, 0.9, 7L);
        IRewardPolicy policy = new CompositeRewardPolicy(List.of(new RewardPolicy(SMALL_BONUS), new CuriosityRewardPolicy(0.0)));
        ExperimentRunner runner = new ExperimentRunner(grid, agent, policy);

        List<ExperimentScore> scores = runner.startExperiment(50, 30, true, 0.2);

        assertEquals(-266.0, scores.stream().mapToDouble(ExperimentScore::totalScore).sum(), DELTA);
    }

    // ==========================================
    // TEST DOUBLES
    // ==========================================

    private static IRewardPolicy fixed(double reward) {
        return outcome -> reward;
    }

    private static final class RecordingPolicy implements IRewardPolicy {
        private final List<StepOutcome> outcomes = new ArrayList<>();

        @Override
        public double calculateReward(StepOutcome outcome) {
            outcomes.add(outcome);
            return 0.0;
        }

        List<StepOutcome> outcomes() {
            return List.copyOf(outcomes);
        }
    }
}
