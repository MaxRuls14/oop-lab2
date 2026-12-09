import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Set;

public class LabTests {
    private static int passed;

    public static void main(String[] args) {
        testFormatter();
        testLogger();
        testValidator();
        testDisplays();
        testManagers();
        testCommands();
        testFiles();
        testCli();
        System.out.println(passed + " checks passed");
    }

    private static void testFormatter() {
        Formatter formatter = new Formatter("[%l] %n: %m");
        check(formatter.format(LogLevel.INFO, "Parser", "Ratio is 100%n")
                .equals("[INFO] Parser: Ratio is 100%n"), "message placeholders stay literal");
        check(formatter.format(LogLevel.ERROR, "%m", "%l")
                .equals("[ERROR] %m: %l"), "inserted names stay literal");
        formatter.setFormat("%t|%x|%m|%");
        check(formatter.format(LogLevel.INFO, "Clock", "hello")
                .matches("\\d{2}:\\d{2}:\\d{2}\\|%x\\|hello\\|%"), "time and unknown tokens");
        formatter.setFormat("%r");
        check(Set.of("Operation failed", "Something went wrong", "Invalid input detected")
                .contains(formatter.format(LogLevel.ERROR, "Random", "unused")), "%r preserved");
        check(capture(() -> formatter.format(LogLevel.INFO, "Quiet", "hello")).isEmpty(),
                "formatter does not print");
    }

    private static void testLogger() {
        Formatter shared = new Formatter("%l:%n:%m");
        ConsoleSink sink = new ConsoleSink();
        Logger first = new Logger("First", shared, sink);
        Logger second = new Logger("Second", shared, sink);
        Logger special = new Logger("Special", new Formatter("%m"), sink);
        Logger.setLevel(LogLevel.TRACE);
        shared.setFormat("%n>%m");
        String output = capture(() -> {
            first.info("a");
            second.info("b");
            special.info("c");
        });
        check(output.equals("First>a\nSecond>b\nc\n"), "shared and independent formatters");
        for (LogLevel minimum : LogLevel.values()) {
            Logger.setLevel(minimum);
            output = capture(() -> {
                first.trace("trace");
                second.info("info");
                first.warn("warn");
                second.error("error");
            });
            check(output.contains("trace") == (minimum == LogLevel.TRACE), "TRACE threshold " + minimum);
            check(output.contains("info") == (minimum.compareTo(LogLevel.INFO) <= 0), "INFO threshold " + minimum);
            check(output.contains("warn") == (minimum.compareTo(LogLevel.WARN) <= 0), "WARN threshold " + minimum);
            check(output.contains("error"), "ERROR threshold " + minimum);
        }
        Logger.setLevel(LogLevel.INFO);
        check(capture(() -> new Logger("Own").info("hello"))
                .matches("\\[\\d{2}:\\d{2}:\\d{2}\\] \\[INFO\\] Own: hello\\n"), "composition constructor");
        check(capture(() -> sink.write("finished")).equals("finished\n"), "console sink writes a line");
    }

    private static void testValidator() {
        String[] inputs = {"()", ")((()))", "(", "(())((()())())", "(()", "())", "", "text(a(b)c)"};
        boolean[] expected = {true, false, false, true, false, false, true, true};
        for (LogLevel level : LogLevel.values()) {
            Logger.setLevel(level);
            capture(() -> {
                ParenthesesValidator validator = new ParenthesesValidator();
                for (int i = 0; i < inputs.length; i++) {
                    check(validator.isValid(inputs[i]) == expected[i], "validator " + inputs[i] + " at " + level);
                }
            });
        }
    }

