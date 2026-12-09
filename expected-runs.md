# Expected runs (written before executing the command files)

Physical diagonals: Dell approximately 27.0 inches, LG 27.0, Samsung 31.6,
Apple 26.9. Apple has the highest PPI. Pixel resolution alone is not physical size.

## shop-monday.txt

| Line | Expected action |
| --- | --- |
| 1 | Ignore the comment. |
| 2 | Create Bob, TRACE. |
| 3 | Create Alice, TRACE. |
| 4 | Ignore blank line. |
| 5 | Create Dell, TRACE. |
| 6 | Create LG, TRACE. |
| 7 | Create Samsung, TRACE. |
| 8 | Create Apple, TRACE. |
| 9 | Ignore blank line. |
| 10 | Assign Dell to Bob, TRACE. |
| 11 | Assign LG to Bob, TRACE. |
| 12 | Assign Samsung to Bob, TRACE. |
| 13 | Assign Apple to Alice, TRACE. |
| 14 | Assign the same Dell object to Alice, TRACE. |
| 15 | Ignore blank line. |
| 16 | Dell is slightly larger, Apple is sharper; tradeoff, INFO. |
| 17 | Bob shows Dell/LG/Samsung, compares Dell-LG and LG-Samsung, INFO. |
| 18 | Bob sells LG; returns the same reference, INFO. |
| 19 | Bob shows Dell/Samsung and compares them, INFO. |
| 20 | Ignore blank line. |
| 21 | Ignore comment. |
| 22 | Bob sells Dell; Alice keeps her reference, INFO. |
| 23 | Alice still shows Apple and Dell and compares them, INFO. |

At TRACE all events appear. At INFO creation/assignment traces disappear.
At ERROR Monday produces no output, because no operation fails.

## shop-tuesday.txt

| Line | Expected action |
| --- | --- |
| 1 | Ignore comment. |
| 2 | Create Carol, TRACE. |
| 3 | Create BenQ, TRACE. |
| 4 | ERROR: abc is not numeric; do not create AOC. |
| 5 | ERROR: DISPLAY is missing PPI; do not create Asus. |
| 6 | WARN: Carol exists; retain the original manager. |
| 7 | Ignore blank line. |
| 8 | ERROR: Dave does not exist. |
| 9 | ERROR: Philips does not exist. |
| 10 | Assign BenQ to Carol, TRACE. |
| 11 | WARN: duplicate assignment; keep one reference. |
| 12 | Ignore blank line. |
| 13 | ERROR: Asus was not created. |
| 14 | ERROR: SELL is not supported. |
| 15 | ERROR: lowercase assist is unknown (commands are case-sensitive). |
| 16 | Ignore blank line. |
| 17 | Sell BenQ, INFO; WARN that Carol now has no displays. |
| 18 | ERROR: BenQ is no longer assigned to Carol. |
| 19 | WARN: Carol has no displays to compare. |
| 20 | ERROR: COMPARE needs two models. |

Expected: 9 ERROR messages and 4 WARN messages. At ERROR only the nine
errors remain, still including the original line numbers. Lowercase `carol`
would also be an unknown manager if used with a valid uppercase command.

## shop-edge-cases.txt

Equal size/sharpness produces an equality verdict; duplicate models warn without
overwriting; multiple spaces and indented comments work. Zero, negative, NaN,
infinity, overflowing integer input, wrong argument counts and missing objects
produce errors without stopping. Huge valid dimensions compare without integer
overflow. A single-display manager shows its model and warns that a comparison
requires two; the last sale and empty assistance warn. Recovery is created and
assigned its display after the invalid lines.

## Verified results

All nine CLI runs completed with no stack traces. Compilation with `-Xlint:all`
reported no warnings. LabTests passed 166 checks; both standalone demos completed.

| File | Level | TRACE | INFO | WARN | ERROR |
| --- | --- | ---: | ---: | ---: | ---: |
| Monday | TRACE | 11 | 32 | 0 | 0 |
| Monday | INFO | 0 | 32 | 0 | 0 |
| Monday | ERROR | 0 | 0 | 0 | 0 |
| Tuesday | TRACE | 3 | 1 | 4 | 9 |
| Tuesday | INFO | 0 | 1 | 4 | 9 |
| Tuesday | ERROR | 0 | 0 | 0 | 9 |
| Edge cases | TRACE | 9 | 17 | 5 | 11 |
| Edge cases | INFO | 0 | 17 | 5 | 11 |
| Edge cases | ERROR | 0 | 0 | 0 | 11 |

The expected shared-reference behavior was observed: the final Monday assistance
contains `Alice shows Dell-U2723QE`. Tuesday's actual error lines match all nine
listed expectations. Missing files and invalid CLI levels produced one clear ERROR
message each and returned without a stack trace.
