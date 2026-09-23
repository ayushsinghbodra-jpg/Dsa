/*
 * Learning perspective for SparseTableRmq
 *
 * 1. Core idea:
 *    The Sparse Table precomputes an answer for every length-2^k range starting at each
 *    index: stMin/stMax/stGcd[k][i] hold the result for [i, i + 2^k - 1]. Cell k is
 *    built by combining two adjacent halves of length 2^(k-1):
 *    min(st[k-1][i], st[k-1][i + 2^(k-1)]). Because min/max/gcd are idempotent
 *    (min(x,x) = x), a query [L, R] of length len = R - L + 1 only needs k = lg[len]:
 *    the two possibly overlapping intervals [L, L + 2^k - 1] and [R - 2^k + 1, R] cover
 *    the whole range, so queryMin/queryMax/queryGcd read exactly two table cells in O(1).
 *
 * 2. Why it matters:
 *    For a static (never-modified) array, range min/max/gcd drops to O(1) after
 *    O(n log n) preprocessing - the fastest possible offline RMQ. It underpins LCA via
 *    Euler tours and GCD-over-subarray problems, but cannot support updates; a segment
 *    tree is used instead when values change.
 *
 * 3. Step-by-step walkthrough:
 *    - The constructor precomputes the logarithm table lg[i] = lg[i/2] + 1 so lg[len]
 *      is the largest power-of-two length <= len, then fills row k = 0 with the raw
 *      array values (stMin = stMax = stGcd = arr[i]).
 *    - The build loop runs k from 1 to maxK-1 using len = 1 << (k-1): each table combines
 *      the two halves st[k-1][i] and st[k-1][i + len], but only for i where the whole
 *      2^k window fits inside the array (i + (1 << k) <= n).
 *    - queryMin(1, 4) on {4, 2, 5, 1, 6, 3, 7, 9, 8} computes k = lg[4] = 2 and combines
 *      stMin[2][1] (range [1..4]) with stMin[2][1] (the second interval degenerates to
 *      [1..4] here), returning min = 1. The GCD demo runs the same two-cell trick over
 *      {24, 36, 48, 60, 18, 9}, with the Euclidean gcd helper combining the two cells.
 *
 * 4. Time & space complexity:
 *    - Preprocessing: Theta(n log n). Query: O(1) for min/max/gcd (idempotent merge).
 *    - Space: O(n log n) for the three tables plus O(n) for lg[].
 */

import java.util.Arrays;

/**
 * Sparse Table: Static Range Minimum / Maximum / GCD Queries in O(1).
 *
 * <h2>Core Concept & Invariant</h2>
 * The Sparse Table is an offline/static data structure that answers Range Extrema Queries (RMQ)
 * in O(1) time after O(n log n) preprocessing.
 *
 * <p><b>Table Definition:</b> {@code st[k][i]} stores the answer for the interval of length {@code 2^k}
 * starting at index {@code i}, i.e., {@code [i, i + 2^k - 1]}.</p>
 *
 * <pre>
 *   st[k][i] = min(st[k - 1][i], st[k - 1][i + 2^(k - 1)])
 * </pre>
 *
 * <p><b>Idempotent Overlapping Query:</b> For any query [L, R] of length {@code len = R - L + 1},
 * let {@code k = log2[len]}. Then [L, R] is fully covered by the union of two overlapping intervals:
 * {@code [L, L + 2^k - 1]} and {@code [R - 2^k + 1, R]}.
 * Because {@code min(x, x) = x}, overlap does not alter the minimum!</p>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Preprocessing Time:</b> &Theta;(n log n)</li>
 *   <li><b>Query Time:</b> &Theta;(1) for idempotent operations (MIN, MAX, GCD, BITWISE AND/OR); O(log n) for non-idempotent sum.</li>
 *   <li><b>Space Complexity:</b> &Theta;(n log n)</li>
 * </ul>
 */
public class SparseTableRmq {

    private final int n;
    private final int maxK;
    private final int[][] stMin;
    private final int[][] stMax;
    private final int[][] stGcd;
    private final int[] lg;

    public SparseTableRmq(int[] arr) {
        this.n = arr.length;
        this.lg = new int[n + 1];

        // Precompute logarithm table in O(n)
        for (int i = 2; i <= n; i++) {
            lg[i] = lg[i / 2] + 1;
        }
        this.maxK = lg[n] + 1;

        stMin = new int[maxK][n];
        stMax = new int[maxK][n];
        stGcd = new int[maxK][n];

        for (int i = 0; i < n; i++) {
            stMin[0][i] = arr[i];
            stMax[0][i] = arr[i];
            stGcd[0][i] = arr[i];
        }

        for (int k = 1; k < maxK; k++) {
            int len = 1 << (k - 1);
            for (int i = 0; i + (1 << k) <= n; i++) {
                stMin[k][i] = Math.min(stMin[k - 1][i], stMin[k - 1][i + len]);
                stMax[k][i] = Math.max(stMax[k - 1][i], stMax[k - 1][i + len]);
                stGcd[k][i] = gcd(stGcd[k - 1][i], stGcd[k - 1][i + len]);
            }
        }
    }

    /** Queries Range Minimum in [L, R] (inclusive, 0-indexed) in O(1) time. */
    public int queryMin(int L, int R) {
        int k = lg[R - L + 1];
        return Math.min(stMin[k][L], stMin[k][R - (1 << k) + 1]);
    }

    /** Queries Range Maximum in [L, R] (inclusive, 0-indexed) in O(1) time. */
    public int queryMax(int L, int R) {
        int k = lg[R - L + 1];
        return Math.max(stMax[k][L], stMax[k][R - (1 << k) + 1]);
    }

    /** Queries Range Greatest Common Divisor in [L, R] in O(1) table lookups. */
    public int queryGcd(int L, int R) {
        int k = lg[R - L + 1];
        return gcd(stGcd[k][L], stGcd[k][R - (1 << k) + 1]);
    }

    private static int gcd(int a, int b) {
        while (b != 0) {
            int t = a % b;
            a = b;
            b = t;
        }
        return Math.abs(a);
    }

    public static void main(String[] args) {
        System.out.println("=== Sparse Table (RMQ & GCD) Demonstration ===");

        int[] data = {4, 2, 5, 1, 6, 3, 7, 9, 8};
        System.out.println("Array: " + Arrays.toString(data));
        SparseTableRmq st = new SparseTableRmq(data);

        System.out.println("1. Range Min [1..4] (elements 2,5,1,6): " + st.queryMin(1, 4) + " (Expected: 1)");
        System.out.println("2. Range Min [4..8] (elements 6,3,7,9,8): " + st.queryMin(4, 8) + " (Expected: 3)");
        System.out.println("3. Range Max [0..3] (elements 4,2,5,1): " + st.queryMax(0, 3) + " (Expected: 5)");

        int[] gcdData = {24, 36, 48, 60, 18, 9};
        System.out.println("\nGCD Array: " + Arrays.toString(gcdData));
        SparseTableRmq stGcd = new SparseTableRmq(gcdData);
        System.out.println("4. Range GCD [0..3] (24, 36, 48, 60): " + stGcd.queryGcd(0, 3) + " (Expected: 12)");
        System.out.println("5. Range GCD [3..5] (60, 18, 9): " + stGcd.queryGcd(3, 5) + " (Expected: 3)");
    }
}
