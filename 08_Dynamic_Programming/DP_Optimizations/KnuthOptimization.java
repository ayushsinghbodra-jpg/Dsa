/*
 * Learning perspective for KnuthOptimization
 *
 * 1. Core idea:
 *    This is an interval DP: dp[i][j] holds the cost of the optimal subtree built
 *    from keys i..j (here an Optimal Binary Search Tree from the frequencies
 *    freq[]). The transition picks a root k inside the interval, combines both
 *    children and charges the cost of raising every key one level deeper:
 *      dp[i][j] = min over k in [i..j] of (dp[i][k-1] + dp[k+1][j])
 *                 + (prefix[j] - prefix[i-1])
 *    A plain implementation re-tests every k in [i..j] for every interval -> O(n^3).
 *    Knuth's optimisation uses the opt table: because opt[i][j-1] <= opt[i][j] <=
 *    opt[i+1][j], each interval only has to try k in [opt[i][j-1], opt[i+1][j]].
 *
 * 2. Why it matters:
 *    Interval-merge problems (OBST, merge-stones, cutting sticks, palindrome costs)
 *    are O(n^3) naive and n = 1000 already means 10^9 operations. Whenever the
 *    optimal split point is monotone across both ends of the interval, Knuth's
 *    bound on the search space collapses the total work to O(n^2), the classic
 *    expected answer for these problems in interviews.
 *
 * 3. How the code runs:
 *    - prefix[] makes the range cost an O(1) lookup: cost(interval i..j) =
 *      prefix[j] - prefix[i-1].
 *    - Base cases: single-key intervals dp[i][i] = freq[i-1] and opt[i][i] = i.
 *    - Intervals are processed by increasing length len = 2..n and inside that for
 *      every start i with j = i + len - 1. The k loop only walks from kStart =
 *      opt[i][j-1] to kEnd = min(j, opt[i+1][j]); the child searches are reused via
 *      (k > i ? dp[i][k-1] : 0) and (k < j ? dp[k+1][j] : 0). Whenever a k improves
 *      the cost, both dp[i][j] and opt[i][j] are updated.
 *    - The length-order guarantees every interval's sub-intervals were computed in
 *      an earlier, shorter pass. dp[1][n] is read as the final optimal search cost.
 *
 * 4. Time & space complexity:
 *    - Time: O(n^2) total, because summing (opt[i+1][j] - opt[i][j-1]) over each
 *      interval telescopes to O(n) per length; naive interval DP is O(n^3).
 *    - Space: O(n^2) for the dp[][] and opt[][] tables.
 */

import java.util.Arrays;

/**
 * Knuth's Dynamic Programming Optimization.
 *
 * <h2>Core Concept & Invariant</h2>
 * Optimizes Interval DP of the form:
 * <pre>
 *   dp[i][j] = min_{i &le; k < j} { dp[i][k] + dp[k + 1][j] } + cost(i, j)
 * </pre>
 *
 * <h3>Knuth's Condition:</h3>
 * If the optimal transition indices satisfy monotonicity on intervals:
 * <pre>
 *   opt[i][j - 1] &le; opt[i][j] &le; opt[i + 1][j]
 * </pre>
 * Then the search space for $k$ is restricted to $[\text{opt}[i][j-1], \text{opt}[i+1][j]]$.
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Standard Interval DP:</b> O(N^3)</li>
 *   <li><b>Knuth's Optimization:</b> &Theta;(N^2) (Telescoping sum &sum; (opt[i+1][j] - opt[i][j-1]) = O(N)).</li>
 * </ul>
 */
public class KnuthOptimization {

    /** Optimal Binary Search Tree (OBST) or Cutting Sticks problem in O(N^2). */
    public static long optimalBST(long[] freq) {
        int n = freq.length;
        long[] prefix = new long[n + 1];
        for (int i = 0; i < n; i++) prefix[i + 1] = prefix[i] + freq[i];

        long[][] dp = new long[n + 2][n + 2];
        int[][] opt = new int[n + 2][n + 2];

        // Base cases: length 1 intervals
        for (int i = 1; i <= n; i++) {
            dp[i][i] = freq[i - 1];
            opt[i][i] = i;
        }

        // DP over interval lengths 2 to n
        for (int len = 2; len <= n; len++) {
            for (int i = 1; i <= n - len + 1; i++) {
                int j = i + len - 1;
                dp[i][j] = Long.MAX_VALUE / 2;
                long rangeWeight = prefix[j] - prefix[i - 1];

                int kStart = opt[i][j - 1];
                int kEnd = Math.min(j, opt[i + 1][j]);

                for (int k = kStart; k <= kEnd; k++) {
                    long cost = (k > i ? dp[i][k - 1] : 0)
                              + (k < j ? dp[k + 1][j] : 0)
                              + rangeWeight;

                    if (cost < dp[i][j]) {
                        dp[i][j] = cost;
                        opt[i][j] = k;
                    }
                }
            }
        }

        return dp[1][n];
    }

    public static void main(String[] args) {
        System.out.println("=== Knuth's DP Optimization Demonstration ===");

        long[] freq = {34, 8, 50};
        long cost = optimalBST(freq);
        System.out.println("Frequencies: " + Arrays.toString(freq));
        System.out.println("Optimal BST search cost (computed in O(N^2)): " + cost + " (Expected: 142)");
    }
}
