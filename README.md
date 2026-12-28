# ScoreLens | Ball-by-Ball Cricket Analyzer

ScoreLens is a Java console application for scoring a cricket innings one delivery at a time. It tracks batter strike rates, partnerships and the team run rate. You can also look up a milestone or find the shortest stretch of play worth at least 10 runs.

## Quick start

Install JDK 11 or newer. Open a terminal in the folder containing [projectCricket.java](projectCricket.java) and run the following commands. No external libraries or test files are required.

```sh
javac projectCricket.java
java projectCricket
```

Enter these commands one line at a time to explore the sample innings.

```text
demo
find 30
analyze
```

The fictional sample ends at **63/2 in 6.3 overs**. That means six complete overs and three more legal balls. One wide and one no-ball bring the total to 41 recorded events. The team reaches 30 runs on event 22.

## Score your own innings

```text
new
1 4 6 0 2 W
card
```

This over produces **13 runs and one wicket**. Enter one delivery at a time or separate multiple deliveries with spaces.

| Input | Meaning |
| --- | --- |
| `0` | Dot ball |
| `1` to `6` | Runs credited to the batter |
| `W` | Striker dismissed on a scoreless legal delivery |
| `WD` | Wide, one extra run |
| `NB` | No-ball, one extra run |

## Commands

| Command | What it does |
| --- | --- |
| `card` | Shows the scorecard, partnerships, recent runs and best scoring surplus. |
| `analyze` | Compares algorithms and reports event counts, scoring patterns and the shortest stretch worth at least 10 runs. |
| `find 30` | Finds the first event where the score reached or passed 30. Replace 30 with any positive target. |
| `undo` | Removes the most recent delivery and rebuilds the scorecard. |
| `practice` | Demonstrates recursion with batting orders, subsets, Fibonacci numbers and a palindrome check. |
| `demo` | Replaces the current innings with the sample. |
| `new` | Clears the current innings and starts again. |
| `quit` | Exits the program. |

## Data structures and algorithms

### Module I · Complexity and algorithmic thinking

ScoreLens measures a scoring burst against a benchmark of one run per legal ball. A four contributes +3, a dot ball contributes −1 and a wide contributes +1. The best surplus is the largest total across consecutive events, with zero as the minimum.

The sample demonstrates how two approaches find the same answer with different amounts of work.

| Approach | Time | Sum additions for 41 events | Best surplus |
| --- | --- | ---: | ---: |
| Check every interval with nested loops | O(n²) | 861 | +25 runs |
| Kadane’s algorithm | O(n) | 41 | +25 runs |

The counts measure additions, not elapsed time. The program skips the quadratic comparison above 2,000 events.

### Module II · Recursion

The recursive sum splits the delivery list into halves, totals each half and combines the results. The sample returns 63 runs, matching the running total. The `practice` command also generates all six batting orders for three players and compares plain and memoized Fibonacci calculations.

### Module III · Arrays, strings and core patterns

| Cricket question | Technique |
| --- | --- |
| How many runs came from the latest six legal balls? | Queue and fixed sliding window |
| What is the shortest stretch worth at least 10 runs? | Variable sliding window |
| When did the team reach a target? | Binary search on cumulative scores |
| How many runs came from a range of events? | Prefix sums |
| Can two separate deliveries total 10 runs? | Two pointers on a sorted copy |
| How often did each outcome occur? | Hash map |
| Did a four immediately precede a six? | String matching |

## Scoring limits

ScoreLens models one innings of up to 20 overs or 10 wickets. Wides and no-balls add one run each and do not count as legal balls or balls faced. The program omits run-outs, byes, leg byes, free hits and runs off the bat on no-balls. Scores stay in memory and disappear when the program closes.
