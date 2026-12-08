package it.aura.experiment;

import it.aura.agent.interfaces.IAgent;
import it.aura.environment.MoveResult;
import it.aura.environment.interfaces.IEnvironment;
import it.aura.policy.IRewardPolicy;
import it.aura.policy.StepOutcome;
import it.aura.record.ExperimentScore;

import java.util.*;

public class ExperimentRunner {
    private final IEnvironment environment;
    private final IAgent agent;
    private final IRewardPolicy rewardPolicy;

    public ExperimentRunner(IEnvironment environment, IAgent agent, IRewardPolicy rewardPolicy){
        //Validation
        if(rewardPolicy == null)
            throw new IllegalArgumentException("Reward policy cannot be null");
        if(environment == null)
            throw new IllegalArgumentException("Environment cannot be null");
        if(agent == null)
            throw new IllegalArgumentException("Agent cannot be null");

        this.rewardPolicy = rewardPolicy;
        this.environment = environment;
        this.agent = agent;
    }

    public List<ExperimentScore> startExperiment(int maxActions, int maxIterations, boolean toLearn, double epsilon){
        List<ExperimentScore> results = new ArrayList<>();

        if(maxActions <= 0){
            throw new IllegalArgumentException("Can't set the number of actions less than or equal to 0");
        }
        if(maxIterations <= 0){
            throw new IllegalArgumentException("Can't set the number of iteration less than or equal to 0");
        }

        for (int i = 1; i <= maxIterations; i++) {
            results.add(runEpisode(maxActions, toLearn, epsilon));
        }

        return results;
    }

    public ExperimentScore runEpisode(int maxActions, boolean toLearn, double epsilon){
        double totalScore = 0;
        int stepsDone = 0;
        boolean goalReached = false;
        boolean done = false;
        List<String> actions = new LinkedList<>();

        environment.reset();

        while(!done){
            if(stepsDone == maxActions){
                break;
            }

            int state = environment.getCurrentState();
            int action = agent.chooseAction(state, epsilon);

            MoveResult result = environment.executeAction(action);
            actions.add(String.valueOf(action));

            int nextState = environment.getCurrentState();
            goalReached = environment.isGoalReached();
            double stepReward = rewardPolicy.calculateReward(new StepOutcome(result.moved(), goalReached, result.bonusJustCollected(), nextState));

            if(toLearn)
                agent.learn(state, action, stepReward, nextState, goalReached);

            totalScore += stepReward;

            if(goalReached){
                done = true;
            }

            stepsDone += 1;
        }

        return new ExperimentScore(totalScore, goalReached, stepsDone, actions);
    }
}
