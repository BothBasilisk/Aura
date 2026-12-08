
package it.aura.reporting;

import it.aura.experiment.ExperimentScore;
import it.aura.training.TrainingResult;

import java.util.*;

public final class ConsoleReporter {

    private static final String DIVIDER =
            "----------------------------------------";

    private ConsoleReporter() {
    }

    public static void printExperimentSummary(
            String title,
            List<ExperimentScore> results) {

        Objects.requireNonNull(title);
        Objects.requireNonNull(results);

        heading(title);

        if (results.isEmpty()) {
            System.out.println("No episodes available.");
            return;
        }

        long successes = results.stream()
                .filter(ExperimentScore::goalReached)
                .count();

        OptionalDouble averageSteps = results.stream()
                .filter(ExperimentScore::goalReached)
                .mapToInt(ExperimentScore::totalSteps)
                .average();

        double averageReward = results.stream()
                .mapToDouble(ExperimentScore::totalScore)
                .average()
                .orElse(0.0);

        System.out.printf(
                Locale.ROOT,
                "Episodes: %d%nSuccess: %d/%d (%.2f%%)%n",
                results.size(),
                successes,
                results.size(),
                successes * 100.0 / results.size()
        );

        if (averageSteps.isPresent()) {
            System.out.printf(
                    Locale.ROOT,
                    "Average actions per success: %.2f%n",
                    averageSteps.getAsDouble()
            );
        } else {
            System.out.println(
                    "Average actions per success: N/D"
            );
        }

        System.out.printf(
                Locale.ROOT,
                "Average reward: %.2f%n%n",
                averageReward
        );
    }

    public static void printTrainingBlock(
            int blockNumber,
            int episodesPerBlock,
            boolean validationPassed) {

        requirePositive(blockNumber, "blockNumber");
        requirePositive(episodesPerBlock, "episodesPerBlock");

        System.out.printf(
                Locale.ROOT,
                "Block %d | Cumulative episodes: %d"
                        + " | Validation: %s%n",
                blockNumber,
                (long) blockNumber * episodesPerBlock,
                validationPassed ? "PASSED" : "FAILED"
        );
    }

    public static void printTrainingResult(
            TrainingResult result) {

        Objects.requireNonNull(result);

        heading("Training result");

        System.out.println(
                "Early stopping criteria met: "
                        + (result.passed() ? "YES" : "NO")
        );

        System.out.println(
                "Completed blocks: " + result.totalBlocks()
        );

        System.out.println(
                "Training episodes: " + result.totalEpisodes()
        );

        System.out.println();
    }

    public static void printTrainingSummary(
            List<TrainingResult> results) {

        Objects.requireNonNull(results);

        heading("Independent trainings summary");

        if (results.isEmpty()) {
            System.out.println("No training available.");
            return;
        }

        List<TrainingResult> successful = results.stream()
                .filter(TrainingResult::passed)
                .toList();

        System.out.printf(
                Locale.ROOT,
                "Total executions: %d%n",
                results.size()
        );

        System.out.printf(
                Locale.ROOT,
                "Completed with success: %d/%d (%.2f%%)%n",
                successful.size(),
                results.size(),
                successful.size() * 100.0 / results.size()
        );

        System.out.println(
                "Not completed: "
                        + (results.size() - successful.size())
        );

        if (successful.isEmpty()) {
            System.out.println(
                    "Episodes needed for success: N/D"
            );
            return;
        }

        double averageEpisodes = successful.stream()
                .mapToInt(TrainingResult::totalEpisodes)
                .average()
                .orElseThrow();

        int minimum = successful.stream()
                .mapToInt(TrainingResult::totalEpisodes)
                .min()
                .orElseThrow();

        int maximum = successful.stream()
                .mapToInt(TrainingResult::totalEpisodes)
                .max()
                .orElseThrow();

        System.out.printf(
                Locale.ROOT,
                "Average episodes till early stop: %.2f%n",
                averageEpisodes
        );

        System.out.println(
                "Minimum: " + minimum + " episodes"
        );

        System.out.println(
                "Maximum: " + maximum + " episodes"
        );

        System.out.println();
    }

    public static void printOptimalitySummary(
            String title,
            List<ExperimentScore> results,
            int optimalSteps) {

        Objects.requireNonNull(title);
        Objects.requireNonNull(results);
        requirePositive(optimalSteps, "optimalSteps");

        heading(title);

        if (results.isEmpty()) {
            System.out.println("No episodes available.");
            return;
        }

        long optimal = results.stream()
                .filter(s -> s.goalReached()
                        && s.totalSteps() == optimalSteps)
                .count();

        long longer = results.stream()
                .filter(s -> s.goalReached()
                        && s.totalSteps() > optimalSteps)
                .count();

        long shorter = results.stream()
                .filter(s -> s.goalReached()
                        && s.totalSteps() < optimalSteps)
                .count();

        long failed = results.stream()
                .filter(s -> !s.goalReached())
                .count();

        System.out.println(
                "Expected optimal steps: " + optimalSteps
        );

        System.out.println(
                "Optimal paths: " + optimal
        );

        System.out.println(
                "Longer successful paths: " + longer
        );

        System.out.println(
                "Unexpected shorter paths: " + shorter
        );

        System.out.println(
                "Failed episodes: " + failed
        );

        System.out.printf(
                Locale.ROOT,
                "Optimality rate: %.2f%%%n%n",
                optimal * 100.0 / results.size()
        );
    }

    private static void heading(String title) {
        System.out.println(DIVIDER);
        System.out.println(title);
        System.out.println(DIVIDER);
    }

    private static void requirePositive(
            int value,
            String name) {

        if (value <= 0) {
            throw new IllegalArgumentException(
                    name + " must be greater than zero"
            );
        }
    }
}
