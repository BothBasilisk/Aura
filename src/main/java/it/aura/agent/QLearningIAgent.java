package it.aura.agent;

import it.aura.agent.interfaces.Agent;

import java.util.Random;

public class QLearningAgent implements Agent {
    private double[][] qTable;
    private final double alpha;
    private final double gamma;

    private final Random random = new Random();

    //Per ora assumiamo che abbia solo avanti e indietro, non chiedo un altro valore
    public QLearningAgent(int totalPositions, double alpha, double gamma){
        //Validation
        if(alpha <= 0 || alpha > 1){
            throw new IllegalArgumentException("Alpha must be greater than 0 and at most 1");
        }
        if(gamma < 0 || gamma > 1){
            throw new IllegalArgumentException("Gamma value must range between 0 and 1");
        }

        this.qTable = new double[totalPositions][2];
        this.alpha = alpha;
        this.gamma = gamma;
    }

    @Override
    public void learn(int state, int action, double reward, int nextState, boolean done){
        double bestFutureQ;
        int oppositeAction = action == 1 ? 0 : 1;

        if(done){
            bestFutureQ = 0;
        }else{
            bestFutureQ = Math.max(qTable[nextState][action], qTable[nextState][oppositeAction]);
        }

        qTable[state][action] = qTable[state][action] + alpha * (reward + gamma * bestFutureQ - qTable[state][action]);
    }

    @Override
    public int chooseAction(int state, double epsilon){
        //Validation
        if(epsilon < 0 || epsilon > 1){
            throw new IllegalArgumentException("Epsilon is a probability, its value must range between 0 and 1");
        }
        if(state < 0 || state >= qTable.length){
            throw new IllegalArgumentException("State must be a valid position");
        }

        if(qTable[state][0] == qTable[state][1]){
            //Random action - can't decide
            return random.nextInt(2);
        }

        if(random.nextDouble() < epsilon){
            //Exploration - random action
            return random.nextInt(2);
        }else{
            return qTable[state][0] > qTable[state][1] ? 0 : 1;
        }
    }

    public double getQValue(int state, int action){
        return qTable[state][action];
    }
}
