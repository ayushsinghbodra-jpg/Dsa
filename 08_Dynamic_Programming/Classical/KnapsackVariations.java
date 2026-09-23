/*
 * Learning perspective for KnapsackVariations
 *
 * 1. Core idea:
 *    The knapsack family stores one number per reachable capacity in a 1-D array
 *    dp[] where dp[cap] = maximum total value obtainable using capacity 'cap'.
 *    Every item (weight w, value v) offers the same decision:
 *      dp[cap] = max(dp[cap], dp[cap - w] + v)
 *    The only difference between the three variations is how we iterate 'cap':
 *      - 0/1 Knapsack iterates cap from maxCapacity down to w (descending)
 *        so a single item can never be reused.
 *      - Unbounded Knapsack iterates cap from w up to maxCapacity (ascending)
 *        so an item may be picked again and again.
 *      - Bounded Knapsack first breaks each item's count into powers of two
 *        (1, 2, 4, ... remainder) and feeds each bundle to the 0/1 loop.
 *
 * 2. Why it matters:
 *    Checking every choose/don't-choose combination is O(2^n). The DP turns it
 *    into O(n * maxCapacity) by noticing that the future only depends on how much
 *    remaining capacity we have, not on which items were chosen. 0/1 and unbounded
 *    appear in interview and resource-allocation problems; binary splitting shrinks
 *    a bounded problem with counts up to 10^5 back into a cheap 0/1 problem.
 *
 * 3. How the code runs:
 *    - knapsack01: dp starts as all zeros. For a fixed item (w, v), updating dp[cap]
 *      right-to-left guarantees dp[cap - w] was NOT yet modified by this same item,
 *      so each item is taken at most once. dp[maxCapacity] is the answer.
 *    - knapsackUnbounded: the same transition runs left-to-right, so dp[cap - w]
 *      may already include this item --- exactly what unlimited supply allows.
 *    - knapsackBounded: for each item the outer 'num' loop carves off take = min(k, num)
 *      copies (1, 2, 4, ...). Each bundle becomes one 0/1 pseudo-item of weight
 *      take * w and value take * v, so a count of e.g. 5 becomes bundles of 1, 2, 2
 *      without any O(count) inner loop. The descending 0/1 pass prevents reusing
 *      a bundle. dp[maxCapacity] is read as the final answer.
 *
 * 4. Time & space complexity:
 *    - Time: O(n * W) for 0/1 and unbounded; O(W * sum(log count_i)) for bounded.
 *    - Space: O(W) --- a single dp[] array instead of the O(n * W) table.
 */

import java.util.Arrays;

/**
 * Knapsack Problem Variations: 0/1, Unbounded, and Bounded.
 *
 * <h2>1. 0/1 Knapsack</h2>
 * <ul>
 *   <li>Each item can be chosen at most once.</li>
 *   <li><b>State:</b> {@code dp[w] = max(dp[w], dp[w - weight[i]] + value[i])} running {@code w} in <b>descending order</b> (to prevent reusing items).</li>
 *   <li><b>Complexity:</b> &Theta;(n &times; W) time, &Theta;(W) space.</li>
 * </ul>
 *
 * <h2>2. Unbounded Knapsack</h2>
 * <ul>
 *   <li>Each item can be chosen infinitely many times.</li>
 *   <li><b>State:</b> {@code dp[w] = max(dp[w], dp[w - weight[i]] + value[i])} running {@code w} in <b>ascending order</b>.</li>
 *   <li><b>Complexity:</b> &Theta;(n &times; W) time, &Theta;(W) space.</li>
 * </ul>
 *
 * <h2>3. Bounded Knapsack (Binary Splitting Optimization)</h2>
 * <ul>
 *   <li>Item {@code i} has count {@code c_i}.</li>
 *   <li>Instead of iterating 1 to {@code c_i}, decompose count into powers of 2: {@code 1, 2, 4, ..., remainder}.</li>
 *   <li>Transforms problem into 0/1 Knapsack with &Theta;(&sum; log c_i) pseudo-items!</li>
 *   <li><b>Complexity:</b> &Theta;(W &times; &sum; log c_i) time.</li>
 * </ul>
 */
public class KnapsackVariations {

    /** 1. 0/1 Knapsack with 1D space optimization. */
    public static long knapsack01(int[] weights, long[] values, int maxCapacity) {
        long[] dp = new long[maxCapacity + 1];
        for (int i = 0; i < weights.length; i++) {
            int w = weights[i];
            long v = values[i];
            for (int cap = maxCapacity; cap >= w; cap--) {
                dp[cap] = Math.max(dp[cap], dp[cap - w] + v);
            }
        }
        return dp[maxCapacity];
    }

    /** 2. Unbounded Knapsack (infinite supply of each item). */
    public static long knapsackUnbounded(int[] weights, long[] values, int maxCapacity) {
        long[] dp = new long[maxCapacity + 1];
        for (int i = 0; i < weights.length; i++) {
            int w = weights[i];
            long v = values[i];
            for (int cap = w; cap <= maxCapacity; cap++) {
                dp[cap] = Math.max(dp[cap], dp[cap - w] + v);
            }
        }
        return dp[maxCapacity];
    }

    /** 3. Bounded Knapsack with Binary Splitting. */
    public static long knapsackBounded(int[] weights, long[] values, int[] counts, int maxCapacity) {
        long[] dp = new long[maxCapacity + 1];

        for (int i = 0; i < weights.length; i++) {
            int num = counts[i];
            int w = weights[i];
            long v = values[i];

            // Binary splitting: 1, 2, 4, 8...
            for (int k = 1; num > 0; k <<= 1) {
                int take = Math.min(k, num);
                int itemWeight = take * w;
                long itemValue = take * v;

                for (int cap = maxCapacity; cap >= itemWeight; cap--) {
                    dp[cap] = Math.max(dp[cap], dp[cap - itemWeight] + itemValue);
                }
                num -= take;
            }
        }
        return dp[maxCapacity];
    }

    public static void main(String[] args) {
        System.out.println("=== Knapsack Problem Variations Demonstration ===");

        int[] weights = {2, 3, 4, 5};
        long[] values = {3, 4, 5, 6};
        int capacity = 8;

        System.out.println("Weights: " + Arrays.toString(weights));
        System.out.println("Values:  " + Arrays.toString(values));
        System.out.println("Capacity: " + capacity);

        long res01 = knapsack01(weights, values, capacity);
        System.out.println("\n1. 0/1 Knapsack Max Value: " + res01 + " (Expected: 10 [items with weight 3 and 5, or 2, 3, 4])");

        long resUnbounded = knapsackUnbounded(weights, values, capacity);
        System.out.println("2. Unbounded Knapsack Max Value: " + resUnbounded + " (Expected: 12 [4 items of weight 2, value 3 each])");

        int[] counts = {2, 1, 2, 1};
        long resBounded = knapsackBounded(weights, values, counts, capacity);
        System.out.println("3. Bounded Knapsack Max Value: " + resBounded + " (Expected: 11)");
    }
}
