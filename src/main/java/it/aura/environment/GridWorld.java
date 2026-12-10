package it.aura.environment;

import it.aura.environment.map.Cell;
import it.aura.environment.map.GridMap;
import it.aura.environment.map.Position;

//Ad un certo punto conviene parametrizzare le lettere dedi componenti forse
public class GridWorld implements IEnvironment {
    private final GridMap map;

    private final Position startPosition;
    private Position currentPosition;

    private final int totalCells;

    private boolean bonusCollected = false;

    public GridWorld(GridMap map){
        //Validation
        if(map == null)
            throw new IllegalArgumentException("Map cannot be null");

        this.map = map;

        this.totalCells = map.rows() * map.columns();

        startPosition = this.map.start();
        currentPosition = startPosition;
    }

    public GridMap getMap() {
        return map;
    }

    public boolean up(){
        return tryMove(-1, 0);
    }

    public boolean down(){
        return tryMove(1, 0);
    }

    public boolean left(){
        return tryMove(0, -1);
    }

    public boolean right(){
        return tryMove(0, 1);
    }

    private boolean tryMove(int rowMovement, int columnMovement){
        Position nextPosition = new Position(currentPosition.row() + rowMovement, currentPosition.column() + columnMovement);
        if(canMove(nextPosition)){
            currentPosition = nextPosition;
            if(map.cellAt(currentPosition.row(), currentPosition.column()) == Cell.SMALL_REWARD)
                bonusCollected = true;
            return true;
        }else{
            return false;
        }
    }

    private boolean canMove(Position nextPosition){
        return map.contains(nextPosition) && map.cellAt(nextPosition.row(), nextPosition.column()) != Cell.WALL;
    }

    public void reset(){
        currentPosition = startPosition;
        bonusCollected = false;
    }

    public boolean isGoalReached(){
        return map.cellAt(currentPosition.row(), currentPosition.column()) == Cell.BIG_REWARD;
    }

    public int getCurrentState(){
        int state = map.getState(currentPosition);

        if(bonusCollected)
            state += totalCells;

        return state;
    }

    public int getTotalStates(){
        return totalCells * 2;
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
