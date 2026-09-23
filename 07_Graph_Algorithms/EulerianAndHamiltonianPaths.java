/*
 * Learning perspective for EulerianAndHamiltonianPaths
 *
 * 1. Core idea:
 *    This file solves two famous "visit-everything" problems. Hierholzer's algorithm
 *    builds an Eulerian path/circuit (visit every EDGE exactly once) using only degree
 *    counts, per-vertex edge pointers (edgePtr[]), and a stack-based DFS, while the
 *    Held-Karp bitmask DP solves the Traveling Salesperson Problem (visit every VERTEX
 *    exactly once and minimize total cost) over the dp[mask][u] state space.
 *
 * 2. Why it matters:
 *    - Eulerian checks appear in real systems that must "cover" all connections exactly
 *      once (street-sweeping / postman routes, DNA fragment assembly, circuit layouts).
 *    - A Hamiltonian path is NP-hard in general, so for small n (n <= ~20) the Held-Karp
 *      DP with O(2^n * n) memory is the standard exact tool for TSP interviews and contests.
 *
 * 3. Step-by-step walk-through:
 *    1) main() first demonstrates HierholzerEulerian on the directed graph 0->1->2->0 and
 *       1->3->1, then demonstrates HeldKarpTSP on a 4-city cost matrix (expected tour 80).
 *    2) Hierholzer: findEulerianPathDirected sums in[u] and out[u] for every vertex and
 *       rejects the graph unless in - out is balanced (outMinusIn / inMinusOut rules). It
 *       picks startNode as the vertex with out - in == 1. A Deque stack then walks unused
 *       edges (edgePtr[u] is the next neighbour to take); when u has no edges left it is
 *       spliced to the FRONT of the path list. The result is valid only if the path holds
 *       exactly edgeCount + 1 vertices -- i.e. every edge was consumed exactly once.
 *    3) Held-Karp: tsp() initialises dp[mask][u] to INF and seeds dp[1][0] = 0 (start at
 *       city 0). It iterates masks in steps of 2 so bit 0 (city 0) is always set, and for
 *       every reachable (mask, u) appends a new city v via dp[nextMask][v] = min(..., dp[mask][u]
 *       + costMatrix[u][v]). Finally it closes tours by adding costMatrix[end][0] for each end.
 *
 * 4. Time & space complexity:
 *    - Hierholzer: O(V + E) time, O(V + E) space (degrees, edgePtr, stack, path).
 *    - Held-Karp TSP: O(2^n * n^2) time and O(2^n * n) memory for dp[mask][u].
 */

import java.util.*;

/**
 * Eulerian and Hamiltonian Paths & Circuits.
 *
 * <h2>1. Eulerian Path & Circuit (Hierholzer's Algorithm)</h2>
 * <ul>
 *   <li><b>Definition:</b> A path/circuit that visits every <b>edge</b> in the graph exactly once.</li>
 *   <li><b>Existence (Undirected):</b>
 *     <ul>
 *       <li>Eulerian Circuit: Connected and all vertices have even degrees.</li>
 *       <li>Eulerian Path: Connected and exactly 0 or 2 vertices have odd degrees.</li>
 *     </ul>
 *   </li>
 *   <li><b>Hierholzer's Algorithm:</b> Greedily traverses edges, backtracking to splice sub-cycles in &Theta;(V + E) time.</li>
 * </ul>
 *
 * <h2>2. Hamiltonian Path & Traveling Salesperson Problem (TSP)</h2>
 * <ul>
 *   <li><b>Definition:</b> A path that visits every <b>vertex</b> in the graph exactly once (NP-Hard).</li>
 *   <li><b>Exact Dynamic Programming (Held-Karp Bitmask DP):</b> Solves TSP in &Theta;(n^2 &times; 2^n) time.</li>
 * </ul>
 */
public class EulerianAndHamiltonianPaths {

