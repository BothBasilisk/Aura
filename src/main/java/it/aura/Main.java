
package it.aura;

import it.aura.runtime.AuraRuntime;
import it.aura.runtime.RuntimeState;

public class Main {

    private static int passed = 0;
    private static int total = 0;

    public static void main(String[] args) {

        System.out.println(
                "=== AURA - RUNTIME STATE TRANSITION TEST ==="
        );

        AuraRuntime aura = new AuraRuntime();

        // TEST 1: stato iniziale
        check(
                "Initial state is STOPPED",
                aura.getState() == RuntimeState.STOPPED
        );

        // TEST 2: impossibile avviare un task
        // quando AURA è spenta.
        check(
                "Cannot start task when STOPPED",
                expectIllegalState(aura::startTask)
        );

        // TEST 3: un errore non cambia lo stato.
        check(
                "State remains STOPPED",
                aura.getState() == RuntimeState.STOPPED
        );

        // Avvio del runtime.
        aura.start();

        // TEST 4
        check(
                "Start transitions to IDLE",
                aura.getState() == RuntimeState.IDLE
        );

        // TEST 5: avvio ripetuto.
        check(
                "Cannot start runtime twice",
                expectIllegalState(aura::start)
        );

        // TEST 6
        check(
                "State remains IDLE",
                aura.getState() == RuntimeState.IDLE
        );

        // Avvio del primo task.
        aura.startTask();

        // TEST 7
        check(
                "Task transitions to RUNNING",
                aura.getState() == RuntimeState.RUNNING
        );

        // TEST 8: impossibile avviare un altro
        // task mentre uno è già in esecuzione.
        check(
                "Cannot start another task while RUNNING",
                expectIllegalState(aura::startTask)
        );

        // TEST 9
        check(
                "State remains RUNNING after rejected task",
                aura.getState() == RuntimeState.RUNNING
        );

        // TEST 10: impossibile avviare nuovamente
        // il runtime mentre è RUNNING.
        check(
                "Cannot restart runtime while RUNNING",
                expectIllegalState(aura::start)
        );

        // TEST 11
        check(
                "State remains RUNNING after rejected start",
                aura.getState() == RuntimeState.RUNNING
        );

        System.out.println("\n=== FINAL RESULT ===");

        System.out.println(
                "Checks passed: " + passed + "/" + total
        );

        if (passed != total) {
            throw new IllegalStateException(
                    "Some lifecycle tests failed"
            );
        }

        System.out.println("ALL TESTS PASSED");
    }

    private static boolean expectIllegalState(
            Runnable operation) {

        try {
            operation.run();
            return false;

        } catch (IllegalStateException e) {

            System.out.println(
                    "Expected exception: " + e.getMessage()
            );

            return true;
        }
    }

    private static void check(
            String description,
            boolean condition) {

        total++;

        if (!condition) {
            System.out.println("[FAIL] " + description);

            throw new IllegalStateException(
                    "Test failed: " + description
            );
        }

        passed++;

        System.out.println("[PASS] " + description);
    }
}
