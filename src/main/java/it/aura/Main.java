
package it.aura;

import it.aura.runtime.AuraRuntime;
import it.aura.runtime.RuntimeState;

public class Main {

    private static int passed = 0;
    private static int total = 0;

    public static void main(String[] args) {

        System.out.println(
                "=== AURA - FULL RUNTIME LIFECYCLE TEST ==="
        );

        AuraRuntime aura = new AuraRuntime();

        // ==========================================
        // PHASE 1 - STOPPED
        // ==========================================

        System.out.println("\n--- PHASE 1: STOPPED ---");

        check(
                "Initial state is STOPPED",
                aura.getState() == RuntimeState.STOPPED
        );

        checkRejected(
                "Cannot start task when STOPPED",
                aura,
                aura::startTask
        );

        checkRejected(
                "Cannot complete task when STOPPED",
                aura,
                aura::completeTask
        );

        checkRejected(
                "Cannot shutdown when already STOPPED",
                aura,
                aura::shutdown
        );

        aura.start();

        check(
                "Start transitions to IDLE",
                aura.getState() == RuntimeState.IDLE
        );

        // ==========================================
        // PHASE 2 - IDLE
        // ==========================================

        System.out.println("\n--- PHASE 2: IDLE ---");

        checkRejected(
                "Cannot start runtime when IDLE",
                aura,
                aura::start
        );

        checkRejected(
                "Cannot complete task when IDLE",
                aura,
                aura::completeTask
        );

        aura.startTask();

        check(
                "Start task transitions to RUNNING",
                aura.getState() == RuntimeState.RUNNING
        );

        // ==========================================
        // PHASE 3 - RUNNING
        // ==========================================

        System.out.println("\n--- PHASE 3: RUNNING ---");

        checkRejected(
                "Cannot start runtime when RUNNING",
                aura,
                aura::start
        );

        checkRejected(
                "Cannot start another task when RUNNING",
                aura,
                aura::startTask
        );

        checkRejected(
                "Cannot shutdown when RUNNING",
                aura,
                aura::shutdown
        );

        aura.completeTask();

        check(
                "Complete task transitions to IDLE",
                aura.getState() == RuntimeState.IDLE
        );

        // ==========================================
        // PHASE 4 - SHUTDOWN AND RESTART
        // ==========================================

        System.out.println(
                "\n--- PHASE 4: SHUTDOWN AND RESTART ---"
        );

        aura.shutdown();

        check(
                "Shutdown transitions to STOPPED",
                aura.getState() == RuntimeState.STOPPED
        );

        aura.start();

        check(
                "Runtime can restart after shutdown",
                aura.getState() == RuntimeState.IDLE
        );

        // ==========================================
        // PHASE 5 - REPEATED TASKS
        // ==========================================

        System.out.println(
                "\n--- PHASE 5: REPEATED TASKS ---"
        );

        for (int task = 1; task <= 5; task++) {

            aura.startTask();

            check(
                    "Task " + task + " starts correctly",
                    aura.getState() == RuntimeState.RUNNING
            );

            aura.completeTask();

            check(
                    "Task " + task + " completes correctly",
                    aura.getState() == RuntimeState.IDLE
            );
        }

        aura.shutdown();

        check(
                "Runtime stops after multiple tasks",
                aura.getState() == RuntimeState.STOPPED
        );

        // ==========================================
        // PHASE 6 - REPEATED LIFECYCLES
        // ==========================================

        System.out.println(
                "\n--- PHASE 6: REPEATED LIFECYCLES ---"
        );

        for (int cycle = 1; cycle <= 3; cycle++) {

            aura.start();

            check(
                    "Cycle " + cycle + " starts correctly",
                    aura.getState() == RuntimeState.IDLE
            );

            aura.startTask();

            check(
                    "Cycle " + cycle + " enters RUNNING",
                    aura.getState() == RuntimeState.RUNNING
            );

            aura.completeTask();

            check(
                    "Cycle " + cycle + " returns to IDLE",
                    aura.getState() == RuntimeState.IDLE
            );

            aura.shutdown();

            check(
                    "Cycle " + cycle + " stops correctly",
                    aura.getState() == RuntimeState.STOPPED
            );
        }

        // ==========================================
        // FINAL REPORT
        // ==========================================

        System.out.println("\n=== FINAL RESULT ===");

        System.out.println(
                "Final runtime state: " + aura.getState()
        );

        System.out.println(
                "Checks passed: " + passed + "/" + total
        );

        System.out.println("ALL TESTS PASSED");
    }

    private static void checkRejected(
            String description,
            AuraRuntime aura,
            Runnable operation) {

        RuntimeState previousState = aura.getState();

        boolean exceptionThrown = false;

        try {
            operation.run();
        } catch (IllegalStateException e) {

            exceptionThrown = true;

            System.out.println(
                    "Expected exception: " + e.getMessage()
            );
        }

        check(description, exceptionThrown);

        check(
                "State preserved: " + previousState,
                aura.getState() == previousState
        );
    }

    private static void check(
            String description,
            boolean condition) {

        total++;

        if (!condition) {
            throw new IllegalStateException(
                    "[FAIL] " + description
            );
        }

        passed++;

        System.out.println("[PASS] " + description);
    }
}
