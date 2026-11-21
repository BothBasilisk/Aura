package it.aura;

public class Corridor {

    private final int length;
    private int pos;

    public Corridor(int length){
        if(length < 1){
            throw new IllegalArgumentException("Can't set the length of the corridor to 0 or less");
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

    public boolean isGoalReached(){
        return this.pos == length - 1;
    }

    public int getPos(){
        return this.pos;
    }

    public int getLength(){
        return this.length;
    }

}
