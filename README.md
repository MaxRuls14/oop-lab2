# Java OOP Lab 2 - Display Shop

This project implements the logger refactor (Part A) and Track 1 (Display Shop) from the lab handout. It uses the same OOP ideas—separate logger, formatter, and sink; composed or shared objects; and file-driven commands—with a one-pass formatter and explicit command validation.

## Requirements

Install a JDK 17 or newer and make `java` and `javac` available in your terminal.

## Compile and run

Open PowerShell in this folder:

```powershell
javac -Xlint:all *.java
java Main
java Main shop-monday.txt TRACE
java Main shop-tuesday.txt INFO
java Main shop-edge-cases.txt ERROR
```

The first argument selects the command file. The optional second argument selects `TRACE`, `INFO`, `WARN`, or `ERROR`. If omitted, the program runs `shop-monday.txt` at `TRACE` level.

Run the demos and checks with:

```powershell
java Lab1Demo
java ShopDemo
java LabTests
```

## Project files

- `Logger.java`, `Formatter.java`, `ConsoleSink.java`, `LogLevel.java` implement logging.
- `ParenthesesValidator.java` keeps the Lab 1 validator working with the refactored logger.
- `Display.java` compares monitor size and sharpness.
- `DisplayManager.java` keeps shared display references and supports assistance and purchases.
- `CommandReader.java` reads UTF-8 command files.
- `Main.java` parses each command and reports errors with line numbers.
- `Lab1Demo.java`, `ShopDemo.java`, and `LabTests.java` demonstrate and check the classes.
- `shop-monday.txt`, `shop-tuesday.txt`, and `shop-edge-cases.txt` are runnable input examples.
- `expected-runs.md` records expected behavior for the command files.

Commands are case-sensitive. Blank lines and lines beginning with `#` are ignored. Invalid input is logged and the program continues to later lines. Displays assigned to multiple managers are shared references; buying one removes it only from the selected manager.

`Formatter` owns an instance format template and scans it once. Text inserted from a message is not scanned again, so `%n` inside a message remains literal. The optional varargs bonus is not included; the Lab 1 `%r` token is preserved.

The handout asks students to understand and explain their own work. Review the code, adapt it, and write any submitted report in your own words.
