package it.aura.environment.map;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GridMapTest {

    private static final Cell W = Cell.WALL;
    private static final Cell S = Cell.START;
    private static final Cell G = Cell.BIG_REWARD;

    @Test
    void shouldNotBeAffectedByChangesToTheOriginalArray() {
        Cell[][] cells = {{W, S, W}, {W, G, W}};
        GridMap map = new GridMap(cells);

        cells[1][1] = Cell.EMPTY;

        assertEquals(G, map.cellAt(1, 1));
    }

    @Test
    void shouldRejectNullOrEmptyCells() {
        assertThrows(IllegalArgumentException.class, () -> new GridMap(null));
        assertThrows(IllegalArgumentException.class, () -> new GridMap(new Cell[0][]));
    }

    @Test
    void shouldRejectNullCell() {
        Cell[][] cells = {{W, S, null}};

        assertThrows(IllegalArgumentException.class, () -> new GridMap(cells));
    }

    @Test
    void shouldRejectPositionsOutsideTheMap() {
        GridMap map = new GridMap(new Cell[][]{{W, S, G}});

        assertThrows(IllegalArgumentException.class, () -> map.cellAt(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> map.cellAt(0, 3));
        assertThrows(IllegalArgumentException.class, () -> map.cellAt(1, 0));
    }
}
