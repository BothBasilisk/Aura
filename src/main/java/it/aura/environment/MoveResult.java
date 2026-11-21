package it.aura.environment;

public record MoveResult(
        boolean moved,
        boolean bonusJustCollected
) {}
