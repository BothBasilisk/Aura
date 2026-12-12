package it.aura.training;

import it.aura.agent.RandomAgent;
import it.aura.environment.GridWorld;
import it.aura.environment.TestMaps;
import it.aura.experiment.ExperimentRunner;
import it.aura.policy.RewardPolicy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TrainingManagerTest {

    private static final int MAX_BLOCKS = 10;

    private static final double SMALL_BONUS = 8.0;
    private static final int EPISODES_PER_BLOCK = 5;
    private static final int MAX_ACTIONS = 20;
    private static final int CONSECUTIVE_SUCCESS = 2;
    private static final double EPSILON = 0.1;

    @Test
    void shouldCreateManagerWithValidArguments() {
        ExperimentRunner runner = newRunner();

        assertDoesNotThrow(() -> new TrainingManager(
                runner, MAX_BLOCKS, EPISODES_PER_BLOCK, MAX_ACTIONS, CONSECUTIVE_SUCCESS, EPSILON));
    }

    @Test
    void shouldRejectNullRunner() {
        assertThrows(IllegalArgumentException.class, () -> new TrainingManager(
                null, MAX_BLOCKS, EPISODES_PER_BLOCK, MAX_ACTIONS, CONSECUTIVE_SUCCESS, EPSILON));
    }

    private static ExperimentRunner newRunner() {
        GridWorld grid = TestMaps.legacyGrid();
        return new ExperimentRunner(grid, new RandomAgent(grid.getTotalStates(), grid.getTotalActions(), 42L),
                new RewardPolicy(SMALL_BONUS));
    }
}
