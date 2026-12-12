package it.aura.environment;

import it.aura.environment.map.Cell;
import it.aura.environment.map.GridMap;
import it.aura.environment.map.Position;

import java.util.HashSet;
import java.util.Set;

public class GridWorld implements IEnvironment {
    private final GridMap map;

    private final Position startPosition;
    private Position currentPosition;

    private final int totalCells;

    private final Set<Position> rewardPositions = new HashSet<>();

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

    public MoveResult up(){
        return tryMove(-1, 0);
    }

    public MoveResult down(){
        return tryMove(1, 0);
    }

    public MoveResult left(){
        return tryMove(0, -1);
    }

    public MoveResult right(){
        return tryMove(0, 1);
    }

    private MoveResult tryMove(int rowMovement, int columnMovement){
        Position nextPosition = new Position(currentPosition.row() + rowMovement, currentPosition.column() + columnMovement);
        if(canMove(nextPosition)){
            currentPosition = nextPosition;
            if(map.cellAt(currentPosition.row(), currentPosition.column()) == Cell.SMALL_REWARD){
                if(rewardPositions.add(currentPosition))
                    return new MoveResult(true, Cell.SMALL_REWARD);
            }
            return new MoveResult(true, Cell.EMPTY);
        }else{
            return new MoveResult(false, Cell.EMPTY);
        }
    }

    private boolean canMove(Position nextPosition){
        return map.contains(nextPosition) && map.cellAt(nextPosition.row(), nextPosition.column()) != Cell.WALL;
    }

    public void reset(){
        currentPosition = startPosition;
        rewardPositions.clear();
    }

    public boolean isGoalReached(){
        return map.cellAt(currentPosition.row(), currentPosition.column()) == Cell.BIG_REWARD;
    }

    /**
     * Returns the current state: the index of the agent position in the map
     * ({@code row * columns + column}, as computed by {@link GridMap#getState(Position)}).
     * <p>
     * The state is the position only: the small rewards already collected are not part of it.
     * This is a known non-Markov limit, accepted for milestone 0.2.
     *
     * @return the state index, in {@code [0, getTotalStates())}
     */
    public int getCurrentState(){
        return map.getState(currentPosition);
    }

    /**
     * Returns the number of states: one per map cell, walls included
     * (walls are never reached, but keep the index equal to {@code row * columns + column}).
     *
     * @return {@code rows * columns} of the map
     */
    public int getTotalStates(){
        return totalCells;
    }

    @Override
    public int getTotalActions() {
        return 4;
    }

    @Override
    public MoveResult move(int action) throws IllegalArgumentException{
        return switch (action) {
            case 0 -> up();
            case 1 -> down();
            case 2 -> left();
            case 3 -> right();
            default -> throw new IllegalArgumentException("The action passed is not registered");
        };
    }
}
