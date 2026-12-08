package it.aura.agent;

import it.aura.agent.interfaces.IAgent;

import java.util.Random;

public class RandomIAgent implements IAgent {
    private final int totalStates;
    private final int totalActions;

    private final Random random;

    public RandomIAgent(int totalStates, int totalActions, long seed){
        //Validation
        if(totalActions <= 0){
            throw new IllegalArgumentException("Total actions value must be greater than 0");
        }
        if(totalStates <= 0){
            throw new IllegalArgumentException("Total states value must be greater than 0");
        }

        this.totalActions = totalActions;
        this.totalStates = totalStates;

        this.random = new Random(seed);
    }

    @Override
    public void learn(int state, int action, double reward, int nextState, boolean done) {
        //Not implemented for random agent
    }

    @Override
    public int chooseAction(int state, double epsilon) {
        //Validation
        if(epsilon < 0 || epsilon > 1){
            throw new IllegalArgumentException("Epsilon is a probability, its value must range between 0 and 1");
        }
        if(state < 0 || state >= totalStates){
            throw new IllegalArgumentException("State must be a valid position");
        }

        //Always a random choice
        return random.nextInt(totalActions);
    }
}
