/*
 * Learning perspective for SlopeTrick
 *
 * 1. Core idea:
 *    The goal is min sum |a[i] - b[i]| where the output b[] must be sorted.
 *    makeNonDecreasingMinCost allows ties; makeStrictlyIncreasingMinCost reduces the
 *    strict case to the non-decreasing one by subtracting the index, since
 *    b[i] < b[i+1]  <=>  b[i] - i <= b[i+1] - (i+1). The code keeps one max-heap
 *    rightHeap (a PriorityQueue reversed with Collections.reverseOrder) and the
 *    running minimum cost 'minCost'. Each element x is offered to the heap, and if
 *    the current peak is larger than x the peak is forced down: cost grows by
 *    peak - x and the heap swaps the peak for x. The heap always holds the best
 *    "free" values that the optimal output b[] should hug.
 *
 * 2. Why it matters:
 *    A naive O(n^2) DP for "cheapest non-decreasing sequence" becomes O(n log n)
 *    with one heap, because the k-th largest value of the processed prefix is
 *    exactly what the optimal b[i] wants to match. This is the same trick used in
 *    "Buy Low Sell High" (max profit from buying/selling) and CF713C (make an array
 *    non-decreasing with minimum summed |changes|).
 *
 * 3. How the code runs:
 *    - makeNonDecreasingMinCost on {5,4,3,2,1}: offer 5 -> heap {5}, peak == x, ok.
 *      4 -> offer, peak 5 > 4 so cost += 1 (now 1), pop 5, offer 4 again -> {4,4}.
 *      3 -> peak 4 > 3, cost += 1 (now 2), swap -> {4,3}. Processing 2 and 1 adds
 *      2 and 1, total cost 6, matching the printed "Expected: 6".
 *    - makeStrictlyIncreasingMinCost builds shifted[i] = arr[i] - i so strict
 *      inequalities become non-strict and defers to the non-decreasing routine; the
 *      demo prints that result for {1,5,10,2,8,12}. This implementation uses a
 *      single max-heap rather than the classical two heaps because this problem
 *      class only needs the left (<= 0 slope) breakpoints of the convex function.
 *
 * 4. Time & space complexity:
 *    - Time: O(n log n) --- per element one offer plus at most one poll/offer pair,
 *      each O(log n).
 *    - Space: O(n) for the part of the heap that retains at most n elements.
 */

import java.util.*;

/**
 * Slope Trick: Convex Piecewise Linear Function Optimization.
 *
 * <h2>Core Concept & Invariant</h2>
 * Slope Trick represents a convex function $f(x)$ by tracking its <b>slope change points</b> (critical inflection points)
 * using two Priority Queues:
 * <ul>
 *   <li>{@code leftHeap} (Max-Heap): Stores inflection points on the left where slopes &le; 0.</li>
 *   <li>{@code rightHeap} (Min-Heap): Stores inflection points on the right where slopes &ge; 0.</li>
 *   <li>{@code minF}: The minimum value of $f(x)$ at its flat base.</li>
 * </ul>
 *
 * <h2>Key Problem (CF713C / Buy Low Sell High):</h2>
 * Find the minimum cost to make an array strictly increasing ($\sum |a_i - b_i|$ with $b_1 \le b_2 \le \dots \le b_n$).
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time Complexity:</b> &Theta;(N log N) using standard priority queues.</li>
 *   <li><b>Space Complexity:</b> &Theta;(N).</li>
 * </ul>
 */
public class SlopeTrick {

    /** Solves minimum operations to make array non-decreasing (min sum |a[i] - b[i]|) in O(N log N). */
    public static long makeNonDecreasingMinCost(int[] arr) {
        int n = arr.length;
        PriorityQueue<Integer> rightHeap = new PriorityQueue<>(Collections.reverseOrder());
        long minCost = 0;

        for (int x : arr) {
            rightHeap.offer(x);
            if (rightHeap.peek() > x) {
                minCost += rightHeap.peek() - x;
                rightHeap.poll();
                rightHeap.offer(x);
            }
        }

        return minCost;
    }

    /** Solves minimum operations to make array strictly increasing (a[i] < a[i+1]). */
    public static long makeStrictlyIncreasingMinCost(int[] arr) {
        int n = arr.length;
        int[] shifted = new int[n];
        for (int i = 0; i < n; i++) {
            shifted[i] = arr[i] - i; // a[i] < a[j] <=> a[i] - i <= a[j] - j
        }
        return makeNonDecreasingMinCost(shifted);
    }

    public static void main(String[] args) {
        System.out.println("=== Slope Trick Dynamic Programming Demonstration ===");

        int[] arr1 = {5, 4, 3, 2, 1};
        System.out.println("Array: " + Arrays.toString(arr1));
        long costNonDec = makeNonDecreasingMinCost(arr1);
        System.out.println("1. Min operations to make non-decreasing (b1 <= b2 <= ...): " + costNonDec + " (Expected: 6)");

        int[] arr2 = {1, 5, 10, 2, 8, 12};
        System.out.println("\nArray 2: " + Arrays.toString(arr2));
        long costStrict = makeStrictlyIncreasingMinCost(arr2);
        System.out.println("2. Min operations to make strictly increasing (b1 < b2 < ...): " + costStrict);
    }
}
