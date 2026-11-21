package it.aura.agent.interfaces.agents;

public interface IAgent {
    //Update a possible Qtable
    void learn(int state, int action, double reward, int nextState, boolean done);

    int chooseAction(int state, double epsilon);
}
