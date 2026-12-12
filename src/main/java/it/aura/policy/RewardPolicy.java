package it.aura.policy;

import it.aura.environment.map.Cell;

public class RewardPolicy implements IRewardPolicy{
    private final double smallReward;

    /**
     * Creates the base reward policy with the given value for collecting a small reward.
     *
     * @param smallReward reward added when a {@link Cell#SMALL_REWARD} is collected;
     *                    must be finite and strictly greater than zero. Zero is rejected
     *                    on purpose: an experiment without small rewards uses a map without
     *                    them, not a policy that ignores them (unlike curiosity, where zero
     *                    switches the component off).
     * @throws IllegalArgumentException if {@code smallReward} is NaN, infinite or not positive
     */
    public RewardPolicy(double smallReward){
        if(Double.isNaN(smallReward) || Double.isInfinite(smallReward) || smallReward <= 0){
            throw new IllegalArgumentException("Small reward value must be greater than zero");
        }
        this.smallReward = smallReward;
    }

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
        if(outcome.collectedCell() == Cell.SMALL_REWARD)
            currentReward += smallReward;
        return currentReward;
    }
}
