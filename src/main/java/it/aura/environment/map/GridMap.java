package it.aura.environment.map;

public final class GridMap {
    private final Cell[][] cells;
    private final Position start;

    public GridMap(Cell[][] cells){
        //Validation
        if(cells == null || cells.length == 0)
            throw new IllegalArgumentException("Map cannot be null or empty");

        int columns = cells[0].length;
        Position foundStart = null;

        this.cells = new Cell[cells.length][];
        for(int row = 0; row < cells.length; row++){
            if(cells[row] == null || cells[row].length != columns)
                throw new IllegalArgumentException("Row " + (row + 1) + " must have " + columns + " cells");

            for(int column = 0; column < columns; column++){
                Cell cell = cells[row][column];
                if(cell == null)
                    throw new IllegalArgumentException("Cell at row " + (row + 1) + ", column " + (column + 1) + " cannot be null");

                if(cell == Cell.START){
                    if(foundStart != null)
                        throw new IllegalArgumentException("Map has more than one start: row " + (row + 1) + ", column " + (column + 1));
                    foundStart = new Position(row, column);
                }
            }

            this.cells[row] = cells[row].clone();
        }

        if(foundStart == null)
            throw new IllegalArgumentException("Map has no start");

        this.start = foundStart;
    }

    public int rows(){
        return cells.length;
    }

    public int columns(){
        return cells[0].length;
    }

    public boolean contains(Position position){
        if(position == null)
            throw new IllegalArgumentException("Position cannot be null");
        return isInside(position.row(), position.column());
    }

    public Cell cellAt(int row, int column){
        requireInside(row, column);
        return cells[row][column];
    }

    //state = row * totalColumns + column
    public int getState(Position position){
        if(position == null)
            throw new IllegalArgumentException("Position cannot be null");
        requireInside(position.row(), position.column());
        return position.row() * columns() + position.column();
    }

    private boolean isInside(int row, int column){
        return row >= 0 && row < rows() && column >= 0 && column < columns();
    }

    private void requireInside(int row, int column){
        if(!isInside(row, column))
            throw new IllegalArgumentException("Position (" + row + ", " + column + ") is outside the map");
    }

    public Position start(){
        return start;
    }
}
