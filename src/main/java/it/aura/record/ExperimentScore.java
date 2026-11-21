package it.aura.record;

import java.util.List;

public record ExperimentScore(
        int totalScore,
        boolean goalReached,
        int totalSteps,
        List<String> actions
) {}
