# Laboratory Report - Formatters, Sinks, and Display Shop

**Student:** Bradu Stanislav, FAF 252
**Programming language:** Java
**Track:** Track 1 - Display Shop

AI-assisted draft notes. Review the code, rewrite the explanations in your own
words, and complete the reflection before submission.

## 1. The logger, split in three

Logger keeps its name and the shared minimum level. Its log method filters a
message and delegates formatting and delivery. Formatter owns the template and
returns text without printing. ConsoleSink.write is the only console print in
the logging classes. Demo and test runners also print their own results.

The template is scanned once. With the template "[%l] %n: %m", an INFO message
"Ratio is 100%n" from Parser becomes "[INFO] Parser: Ratio is 100%n".
Inserted text is never scanned again, so the message's %n stays literal.
The time token %t uses HH:mm:ss; %r retains the original level-specific random
messages from Lab 1. Logger no longer has a format attribute or setFormat method.

## 2. Composition and aggregation

The name-only Logger constructor creates its parts:

```java
public Logger(String name) {
    this(name, new Formatter(), new ConsoleSink());
}
```

The parts have no other external references. Once the logger is unreachable,
its parts can also become eligible for garbage collection: composition.

The other constructor accepts existing objects:

```java
public Logger(String name, Formatter formatter, ConsoleSink sink)
```

It stores the supplied references. Main creates one Formatter and one ConsoleSink
and supplies them to every shop logger. Those parts can remain reachable after
an individual logger is discarded: aggregation. Display and DisplayManager
receive their Logger through constructors; the convenience constructors create
a default logger for standalone use.

In the shop, DisplayManager creates its own list container:

```java
private final List<Display> assignedDisplays = new ArrayList<>();
```

This is composition for the list container. The Display objects inside it are
aggregation: they are created before assignment and can be referenced by the
catalog and several managers. buyDisplay removes a reference from one list and
returns that exact object. In Monday's final ASSIST, Alice still shows both Apple
and Dell after Bob sells Dell, because Alice's list was not changed.

## 3. Static vs shared objects

Formatter's template is an instance attribute, using the alternative explicitly
allowed by section 4.6 of the handout. Loggers given the same Formatter share
format changes; another Formatter can use a different template. This gains
independent formats and testable formatting. It loses automatic global format
sharing: callers must deliberately pass the shared object.

Logger.level remains static so one setLevel call controls the whole program.
This makes TRACE, INFO and ERROR runs easy to compare. Per-logger thresholds
could be useful in a larger application, but are unnecessary for this lab.

<!-- pagebreak -->

## 4. Display Shop and verification

CommandReader reads UTF-8 lines. Main.processFile passes each line and its
one-based file number to parseCommand. Empty/comment lines return immediately;
the others split on whitespace, check the exact argument count, then dispatch
through a switch. Managers and displays are held in separate lists and found
with simple loops. Errors log the line number and parsing continues.

Commands and object names are case-sensitive. Duplicate creation/assignment is
WARN because the original object can safely be retained. An empty manager or
one-display comparison also warns because the request is valid but cannot yield
a comparison. Unknown commands, bad argument counts/numbers, unknown objects,
and purchases of unassigned displays are ERROR.

Tuesday has nine error lines: 4 (abc PPI), 5 (missing PPI), 8 (unknown Dave),
9 (unknown Philips), 13 (Asus was never created), 14 (unsupported SELL),
15 (lowercase assist), 18 (BenQ already sold), and 20 (missing comparison model).
Its four warnings are duplicate Carol, duplicate BenQ assignment, no displays
after the sale, and empty assistance. See expected-runs.md for every sample line.

Display size is Math.hypot(width, height) / ppi, in inches. Higher resolution
does not necessarily mean a larger physical screen. compareWithMonitor calls
compareSize and compareSharpness and reports equality, dominance, or a tradeoff.
Managers compare adjacent entries in assignment order.

Verification uses javac -Xlint:all, LabTests, Lab1Demo and ShopDemo. The tests
cover literal template tokens, shared/independent formatters, all log levels,
the original validator, geometry, equality, invalid numeric boundaries, shared
purchases, malformed lines, missing files and CLI arguments. Both supplied files
and the custom edge-case file are checked at TRACE, INFO and ERROR.

Monday has no WARN/ERROR events and no output at ERROR. At INFO, creation and
assignment traces disappear while purchases and comparisons remain. Tuesday's
nine errors remain at ERROR. The custom file tests equality, duplicate models,
extra whitespace, invalid numeric boundaries and valid actions after failures.

## 5. Reflection - complete personally

Which method was hardest to write or understand? Describe a specific difficulty
from your own work with this code, what you tried, and what helped.

[Write your own answer here.]

One possible improvement is a file sink after learning interfaces. Another is
a separate command parser if Main grows. Explain which improvement you would
choose and why it matters to your use of the program.

[Write your own answer here.]

The optional Lab 2 varargs bonus is not implemented. The original Lab 1 %r
feature is preserved. Review and complete this draft before exporting your final
report and presenting the classes.
