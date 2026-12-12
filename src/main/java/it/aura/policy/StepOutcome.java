package it.aura.policy;

import it.aura.environment.map.Cell;

public record StepOutcome(
        boolean moved,
        boolean goalReached,
        Cell collectedCell,
        int nextState
) {}
