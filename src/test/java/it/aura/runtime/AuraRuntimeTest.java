
package it.aura.runtime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

class AuraRuntimeTest {

    private AuraRuntime aura;

    @BeforeEach
    void setUp() {
        aura = new AuraRuntime();
    }

    // ==========================================
    // INITIAL STATE
    // ==========================================

    @Test
    void shouldInitializeInStoppedState() {
        assertEquals(
                RuntimeState.STOPPED,
                aura.getState()
        );
    }

    // ==========================================
    // VALID TRANSITIONS
    // ==========================================

    @Test
    void shouldTransitionFromStoppedToIdle() {
        aura.start();

        assertEquals(
                RuntimeState.IDLE,
                aura.getState()
        );
    }

    @Test
    void shouldTransitionFromIdleToRunning() {
        aura.start();
        aura.startTask();

        assertEquals(
                RuntimeState.RUNNING,
                aura.getState()
        );
    }

    @Test
    void shouldTransitionFromRunningToIdle() {
        aura.start();
        aura.startTask();
        aura.completeTask();

        assertEquals(
                RuntimeState.IDLE,
                aura.getState()
        );
    }

    @Test
    void shouldTransitionFromIdleToStopped() {
        aura.start();
        aura.shutdown();

        assertEquals(
                RuntimeState.STOPPED,
                aura.getState()
        );
    }

    // ==========================================
    // INVALID TRANSITIONS
    // ==========================================

    @ParameterizedTest
    @EnumSource(
            value = RuntimeState.class,
            names = {"IDLE", "RUNNING"}
    )
    void shouldRejectInvalidRuntimeStart(
            RuntimeState initialState) {

        prepareState(initialState);

        assertThrows(
                IllegalStateException.class,
                aura::start
        );

        assertEquals(initialState, aura.getState());
    }

    @ParameterizedTest
    @EnumSource(
            value = RuntimeState.class,
            names = {"STOPPED", "RUNNING"}
    )
    void shouldRejectInvalidTaskStart(
            RuntimeState initialState) {

        prepareState(initialState);

        assertThrows(
                IllegalStateException.class,
                aura::startTask
        );

        assertEquals(initialState, aura.getState());
    }

    @ParameterizedTest
    @EnumSource(
            value = RuntimeState.class,
            names = {"STOPPED", "IDLE"}
    )
    void shouldRejectInvalidTaskCompletion(
            RuntimeState initialState) {

        prepareState(initialState);

        assertThrows(
                IllegalStateException.class,
                aura::completeTask
        );

        assertEquals(initialState, aura.getState());
    }

    @ParameterizedTest
    @EnumSource(
            value = RuntimeState.class,
            names = {"STOPPED", "RUNNING"}
    )
    void shouldRejectInvalidShutdown(
            RuntimeState initialState) {

        prepareState(initialState);

        assertThrows(
                IllegalStateException.class,
                aura::shutdown
        );

        assertEquals(initialState, aura.getState());
    }

    // ==========================================
    // REPEATED TASKS
    // ==========================================

    @Test
    void shouldSupportMultipleConsecutiveTasks() {

        aura.start();

        for (int task = 0; task < 5; task++) {

            aura.startTask();

            assertEquals(
                    RuntimeState.RUNNING,
                    aura.getState()
            );

            aura.completeTask();

            assertEquals(
                    RuntimeState.IDLE,
                    aura.getState()
            );
        }

        aura.shutdown();

        assertEquals(
                RuntimeState.STOPPED,
                aura.getState()
        );
    }

    // ==========================================
    // REPEATED LIFECYCLES
    // ==========================================

    @Test
    void shouldSupportRepeatedRuntimeLifecycles() {

        for (int cycle = 0; cycle < 3; cycle++) {

            aura.start();

            assertEquals(
                    RuntimeState.IDLE,
                    aura.getState()
            );

            aura.startTask();

            assertEquals(
                    RuntimeState.RUNNING,
                    aura.getState()
            );

            aura.completeTask();

            assertEquals(
                    RuntimeState.IDLE,
                    aura.getState()
            );

            aura.shutdown();

            assertEquals(
                    RuntimeState.STOPPED,
                    aura.getState()
            );
        }
    }

    // ==========================================
    // TEST UTILITIES
    // ==========================================

    private void prepareState(RuntimeState targetState) {

        switch (targetState) {

            case STOPPED -> {
                // Initial state.
            }

            case IDLE -> aura.start();

            case RUNNING -> {
                aura.start();
                aura.startTask();
            }
        }

        assertEquals(targetState, aura.getState());
    }
}
