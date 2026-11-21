
package it.aura;

import it.aura.runtime.AuraRuntime;
import it.aura.runtime.RuntimeState;

public class Main {

    private static int passed = 0;

    public static void main(String[] args) {

        System.out.println(
                "=== AURA - RUNTIME LIFECYCLE TEST ==="
        );

        AuraRuntime aura = new AuraRuntime();

        // TEST 1: stato iniziale
        check(
                "Initial state is STOPPED",
                aura.getState() == RuntimeState.STOPPED
        );

        // TEST 2: avvio del runtime
        aura.start();

        check(
                "Start transitions to IDLE",
                aura.getState() == RuntimeState.IDLE
        );

        // TEST 3: secondo avvio non consentito
        boolean exceptionThrown = false;

        try {
            aura.start();
        } catch (IllegalStateException e) {
            exceptionThrown = true;

            System.out.println(
                    "Expected exception: " + e.getMessage()
            );
        }

        check(
                "Repeated start is rejected",
                exceptionThrown
        );

        // TEST 4: lo stato rimane invariato
        check(
                "State remains IDLE after rejection",
                aura.getState() == RuntimeState.IDLE
        );

        System.out.println("\n=== FINAL RESULT ===");
        System.out.println("Checks passed: " + passed + "/4");
        System.out.println("ALL TESTS PASSED");
    }

    private static void check(
            String description,
            boolean condition) {

        if (!condition) {
            throw new IllegalStateException(
                    "[FAIL] " + description
            );
        }

        passed++;

        System.out.println("[PASS] " + description);
    }
}
