package it.aura.environment;

import it.aura.environment.interfaces.IEnvironment;

public class Corridor implements IEnvironment {

    private final int length;
    private int pos;

    public Corridor(int length){
        if(length <= 1){
            throw new IllegalArgumentException("Can't set the length of the corridor to 1 or less");
        }
        this.length = length;
        this.pos = 0;
    }

    public boolean advance(){
        if (this.pos < this.length - 1){
            this.pos += 1;
            return true;
        }else {
            return false;
        }
    }

    public boolean retreat(){
        if (this.pos > 0){
            this.pos -= 1;
            return true;
        }else {
            return false;
        }
    }

    public void reset(){
        this.pos = 0;
    }

    @Override
    public int getCurrentState() {
        return pos;
    }

    @Override
    public int getTotalStates() {
        return length;
    }

    @Override
    public int getTotalActions() {
        return 2;
    }

    @Override
    public boolean move(int action) throws IllegalArgumentException{
        return switch (action) {
            case 0 -> advance();
            case 1 -> retreat();
            default -> throw new IllegalArgumentException("The action passed is not registered");
        };
    }

    public boolean isGoalReached(){
        return this.pos == length - 1;
    }

    @Override
    public MoveResult executeAction(int action) {
        boolean moved = move(action);
        return new MoveResult(moved, false);
    }

    public int getPos(){
        return this.pos;
    }

    public int getLength(){
        return this.length;
    }

}
