# ScoreLens

A Java console project for analyzing a cricket innings ball by ball and exploring data structures and algorithms.

## Run with JDK 11 or newer

```sh
javac projectCricket.java CricketTest.java
java -ea CricketTest
java projectCricket
```

Try these commands one line at a time.

```text
demo
analyze
find 30
practice
new
1 4 6 0 2 W
card
undo
quit
```

The fictional demo scores 63/2 in 6.3 overs. Each WD or NB adds one extra without consuming a legal ball. W dismisses the striker on a dot ball. The simplified model stops at 120 legal balls or ten wickets. New and demo replace the current innings. Nothing persists after exit.

## DSA examples

- Compare nested loops with Kadane's algorithm for the maximum surplus above one run per legal ball. The sample takes 861 versus 41 sum additions.
- Compare recursive summation with a running total. Practice subsets, permutations and memoization.
- Use prefix sums for range totals, a queue for recent runs, two pointers for pair search and a sliding window to find the shortest stretch worth ten runs.

The test suite includes 200 randomized checks. Enable assertions with the -ea flag shown above.
