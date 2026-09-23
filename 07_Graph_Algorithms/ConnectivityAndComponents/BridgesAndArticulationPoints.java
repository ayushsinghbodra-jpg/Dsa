/*
 * Learning perspective for BridgesAndArticulationPoints
 *
 * 1. Core idea:
 *    This file finds the "single points of failure" of an undirected graph: bridges (edges)
 *    and articulation points / cut vertices (vertices) whose removal disconnects the graph.
 *    One DFS pass labels every vertex with tin[u] (discovery time) and low[u] (the earliest
 *    discovery time reachable from u's DFS subtree via back-edges), then two inequalities
 *    classify the cuts: low[v] > tin[u] marks tree edge (u, v) as a bridge, and for non-root u,
 *    low[v] >= tin[u] (or >= 2 children at the root) marks u as an articulation point.
 *
 * 2. Why it matters:
 *    - Cutting a bridge or cut vertex disconnects a network, so identifying them tells you which
 *      router, road, or cable is critical BEFORE it fails (network reliability, redundance design).
 *    - Naively removing each vertex/edge and re-running BFS costs O(E * (V + E)); Tarjan's
 *      single DFS pass is O(V + E), the theoretical minimum.
 *    - This exact tin/low template is reused by BiconnectedComponents and SCC Tarjan in this repo.
 *
 * 3. Step-by-step walk-through:
 *    1) main() builds the triangle 0-1-2-0 plus the trail 1-3-4; the expected answer is
 *       articulation points [1, 3] and bridges [1-3], [3-4].
 *    2) findBridgesAndCutVertices(...) allocates tin[] = -1, low[], isCut[], a bridges list, and
 *       an int[] timer (boxed so the counter survives recursion). Each still-unvisited vertex
 *       starts dfs(i, -1, ...).
 *    3) dfs(u, p, ...) sets tin[u] = low[u] = ++timer, then scans adj.get(u):
 *       - v == p is skipped (do not reuse the tree edge we climbed down).
 *       - A visited neighbour is a back edge: low[u] = min(low[u], tin[v]).
 *       - An unvisited neighbour is a tree edge: children++, recurse into v, then pull up
 *         low[u] = min(low[u], low[v]). Now classify: low[v] > tin[u] => bridge (u, v);
 *         for p != -1, low[v] >= tin[u] => isCut[u] = true.
 *    4) After the neighbour loop, a root (p == -1) with children > 1 is also a cut vertex.
 *    5) Back in the caller, all isCut[i] flags are gathered into cutVertices and returned with
 *       the bridges inside the BridgeResult object for main() to print.
 *
 * 4. Time & space complexity:
 *    - O(V + E) time: one DFS, every vertex/edge touched a constant number of times.
 *    - O(V + E) space: adjacency list plus tin[], low[], isCut[] and the bridges list.
 */

import java.util.*;

/**
 * Bridges and Articulation Points (Cut Vertices & Cut Edges) in Undirected Graphs.
 *
 * <h2>Core Concept & Invariant</h2>
 * Using Tarjan's DFS discovery timestamps {@code tin[u]} and low-link values {@code low[u]}:
 * <ul>
 *   <li><b>Bridge (Cut Edge) Condition:</b> An edge {@code (u, v)} is a bridge &iff; {@code low[v] > tin[u]}.
 *       (No back-edge from {@code v}'s subtree can reach {@code u} or ancestors of {@code u}).</li>
 *   <li><b>Articulation Point (Cut Vertex) Condition:</b>
 *     <ol>
 *       <li>If {@code u} is the DFS root: {@code u} is an articulation point &iff; it has &ge; 2 children in the DFS tree.</li>
 *       <li>If {@code u} is non-root: {@code u} is an articulation point &iff; it has a child {@code v} such that {@code low[v] >= tin[u]}.</li>
 *     </ol>
 *   </li>
 * </ul>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time Complexity:</b> &Theta;(V + E) single DFS pass.</li>
 *   <li><b>Space Complexity:</b> &Theta;(V + E).</li>
 * </ul>
 */
public class BridgesAndArticulationPoints {

    public static class BridgeResult {
        public final List<int[]> bridges;
        public final List<Integer> articulationPoints;

        public BridgeResult(List<int[]> bridges, List<Integer> articulationPoints) {
            this.bridges = bridges;
            this.articulationPoints = articulationPoints;
        }
    }

    public static BridgeResult findBridgesAndCutVertices(int n, List<List<Integer>> adj) {
        int[] tin = new int[n];
        int[] low = new int[n];
        boolean[] isCut = new boolean[n];
        Arrays.fill(tin, -1);

        List<int[]> bridges = new ArrayList<>();
        int[] timer = {0};

        for (int i = 0; i < n; i++) {
            if (tin[i] == -1) {
                dfs(i, -1, adj, tin, low, isCut, bridges, timer);
            }
        }

        List<Integer> cutVertices = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (isCut[i]) cutVertices.add(i);
        }

        return new BridgeResult(bridges, cutVertices);
    }

    private static void dfs(int u, int p, List<List<Integer>> adj, int[] tin, int[] low,
                            boolean[] isCut, List<int[]> bridges, int[] timer) {
        tin[u] = low[u] = ++timer[0];
        int children = 0;

        for (int v : adj.get(u)) {
            if (v == p) continue; // Skip edge to direct parent

            if (tin[v] != -1) {
                // Back edge
                low[u] = Math.min(low[u], tin[v]);
            } else {
                // Tree edge
                children++;
                dfs(v, u, adj, tin, low, isCut, bridges, timer);
                low[u] = Math.min(low[u], low[v]);

                // Bridge check
                if (low[v] > tin[u]) {
                    bridges.add(new int[]{u, v});
                }

                // Articulation point check (non-root)
                if (p != -1 && low[v] >= tin[u]) {
                    isCut[u] = true;
                }
            }
        }

        // Articulation point check (root)
        if (p == -1 && children > 1) {
            isCut[u] = true;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Bridges and Articulation Points Demonstration ===");

        // Graph:
        // 0 - 1 - 2 - 0 (Triangle)
        // 1 - 3 (Bridge edge!)
        // 3 - 4
        int n = 5;
        List<List<Integer>> adj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());

        adj.get(0).add(1); adj.get(1).add(0);
        adj.get(1).add(2); adj.get(2).add(1);
        adj.get(2).add(0); adj.get(0).add(2);
        adj.get(1).add(3); adj.get(3).add(1);
        adj.get(3).add(4); adj.get(4).add(3);

        BridgeResult res = findBridgesAndCutVertices(n, adj);

        System.out.println("1. Articulation Points (Cut Vertices): " + res.articulationPoints + " (Expected: [1, 3])");
        System.out.print("2. Bridges (Cut Edges): ");
        for (int[] b : res.bridges) {
            System.out.printf("[%d - %d] ", b[0], b[1]);
        }
        System.out.println("(Expected: [1-3], [3-4])");
    }
}
