package it.aura.environment;

import it.aura.environment.interfaces.IEnvironment;

//Ad un certo punto conviene parametrizzare le lettere dedi componenti forse
public class GridWorld implements IEnvironment {
    private char[][] gridWorld = new char[][] {
            {'W', 'W', 'W', 'W', 'W', 'W', 'W', 'W', 'W'},
            {'W', 'S', 'E', 'E', 'E', 'E', 'E', 'F', 'W'},
            {'W', 'E', 'W', 'W', 'W', 'W', 'W', 'E', 'W'},
            {'W', 'E', 'E', 'E', 'B', 'E', 'E', 'E', 'W'},
            {'W', 'W', 'W', 'W', 'E', 'W', 'W', 'W', 'W'},
            {'W', 'W', 'W', 'W', 'E', 'W', 'W', 'W', 'W'},
            {'W', 'W', 'W', 'W', 'W', 'W', 'W', 'W', 'W'}
    };

    private int row;
    private int column;

    private boolean bonusCollected = false;

    public GridWorld(){
        this.row = 1;
        this.column = 1;
    }

    public char[][] getGridWorld() {
        return gridWorld;
    }

    public char getCell(int row, int column){
        return gridWorld[row][column];
    }

    public boolean up(){
        if(canMove(row - 1, column)){
            row -= 1;
            if(getCell(row, column) == 'B')
                bonusCollected = true;
            return true;
        }else{
            return false;
        }
    }

    public boolean down(){
        if(canMove(row + 1, column)){
            row += 1;
            if(getCell(row, column) == 'B')
                bonusCollected = true;
            return true;
        }else{
            return false;
        }
    }

    public boolean left(){
        if(canMove(row, column - 1)){
            column -= 1;
            if(getCell(row, column) == 'B')
                bonusCollected = true;
            return true;
        }else{
            return false;
        }
    }

    public boolean right(){
        if(canMove(row, column + 1)){
            column += 1;
            if(getCell(row, column) == 'B')
                bonusCollected = true;
            return true;
        }else{
            return false;
        }
    }

    private boolean canMove(int row, int column){
        if(row > gridWorld.length - 1) return false;
        if(row < 0) return false;
        if(column > gridWorld[row].length - 1) return false;
        if(column < 0) return false;
        return getCell(row, column) != 'W';
    }

    public void reset(){
        this.row = 1;
        this.column = 1;
        bonusCollected = false;
    }

    public boolean isGoalReached(){
        return getCell(row, column) == 'F';
    }

    //state = row * totalColumns + column
    public int getCurrentState(){
        int totalColumns = gridWorld[row].length;
        int totalCells = gridWorld.length * gridWorld[0].length;

        int state = row * totalColumns + column;

        if(bonusCollected)
            state += totalCells;

        return state;
    }

    public int getTotalStates(){
        return (gridWorld.length * gridWorld[0].length) * 2;
    }

    @Override
    public int getTotalActions() {
        return 4;
    }

    @Override
    public boolean move(int action) throws IllegalArgumentException{
        return switch (action) {
            case 0 -> up();
            case 1 -> down();
            case 2 -> left();
            case 3 -> right();
            default -> throw new IllegalArgumentException("The action passed is not registered");
        };
    }

    @Override
    public MoveResult executeAction(int action){
        boolean bonusBefore = bonusCollected;
        boolean moved = move(action);
        boolean bonusJustCollected =
                !bonusBefore && bonusCollected;
        return new MoveResult(moved, bonusJustCollected);
    }
}
