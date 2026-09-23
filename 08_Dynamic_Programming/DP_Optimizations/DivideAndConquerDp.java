/*
 * Learning perspective for DivideAndConquerDp
 *
 * 1. Core idea:
 *    This optimises a two-layered DP of the form
 *      dp[k][j] = min over p < j of { dp[k-1][p] + cost(p+1, j) }
 *    where the extra cost is computed on the fly from a prefix sum array
 *    (here cost of segment [p+1..j] is (prefix[j] - prefix[p])^2).
 *    The critical assumption: the optimal split opt[k][j] is monotone in j
 *    (opt[k][j] <= opt[k][j+1]), which holds when cost satisfies the quadrangle
 *    inequality. computeRowDC then avoids testing every p for every j: for a whole
 *    range of columns j in [l, r] it only needs splits p in [optL, optR], and it
 *    cuts that search range in half recursively.
 *
 * 2. Why it matters:
 *    Testing all O(n) splits for all O(n) columns per layer is O(K * n^2). Because
 *    the optimal split is monotone, the whole layer shares one shrinking search
 *    space, dropping each layer to O(n log n) and the DP to O(K * n log n). This is
 *    the workhorse for partitioning problems: segment-sum minimisation, k-median of
 *    points on a line, and splitting an array into K blocks minimising the sum of
 *    squared segment sums as demoed here.
 *
 * 3. How the code runs:
 *    - solveMinPartitionCost builds prefix[] and fills the whole dp table with +INF,
 *      then seeds the base layer dp[1][j] = (prefix[j])^2 for every prefix end j.
 *    - Each layer k in 2..K calls computeRowDC(k, 1, n, 1, n, ...). Inside, mid =
 *      (l + r) / 2 is the column solved first; every p in [optL, min(mid-1, optR)]
 *      is tested with cost = dp[k-1][p] + (prefix[mid] - prefix[p])^2 and the winner
 *      becomes bestOpt. dp[k][mid] stores that bestCost.
 *    - The recursion then splits the work: columns left of mid may only use splits
 *      in [optL, bestOpt] and columns right of mid only splits in [bestOpt, optR] --
 *      the monotone-split assumption is what makes this safe and removes the O(n)
 *      factor. When ranges are exhausted (l > r) the row for layer k is complete.
 *
 * 4. Time & space complexity:
 *    - Time: O(K * n log n) instead of O(K * n^2) for the plain version.
 *    - Space: O(K * n) for the dp table plus O(n) for the prefix sums.
 */

import java.util.Arrays;

/**
 * Divide and Conquer (D&C) Dynamic Programming Optimization.
 *
 * <h2>Core Concept & Invariant</h2>
 * Optimizes 2D DP recurrences of the form:
 * <pre>
 *   dp[i][j] = min_{k < j} { dp[i - 1][k] + cost(k + 1, j) }
 * </pre>
 * where the optimal transition point {@code opt[i][j]} is monotonically non-decreasing:
 * <pre>
 *   opt[i][j] &le; opt[i][j + 1]
 * </pre>
 * (Satisfied when the cost function satisfies the <b>Quadrangle Inequality</b>).
 *
 * <h3>Divide and Conquer Optimization:</h3>
 * To compute {@code dp[i][l..r]}, pick {@code mid = (l + r) / 2}. Find its optimal transition {@code opt[i][mid]}
 * by testing $k \in [\text{optL}, \text{optR}]$. Then divide:
 * <ul>
 *   <li>Recurse for left half: $j \in [l, mid - 1]$ with search space $[\text{optL}, \text{opt}[i][mid]]$.</li>
 *   <li>Recurse for right half: $j \in [mid + 1, r]$ with search space $[\text{opt}[i][mid], \text{optR}]$.</li>
 * </ul>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Standard DP:</b> O(K &times; N^2)</li>
 *   <li><b>D&C Optimized DP:</b> &Theta;(K &times; N log N)</li>
 * </ul>
 */
public class DivideAndConquerDp {

    /** Example problem: Partition array of length N into K contiguous segments to minimize sum of squared sums. */
    public static long solveMinPartitionCost(long[] arr, int K) {
        int n = arr.length;
        long[] prefix = new long[n + 1];
        for (int i = 0; i < n; i++) prefix[i + 1] = prefix[i] + arr[i];

        long[][] dp = new long[K + 1][n + 1];
        for (int k = 0; k <= K; k++) Arrays.fill(dp[k], Long.MAX_VALUE / 2);

        // Base case: 1 partition
        for (int j = 1; j <= n; j++) {
            long sum = prefix[j];
            dp[1][j] = sum * sum;
        }

        // DP transitions for k = 2..K
        for (int k = 2; k <= K; k++) {
            computeRowDC(k, 1, n, 1, n, prefix, dp);
        }

        return dp[K][n];
    }

    private static void computeRowDC(int k, int l, int r, int optL, int optR, long[] prefix, long[][] dp) {
        if (l > r) return;

        int mid = l + (r - l) / 2;
        long bestCost = Long.MAX_VALUE / 2;
        int bestOpt = -1;

        int searchEnd = Math.min(mid - 1, optR);
        for (int p = optL; p <= searchEnd; p++) {
            long segSum = prefix[mid] - prefix[p];
            long cost = dp[k - 1][p] + segSum * segSum;
            if (cost < bestCost) {
                bestCost = cost;
                bestOpt = p;
            }
        }

        dp[k][mid] = bestCost;

        if (bestOpt == -1) bestOpt = optL;

        // Recurse left and right
        computeRowDC(k, l, mid - 1, optL, bestOpt, prefix, dp);
        computeRowDC(k, mid + 1, r, bestOpt, optR, prefix, dp);
    }

    public static void main(String[] args) {
        System.out.println("=== Divide and Conquer DP Optimization Demonstration ===");

        long[] arr = {1, 2, 3, 4, 5, 6};
        int K = 3;

        long minCost = solveMinPartitionCost(arr, K);
        System.out.println("Array: " + Arrays.toString(arr));
        System.out.printf("Min cost to partition into %d segments (sum of squares): %d%n", K, minCost);
    }
}
