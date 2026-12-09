import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Main {
    private final List<DisplayManager> managers = new ArrayList<>();
    private final List<Display> displays = new ArrayList<>();
    private final Formatter formatter;
    private final ConsoleSink sink;
    private final Logger logger;

    public Main(Formatter formatter, ConsoleSink sink) {
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.sink = Objects.requireNonNull(sink, "sink");
        this.logger = new Logger("Parser", formatter, sink);
    }

    public static void main(String[] args) {
        Formatter formatter = new Formatter("[%l] %n: %m");
        ConsoleSink sink = new ConsoleSink();
        Logger startup = new Logger("Main", formatter, sink);
        if (args.length > 2) {
            startup.error("Usage: java Main [command-file] [TRACE|INFO|WARN|ERROR]");
            return;
        }
        try {
            Logger.setLevel(args.length == 2 ? LogLevel.valueOf(args[1]) : LogLevel.TRACE);
        } catch (IllegalArgumentException e) {
            startup.error("Unknown log level '" + args[1] + "'. Choose TRACE, INFO, WARN or ERROR.");
            return;
        }
        String path = args.length == 0 ? "shop-monday.txt" : args[0];
        new Main(formatter, sink).processFile(path);
    }

    public void processFile(String path) {
        CommandReader reader = new CommandReader(new Logger("Reader", formatter, sink));
        List<String> lines = reader.read(path);
        for (int i = 0; i < lines.size(); i++) {
            parseCommand(lines.get(i), i + 1);
        }
    }

    public void parseCommand(String line, int lineNumber) {
        String trimmed = line.trim();
        if (trimmed.isEmpty() || trimmed.startsWith("#")) {
            return;
        }
        String[] words = trimmed.split("\\s+");
        try {
            switch (words[0]) {
                case "MANAGER":
                    requireWordCount(words, 2);
                    for (DisplayManager existing : managers) {
                        if (existing.getName().equals(words[1])) {
                            logger.warn("Line " + lineNumber + ": Manager " + words[1] + " already exists");
                            return;
                        }
                    }
                    managers.add(new DisplayManager(words[1], new Logger("Manager", formatter, sink)));
                    break;
                case "DISPLAY":
                    requireWordCount(words, 5);
                    int width = Integer.parseInt(words[2]);
                    int height = Integer.parseInt(words[3]);
                    float ppi = Float.parseFloat(words[4]);
                    for (Display existing : displays) {
                        if (existing.getModel().equals(words[1])) {
                            logger.warn("Line " + lineNumber + ": Display " + words[1] + " already exists");
                            return;
                        }
                    }
                    displays.add(new Display(words[1], width, height, ppi, new Logger("Display", formatter, sink)));
                    break;
                case "ASSIGN":
                    requireWordCount(words, 3);
                    Display assigned = findDisplay(words[1]);
                    findManager(words[2]).assignDisplay(assigned);
                    break;
                case "COMPARE":
                    requireWordCount(words, 3);
                    findDisplay(words[1]).compareWithMonitor(findDisplay(words[2]));
                    break;
                case "ASSIST":
                    requireWordCount(words, 2);
                    findManager(words[1]).assist();
                    break;
                case "BUY":
                    requireWordCount(words, 3);
                    Display bought = findDisplay(words[1]);
                    findManager(words[2]).buyDisplay(bought);
                    break;
                default:
                    throw new IllegalArgumentException("Unknown command '" + words[0] + "'");
            }
        } catch (NumberFormatException e) {
            logger.error("Line " + lineNumber + ": Invalid number: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            logger.error("Line " + lineNumber + ": " + e.getMessage());
        }
    }

    private void requireWordCount(String[] words, int expected) {
        if (words.length != expected) {
            throw new IllegalArgumentException(words[0] + " expects " + (expected - 1)
                    + " argument(s), got " + (words.length - 1));
        }
    }

    private Display findDisplay(String model) {
        for (Display display : displays) {
            if (display.getModel().equals(model)) {
                return display;
            }
        }
        throw new IllegalArgumentException("Display '" + model + "' does not exist");
    }

    private DisplayManager findManager(String name) {
        for (DisplayManager manager : managers) {
            if (manager.getName().equals(name)) {
                return manager;
            }
        }
        throw new IllegalArgumentException("Manager '" + name + "' does not exist");
    }
}
