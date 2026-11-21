package it.aura.agent;

import it.aura.agent.interfaces.IAgent;

import java.util.Random;

public class RandomIAgent implements IAgent {
    private final int totPositions;
    private final Random random = new Random();

    public RandomIAgent(int totPositions){
        this.totPositions = totPositions;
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
        if(state < 0 || state >= totPositions){
            throw new IllegalArgumentException("State must be a valid position");
        }

        //Alway a random choice
        return random.nextInt(2);
    }
}