    private static void testDisplays() {
        Logger.setLevel(LogLevel.TRACE);
        Logger logger = new Logger("Display", new Formatter("[%l] %m"), new ConsoleSink());
        capture(() -> {
            Display first = new Display("First", 3000, 4000, 100, logger);
            Display larger = new Display("Larger", 3000, 4000, 50, logger);
            Display equal = new Display("Equal", 3000, 4000, 100, logger);
            check(first.getDiagonalInches() == 50.0, "physical diagonal is pixels divided by PPI");
            check(first.compareSize(larger) < 0, "same pixels lower PPI means larger screen");
            check(first.compareSharpness(larger) > 0, "higher PPI means sharper screen");
            check(first.compareSize(equal) == 0, "equal size");
            check(first.compareSharpness(equal) == 0, "equal sharpness");
            String comparison = capture(() -> first.compareWithMonitor(larger));
            check(comparison.contains("50.0\"") && comparison.contains("100.0\""), "comparison includes physical sizes");
            check(comparison.contains("sharper") && comparison.contains("smaller"), "comparison explains tradeoff");
            check(Double.isFinite(new Display("Huge", Integer.MAX_VALUE, Integer.MAX_VALUE, 1, logger)
                    .getDiagonalInches()), "large pixel dimensions do not overflow");
            expectInvalid(() -> new Display("Zero", 0, 1080, 100, logger));
            expectInvalid(() -> new Display("Negative", 1920, -1, 100, logger));
            expectInvalid(() -> new Display("ZeroPpi", 1920, 1080, 0, logger));
            expectInvalid(() -> new Display("NaN", 1920, 1080, Float.NaN, logger));
            expectInvalid(() -> new Display("Infinite", 1920, 1080, Float.POSITIVE_INFINITY, logger));
        });
    }

    private static void testManagers() {
        Logger.setLevel(LogLevel.TRACE);
        Logger logger = new Logger("Manager", new Formatter("[%l] %m"), new ConsoleSink());
        capture(() -> {
            Display shared = new Display("Shared", 3000, 4000, 100, logger);
            Display second = new Display("Second", 3000, 4000, 50, logger);
            Display third = new Display("Third", 3000, 4000, 200, logger);
            DisplayManager bob = new DisplayManager("Bob", logger);
            DisplayManager alice = new DisplayManager("Alice", logger);
            check(capture(bob::assist).contains("[WARN]"), "empty manager warns");
            bob.assignDisplay(shared);
            bob.assignDisplay(second);
            bob.assignDisplay(third);
            alice.assignDisplay(shared);
            String assistance = capture(bob::assist);
            check(assistance.contains("Shared vs Second") && assistance.contains("Second vs Third"),
                    "assist compares adjacent displays");
            check(!assistance.contains("Shared vs Third"), "assist does not compare every pair");
            check(capture(() -> bob.assignDisplay(shared)).contains("[WARN]"), "duplicate assignment warns");
            check(bob.buyDisplay(shared) == shared, "buy returns original reference");
            expectInvalid(() -> bob.buyDisplay(shared));
            check(alice.buyDisplay(shared) == shared, "other manager retains shared reference");
            check(capture(alice::assist).contains("[WARN]"), "last purchase leaves empty manager");
            check(bob.buyDisplay(second) == second, "second purchase");
            check(capture(bob::assist).contains("Third"), "single-display assistance shows its model");
        });
    }

    private static void testCommands() {
        Logger.setLevel(LogLevel.TRACE);
        Main shop = new Main(new Formatter("[%l] %n: %m"), new ConsoleSink());
        check(capture(() -> {
            shop.parseCommand("   ", 1);
            shop.parseCommand("  # comment", 2);
        }).isEmpty(), "comments and blanks ignored");
        String output = capture(() -> {
            shop.parseCommand("MANAGER Bob", 3);
            shop.parseCommand("MANAGER Bob", 4);
            shop.parseCommand("DISPLAY Test 3000 4000 100", 5);
            shop.parseCommand("DISPLAY Test 10 10 10", 6);
            shop.parseCommand("ASSIGN   Test\\tBob".replace("\\t", "\t"), 7);
            shop.parseCommand("ASSIGN Test Bob", 8);
            shop.parseCommand("ASSIST Bob", 9);
            shop.parseCommand("BUY Test Bob", 10);
            shop.parseCommand("BUY Test Bob", 11);
            shop.parseCommand("COMPARE Test Test", 12);
        });
        check(output.contains("[WARN]") && output.contains("Bob sold Test"), "duplicates retain usable objects");
        check(output.contains("[ERROR] Parser: Line 11:") && output.contains("not assigned"), "unassigned purchase has line number");
        check(output.contains("equal size and sharpness"), "purchase preserves catalog object");
        String[] invalid = {
            "SELL Test Bob", "assist Bob", "MANAGER", "MANAGER Extra word",
            "DISPLAY Bad 1920 1080 abc", "DISPLAY Missing 1920 1080", "DISPLAY Extra 1 1 1 word",
            "DISPLAY Zero 0 1080 100", "DISPLAY NaN 1920 1080 NaN",
            "DISPLAY Infinite 1920 1080 Infinity", "DISPLAY Overflow 2147483648 1080 100",
            "ASSIGN Missing Bob", "ASSIGN Test Missing", "COMPARE Test Missing",
            "COMPARE Test", "ASSIST bob", "BUY Test Bob extra"
        };
        for (int i = 0; i < invalid.length; i++) {
            final int line = i + 20;
            final String command = invalid[i];
            check(capture(() -> shop.parseCommand(command, line))
                    .contains("[ERROR] Parser: Line " + line + ":"), "invalid command " + command);
        }
        check(capture(() -> shop.parseCommand("MANAGER Recovery", 100)).contains("created"),
                "valid command runs after errors");
    }

