public class ShopDemo {
    public static void main(String[] args) {
        Logger.setLevel(LogLevel.TRACE);
        Formatter formatter = new Formatter("[%l] %n: %m");
        ConsoleSink sink = new ConsoleSink();
        Display dell = new Display("Dell-U2723QE", 3840, 2160, 163.0f,
                new Logger("Display", formatter, sink));
        Display lg = new Display("LG-27GP850", 2560, 1440, 108.8f,
                new Logger("Display", formatter, sink));
        Display samsung = new Display("Samsung-Odyssey-G5", 2560, 1440, 93.0f,
                new Logger("Display", formatter, sink));
        DisplayManager bob = new DisplayManager("Bob", new Logger("Manager", formatter, sink));
        DisplayManager alice = new DisplayManager("Alice", new Logger("Manager", formatter, sink));
        bob.assignDisplay(dell);
        bob.assignDisplay(lg);
        bob.assignDisplay(samsung);
        alice.assignDisplay(dell);
        bob.assist();
        Display bought = bob.buyDisplay(dell);
        if (bought != dell) {
            throw new AssertionError("Buying must return the existing display");
        }
        alice.assist();
    }
}
