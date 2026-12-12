package it.aura.environment;

import it.aura.environment.map.Cell;

public record MoveResult(
        boolean moved,
        Cell collectedCell
) {}
