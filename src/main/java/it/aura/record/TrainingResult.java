package it.aura.record;

public record TrainingResult(
        int totalBlocks,
        int totalEpisodes,
        boolean passed
) {}
