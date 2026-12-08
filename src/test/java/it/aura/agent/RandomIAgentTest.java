package it.aura.agent;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class RandomIAgentTest {

    private static final int TOTAL_STATES = 5;
    private static final int TOTAL_ACTIONS = 4;
    private static final int SAMPLES = 1_000;
    private static final long SEED = 42L;

    // ==========================================
    // CONSTRUCTION
    // ==========================================

    @Test
    void shouldCreateAgentWithValidArguments() {
        assertDoesNotThrow(() -> new RandomIAgent(TOTAL_STATES, TOTAL_ACTIONS, SEED));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void shouldRejectNonPositiveTotalActions(int totalActions) {
        assertThrows(IllegalArgumentException.class, () -> new RandomIAgent(TOTAL_STATES, totalActions, SEED));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void shouldRejectNonPositiveTotalStates(int totalStates) {
        assertThrows(IllegalArgumentException.class, () -> new RandomIAgent(totalStates, TOTAL_ACTIONS, SEED));
    }

    // ==========================================
    // ACTION CHOICE
    // ==========================================

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 4, 7})
    void shouldAlwaysChooseActionInRange(int totalActions) {
        RandomIAgent agent = new RandomIAgent(TOTAL_STATES, totalActions, SEED);

        for (int i = 0; i < SAMPLES; i++) {
            int action = agent.chooseAction(0, 0.5);
            assertTrue(action >= 0 && action < totalActions,
                    "Action " + action + " is outside [0, " + totalActions + ")");
        }
    }

    @Test
    void shouldEventuallyChooseEveryAction() {
        RandomIAgent agent = new RandomIAgent(TOTAL_STATES, TOTAL_ACTIONS, SEED);
        Set<Integer> chosen = new HashSet<>();

        for (int i = 0; i < SAMPLES; i++) {
            chosen.add(agent.chooseAction(0, 0.5));
        }

        Set<Integer> allActions = new HashSet<>();
        IntStream.range(0, TOTAL_ACTIONS).forEach(allActions::add);
        assertEquals(allActions, chosen);
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, 1.0})
    void shouldAcceptEpsilonBounds(double epsilon) {
        RandomIAgent agent = new RandomIAgent(TOTAL_STATES, TOTAL_ACTIONS, SEED);

        assertDoesNotThrow(() -> agent.chooseAction(0, epsilon));
    }

    @ParameterizedTest
    @ValueSource(doubles = {-0.1, 1.1})
    void shouldRejectEpsilonOutsideProbabilityRange(double epsilon) {
        RandomIAgent agent = new RandomIAgent(TOTAL_STATES, TOTAL_ACTIONS, SEED);

        assertThrows(IllegalArgumentException.class, () -> agent.chooseAction(0, epsilon));
    }

    @Test
    void shouldAcceptFirstAndLastState() {
        RandomIAgent agent = new RandomIAgent(TOTAL_STATES, TOTAL_ACTIONS, SEED);

        assertDoesNotThrow(() -> agent.chooseAction(0, 0.5));
        assertDoesNotThrow(() -> agent.chooseAction(TOTAL_STATES - 1, 0.5));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, TOTAL_STATES})
    void shouldRejectStateOutsideRange(int state) {
        RandomIAgent agent = new RandomIAgent(TOTAL_STATES, TOTAL_ACTIONS, SEED);

        assertThrows(IllegalArgumentException.class, () -> agent.chooseAction(state, 0.5));
    }

    // ==========================================
    // REPRODUCIBILITY
    // ==========================================

    @Test
    void shouldProduceSameSequenceWithSameSeed() {
        RandomIAgent first = new RandomIAgent(TOTAL_STATES, TOTAL_ACTIONS, SEED);
        RandomIAgent second = new RandomIAgent(TOTAL_STATES, TOTAL_ACTIONS, SEED);

        assertArrayEquals(chooseActions(first), chooseActions(second));
    }

    @Test
    void shouldProduceDifferentSequencesWithDifferentSeeds() {
        RandomIAgent first = new RandomIAgent(TOTAL_STATES, TOTAL_ACTIONS, SEED);
        RandomIAgent second = new RandomIAgent(TOTAL_STATES, TOTAL_ACTIONS, SEED + 1);

        assertFalse(Arrays.equals(chooseActions(first), chooseActions(second)));
    }

    private static int[] chooseActions(RandomIAgent agent) {
        return IntStream.range(0, SAMPLES)
                .map(i -> agent.chooseAction(0, 0.5))
                .toArray();
    }

    // ==========================================
    // LEARNING
    // ==========================================

    @Test
    void shouldIgnoreLearning() {
        RandomIAgent agent = new RandomIAgent(TOTAL_STATES, TOTAL_ACTIONS, SEED);

        assertDoesNotThrow(() -> agent.learn(0, 1, 1.0, 1, false));
    }
}