    // ==========================================
    // 1. HIERHOLZER'S ALGORITHM (Eulerian Path/Circuit)
    // ==========================================
    public static class HierholzerEulerian {
        public static List<Integer> findEulerianPathDirected(int n, List<List<Integer>> adj) {
            int[] in = new int[n];
            int[] out = new int[n];
            int edgeCount = 0;

            for (int u = 0; u < n; u++) {
                out[u] = adj.get(u).size();
                edgeCount += out[u];
                for (int v : adj.get(u)) {
                    in[v]++;
                }
            }

            // Find starting vertex
            int startNode = 0;
            int outMinusIn = 0, inMinusOut = 0;
            for (int i = 0; i < n; i++) {
                if (out[i] - in[i] == 1) {
                    outMinusIn++;
                    startNode = i;
                } else if (in[i] - out[i] == 1) {
                    inMinusOut++;
                } else if (in[i] != out[i]) {
                    return Collections.emptyList(); // Invalid degree distribution
                }
            }

            if (!((outMinusIn == 0 && inMinusOut == 0) || (outMinusIn == 1 && inMinusOut == 1))) {
                return Collections.emptyList();
            }

            // Copy adjacency list iterator positions
            int[] edgePtr = new int[n];
            Deque<Integer> stack = new ArrayDeque<>();
            LinkedList<Integer> path = new LinkedList<>();

            stack.push(startNode);
            while (!stack.isEmpty()) {
                int u = stack.peek();
                if (edgePtr[u] < adj.get(u).size()) {
                    int next = adj.get(u).get(edgePtr[u]++);
                    stack.push(next);
                } else {
                    path.addFirst(stack.pop());
                }
            }

            return (path.size() == edgeCount + 1) ? path : Collections.emptyList();
        }
    }

    // ==========================================
    // 2. HELD-KARP BITMASK DP (Traveling Salesperson)
    // ==========================================
    public static class HeldKarpTSP {
        public static long tsp(int n, long[][] costMatrix) {
            int totalStates = 1 << n;
            long[][] dp = new long[totalStates][n];
            for (int i = 0; i < totalStates; i++) {
                Arrays.fill(dp[i], Long.MAX_VALUE / 2);
            }

            // Base case: starting at city 0
            dp[1][0] = 0;

            for (int mask = 1; mask < totalStates; mask += 2) { // City 0 is always included (bit 0 = 1)
                for (int u = 0; u < n; u++) {
                    if ((mask & (1 << u)) == 0 || dp[mask][u] >= Long.MAX_VALUE / 2) continue;

                    for (int v = 0; v < n; v++) {
                        if ((mask & (1 << v)) == 0 && costMatrix[u][v] < Long.MAX_VALUE / 2) {
                            int nextMask = mask | (1 << v);
                            dp[nextMask][v] = Math.min(dp[nextMask][v], dp[mask][u] + costMatrix[u][v]);
                        }
                    }
                }
            }

            long minCost = Long.MAX_VALUE / 2;
            int allVisited = (1 << n) - 1;
            for (int end = 1; end < n; end++) {
                if (costMatrix[end][0] < Long.MAX_VALUE / 2) {
                    minCost = Math.min(minCost, dp[allVisited][end] + costMatrix[end][0]);
                }
            }
            return minCost;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Eulerian & Hamiltonian Paths Demonstration ===");

        // 1. Eulerian Circuit in Directed Graph
        // 0 -> 1 -> 2 -> 0, 1 -> 3 -> 1
        int n = 4;
        List<List<Integer>> adj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        adj.get(0).add(1);
        adj.get(1).add(2);
        adj.get(2).add(0);
        adj.get(1).add(3);
        adj.get(3).add(1);

        List<Integer> eulerPath = HierholzerEulerian.findEulerianPathDirected(n, adj);
        System.out.println("1. Hierholzer Eulerian Circuit: " + eulerPath);

        // 2. TSP on 4 cities
        long INF = Long.MAX_VALUE / 2;
        long[][] tspCost = {
            {0, 10, 15, 20},
            {10, 0, 35, 25},
            {15, 35, 0, 30},
            {20, 25, 30, 0}
        };
        long minTsp = HeldKarpTSP.tsp(4, tspCost);
        System.out.println("2. Held-Karp TSP Minimum Tour Cost: " + minTsp + " (Expected: 80 [0->1->3->2->0 = 10+25+30+15])");
    }
}
