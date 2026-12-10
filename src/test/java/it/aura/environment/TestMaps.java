package it.aura.environment;

import it.aura.environment.map.GridMap;
import it.aura.environment.map.TextMapLoader;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;

/** Loads test maps from the test classpath (src/test/resources/maps). */
public final class TestMaps {

    public static final String LEGACY_7X9 = "/maps/legacy-7x9.txt";

    private TestMaps() {}

    public static GridMap load(String resource) {
        URL url = TestMaps.class.getResource(resource);
        if (url == null)
            throw new IllegalStateException("Test map not found on classpath: " + resource);
        try {
            return new TextMapLoader().load(Path.of(url.toURI()));
        } catch (IOException | URISyntaxException e) {
            throw new IllegalStateException("Cannot load test map " + resource, e);
        }
    }

    /** The original hardcoded 7x9 GridWorld, used by the regression tests. */
    public static GridWorld legacyGrid() {
        return new GridWorld(load(LEGACY_7X9));
    }
}
