package it.aura.runtime;

import it.aura.task.ITask;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AuraRuntimeTaskExecutionTest {

    private AuraRuntime aura;

    @BeforeEach
    void setUp() {
        aura = new AuraRuntime();
    }

    // ==========================================
    // VALIDATION
    // ==========================================

    @Test
    void shouldRejectNullTask() {
        aura.start();

        assertThrows(IllegalArgumentException.class, () -> aura.executeTask(null));
        assertEquals(RuntimeState.IDLE, aura.getState());
    }

    @Test
    void shouldRejectTaskWhenStopped() {
        RecordingTask task = new RecordingTask(aura);

        assertThrows(IllegalStateException.class, () -> aura.executeTask(task));
        assertEquals(0, task.executions());
        assertEquals(RuntimeState.STOPPED, aura.getState());
    }

    @Test
    void shouldRejectTaskWhileAnotherTaskIsRunning() {
        aura.start();
        aura.startTask();
        RecordingTask task = new RecordingTask(aura);

        assertThrows(IllegalStateException.class, () -> aura.executeTask(task));
        assertEquals(0, task.executions());
        assertEquals(RuntimeState.RUNNING, aura.getState());
    }

    // ==========================================
    // SUCCESSFUL EXECUTION
    // ==========================================

    @Test
    void shouldExecuteTaskExactlyOnce() {
        aura.start();
        RecordingTask task = new RecordingTask(aura);

        aura.executeTask(task);

        assertEquals(1, task.executions());
    }

    @Test
    void shouldBeRunningWhileTaskExecutes() {
        aura.start();
        RecordingTask task = new RecordingTask(aura);

        aura.executeTask(task);

        assertEquals(List.of(RuntimeState.RUNNING), task.observedStates());
    }

    @Test
    void shouldReturnTaskResult() {
        aura.start();

        RuntimeState result = aura.executeTask(new RecordingTask(aura));

        assertEquals(RuntimeState.RUNNING, result);
    }

    @Test
    void shouldReturnToIdleAfterSuccessfulExecution() {
        aura.start();

        aura.executeTask(new RecordingTask(aura));

        assertEquals(RuntimeState.IDLE, aura.getState());
    }

    @Test
    void shouldExecuteTasksSequentially() {
        aura.start();
        RecordingTask first = new RecordingTask(aura);
        RecordingTask second = new RecordingTask(aura);

        aura.executeTask(first);
        aura.executeTask(second);

        assertEquals(1, first.executions());
        assertEquals(1, second.executions());
        assertEquals(RuntimeState.IDLE, aura.getState());
    }

    @Test
    void shouldAllowShutdownAfterExecution() {
        aura.start();
        aura.executeTask(new RecordingTask(aura));

        aura.shutdown();

        assertEquals(RuntimeState.STOPPED, aura.getState());
    }

    // ==========================================
    // FAILING EXECUTION
    // ==========================================

    @Test
    void shouldPropagateTaskFailureUnchanged() {
        aura.start();
        IllegalStateException failure = new IllegalStateException("Task failed");

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> aura.executeTask(new FailingTask(failure)));

        assertSame(failure, thrown);
    }

    @Test
    void shouldReturnToIdleAfterTaskFailure() {
        aura.start();

        assertThrows(RuntimeException.class,
                () -> aura.executeTask(new FailingTask(new RuntimeException("Task failed"))));

        assertEquals(RuntimeState.IDLE, aura.getState());
    }

    @Test
    void shouldAcceptNewTaskAfterTaskFailure() {
        aura.start();
        assertThrows(RuntimeException.class,
                () -> aura.executeTask(new FailingTask(new RuntimeException("Task failed"))));
        RecordingTask task = new RecordingTask(aura);

        aura.executeTask(task);

        assertEquals(1, task.executions());
        assertEquals(RuntimeState.IDLE, aura.getState());
    }

    // ==========================================
    // TEST DOUBLES
    // ==========================================

    /** Records how many times it runs and returns the runtime state seen during each run. */
    private static final class RecordingTask implements ITask<RuntimeState> {
        private final AuraRuntime runtime;
        private final List<RuntimeState> observedStates = new ArrayList<>();

        RecordingTask(AuraRuntime runtime) {
            this.runtime = runtime;
        }

        @Override
        public String getName() {
            return "Recording task";
        }

        @Override
        public RuntimeState execute() {
            RuntimeState state = runtime.getState();
            observedStates.add(state);
            return state;
        }

        int executions() {
            return observedStates.size();
        }

        List<RuntimeState> observedStates() {
            return List.copyOf(observedStates);
        }
    }

    /** Always fails with the given exception. */
    private static final class FailingTask implements ITask<Void> {
        private final RuntimeException failure;

        FailingTask(RuntimeException failure) {
            this.failure = failure;
        }

        @Override
        public String getName() {
            return "Failing task";
        }

        @Override
        public Void execute() {
            throw failure;
        }
    }
}
