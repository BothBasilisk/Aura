package it.aura.policy;

import java.util.HashMap;
import java.util.Map;

public class CuriosityRewardPolicy implements IRewardPolicy{
    private final double curiosity;
    private final Map<Integer, Integer> stateVisits = new HashMap<>();

    public CuriosityRewardPolicy(double curiosity){
        if(Double.isNaN(curiosity) || Double.isInfinite(curiosity) || curiosity < 0)
            throw new IllegalArgumentException("Curiosity must be greater than or equal to zero");

        this.curiosity = curiosity;
    }

    @Override
    public double calculateReward(StepOutcome outcome) {
        int stateVisit = stateVisits.getOrDefault(outcome.nextState(), 0);
        stateVisits.put(outcome.nextState(), stateVisit + 1);

        return curiosity / Math.sqrt(stateVisits.get(outcome.nextState()));
    }
}
