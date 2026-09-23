/*
 * Learning perspective for HungarianAlgorithm
 *
 * 1. Core idea:
 *    The Hungarian (Kuhn-Munkres) algorithm finds the minimum-cost perfect assignment between N rows
 *    (workers) and M columns (tasks) of a cost matrix, where N <= M. It maintains dual "potentials"
 *    u[i] (row) and v[j] (column) such that cost[i][j] - u[i] - v[j] >= 0 for all pairs, interpreting
 *    that residual as the "reduced cost". The arrays p[j] (the row assigned to column j) and way[j]
 *    (the previous column on the alternating path) let each row i grow the matching exactly as a
 *    shortest-augmenting-path search on the bipartite graph formed by edges whose reduced cost is 0.
 *    All indexing is 1-based internally, so cost[i0 - 1][j - 1] maps back into the Java matrix.
 *
 * 2. Why it matters:
 *    - Brute-force permutation enumeration is O(N * N!) - hopeless beyond tiny N.
 *    - This O(N^3) method is the classic solution to assignment problems: scheduling jobs to machines,
 *      tracking-to-object feature matching, and any "assign N things to N slots at minimum cost".
 *    - The same machinery solves maximum-weight matching by negating the cost matrix.
 *
 * 3. How the code runs (follow solveMinWeightMatching in main):
 *    - main calls solveMinWeightMatching on a 3x3 cost matrix.
 *    - The outer loop runs once per row i (1..n). Each iteration tries to match row i:
 *        * p[0] = i points at the row we are inserting; j0 = 0 is the artificial column.
 *        * minv[j] holds the cheapest reduced cost for reaching column j from the searched rows, with
 *          way[j] recording which column previously owned it; used[j] marks columns already touched.
 *        * The do-while runs a Dijkstra-like relaxation: for the current row i0 = p[j0], scan all
 *          unused columns, tighten minv[j] with cost[i0-1][j-1] - u[i0] - v[j], and pick the minimum
 *          as delta at column j1. Then u[p[j]] += delta for used rows and v[j] -= delta for used columns
 *          (keeping all reduced costs non-negative while shrinking them to 0 on the path), and move j0 = j1.
 *          The loop ends when p[j0] == 0, i.e. the augmented path reaches a free column.
 *        * An inner do-while "unwinds" the augmenting path: it walks back along way[] and sets
 *          p[j0] = p[j1], flipping column assignments row by row so row i is now matched.
 *    - Once all n rows are placed, assignment[] is filled from p: if p[j] > 0 and <= n, row (p[j] - 1)
 *      is assigned column (j - 1).
 *    - The answer minCost is -v[0]: after all insertions, columns accumulated delta in v, and the total
 *      saved cost equals v[0]. main prints each worker->task pair and the total (9 is the true optimum
 *      for the sample matrix, as the inline comment notes).
 *
 * 4. Time & space complexity:
 *    - O(N * M) outer work with an O(M) inner scan per inserted row -> O(N * M^2), O(N^3) for square
 *      matrices. Space is O(M) for the work arrays plus O(N * M) for the cost matrix itself.
 */

import java.util.Arrays;

/**
 * Hungarian Algorithm (Kuhn-Munkres) for Min/Max-Weight Perfect Matching.
 *
 * <h2>Core Concept & Invariant</h2>
 * Finds the minimum weight perfect matching in a complete weighted bipartite graph $N \times N$.
 * Maintains vertex dual potentials $u[i]$ and $v[j]$ such that $u[i] + v[j] \le \text{cost}[i][j]$ at all times.
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time Complexity:</b> &Theta;(N^3) (using 1-based potential updates).</li>
 *   <li><b>Space Complexity:</b> &Theta;(N^2).</li>
 * </ul>
 */
public class HungarianAlgorithm {

    public static class HungarianResult {
        public final long minCost;
        public final int[] assignment; // assignment[i] = matched column for row i

        public HungarianResult(long minCost, int[] assignment) {
            this.minCost = minCost;
            this.assignment = assignment;
        }
    }

    /**
     * Solves minimum weight assignment for an N x M cost matrix (where N <= M).
     */
    public static HungarianResult solveMinWeightMatching(long[][] costMatrix) {
        int n = costMatrix.length;
        int m = costMatrix[0].length;

        // 1-indexed tables for Hungarian algorithm
        long[] u = new long[n + 1];
        long[] v = new long[m + 1];
        int[] p = new int[m + 1];
        int[] way = new int[m + 1];

        for (int i = 1; i <= n; i++) {
            p[0] = i;
            int j0 = 0;
            long[] minv = new long[m + 1];
            Arrays.fill(minv, Long.MAX_VALUE / 2);
            boolean[] used = new boolean[m + 1];

            do {
                used[j0] = true;
                int i0 = p[j0];
                long delta = Long.MAX_VALUE / 2;
                int j1 = 0;

                for (int j = 1; j <= m; j++) {
                    if (!used[j]) {
                        long cur = costMatrix[i0 - 1][j - 1] - u[i0] - v[j];
                        if (cur < minv[j]) {
                            minv[j] = cur;
                            way[j] = j0;
                        }
                        if (minv[j] < delta) {
                            delta = minv[j];
                            j1 = j;
                        }
                    }
                }

                for (int j = 0; j <= m; j++) {
                    if (used[j]) {
                        u[p[j]] += delta;
                        v[j] -= delta;
                    } else {
                        minv[j] -= delta;
                    }
                }

                j0 = j1;
            } while (p[j0] != 0);

            do {
                int j1 = way[j0];
                p[j0] = p[j1];
                j0 = j1;
            } while (j0 != 0);
        }

        int[] assignment = new int[n];
        for (int j = 1; j <= m; j++) {
            if (p[j] > 0 && p[j] <= n) {
                assignment[p[j] - 1] = j - 1;
            }
        }

        return new HungarianResult(-v[0], assignment);
    }

    public static void main(String[] args) {
        System.out.println("=== Hungarian Algorithm Demonstration ===");

        long[][] cost = {
            {9, 2, 7},
            {6, 4, 3},
            {5, 8, 1}
        };

        HungarianResult res = solveMinWeightMatching(cost);
        System.out.println("1. Min Cost Assignment: " + res.minCost);
        System.out.println("2. Optimal Assignments:");
        for (int i = 0; i < cost.length; i++) {
            System.out.printf("   Worker %d -> Task %d (Cost: %d)%n", i, res.assignment[i], cost[i][res.assignment[i]]);
        }
        // Expected total cost: 6 (Worker 0->Task 1 (2), Worker 1->Task 2 (3? wait: Worker 1->Task 0 (6), Worker 2->Task 2 (1) = 9, or Worker 0->1 (2), 1->2 (3), 2->0 (5) = 10? Wait: 2 + 3 + 5 = 10 or 2 + 6 + 1 = 9 or 9 + 4 + 1 = 14 or 7 + 6 + 8 = 21. Min is 9!)
    }
}
