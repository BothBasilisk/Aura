package it.aura.environment;

import it.aura.environment.map.Cell;
import it.aura.environment.map.GridMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class GridWorldTest {

    private static final Cell W = Cell.WALL;
    private static final Cell S = Cell.START;
    private static final Cell E = Cell.EMPTY;
    private static final Cell g = Cell.SMALL_REWARD;
    private static final Cell G = Cell.BIG_REWARD;

    private static final int UP = 0;
    private static final int DOWN = 1;
    private static final int LEFT = 2;
    private static final int RIGHT = 3;

    /*
     * 5x5, start at (2, 2), four free cells around the start.
     *   # # # # #
     *   # . . g #
     *   # . S . #
     *   # # . G #
     *   # # # # #
     */
    private static final int COLUMNS = 5;
    private static final int TOTAL_CELLS = 25;

    private static GridWorld crossWorld() {
        return new GridWorld(new GridMap(new Cell[][]{
                {W, W, W, W, W},
                {W, E, E, g, W},
                {W, E, S, E, W},
                {W, W, E, G, W},
                {W, W, W, W, W}
        }));
    }

    private static int state(int row, int column) {
        return row * COLUMNS + column;
    }

    // ==========================================
    // CONSTRUCTION
    // ==========================================

    @Test
    void shouldRejectNullMap() {
        assertThrows(IllegalArgumentException.class, () -> new GridWorld(null));
    }

    @Test
    void shouldStartFromTheMapStart() {
        GridWorld world = crossWorld();

        assertEquals(state(2, 2), world.getCurrentState());
        assertFalse(world.isGoalReached());
    }

    @Test
    void shouldStartFromTheMapStartOnLegacyMap() {
        GridWorld world = TestMaps.legacyGrid();

        assertEquals(1 * 9 + 1, world.getCurrentState());
    }

    @Test
    void shouldExposeTheMap() {
        GridMap map = new GridMap(new Cell[][]{{S, G}});

        assertSame(map, new GridWorld(map).getMap());
    }

    @Test
    void shouldHaveTwiceTheCellsAsTotalStates() {
        assertEquals(TOTAL_CELLS * 2, crossWorld().getTotalStates());
        assertEquals(7 * 9 * 2, TestMaps.legacyGrid().getTotalStates());
    }

    @Test
    void shouldHaveFourActions() {
        assertEquals(4, crossWorld().getTotalActions());
    }

    // ==========================================
    // MOVEMENT
    // ==========================================

    @Test
    void shouldMoveUp() {
        GridWorld world = crossWorld();

        assertTrue(world.move(UP).moved());
        assertEquals(state(1, 2), world.getCurrentState());
    }

    @Test
    void shouldMoveDown() {
        GridWorld world = crossWorld();

        assertTrue(world.move(DOWN).moved());
        assertEquals(state(3, 2), world.getCurrentState());
    }

    @Test
    void shouldMoveLeft() {
        GridWorld world = crossWorld();

        assertTrue(world.move(LEFT).moved());
        assertEquals(state(2, 1), world.getCurrentState());
    }

    @Test
    void shouldMoveRight() {
        GridWorld world = crossWorld();

        assertTrue(world.move(RIGHT).moved());
        assertEquals(state(2, 3), world.getCurrentState());
    }

    @Test
    void shouldNotMoveIntoAWall() {
        GridWorld world = crossWorld();
        world.move(DOWN);                       // (3, 2), wall on the left

        MoveResult result = world.move(LEFT);

        assertFalse(result.moved());
        assertEquals(state(3, 2), world.getCurrentState());
    }

    @Test
    void shouldNotMoveOutsideTheMapBorder() {
        GridWorld world = new GridWorld(new GridMap(new Cell[][]{{S, G}}));
        int before = world.getCurrentState();

        assertFalse(world.move(UP).moved());
        assertFalse(world.move(DOWN).moved());
        assertFalse(world.move(LEFT).moved());
        assertEquals(before, world.getCurrentState());
    }

    @Test
    void shouldAllowWalkingBackOntoTheStartCell() {
        GridWorld world = crossWorld();
        world.move(UP);

        assertTrue(world.move(DOWN).moved());
        assertEquals(state(2, 2), world.getCurrentState());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 4, 99})
    void shouldRejectUnknownAction(int action) {
        GridWorld world = crossWorld();

        assertThrows(IllegalArgumentException.class, () -> world.move(action));
    }

    // ==========================================
    // BONUS, GOAL, RESET
    // ==========================================

    @Test
    void shouldCollectBonusOnlyTheFirstTime() {
        GridWorld world = crossWorld();
        world.move(UP);                         // (1, 2)

        MoveResult first = world.move(RIGHT);   // onto g (1, 3)
        assertTrue(first.moved());
        assertEquals(Cell.SMALL_REWARD, first.collectedCell());
        assertEquals(state(1, 3) + TOTAL_CELLS, world.getCurrentState());

        MoveResult away = world.move(LEFT);
        assertEquals(Cell.EMPTY, away.collectedCell());
        assertEquals(state(1, 2) + TOTAL_CELLS, world.getCurrentState());

        MoveResult again = world.move(RIGHT);   // back onto g
        assertTrue(again.moved());
        assertEquals(Cell.EMPTY, again.collectedCell());
        assertEquals(state(1, 3) + TOTAL_CELLS, world.getCurrentState());
    }

    @Test
    void shouldNotReportBonusOnAFailedMove() {
        GridWorld world = crossWorld();
        world.move(UP);
        world.move(RIGHT);                      // bonus collected

        MoveResult blocked = world.move(UP);    // wall above g

        assertFalse(blocked.moved());
        assertEquals(Cell.EMPTY, blocked.collectedCell());
    }

    @Test
    void shouldReachGoalOnBigReward() {
        GridWorld world = crossWorld();
        world.move(DOWN);
        assertFalse(world.isGoalReached());

        world.move(RIGHT);                      // (3, 3) = G

        assertTrue(world.isGoalReached());
        assertEquals(state(3, 3), world.getCurrentState());
    }

    @Test
    void shouldReachGoalOnLegacyMap() {
        GridWorld world = TestMaps.legacyGrid();
        for (int i = 0; i < 6; i++)
            assertTrue(world.move(RIGHT).moved());

        assertTrue(world.isGoalReached());
        assertEquals(1 * 9 + 7, world.getCurrentState());
    }

    @Test
    void shouldResetToStartAndClearBonus() {
        GridWorld world = crossWorld();
        world.move(UP);
        world.move(RIGHT);                      // bonus collected
        assertTrue(world.getCurrentState() >= TOTAL_CELLS);

        world.reset();

        assertEquals(state(2, 2), world.getCurrentState());
        assertFalse(world.isGoalReached());

        world.move(UP);
        assertEquals(Cell.SMALL_REWARD, world.move(RIGHT).collectedCell(), "bonus must be collectable again after reset");
    }
}
