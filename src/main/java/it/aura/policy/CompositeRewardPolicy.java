package it.aura.policy;

import java.util.List;

public class CompositeRewardPolicy implements IRewardPolicy{
    private final List<IRewardPolicy> policies;

    public CompositeRewardPolicy(List<IRewardPolicy> policies){
        this.policies = List.copyOf(policies);
    }

    @Override
    public double calculateReward(StepOutcome outcome){
        double reward = 0;

        for (IRewardPolicy policy : policies){
            reward += policy.calculateReward(outcome);
        }

        return reward;
    }
}
