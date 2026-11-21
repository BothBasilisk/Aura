package it.aura.policy;

public class RewardPolicy {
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

    public int calculateReward(boolean moved, boolean goalReached, boolean bonusJustCollected){
        int currentReward = calculateReward(moved, goalReached);
        if(bonusJustCollected)
            currentReward += 8;
        return currentReward;
    }
}
