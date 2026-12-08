package it.aura.task;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

@ResourceLock(Resources.SYSTEM_OUT)
class PrintTaskTest {

    @Test
    void shouldCreateTaskWithValidArguments() {
        assertDoesNotThrow(() -> new PrintTask("Greeting", "Hello from AURA!"));
    }

    @Test
    void shouldReturnTaskName() {
        ITask<Void> task = new PrintTask("Greeting", "Hello from AURA!");
        assertEquals("Greeting", task.getName());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldRejectInvalidTaskName(String name) {
        assertThrows(IllegalArgumentException.class, () -> new PrintTask(name, "Hello!"));
    }

    @Test
    void shouldRejectNullMessage() {
        assertThrows(IllegalArgumentException.class, () -> new PrintTask("Greeting", null));
    }

    @Test
    void shouldReturnNullWhenExecuted() {
        ITask<Void> task = new PrintTask("Greeting", "Hello from AURA!");
        assertNull(captureResult(task::execute));
    }

    @Test
    void shouldPrintEmptyMessage() {
        ITask<Void> task = new PrintTask("Empty message", "");
        assertEquals(System.lineSeparator(), captureOutput(task::execute));
    }

    @Test
    void shouldPrintMessageWhenExecuted() {
        ITask<Void> task = new PrintTask("Greeting", "Hello from AURA!");
        assertEquals("Hello from AURA!" + System.lineSeparator(), captureOutput(task::execute));
    }

    @Test
    void shouldSupportRepeatedExecutions() {
        ITask<Void> task = new PrintTask("Repeated greeting", "Hello from AURA!");
        String output = captureOutput(() -> {
            task.execute();
            task.execute();
            task.execute();
        });
        String expectedLine = "Hello from AURA!" + System.lineSeparator();
        assertEquals(expectedLine.repeat(3), output);
    }

    private <T> T captureResult(Supplier<T> operation) {
        PrintStream originalOut = System.out;
        try (PrintStream silentOut = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8)) {
            System.setOut(silentOut);
            return operation.get();
        } finally {
            System.setOut(originalOut);
        }
    }

    private String captureOutput(Runnable operation) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try (PrintStream capturedOut = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(capturedOut);
            operation.run();
            capturedOut.flush();
            return output.toString(StandardCharsets.UTF_8);
        } finally {
            System.setOut(originalOut);
        }
    }
}
