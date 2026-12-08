package it.aura.environment.map;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TextMapLoader implements IMapLoader{
    @Override
    public GridMap load(Path mapPath) throws IOException {
        //Validation
        if(mapPath == null)
            throw new IllegalArgumentException("Map path cannot be null");

        List<String> lines = removeEmptyLinesAtEnd(Files.readAllLines(mapPath));
        if(lines.isEmpty())
            throw new IllegalArgumentException("Map " + mapPath + " is empty");

        Cell[][] cells = new Cell[lines.size()][];
        for(int row = 0; row < lines.size(); row++){
            String line = lines.get(row).trim();
            if(line.isEmpty())
                throw new IllegalArgumentException("Line " + (row + 1) + " of " + mapPath + " is empty");

            String[] symbols = line.split("\\s+");
            cells[row] = new Cell[symbols.length];
            for(int column = 0; column < symbols.length; column++){
                cells[row][column] = toCell(symbols[column], row, column);
            }
        }

        return new GridMap(cells);
    }

    private static Cell toCell(String symbol, int row, int column){
        return switch (symbol) {
            case "S" -> Cell.START;
            case "#" -> Cell.WALL;
            case "." -> Cell.EMPTY;
            case "g" -> Cell.SMALL_REWARD;
            case "G" -> Cell.BIG_REWARD;
            default -> throw new IllegalArgumentException(
                    "Unknown symbol '" + symbol + "' at line " + (row + 1) + ", column " + (column + 1));
        };
    }

    private static List<String> removeEmptyLinesAtEnd(List<String> lines){
        List<String> result = new ArrayList<>(lines);
        while(!result.isEmpty() && result.getLast().isBlank()){
            result.removeLast();
        }
        return result;
    }
}
