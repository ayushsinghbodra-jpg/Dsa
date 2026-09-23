/*
 * Learning perspective for KruskalsAlgorithm
 *
 * 1. Core idea:
 *    Kruskal is the "sort all edges, then be careful". Every Edge (Comparable by weight) is
 *    sorted once; then the algorithm walks ascending order and accepts an edge only when DSU
 *    union(e.u, e.v) reports the endpoints were in DIFFERENT components -- i.e. adding it cannot
 *    create a cycle. The MST is exactly the first n - 1 accepted edges, and accepting anything
 *    less means the graph was disconnected (isConnected flag).
 *
 * 2. Why it matters:
 *    - MST = cheapest connection of all nodes; used for power grids, network rollouts, and the
 *      single-linkage clustering used in ML. Because the cost is dominated by sorting
 *      (O(E log E)), Kruskal is the natural choice on SPARSE graphs (E close to V).
 *    - Its DSU component is Q&A gold: union by size plus path compression makes every find/union
 *      effectively constant.
 *
 * 3. Step-by-step walk-through:
 *    1) main() feeds 5 edges over 4 vertices -- 0-1:10, 0-2:6, 0-3:5, 1-3:15, 2-3:4 -- so the
 *       expected MST weight is 19 (edges 2-3, 0-3, 0-1).
 *    2) kruskalMST(...) copies the edge list and Collections.sort()s it (lightest first): (2,3):4,
 *       then (0,3):5, (0,2):6, (0,1):10, (1,3):15.
 *    3) The loop over the sorted list calls dsu.union(e.u, e.v); when it returns true we append e
 *       to mst, add e.weight to totalWeight, and break early once mst.size() reaches n - 1 = 3.
 *    4) Trace: (2,3):4 and (0,3):5 are both accepted; (0,2):6 makes a cycle so it is skipped;
 *       (0,1):10 is accepted as the third edge -> total 19, loops breaks with isConnected true.
 *
 * 4. Time & space complexity:
 *    - O(E log E) = O(E log V) time (sorting dominates; DSU calls are near O(1) amortised).
 *    - O(V + E) space: the sorted edge copy plus DSU parent[]/size[].
 */

import java.util.*;

/**
 * Kruskal's Minimum Spanning Tree (MST) Algorithm.
 *
 * <h2>Core Concept & Invariant</h2>
 * Kruskal's algorithm builds a minimum spanning tree by greedily adding the lowest-weight edge
 * that does not form a cycle, using Disjoint Set Union (DSU).
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time Complexity:</b> &Theta;(E log E) = &Theta;(E log V) dominated by sorting edges.</li>
 *   <li><b>Space Complexity:</b> &Theta;(V + E).</li>
 * </ul>
 */
public class KruskalsAlgorithm {

    public static class Edge implements Comparable<Edge> {
        public final int u, v, weight;
        public Edge(int u, int v, int weight) { this.u = u; this.v = v; this.weight = weight; }
        public int compareTo(Edge o) { return Integer.compare(this.weight, o.weight); }
        public String toString() { return String.format("(%d - %d, wt: %d)", u, v, weight); }
    }

    private static class DSU {
        int[] parent, size;
        DSU(int n) {
            parent = new int[n]; size = new int[n];
            for (int i = 0; i < n; i++) { parent[i] = i; size[i] = 1; }
        }
        int find(int i) {
            if (parent[i] == i) return i;
            return parent[i] = find(parent[i]);
        }
        boolean union(int i, int j) {
            int rootI = find(i), rootJ = find(j);
            if (rootI == rootJ) return false;
            if (size[rootI] < size[rootJ]) { parent[rootI] = rootJ; size[rootJ] += size[rootI]; }
            else { parent[rootJ] = rootI; size[rootI] += size[rootJ]; }
            return true;
        }
    }

    public static class MSTResult {
        public final long totalWeight;
        public final List<Edge> mstEdges;
        public final boolean isConnected;

        public MSTResult(long totalWeight, List<Edge> mstEdges, boolean isConnected) {
            this.totalWeight = totalWeight;
            this.mstEdges = mstEdges;
            this.isConnected = isConnected;
        }
    }

    public static MSTResult kruskalMST(int n, List<Edge> edges) {
        List<Edge> sortedEdges = new ArrayList<>(edges);
        Collections.sort(sortedEdges);

        DSU dsu = new DSU(n);
        List<Edge> mst = new ArrayList<>();
        long totalWeight = 0;

        for (Edge e : sortedEdges) {
            if (dsu.union(e.u, e.v)) {
                mst.add(e);
                totalWeight += e.weight;
                if (mst.size() == n - 1) break;
            }
        }

        return new MSTResult(totalWeight, mst, mst.size() == n - 1);
    }

    public static void main(String[] args) {
        System.out.println("=== Kruskal's MST Demonstration ===");

        int n = 4;
        List<Edge> edges = new ArrayList<>();
        edges.add(new Edge(0, 1, 10));
        edges.add(new Edge(0, 2, 6));
        edges.add(new Edge(0, 3, 5));
        edges.add(new Edge(1, 3, 15));
        edges.add(new Edge(2, 3, 4));

        MSTResult res = kruskalMST(n, edges);
        System.out.println("MST Connected: " + res.isConnected);
        System.out.println("Total MST Weight: " + res.totalWeight + " (Expected: 19 [edges: 2-3(4), 0-3(5), 0-1(10)])");
        System.out.println("MST Edges: " + res.mstEdges);
    }
}
