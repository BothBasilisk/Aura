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

        assertTrue(world.move(UP));
        assertEquals(state(1, 2), world.getCurrentState());
    }

    @Test
    void shouldMoveDown() {
        GridWorld world = crossWorld();

        assertTrue(world.move(DOWN));
        assertEquals(state(3, 2), world.getCurrentState());
    }

    @Test
    void shouldMoveLeft() {
        GridWorld world = crossWorld();

        assertTrue(world.move(LEFT));
        assertEquals(state(2, 1), world.getCurrentState());
    }

    @Test
    void shouldMoveRight() {
        GridWorld world = crossWorld();

        assertTrue(world.move(RIGHT));
        assertEquals(state(2, 3), world.getCurrentState());
    }

    @Test
    void shouldNotMoveIntoAWall() {
        GridWorld world = crossWorld();
        world.move(DOWN);                       // (3, 2), wall on the left

        MoveResult result = world.executeAction(LEFT);

        assertFalse(result.moved());
        assertEquals(state(3, 2), world.getCurrentState());
    }

    @Test
    void shouldNotMoveOutsideTheMapBorder() {
        GridWorld world = new GridWorld(new GridMap(new Cell[][]{{S, G}}));
        int before = world.getCurrentState();

        assertFalse(world.move(UP));
        assertFalse(world.move(DOWN));
        assertFalse(world.move(LEFT));
        assertEquals(before, world.getCurrentState());
    }

    @Test
    void shouldAllowWalkingBackOntoTheStartCell() {
        GridWorld world = crossWorld();
        world.move(UP);

        assertTrue(world.move(DOWN));
        assertEquals(state(2, 2), world.getCurrentState());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 4, 99})
    void shouldRejectUnknownAction(int action) {
        GridWorld world = crossWorld();

        assertThrows(IllegalArgumentException.class, () -> world.move(action));
        assertThrows(IllegalArgumentException.class, () -> world.executeAction(action));
    }

    // ==========================================
    // BONUS, GOAL, RESET
    // ==========================================

    @Test
    void shouldCollectBonusOnlyTheFirstTime() {
        GridWorld world = crossWorld();
        world.move(UP);                         // (1, 2)

        MoveResult first = world.executeAction(RIGHT);   // onto g (1, 3)
        assertTrue(first.moved());
        assertTrue(first.bonusJustCollected());
        assertEquals(state(1, 3) + TOTAL_CELLS, world.getCurrentState());

        MoveResult away = world.executeAction(LEFT);
        assertFalse(away.bonusJustCollected());
        assertEquals(state(1, 2) + TOTAL_CELLS, world.getCurrentState());

        MoveResult again = world.executeAction(RIGHT);   // back onto g
        assertTrue(again.moved());
        assertFalse(again.bonusJustCollected());
        assertEquals(state(1, 3) + TOTAL_CELLS, world.getCurrentState());
    }

    @Test
    void shouldNotReportBonusOnAFailedMove() {
        GridWorld world = crossWorld();
        world.move(UP);
        world.move(RIGHT);                      // bonus collected

        MoveResult blocked = world.executeAction(UP);    // wall above g

        assertFalse(blocked.moved());
        assertFalse(blocked.bonusJustCollected());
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
            assertTrue(world.move(RIGHT));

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
        assertTrue(world.executeAction(RIGHT).bonusJustCollected(), "bonus must be collectable again after reset");
    }
}
