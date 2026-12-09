public class Lab1Demo {
    public static void main(String[] args) {
        Logger.setLevel(LogLevel.TRACE);
        Formatter formatter = new Formatter("[%l] %n: %m");
        ConsoleSink sink = new ConsoleSink();

        String[] examples = {"()", ")((()))", "(", "(())((()())())", "(()", "())", "", "text(a(b)c)"};
        ParenthesesValidator validator = new ParenthesesValidator();
        for (String example : examples) {
            System.out.println("Validating: " + example);
            validator.isValid(example);
        }

        System.out.println("\nFormatter demo:");
        System.out.println(formatter.format(LogLevel.INFO, "Demo", "Ratio is 100%n"));
        formatter.setFormat("%l >> %r");
        System.out.println(formatter.format(LogLevel.WARN, "Demo", "This message is replaced by %r"));

        // Keep these objects visible in this demo: other classes use the same aggregation pattern.
        new Logger("Demo", formatter, sink).info("Logger delegates the completed line to ConsoleSink");
    }
}
