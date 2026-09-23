/*
 * Learning perspective for MoStandard
 *
 * 1. Core idea:
 *    Mo's algorithm is an offline range-query technique. All queries are collected,
 *    sorted by (block of l, r) with a snake-like alternating order, and then answered
 *    by sliding two pointers curL/curR across the array while keeping a running state -
 *    here freq[] plus distinctCount for distinct-value queries. Expanding the window
 *    (curR++ / curL--) adds the element and bumps distinctCount when its frequency goes
 *    0 -> 1; shrinking removes it and drops distinctCount when the frequency hits 0.
 *
 * 2. Why it matters:
 *    Answering Q queries naively costs O(Q*N). Because the sorted order keeps pointer
 *    movement near O(N*sqrt(Q)), total time falls to O((N + Q) * sqrt(N)), making Mo a
 *    workhorse for problems like "number of distinct elements in a subarray", where a
 *    normal segment tree cannot easily maintain the answer under empty-state updates.
 *
 * 3. Step-by-step walkthrough:
 *    - main() uses arr = {1, 1, 2, 1, 3, 4, 5, 2, 3} and four ranges. blockSize =
 *      max(1, n/sqrt(q)) ~ 4, and each Query stores id, l, r and block = l / blockSize.
 *    - Arrays.sort(queries) applies Query.compareTo: primary key is block, secondary is
 *      r sorted ascending on even blocks and descending on odd blocks (the "snake"
 *      trick that avoids sweeping r back and forth between adjacent blocks).
 *    - curL=0, curR=-1 start with an empty window. For the first query [0, 4] the four
 *      while loops expand/shrink to that window, and each single-step movement updates
 *      freq[] and distinctCount. The state is never rebuilt from scratch.
 *    - answers[query.id] = distinctCount records the result; the demo prints 3, 2, 5, 5
 *      for the four ranges.
 *
 * 4. Time & space complexity:
 *    - O((N + Q) * sqrt(N)) time; every single-step pointer move is O(1).
 *    - Space: O(N + Q) for freq[] (size up to max value), the query array, and answers.
 */

import java.util.Arrays;

/**
 * Mo's Algorithm (Offline Sqrt Decomposition for Range Queries).
 *
 * <h2>Core Concept & Invariant</h2>
 * Mo's algorithm answers Q offline range queries on an array of length N in O((N + Q) &radic;N) time.
 * It orders queries using sqrt block decomposition so that two pointers {@code curL} and {@code curR}
 * move a total of at most O(N &radic;Q) times.
 *
 * <h3>Query Sorting Order:</h3>
 * <ol>
 *   <li>Primary sort: by block of L: {@code L / blockSize}.</li>
 *   <li>Secondary sort: by R (alternating ascending/descending on odd/even blocks for snake-like optimization).</li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Block size:</b> B = N / &radic;Q</li>
 *   <li><b>Time Complexity:</b> O((N + Q) &radic;N) with O(1) state transitions.</li>
 *   <li><b>Space Complexity:</b> &Theta;(N + Q)</li>
 * </ul>
 */
public class MoStandard {

    public static class Query implements Comparable<Query> {
        public final int id;
        public final int l, r;
        public final int block;

        public Query(int id, int l, int r, int blockSize) {
            this.id = id;
            this.l = l;
            this.r = r;
            this.block = l / blockSize;
        }

        @Override
        public int compareTo(Query other) {
            if (this.block != other.block) {
                return Integer.compare(this.block, other.block);
            }
            // Snake-like ordering optimization
            return (this.block % 2 == 1) ? Integer.compare(this.r, other.r) : Integer.compare(other.r, this.r);
        }
    }

    /** Solves range distinct elements count query offline. */
    public static int[] solveRangeDistinct(int[] arr, int[][] queryRanges) {
        int n = arr.length;
        int q = queryRanges.length;
        int blockSize = Math.max(1, (int) (n / Math.sqrt(Math.max(1, q))));

        Query[] queries = new Query[q];
        for (int i = 0; i < q; i++) {
            queries[i] = new Query(i, queryRanges[i][0], queryRanges[i][1], blockSize);
        }
        Arrays.sort(queries);

        int maxVal = 0;
        for (int x : arr) if (x > maxVal) maxVal = x;
        int[] freq = new int[maxVal + 1];
        int distinctCount = 0;

        int[] answers = new int[q];
        int curL = 0, curR = -1;

        for (Query query : queries) {
            // Expand / shrink window to match [query.l, query.r]
            while (curL > query.l) {
                curL--;
                if (++freq[arr[curL]] == 1) distinctCount++;
            }
            while (curR < query.r) {
                curR++;
                if (++freq[arr[curR]] == 1) distinctCount++;
            }
            while (curL < query.l) {
                if (--freq[arr[curL]] == 0) distinctCount--;
                curL++;
            }
            while (curR > query.r) {
                if (--freq[arr[curR]] == 0) distinctCount--;
                curR--;
            }

            answers[query.id] = distinctCount;
        }

        return answers;
    }

    public static void main(String[] args) {
        System.out.println("=== Standard Mo's Algorithm Demonstration ===");

        int[] arr = {1, 1, 2, 1, 3, 4, 5, 2, 3};
        System.out.println("Array: " + Arrays.toString(arr));

        int[][] queryRanges = {
            {0, 4}, // [1, 1, 2, 1, 3] -> distinct: 3
            {1, 3}, // [1, 2, 1] -> distinct: 2
            {2, 7}, // [2, 1, 3, 4, 5, 2] -> distinct: 5
            {0, 8}  // entire array -> distinct: 5
        };

        int[] ans = solveRangeDistinct(arr, queryRanges);
        for (int i = 0; i < queryRanges.length; i++) {
            System.out.printf("Query [%d, %d]: Distinct Count = %d%n", queryRanges[i][0], queryRanges[i][1], ans[i]);
        }
    }
}
