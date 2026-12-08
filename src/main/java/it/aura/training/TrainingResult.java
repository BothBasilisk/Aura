package it.aura.training;

public record TrainingResult(
        int totalBlocks,
        int totalEpisodes,
        boolean passed
) {}
