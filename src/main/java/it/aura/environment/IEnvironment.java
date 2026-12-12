package it.aura.environment;

public interface IEnvironment {
    void reset();

    int getCurrentState();

    int getTotalStates();

    int getTotalActions();

    MoveResult move(int action);

    boolean isGoalReached();
}
