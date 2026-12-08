package it.aura.task;

import it.aura.experiment.ExperimentScore;
import it.aura.training.TrainingResult;
import it.aura.training.TrainingManager;

import java.util.function.Predicate;

public class TrainingTask implements ITask<TrainingResult> {
    private final String name;
    private final TrainingManager manager;
    private final Predicate<ExperimentScore> validationRule;

    public TrainingTask(String name, TrainingManager manager, Predicate<ExperimentScore> validationRule){
        if(name == null || name.isBlank())
            throw new IllegalArgumentException("Task name cannot be null or blank");
        if(manager == null)
            throw new IllegalArgumentException("Training manager cannot be null");
        if(validationRule == null)
            throw new IllegalArgumentException("Validation rule cannot be null");

        this.name = name;
        this.manager = manager;
        this.validationRule = validationRule;
    }

    @Override
    public TrainingResult execute() {
        return manager.startTraining(validationRule);
    }

    @Override
    public String getName() {
        return name;
    }
}
