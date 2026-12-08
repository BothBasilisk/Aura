package it.aura.environment;

import java.io.IOException;
import java.nio.file.Path;

public interface IMapLoader {
    GridMap load(Path mapPath) throws IOException;
}
