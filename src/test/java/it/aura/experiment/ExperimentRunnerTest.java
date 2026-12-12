package it.aura.experiment;

import it.aura.agent.QLearningAgent;
import it.aura.agent.RandomAgent;
import it.aura.agent.IAgent;
import it.aura.environment.GridWorld;
import it.aura.environment.TestMaps;
import it.aura.policy.IRewardPolicy;
import it.aura.policy.RewardPolicy;
import it.aura.policy.StepOutcome;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExperimentRunnerTest {

    private static final long SEED = 42L;

    private static final double SMALL_BONUS = 8.0;
    private static final double LOW_SMALL_BONUS = 2.0;
    private static final int MAX_ACTIONS = 20;

    @Test
    void shouldRejectNullRewardPolicy() {
        GridWorld grid = TestMaps.legacyGrid();
        RandomAgent agent = newRandomAgent(grid);

        assertThrows(IllegalArgumentException.class, () -> new ExperimentRunner(grid, agent, null));
    }

    @Test
    void shouldRejectNullEnvironment() {
        GridWorld grid = TestMaps.legacyGrid();
        RandomAgent agent = newRandomAgent(grid);

        assertThrows(IllegalArgumentException.class, () -> new ExperimentRunner(null, agent, new RewardPolicy(SMALL_BONUS)));
    }

    @Test
    void shouldRejectNullAgent() {
        GridWorld grid = TestMaps.legacyGrid();

        assertThrows(IllegalArgumentException.class, () -> new ExperimentRunner(grid, null, new RewardPolicy(SMALL_BONUS)));
    }

    @Test
    void shouldPassArrivalStateToPolicy() {
        GridWorld grid = TestMaps.legacyGrid();
        RecordingAgent agent = new RecordingAgent(newRandomAgent(grid));
        CountingPolicy policy = new CountingPolicy(-1);
        ExperimentRunner runner = new ExperimentRunner(grid, agent, policy);

        runner.runEpisode(MAX_ACTIONS, true, 0.0);

        assertFalse(policy.states().isEmpty());
        assertEquals(agent.nextStates(), policy.states());
    }

    @Test
    void shouldUseInjectedPolicyForEveryStep() {
        GridWorld grid = TestMaps.legacyGrid();
        CountingPolicy policy = new CountingPolicy(5);
        ExperimentRunner runner = new ExperimentRunner(grid, newRandomAgent(grid), policy);

        ExperimentScore score = runner.runEpisode(MAX_ACTIONS, false, 0.0);

        assertEquals(score.totalSteps(), policy.calls());
        assertEquals(5.0 * score.totalSteps(), score.totalScore(), 1e-9);
    }

    /**
     * Regression check: results captured on master (before the policy became injectable)
     * with the same seed and configuration.
     */
    @Test
    void shouldKeepTheOriginalTrainingScores() {
        GridWorld grid = TestMaps.legacyGrid();
        QLearningAgent agent = new QLearningAgent(grid.getTotalStates(), grid.getTotalActions(), 0.5, 0.9, 7L);
        ExperimentRunner runner = new ExperimentRunner(grid, agent, new RewardPolicy(SMALL_BONUS));

        List<ExperimentScore> scores = runner.startExperiment(50, 30, true, 0.2);

        assertEquals(-260.0, scores.stream().mapToDouble(ExperimentScore::totalScore).sum(), 1e-9);
    }

    /**
     * Regression check for the experiment value of the small reward (+2 instead of +8):
     * same map, seed and configuration as {@link #shouldKeepTheOriginalTrainingScores()}.
     * -375 was captured on 2026-12-12. With +2 the detour to the
     * small reward no longer pays off, so the agent learns shorter episodes (529 steps in
     * total instead of 612) but collects much less bonus, and the total score drops.
     */
    @Test
    void shouldKeepTrainingScoresWithLowSmallReward() {
        GridWorld grid = TestMaps.legacyGrid();
        QLearningAgent agent = new QLearningAgent(grid.getTotalStates(), grid.getTotalActions(), 0.5, 0.9, 7L);
        ExperimentRunner runner = new ExperimentRunner(grid, agent, new RewardPolicy(LOW_SMALL_BONUS));

        List<ExperimentScore> scores = runner.startExperiment(50, 30, true, 0.2);

        assertEquals(-375.0, scores.stream().mapToDouble(ExperimentScore::totalScore).sum(), 1e-9);
    }

    private static RandomAgent newRandomAgent(GridWorld grid) {
        return new RandomAgent(grid.getTotalStates(), grid.getTotalActions(), SEED);
    }

    /** Returns a fixed reward and records the arrival state of every step it is asked about. */
    private static final class CountingPolicy implements IRewardPolicy {
        private final double reward;
        private final List<Integer> states = new ArrayList<>();

        CountingPolicy(double reward) {
            this.reward = reward;
        }

        @Override
        public double calculateReward(StepOutcome outcome) {
            states.add(outcome.nextState());
            return reward;
        }

        int calls() {
            return states.size();
        }

        List<Integer> states() {
            return List.copyOf(states);
        }
    }

    /** Delegates to another agent and records the next state it is taught with. */
    private static final class RecordingAgent implements IAgent {
        private final IAgent delegate;
        private final List<Integer> nextStates = new ArrayList<>();

        RecordingAgent(IAgent delegate) {
            this.delegate = delegate;
        }

        @Override
        public void learn(int state, int action, double reward, int nextState, boolean done) {
            nextStates.add(nextState);
            delegate.learn(state, action, reward, nextState, done);
        }

        @Override
        public int chooseAction(int state, double epsilon) {
            return delegate.chooseAction(state, epsilon);
        }

        List<Integer> nextStates() {
            return List.copyOf(nextStates);
        }
    }
}
