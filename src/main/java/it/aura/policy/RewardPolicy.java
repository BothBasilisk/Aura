package it.aura.policy;

public class RewardPolicy implements IRewardPolicy{
    public int calculateReward(boolean movementSucceded, boolean goalReached){
        if(goalReached){
            return 10;
        }
        if(movementSucceded){
            return -1;
        }else{
            return -2;
        }
    }

    @Override
    public int calculateReward(StepOutcome outcome){
        int currentReward = calculateReward(outcome.moved(), outcome.goalReached());
        if(outcome.bonusJustCollected())
            currentReward += 8;
        return currentReward;
    }
}
