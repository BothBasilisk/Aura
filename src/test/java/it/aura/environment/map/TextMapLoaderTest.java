package it.aura.environment.map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class TextMapLoaderTest {

    private final IMapLoader loader = new TextMapLoader();

    @TempDir
    Path tempDir;

    // ==========================================
    // VALID MAPS
    // ==========================================

    @Test
    void shouldTranslateEverySymbol() throws IOException {
        GridMap map = loader.load(write("""
                # # # #
                # S g #
                # . G #
                # # # #
                """));

        assertEquals(4, map.rows());
        assertEquals(4, map.columns());
        assertEquals(Cell.WALL, map.cellAt(0, 0));
        assertEquals(Cell.START, map.cellAt(1, 1));
        assertEquals(Cell.SMALL_REWARD, map.cellAt(1, 2));
        assertEquals(Cell.EMPTY, map.cellAt(2, 1));
        assertEquals(Cell.BIG_REWARD, map.cellAt(2, 2));
        assertEquals(new Position(1, 1), map.start());
    }

    @Test
    void shouldIgnoreTrailingEmptyLines() throws IOException {
        GridMap map = loader.load(write("# S #\n# G #\n\n   \n"));

        assertEquals(2, map.rows());
    }

    @Test
    void shouldAcceptWindowsLineEndings() throws IOException {
        GridMap map = loader.load(write("# S #\r\n# G #\r\n"));

        assertEquals(2, map.rows());
        assertEquals(3, map.columns());
        assertEquals(Cell.BIG_REWARD, map.cellAt(1, 1));
    }

    @Test
    void shouldAcceptExtraSpacesBetweenSymbols() throws IOException {
        GridMap map = loader.load(write("  #   S  #\n# G #\n"));

        assertEquals(3, map.columns());
        assertEquals(new Position(0, 1), map.start());
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            // map, rows, columns, start row, start column, small rewards, big rewards
            "trap-small.txt, 10, 10, 1, 1, 1, 1",
            "trap-large.txt, 15, 15, 1, 1, 1, 1",
            "control.txt,     7,  7, 1, 1, 0, 1"
    })
    void shouldLoadBundledMaps(String name, int rows, int columns, int startRow, int startColumn,
                               int smallRewards, int bigRewards) throws Exception {
        GridMap map = loader.load(resource(name));

        assertEquals(rows, map.rows());
        assertEquals(columns, map.columns());
        assertEquals(new Position(startRow, startColumn), map.start());
        assertEquals(smallRewards, count(map, Cell.SMALL_REWARD));
        assertEquals(bigRewards, count(map, Cell.BIG_REWARD));
    }

    // ==========================================
    // INVALID MAPS
    // ==========================================

    @Test
    void shouldRejectNullPath() {
        assertThrows(IllegalArgumentException.class, () -> loader.load(null));
    }

    @Test
    void shouldPropagateMissingFile() {
        assertThrows(NoSuchFileException.class, () -> loader.load(tempDir.resolve("missing.txt")));
    }

    @Test
    void shouldRejectEmptyFile() throws IOException {
        Path empty = write("\n\n");

        assertThrows(IllegalArgumentException.class, () -> loader.load(empty));
    }

    @Test
    void shouldRejectUnknownSymbolWithItsPosition() throws IOException {
        Path map = write("# S #\n# X G\n");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> loader.load(map));

        assertTrue(error.getMessage().contains("'X'"));
        assertTrue(error.getMessage().contains("line 2, column 2"));
    }

    @Test
    void shouldRejectRowsOfDifferentLength() throws IOException {
        Path map = write("# S #\n# G\n");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> loader.load(map));

        assertTrue(error.getMessage().contains("Row 2"));
    }

    @Test
    void shouldRejectEmptyLineInsideTheMap() throws IOException {
        Path map = write("# S #\n\n# G #\n");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> loader.load(map));

        assertTrue(error.getMessage().contains("Line 2"));
    }

    @Test
    void shouldRejectMapWithoutStart() throws IOException {
        Path map = write("# . #\n# G #\n");

        assertThrows(IllegalArgumentException.class, () -> loader.load(map));
    }

    @Test
    void shouldRejectMapWithMoreThanOneStart() throws IOException {
        Path map = write("# S #\n# S G\n");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> loader.load(map));

        assertTrue(error.getMessage().contains("row 2, column 2"));
    }

    // ==========================================
    // HELPERS
    // ==========================================

    private Path write(String content) throws IOException {
        return Files.writeString(Files.createTempFile(tempDir, "map", ".txt"), content);
    }

    private static Path resource(String name) throws URISyntaxException {
        return Path.of(TextMapLoaderTest.class.getResource("/maps/" + name).toURI());
    }

    private static int count(GridMap map, Cell cell) {
        int count = 0;
        for (int row = 0; row < map.rows(); row++) {
            for (int column = 0; column < map.columns(); column++) {
                if (map.cellAt(row, column) == cell) {
                    count++;
                }
            }
        }
        return count;
    }
}
