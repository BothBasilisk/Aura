package it.aura.environment;

public interface IEnvironment {
    void reset();

    int getCurrentState();

    int getTotalStates();

    int getTotalActions();

    boolean move(int action);

    boolean isGoalReached();

    MoveResult executeAction(int action);
}
