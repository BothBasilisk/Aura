package it.aura.experiment;

import java.util.List;

public record ExperimentScore(
        double totalScore,
        boolean goalReached,
        int totalSteps,
        List<String> actions
) {}
