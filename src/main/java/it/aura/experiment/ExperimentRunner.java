package it.aura;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ExperimentRunner {
    private Corridor corridor;

    //Per il test
    Random rand = new Random();

    private int maxActions;
    private List<Integer> results;

    public ExperimentRunner(Corridor corridor){
        this.corridor = corridor;
    }

    public void startExperiment(int maxActions, int maxIterations){
        this.maxActions = maxActions;
        results = new ArrayList<>();

        for (int i = 1; i <= maxIterations; i++) {
            for (int j = 1; j <= maxActions; j++){

                if(rand.nextBoolean()){
                    corridor.advance();
                }else {
                    corridor.retreat();
                }

                if(corridor.isGoalReached()){
                    results.add(j);
                    break;
                }
            }

            if(!corridor.isGoalReached()){
                results.add(maxActions);
            }
            corridor.reset();
        }

        System.out.println(results.stream().distinct());
    }
}
