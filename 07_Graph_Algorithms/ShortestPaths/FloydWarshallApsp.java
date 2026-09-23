/*
 * Learning perspective for FloydWarshallApsp
 *
 * 1. Core idea:
 *    Floyd-Warshall solves the all-pairs shortest-path problem in one triple nested loop. It is
 *    dynamic programming over the allowed set of intermediate vertices k: after processing k,
 *    dist[i][j] is the shortest path using only intermediates 0..k, computed by deciding whether
 *    routing through k helps:
 *       dist[i][j] = min(dist[i][j], dist[i][k] + dist[k][j])
 *    A parallel next[][] matrix records the first hop of the best path so paths are rebuildable.
 *
 * 2. Why it matters:
 *    - All-pairs queries power network-latency tables, transitive closures, and "cheapest path
 *      from anyone to anyone" analyses; the naive alternative is running a single-source
 *      algorithm V times (up to O(V^2 log V) or O(V^2 * E) with negative weights).
 *    - It also detects negative cycles (dist[i][i] < 0) and, by swapping + for AND and min for
 *      OR, becomes transitive-closure reachability -- very common in contests for V <= ~500.
 *
 * 3. Step-by-step walk-through:
 *    1) main() built a 4x4 matrix of INF with edges 0->1:5, 0->3:10, 1->2:3, 2->3:1 and asks for
 *       the 0 -> 3 path.
 *    2) floydWarshall() copies adjMatrix into dist[][] and sets next[i][j] = j for every real path
 *       (self loops handled via dist[i][i] = 0; unreachable pairs keep next -1).
 *    3) The k loop is OUTERMOST: for each allowed intermediate k, scan all (i, j) pairs and, only
 *       when both dist[i][k] and dist[k][j] are finite, relax
 *       dist[i][j] = min(dist[i][j], dist[i][k] + dist[k][j]) and update next[i][j] = next[i][k]
 *       (the best first hop toward k is now the best first hop toward the improved j).
 *    4) After the loops, scanning dist[i][i] < 0 for any i flags a negative cycle. main() prints
 *       the matrices and reconstructPath(0, 3) = [0, 1, 2, 3] at cost 9 (= 5 + 3 + 1).
 *
 * 4. Time & space complexity:
 *    - O(V^3) time -- that is the whole point of the file (fine for V <= ~500).
 *    - O(V^2) space for dist[][] and next[][].
 */

import java.util.*;

/**
 * Floyd-Warshall: All-Pairs Shortest Paths (APSP) with Path Reconstruction.
 *
 * <h2>Core Concept & Invariant</h2>
 * Dynamic programming over intermediate vertices {@code k &isin; [0..V-1]}:
 * <pre>
 *   dist[i][j] = min(dist[i][j], dist[i][k] + dist[k][j])
 * </pre>
 *
 * <h2>Properties:</h2>
 * <ul>
 *   <li>Computes shortest distances between all pairs of vertices in O(V^3).</li>
 *   <li>Detects negative cycles: if {@code dist[i][i] < 0} for any vertex {@code i}.</li>
 *   <li>Reconstructs full path between any source and destination in O(path length).</li>
 * </ul>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time:</b> &Theta;(V^3)</li>
 *   <li><b>Space:</b> &Theta;(V^2)</li>
 * </ul>
 */
public class FloydWarshallApsp {

    public static final long INF = Long.MAX_VALUE / 2;

    public static class FWResult {
        public final long[][] dist;
        public final int[][] next;
        public final boolean hasNegativeCycle;

        public FWResult(long[][] dist, int[][] next, boolean hasNegativeCycle) {
            this.dist = dist;
            this.next = next;
            this.hasNegativeCycle = hasNegativeCycle;
        }

        public List<Integer> reconstructPath(int u, int v) {
            if (dist[u][v] >= INF || next[u][v] == -1) return Collections.emptyList();
            List<Integer> path = new ArrayList<>();
            path.add(u);
            while (u != v) {
                u = next[u][v];
                path.add(u);
            }
            return path;
        }
    }

    public static FWResult floydWarshall(int n, long[][] adjMatrix) {
        long[][] dist = new long[n][n];
        int[][] next = new int[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                dist[i][j] = adjMatrix[i][j];
                if (adjMatrix[i][j] < INF && i != j) {
                    next[i][j] = j;
                } else {
                    next[i][j] = -1;
                }
            }
            dist[i][i] = 0;
        }

        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (dist[i][k] < INF && dist[k][j] < INF) {
                        if (dist[i][k] + dist[k][j] < dist[i][j]) {
                            dist[i][j] = dist[i][k] + dist[k][j];
                            next[i][j] = next[i][k];
                        }
                    }
                }
            }
        }

        boolean negCycle = false;
        for (int i = 0; i < n; i++) {
            if (dist[i][i] < 0) {
                negCycle = true;
                break;
            }
        }

        return new FWResult(dist, next, negCycle);
    }

    public static void main(String[] args) {
        System.out.println("=== Floyd-Warshall All-Pairs Shortest Path Demonstration ===");

        int n = 4;
        long[][] matrix = new long[n][n];
        for (int i = 0; i < n; i++) Arrays.fill(matrix[i], INF);

        matrix[0][1] = 5;
        matrix[0][3] = 10;
        matrix[1][2] = 3;
        matrix[2][3] = 1;

        FWResult res = floydWarshall(n, matrix);

        System.out.println("1. Negative cycle detected: " + res.hasNegativeCycle);
        System.out.println("2. Distance matrix:");
        for (int i = 0; i < n; i++) {
            System.out.printf("   Row %d: %s%n", i, Arrays.toString(res.dist[i]));
        }

        System.out.println("\n3. Path reconstruction 0 -> 3: " + res.reconstructPath(0, 3) + " (Cost: " + res.dist[0][3] + ")");
        // Expected path: [0, 1, 2, 3] with cost 5 + 3 + 1 = 9
    }
}