    private static void testFiles() {
        for (LogLevel level : new LogLevel[] {LogLevel.TRACE, LogLevel.INFO, LogLevel.ERROR}) {
            Logger.setLevel(level);
            String monday = capture(() -> new Main(new Formatter("[%l] %n: %m"), new ConsoleSink())
                    .processFile("shop-monday.txt"));
            check(!monday.contains("[ERROR]") && !monday.contains("[WARN]"), "Monday has no problems at " + level);
            if (level == LogLevel.ERROR) {
                check(monday.isEmpty(), "Monday quiet at ERROR");
            } else {
                check(monday.contains("Alice shows Dell-U2723QE"), "Alice retains Dell at " + level);
                check(monday.contains("Bob sold LG-27GP850"), "Monday purchase at " + level);
                check(monday.contains("[TRACE]") == (level == LogLevel.TRACE), "Monday trace filter");
            }
            String tuesday = capture(() -> new Main(new Formatter("[%l] %n: %m"), new ConsoleSink())
                    .processFile("shop-tuesday.txt"));
            for (int line : new int[] {4, 5, 8, 9, 13, 14, 15, 18, 20}) {
                check(tuesday.contains("[ERROR] Parser: Line " + line + ":"), "Tuesday error line " + line + " at " + level);
            }
            check(tuesday.lines().filter(line -> line.startsWith("[ERROR]")).count() == 9, "Tuesday nine errors");
            check(tuesday.lines().filter(line -> line.startsWith("[WARN]")).count()
                    == (level == LogLevel.ERROR ? 0 : 4), "Tuesday warn filter");
            check(tuesday.contains("[TRACE]") == (level == LogLevel.TRACE), "Tuesday trace filter");
            check(tuesday.contains("Carol sold BenQ-PD2705U") == (level != LogLevel.ERROR), "Tuesday continues after errors");
            String edge = capture(() -> new Main(new Formatter("[%l] %n: %m"), new ConsoleSink())
                    .processFile("shop-edge-cases.txt"));
            check(edge.contains("[ERROR]"), "edge file has errors at " + level);
            check(edge.contains("[TRACE]") == (level == LogLevel.TRACE), "edge trace filter");
            check(edge.contains("Recovery shows Recovery-Display") == (level != LogLevel.ERROR), "edge file reaches end");
        }
        Logger.setLevel(LogLevel.ERROR);
        CommandReader reader = new CommandReader(new Logger("Reader", new Formatter("[%l] %m"), new ConsoleSink()));
        check(capture(() -> check(reader.read("definitely-not-a-lab2-file.txt").isEmpty(), "missing file returns empty"))
                .contains("[ERROR]"), "missing file logs error");
        check(capture(() -> reader.read("\0")).contains("[ERROR]"), "invalid path handled");
        check(capture(() -> reader.read(".")).contains("[ERROR]"), "directory instead of file handled");
    }

    private static void testCli() {
        check(capture(() -> Main.main(new String[] {"shop-monday.txt", "quiet"})).contains("[ERROR]"), "invalid CLI level handled");
        check(capture(() -> Main.main(new String[] {"a", "b", "c"})).contains("Usage:"), "extra CLI arguments handled");
        check(capture(() -> Main.main(new String[] {"shop-monday.txt", "ERROR"})).isEmpty(), "CLI ERROR level");
    }

    private static void expectInvalid(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            passed++;
            return;
        }
        throw new AssertionError("Invalid operation was accepted");
    }

    private static String capture(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (PrintStream redirected = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(redirected);
            action.run();
        } finally {
            System.setOut(original);
        }
        return bytes.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    private static void check(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError(description);
        }
        passed++;
    }
}
