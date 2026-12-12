package it.aura.task;

import it.aura.agent.QLearningAgent;
import it.aura.environment.GridWorld;
import it.aura.environment.TestMaps;
import it.aura.experiment.ExperimentRunner;
import it.aura.policy.RewardPolicy;
import it.aura.experiment.ExperimentScore;
import it.aura.training.TrainingResult;
import it.aura.runtime.AuraRuntime;
import it.aura.runtime.RuntimeState;
import it.aura.training.TrainingManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

class TrainingTaskTest {

    private static final long SEED = 42L;

    private static final double SMALL_BONUS = 8.0;
    private static final int MAX_BLOCKS = 100;
    private static final int EPISODES_PER_BLOCK = 10;
    private static final int MAX_ACTIONS = 50;
    private static final int CONSECUTIVE_SUCCESS = 2;
    private static final double EPSILON = 0.1;

    private static final Predicate<ExperimentScore> GOAL_REACHED = ExperimentScore::goalReached;
    private static final Predicate<ExperimentScore> NEVER_VALID = score -> false;

    // ==========================================
    // CONSTRUCTION
    // ==========================================

    @Test
    void shouldReturnTaskName() {
        ITask<TrainingResult> task = new TrainingTask("GridWorld training", newManager(), GOAL_REACHED);

        assertEquals("GridWorld training", task.getName());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldRejectInvalidTaskName(String name) {
        TrainingManager manager = newManager();

        assertThrows(IllegalArgumentException.class, () -> new TrainingTask(name, manager, GOAL_REACHED));
    }

    @Test
    void shouldRejectNullManager() {
        assertThrows(IllegalArgumentException.class,
                () -> new TrainingTask("GridWorld training", null, GOAL_REACHED));
    }

    @Test
    void shouldRejectNullValidationRule() {
        TrainingManager manager = newManager();

        assertThrows(IllegalArgumentException.class,
                () -> new TrainingTask("GridWorld training", manager, null));
    }

    // ==========================================
    // EXECUTION THROUGH THE RUNTIME
    // ==========================================

    @Test
    void shouldReturnPassedResultWhenAgentLearnsTheGrid() {
        AuraRuntime aura = startedRuntime();

        TrainingResult result = aura.executeTask(new TrainingTask("GridWorld training", newManager(), GOAL_REACHED));

        assertTrue(result.passed());
        assertTrue(result.totalBlocks() >= CONSECUTIVE_SUCCESS && result.totalBlocks() <= MAX_BLOCKS);
        assertEquals(result.totalBlocks() * EPISODES_PER_BLOCK, result.totalEpisodes());
        assertEquals(RuntimeState.IDLE, aura.getState());
    }

    /**
     * Regression check with the same seed and configuration. It took 3 blocks (30 episodes)
     * with the composite state; with the position-only state (step 3) it passes in 2 blocks.
     */
    @Test
    void shouldKeepTheOriginalTrainingResult() {
        AuraRuntime aura = startedRuntime();

        TrainingResult result = aura.executeTask(new TrainingTask("GridWorld training", newManager(), GOAL_REACHED));

        assertEquals(new TrainingResult(2, 20, true), result);
    }

    @Test
    void shouldReturnFailedResultWhenValidationNeverPasses() {
        AuraRuntime aura = startedRuntime();

        TrainingResult result = aura.executeTask(new TrainingTask("Impossible training", newManager(), NEVER_VALID));

        assertEquals(new TrainingResult(MAX_BLOCKS, MAX_BLOCKS * EPISODES_PER_BLOCK, false), result);
        assertEquals(RuntimeState.IDLE, aura.getState());
    }

    @Test
    void shouldProduceSameResultWithSameSeed() {
        AuraRuntime aura = startedRuntime();

        TrainingResult first = aura.executeTask(new TrainingTask("First run", newManager(), GOAL_REACHED));
        TrainingResult second = aura.executeTask(new TrainingTask("Second run", newManager(), GOAL_REACHED));

        assertEquals(first, second);
    }

    @Test
    void shouldReturnToIdleWhenTrainingFails() {
        AuraRuntime aura = startedRuntime();
        IllegalStateException failure = new IllegalStateException("Validation failed");
        Predicate<ExperimentScore> failingRule = score -> {
            throw failure;
        };

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> aura.executeTask(new TrainingTask("Broken training", newManager(), failingRule)));

        assertSame(failure, thrown);
        assertEquals(RuntimeState.IDLE, aura.getState());
    }

    // ==========================================
    // HELPERS
    // ==========================================

    private static AuraRuntime startedRuntime() {
        AuraRuntime aura = new AuraRuntime();
        aura.start();
        return aura;
    }

    /** Small, seeded GridWorld setup: fast and deterministic. */
    private static TrainingManager newManager() {
        GridWorld grid = TestMaps.legacyGrid();
        QLearningAgent agent = new QLearningAgent(grid.getTotalStates(), grid.getTotalActions(), 0.5, 0.9, SEED);
        ExperimentRunner runner = new ExperimentRunner(grid, agent, new RewardPolicy(SMALL_BONUS));
        return new TrainingManager(runner, MAX_BLOCKS, EPISODES_PER_BLOCK, MAX_ACTIONS, CONSECUTIVE_SUCCESS, EPSILON);
    }
}
