/*
 * Learning perspective for AliensTrick
 *
 * 1. Core idea:
 *    The "at most K transactions" DP normally needs a second dimension for the
 *    transaction count and runs in O(K * N). Aliens' Trick (WQS binary search /
 *    Lagrangian relaxation) removes that dimension by charging a penalty 'lambda'
 *    for every opened transaction and then solving the UNCONSTRAINED problem.
 *    solveWithPenalty keeps just two rolling values:
 *      free       = best profit NOT holding stock, with countFree  transactions used,
 *      hold       = best profit holding stock,    with countHold  transactions used.
 *    Each day it may sell (hold + p > free) or buy (free - p - penalty > hold).
 *    Larger lambda discourages transactions, smaller lambda encourages them, so the
 *    returned transaction count txCount is monotone in lambda; binary search finds
 *    the lambda where txCount just crosses K, then the true answer is restored with
 *    bestProfit = profitWithPenalty + lambda * K.
 *
 * 2. Why it matters:
 *    A K-dimensional state is O(K * N) and blows up when K ~ 10^6. If the profit is
 *    concave as a function of the number of transactions, the trick is a sequence of
 *    O(N) penalty solves plus O(log(priceRange)) binary-search rounds: O(N log C)
 *    total. It is the standard trick for k-division, k-median and k-transaction
 *    style problems with convex cost.
 *
 * 3. How the code runs:
 *    - main calls maxProfitWithKTransactions(prices, 2). If k >= n/2 the code just
 *      sums every rising step (unbounded profit) and returns.
 *    - Otherwise low = 0, high = 1e9 and a binary search runs. For the middle
 *      lambda, solveWithPenalty scans the prices: it starts holding one bought
 *      share (hold = -prices[0] - penalty, countHold = 1) and free = 0. Each i first
 *      tries to sell at p (free = hold + p copying countHold), then tries to buy
 *      (hold = free - p - penalty copying countFree + 1). At the end free is the max
 *      profit under that penalty and countFree the transactions used.
 *    - If txCount >= k the answer may be feasible, so bestProfit = profit + lambda*k
 *      and low = lambda+1 to raise the penalty (fewer trades); else high = lambda-1
 *      to allow more trades. After the loop bestProfit holds the true max profit
 *      with at most k transactions.
 *
 * 4. Time & space complexity:
 *    - Time: O(N log(priceRange)) --- one O(N) scan per binary-search step.
 *    - Space: O(1) --- only the rolling free/hold and countFree/countHold scalars.
 */

import java.util.Arrays;

/**
 * Aliens' Trick (WQS Binary Search / Lagrange Multiplier on Convex DP).
 *
 * <h2>Core Concept & Invariant</h2>
 * Aliens' Trick removes an exact cardinality constraint ("choose exactly $K$ items")
 * by introducing a cost/penalty $\lambda$ for each chosen item (Lagrangian relaxation).
 *
 * <h3>Mechanism:</h3>
 * <ol>
 *   <li>Let $f(k)$ be the optimal answer when choosing exactly $k$ items. If $f(k)$ is concave/convex with respect to $k$:</li>
 *   <li>Define $g(\lambda) = \max_k \{ f(k) - \lambda \cdot k \}$.</li>
 *   <li>For a fixed penalty $\lambda$, the unrestricted problem is solved in standard DP time (e.g. O(N)),
 *       also tracking the number of operations taken ($k_{\lambda}$).</li>
 *   <li>Binary search on penalty $\lambda \in [\text{minCost}, \text{maxCost}]$ until $k_{\lambda} = K$.</li>
 *   <li>The optimal answer is $g(\lambda) + \lambda \cdot K$.</li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li>Reduces $O(K \times N)$ state DP to &Theta;(N \log(\text{Range})) time!</li>
 * </ul>
 */
public class AliensTrick {

    /**
     * Problem: Best Time to Buy and Sell Stock with at most K transactions (LeetCode 188 / Aliens' Trick).
     * Solved in O(N log(maxPrice)) time.
     */
    public static long maxProfitWithKTransactions(int[] prices, int k) {
        int n = prices.length;
        if (n <= 1 || k == 0) return 0;
        if (k >= n / 2) {
            // Unrestricted transactions
            long quickProfit = 0;
            for (int i = 1; i < n; i++) {
                if (prices[i] > prices[i - 1]) quickProfit += prices[i] - prices[i - 1];
            }
            return quickProfit;
        }

        long low = 0, high = 1_000_000_000L;
        long bestProfit = 0;

        while (low <= high) {
            long lambda = low + (high - low) / 2;
            long[] res = solveWithPenalty(prices, lambda);
            long profitWithPenalty = res[0];
            long txCount = res[1];

            if (txCount >= k) {
                bestProfit = profitWithPenalty + lambda * k;
                low = lambda + 1; // Increase penalty to reduce transaction count
            } else {
                high = lambda - 1; // Decrease penalty to allow more transactions
            }
        }

        return bestProfit;
    }

    private static long[] solveWithPenalty(int[] prices, long penalty) {
        int n = prices.length;
        // dp[i][0]: Max profit not holding stock
        // dp[i][1]: Max profit holding stock
        long free = 0, countFree = 0;
        long hold = -prices[0] - penalty, countHold = 1;

        for (int i = 1; i < n; i++) {
            long p = prices[i];

            // Option 1: Sell stock (complete transaction)
            if (hold + p > free) {
                free = hold + p;
                countFree = countHold;
            }

            // Option 2: Buy stock (start transaction with penalty)
            if (free - p - penalty > hold) {
                hold = free - p - penalty;
                countHold = countFree + 1;
            }
        }

        return new long[]{free, countFree};
    }

    public static void main(String[] args) {
        System.out.println("=== Aliens' Trick (WQS Binary Search) Demonstration ===");

        int[] prices = {3, 2, 6, 5, 0, 3};
        int k = 2;

        long profit = maxProfitWithKTransactions(prices, k);
        System.out.println("Prices: " + Arrays.toString(prices) + ", k = " + k);
        System.out.println("Max Profit with at most k transactions: " + profit + " (Expected: 7 [Buy 2 Sell 6 (4) + Buy 0 Sell 3 (3)])");
    }
}
