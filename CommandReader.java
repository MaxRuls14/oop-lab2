import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public class CommandReader {
    private final Logger logger;

    public CommandReader(Logger logger) {
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    public List<String> read(String path) {
        try {
            return Files.readAllLines(Path.of(path), StandardCharsets.UTF_8);
        } catch (IOException | InvalidPathException | SecurityException e) {
            logger.error("Cannot read command file '" + path + "': " + e.getMessage());
            return List.of();
        }
    }
}
