package it.aura.training;

import it.aura.experiment.ExperimentRunner;
import it.aura.record.ExperimentScore;
import it.aura.record.TrainingResult;

import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

public class TrainingManager {
    private ExperimentRunner runner;
    private int maxBlocks;
    private int episodesPerBlock;
    private int maxActions;
    private int consecutiveSuccess;
    private double epsilon;

    public TrainingManager(ExperimentRunner runner, int maxBlocks, int episodesPerBlock, int maxActions, int consecutiveSuccess, double epsilon){
        //Validation
        if(runner == null)
            throw new IllegalArgumentException("Experiment runner cannot be null");

        setMaxBlocks(maxBlocks);
        setEpisodesPerBlock(episodesPerBlock);
        setMaxActions(maxActions);
        setConsecutiveSuccess(consecutiveSuccess);

        this.runner = runner;
        this.epsilon = epsilon;
    }

    public TrainingResult startTraining(Predicate<ExperimentScore> validationRule){
        int successfulValidations = 0;
        boolean passed;

        //Validation
        Objects.requireNonNull(validationRule, "Validation rule cannot be null");

        for(int i = 1; i <= maxBlocks; i++){
            runner.startExperiment(maxActions, episodesPerBlock, true, epsilon);
            passed = startValidation(validationRule);
            if(passed){
                successfulValidations += 1;
            }else{
                successfulValidations = 0;
            }
            if(successfulValidations == consecutiveSuccess)
                return new TrainingResult(i, episodesPerBlock * i, true);
        }
        return new TrainingResult(maxBlocks, episodesPerBlock * maxBlocks, false);
    }

    private boolean startValidation(Predicate<ExperimentScore> validationRule){
        List<ExperimentScore> results = runner.startExperiment(maxActions, episodesPerBlock, false, 0.0);
        return results.stream()
                .allMatch(validationRule);
    }

    public void setMaxBlocks(int maxBlocks) {
        if(maxBlocks <= 0){
            throw new IllegalArgumentException("Number of max training blocks cannot be less than or equal to 0");
        }else{
            this.maxBlocks = maxBlocks;
        }
    }

    public void setEpisodesPerBlock(int episodesPerBlock) {
        if(episodesPerBlock <= 0){
            throw new IllegalArgumentException("Number of episode per training block cannot be less than or equal to 0");
        }else{
            this.episodesPerBlock = episodesPerBlock;
        }
    }

    public void setMaxActions(int maxActions) {
        if(maxActions <= 0){
            throw new IllegalArgumentException("Number of max actions cannot be less than or equal to 0");
        }else{
            this.maxActions = maxActions;
        }
    }

    public void setConsecutiveSuccess(int consecutiveSuccess) {
        if(consecutiveSuccess <= 0){
            throw new IllegalArgumentException("Number of consecutive success for validation cannot be less than or equal to 0");
        }else{
            this.consecutiveSuccess = consecutiveSuccess;
        }
    }
}
