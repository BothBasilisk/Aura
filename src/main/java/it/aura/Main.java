
package it.aura;

import it.aura.agent.QLearningIAgent;
import it.aura.environment.GridWorld;
import it.aura.experiment.ExperimentRunner;
import it.aura.record.ExperimentScore;
import it.aura.record.TrainingResult;
import it.aura.reporting.ConsoleReporter;
import it.aura.training.TrainingManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

public class Main {

    private static final double[] GAMMAS = {
            0.0, 0.5, 0.9
    };

    private static final int RUNS = 10;
    private static final int MAX_BLOCKS = 300;
    private static final int EPISODES_PER_BLOCK = 10;
    private static final int MAX_ACTIONS = 100;
    private static final int CONSECUTIVE_SUCCESS = 3;
    private static final int VALIDATION_EPISODES = 30;

    private static final double ALPHA = 0.5;
    private static final double EPSILON = 0.2;

    private static final long BASE_SEED = 12345L;

    public static void main(String[] args) {

        System.out.println(
                "=== AURA - GAMMA COMPARISON TEST ==="
        );

        Predicate<ExperimentScore> validationRule =
                score -> score.goalReached()
                        && score.totalScore() >= 9;

        for (double gamma : GAMMAS) {

            System.out.printf(
                    Locale.ROOT,
                    "%n========== GAMMA %.2f ==========%n",
                    gamma
            );

            List<TrainingResult> trainingResults =
                    new ArrayList<>();

            List<ExperimentScore> validationResults =
                    new ArrayList<>();

            int passedTrainings = 0;

            for (int run = 0; run < RUNS; run++) {

                long seed = BASE_SEED + run;

                // Agente e ambiente indipendenti.
                GridWorld environment = new GridWorld();

                QLearningIAgent agent =
                        new QLearningIAgent(
                                environment.getTotalStates(),
                                environment.getTotalActions(),
                                ALPHA,
                                gamma,
                                seed
                        );

                ExperimentRunner runner =
                        new ExperimentRunner(environment, agent);

                TrainingManager manager =
                        new TrainingManager(
                                runner,
                                MAX_BLOCKS,
                                EPISODES_PER_BLOCK,
                                MAX_ACTIONS,
                                CONSECUTIVE_SUCCESS,
                                EPSILON
                        );

                TrainingResult training =
                        manager.startTraining(validationRule);

                trainingResults.add(training);

                if (training.passed()) {
                    passedTrainings++;
                }

                // Validazione finale senza apprendimento.
                List<ExperimentScore> scores =
                        runner.startExperiment(
                                MAX_ACTIONS,
                                VALIDATION_EPISODES,
                                false,
                                0.0
                        );

                validationResults.addAll(scores);

                long profitable = scores.stream()
                        .filter(validationRule)
                        .count();

                System.out.printf(
                        Locale.ROOT,
                        "Run %02d | Seed %d"
                                + " | Episodes %4d"
                                + " | Training %-6s"
                                + " | Reward >= 9: %02d/%02d%n",
                        run + 1,
                        seed,
                        training.totalEpisodes(),
                        training.passed() ? "PASSED" : "FAILED",
                        profitable,
                        VALIDATION_EPISODES
                );
            }

            System.out.printf(
                    Locale.ROOT,
                    "%n--- GAMMA %.2f SUMMARY ---%n",
                    gamma
            );

            ConsoleReporter.printTrainingSummary(
                    trainingResults
            );

            ConsoleReporter.printExperimentSummary(
                    "Gamma " + gamma + " - Final validation",
                    validationResults
            );

            long optimalPaths = validationResults.stream()
                    .filter(score ->
                            score.goalReached()
                                    && score.totalSteps() == 10
                                    && score.totalScore() == 9)
                    .count();

            System.out.println(
                    "Successful trainings: "
                            + passedTrainings + "/" + RUNS
            );

            System.out.println(
                    "Optimal paths: "
                            + optimalPaths + "/"
                            + validationResults.size()
            );
        }

        System.out.println(
                "\n=== GAMMA COMPARISON COMPLETED ==="
        );
    }
}
