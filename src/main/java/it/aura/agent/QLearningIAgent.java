package it.aura.agent;

import it.aura.agent.interfaces.IAgent;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class QLearningIAgent implements IAgent {
    private double[][] qTable;
    private final int totalActions;
    private final double alpha;
    private final double gamma;

    private Random random = null;

    public QLearningIAgent(int totalStates, int totalActions, double alpha, double gamma, long seed){
        //Validation
        if(alpha <= 0 || alpha > 1){
            throw new IllegalArgumentException("Alpha must be greater than 0 and at most 1");
        }
        if(gamma < 0 || gamma > 1){
            throw new IllegalArgumentException("Gamma value must range between 0 and 1");
        }
        if(totalActions <= 0){
            throw new IllegalArgumentException("Total actions value must be greater than 0");
        }
        if(totalStates <= 0){
            throw new IllegalArgumentException("Total states value must be greater than 0");
        }

        this.qTable = new double[totalStates][totalActions];
        this.totalActions = totalActions;
        this.alpha = alpha;
        this.gamma = gamma;
        this.random = new Random(seed);
    }

    @Override
    public void learn(int state, int action, double reward, int nextState, boolean done){
        double bestFutureQ;
        double max = Double.NEGATIVE_INFINITY;

        if(done){
            bestFutureQ = 0;
        }else{
            for (int i = 0; i <= totalActions - 1; i++){
                max = Math.max(max, qTable[nextState][i]);
            }
            bestFutureQ = max;
        }

        qTable[state][action] = qTable[state][action] + alpha * (reward + gamma * bestFutureQ - qTable[state][action]);
    }

    @Override
    public int chooseAction(int state, double epsilon){
        List<Integer> bestActions = new ArrayList<>();
        double max = Double.NEGATIVE_INFINITY;

        //Validation
        if(epsilon < 0 || epsilon > 1){
            throw new IllegalArgumentException("Epsilon is a probability, its value must range between 0 and 1");
        }
        if(state < 0 || state >= qTable.length){
            throw new IllegalArgumentException("State must be a valid position");
        }

        //Populating bestActions
        for (int i = 0; i <= totalActions - 1; i++){
            if(max == qTable[state][i]){
                bestActions.add(i);
            }else{
                if(qTable[state][i] > max){
                    max = qTable[state][i];
                    bestActions.clear();
                    bestActions.add(i);
                }
            }
        }

        if(random.nextDouble() < epsilon){
            //Exploration - random action
            return random.nextInt(totalActions);
        }else{
            return bestActions.get(random.nextInt(bestActions.size()));
        }
    }

    public double getQValue(int state, int action){
        return qTable[state][action];
    }
}
