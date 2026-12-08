package it.aura.policy;

public class RewardPolicy implements IRewardPolicy{
    public double calculateReward(boolean movementSucceded, boolean goalReached){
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
    public double calculateReward(StepOutcome outcome){
        double currentReward = calculateReward(outcome.moved(), outcome.goalReached());
        if(outcome.bonusJustCollected())
            currentReward += 8;
        return currentReward;
    }
}
