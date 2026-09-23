/*
 * Learning perspective for IntervalDp
 *
 * 1. Core idea:
 *    Interval DP solves problems where the answer for a sub-array [i..j] depends only on answers
 *    of smaller sub-arrays fully inside it. State: dp[i][j] = optimal value for the interval [i..j].
 *    Subproblems are filled in increasing interval length (len = 2, 3, ..., n) so that when we
 *    combine dp[i][k] and dp[k+1][j] for some split point k, both sub-intervals are already solved.
 *      Matrix Chain:     dp[i][j] = min over k of { dp[i][k] + dp[k+1][j] + dims[i-1]*dims[k]*dims[j] }
 *      Burst Balloons:   dp[i][j] = max over k of { lets balloon k burst LAST, coins + dp[i][k-1] + dp[k+1][j] }
 *
 * 2. Why it matters:
 *    - MCM: choosing the right parenthesization naively is Catalan explosive; interval DP makes it O(n^3).
 *    - Burst Balloons: greedy fails; fixing the LAST balloon to burst turns the problem into clean
 *      sub-intervals [left..k-1] and [k+1..right] which never interact, giving O(n^3).
 *
 * 3. How the code runs (walkthrough):
 *    - matrixChainMultiplication(int[] dims): for each length len, for each left i, compute j = i+len-1,
 *      then try every split k in [i..j-1] and keep the minimum total scalar multiplications in dp[i][j].
 *    - maxCoinsBurstBalloons(int[] nums): pad the array with boundary 1s at index 0 and n+1 so the
 *      formula always has valid (left-1) and (right+1) neighbours. For every interval [left..right]
 *      and every candidate k as the last burst, add padded[left-1]*padded[k]*padded[right+1] and the two
 *      already-solved child intervals, taking the max.
 *
 * 4. Time & Space Complexity:
 *    - Time: O(n^3) (three nested loops over len, left/right, and split k).
 *    - Space: O(n^2) for the dp table.
 */

import java.util.Arrays;

/**
 * Interval Dynamic Programming (Matrix Chain Multiplication & Burst Balloons).
 *
 * <h2>Core Concept & Invariant</h2>
 * In Interval DP, states represent sub-segments {@code [i, j]} of an array.
 * Subproblems are solved in increasing order of interval length {@code len = 2, 3, ..., N}.
 *
 * <pre>
 *   dp[i][j] = min_{i <= k < j} { dp[i][k] + dp[k + 1][j] + cost(i, k, j) }
 * </pre>
 *
 * <h2>Applications Included:</h2>
 * <ol>
 *   <li><b>Matrix Chain Multiplication (MCM):</b> Finds the optimal parenthesization of matrices to minimize scalar multiplications.</li>
 *   <li><b>Burst Balloons:</b> Solves maximum coins obtained by bursting balloons in optimal order in O(N^3).</li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time:</b> &Theta;(n^3)</li>
 *   <li><b>Space:</b> &Theta;(n^2)</li>
 * </ul>
 */
public class IntervalDp {

    /** 1. Matrix Chain Multiplication: Dimensions array where matrix i has size dims[i-1] x dims[i]. */
    public static long matrixChainMultiplication(int[] dims) {
        int n = dims.length - 1; // Number of matrices
        long[][] dp = new long[n + 1][n + 1];

        for (int len = 2; len <= n; len++) {
            for (int i = 1; i <= n - len + 1; i++) {
                int j = i + len - 1;
                dp[i][j] = Long.MAX_VALUE;

                for (int k = i; k < j; k++) {
                    long cost = dp[i][k] + dp[k + 1][j] + (long) dims[i - 1] * dims[k] * dims[j];
                    dp[i][j] = Math.min(dp[i][j], cost);
                }
            }
        }

        return dp[1][n];
    }

    /** 2. Burst Balloons: Find maximum coins obtained by bursting all balloons. */
    public static int maxCoinsBurstBalloons(int[] nums) {
        int n = nums.length;
        int[] padded = new int[n + 2];
        padded[0] = 1;
        padded[n + 1] = 1;
        System.arraycopy(nums, 0, padded, 1, n);

        int[][] dp = new int[n + 2][n + 2];

        for (int len = 1; len <= n; len++) {
            for (int left = 1; left <= n - len + 1; left++) {
                int right = left + len - 1;

                // Assume balloon k is the LAST balloon burst in interval [left, right]
                for (int k = left; k <= right; k++) {
                    int coins = padded[left - 1] * padded[k] * padded[right + 1]
                              + dp[left][k - 1] + dp[k + 1][right];
                    dp[left][right] = Math.max(dp[left][right], coins);
                }
            }
        }

        return dp[1][n];
    }

    public static void main(String[] args) {
        System.out.println("=== Interval DP Demonstration ===");

        // Matrix sizes: A1 (10x30), A2 (30x5), A3 (5x60)
        int[] dims = {10, 30, 5, 60};
        long minScalarMults = matrixChainMultiplication(dims);
        System.out.println("1. Min Scalar Multiplications for MCM: " + minScalarMults + " (Expected: 4500 [(A1*A2)*A3])");

        int[] balloons = {3, 1, 5, 8};
        int maxCoins = maxCoinsBurstBalloons(balloons);
        System.out.println("2. Max Coins for Burst Balloons: " + maxCoins + " (Expected: 167)");
    }
}
