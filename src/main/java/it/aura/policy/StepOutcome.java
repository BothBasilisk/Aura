package it.aura.policy;

public record StepOutcome(
        boolean moved,
        boolean goalReached,
        boolean bonusJustCollected,
        int currentState
) {}
