import java.util.Objects;

public class Logger {
    private static LogLevel level = LogLevel.INFO;
    private final String name;
    private final Formatter formatter;
    private final ConsoleSink sink;

    // Composition: this logger creates its parts.
    public Logger(String name) {
        this(name, new Formatter(), new ConsoleSink());
    }

    // Aggregation: the caller can share these parts with other loggers.
    public Logger(String name, Formatter formatter, ConsoleSink sink) {
        this.name = Objects.requireNonNull(name, "name");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.sink = Objects.requireNonNull(sink, "sink");
    }

    public static void setLevel(LogLevel newLevel) {
        level = Objects.requireNonNull(newLevel, "level");
    }

    public void log(LogLevel messageLevel, String message) {
        if (messageLevel.compareTo(level) < 0) {
            return;
        }
        sink.write(formatter.format(messageLevel, name, message));
    }

    public void trace(String message) {
        log(LogLevel.TRACE, message);
    }

    public void info(String message) {
        log(LogLevel.INFO, message);
    }

    public void warn(String message) {
        log(LogLevel.WARN, message);
    }

    public void error(String message) {
        log(LogLevel.ERROR, message);
    }
}
