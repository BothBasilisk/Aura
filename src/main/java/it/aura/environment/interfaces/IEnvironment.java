package it.aura.agent.interfaces.environments;

public interface IEnvironment {
    void reset();

    int getCurrentState();

    int getTotalStates();

    int getTotalActions();

    boolean move(int action);

    boolean isGoalReached();
}
