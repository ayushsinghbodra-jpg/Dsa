/*
 * Learning perspective for BoruvkasAlgorithm
 *
 * 1. Core idea:
 *    Boruvka builds the MST in parallel-friendly phases. A DSU tracks current components (each
 *    vertex starts alone, numComponents = n) and each phase is two steps: (A) every component
 *    scans all edges and records its single cheapest outgoing edge in the cheapest[] array
 *    (skipping intra-component edges where find(u) == find(v)); (B) all discovered cheapest
 *    edges are UNIONed at once, roughly halving the component count per round until one remains.
 *
 * 2. Why it matters:
 *    - The MST is the minimum-cost connected backbone (power grids, network cabling, clustering);
 *      Boruvka's phase structure parallelises naturally and underpins the theoretical randomized
 *      linear-time MST of Karger-Klein-Tarjan. Its "every component emits one edge" pattern also
 *      appears in graph-contraction algorithms well beyond MST problems.
 *
 * 3. Step-by-step walk-through:
 *    1) main() passes 4 vertices and 5 explicit edges -- 0-1:10, 0-2:6, 0-3:5, 1-3:15, 2-3:4.
 *    2) boruvkaMST(...) allocates DSU dsu (parent[i] = i, size[i] = 1) and loops
 *       while (dsu.numComponents > 1).
 *    3) Phase A scans every Edge e: rootU = dsu.find(e.u), rootV = dsu.find(e.v); skip when equal,
 *       else update cheapest[rootU] and cheapest[rootV] to the min-weight edge found for each side.
 *    4) Phase B iterates over all n component indices; for each non-null cheapest[i] it tries
 *       dsu.union(e.u, e.v). A successful merge appends e to mstEdges, adds e.weight to
 *       totalWeight, and sets addedAny.
 *    5) If a whole phase added nothing, the graph is disconnected, so break. On this graph the
 *       cheapest edges selected across phases yield total MST weight 19 as expected.
 *
 * 4. Time & space complexity:
 *    - At most O(log V) phases, each sweeping all E edges => O(E log V) time (near O(E) in
 *      practice thanks to DSU path compression).
 *    - O(V + E) space: DSU parent/size, cheapest[] of length V, plus the edge list.
 */

import java.util.*;

/**
 * Bor&uring;vka's Minimum Spanning Tree (MST) Algorithm.
 *
 * <h2>Core Concept & Invariant</h2>
 * Bor&uring;vka's algorithm is a parallel-friendly MST algorithm:
 * <ol>
 *   <li>Initially, each vertex is its own component.</li>
 *   <li>In each phase, every component finds its cheapest outgoing edge to another component.</li>
 *   <li>All selected cheapest edges are simultaneously added to the MST.</li>
 *   <li>The number of components decreases by at least a factor of 2 in each round.</li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Phases:</b> At most &le; log_2(V) phases.</li>
 *   <li><b>Time Complexity:</b> &Theta;(E log V).</li>
 *   <li><b>Space Complexity:</b> &Theta;(V + E).</li>
 * </ul>
 */
public class BoruvkasAlgorithm {

    public static class Edge {
        public final int u, v, weight;
        public Edge(int u, int v, int weight) { this.u = u; this.v = v; this.weight = weight; }
        public String toString() { return String.format("(%d - %d, wt: %d)", u, v, weight); }
    }

    private static class DSU {
        int[] parent, size;
        int numComponents;
        DSU(int n) {
            parent = new int[n]; size = new int[n]; numComponents = n;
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
            numComponents--;
            return true;
        }
    }

    public static class BoruvkaResult {
        public final long totalWeight;
        public final List<Edge> mstEdges;

        public BoruvkaResult(long totalWeight, List<Edge> mstEdges) {
            this.totalWeight = totalWeight;
            this.mstEdges = mstEdges;
        }
    }

    public static BoruvkaResult boruvkaMST(int n, List<Edge> edges) {
        DSU dsu = new DSU(n);
        List<Edge> mstEdges = new ArrayList<>();
        long totalWeight = 0;

        while (dsu.numComponents > 1) {
            // Find cheapest edge for each component
            Edge[] cheapest = new Edge[n];

            for (Edge e : edges) {
                int rootU = dsu.find(e.u);
                int rootV = dsu.find(e.v);
                if (rootU == rootV) continue;

                if (cheapest[rootU] == null || e.weight < cheapest[rootU].weight) {
                    cheapest[rootU] = e;
                }
                if (cheapest[rootV] == null || e.weight < cheapest[rootV].weight) {
                    cheapest[rootV] = e;
                }
            }

            boolean addedAny = false;
            for (int i = 0; i < n; i++) {
                if (cheapest[i] != null) {
                    Edge e = cheapest[i];
                    if (dsu.union(e.u, e.v)) {
                        mstEdges.add(e);
                        totalWeight += e.weight;
                        addedAny = true;
                    }
                }
            }

            if (!addedAny) break; // Graph is disconnected
        }

        return new BoruvkaResult(totalWeight, mstEdges);
    }

    public static void main(String[] args) {
        System.out.println("=== Boruvka's MST Algorithm Demonstration ===");

        int n = 4;
        List<Edge> edges = new ArrayList<>();
        edges.add(new Edge(0, 1, 10));
        edges.add(new Edge(0, 2, 6));
        edges.add(new Edge(0, 3, 5));
        edges.add(new Edge(1, 3, 15));
        edges.add(new Edge(2, 3, 4));

        BoruvkaResult res = boruvkaMST(n, edges);
        System.out.println("Total MST Weight: " + res.totalWeight + " (Expected: 19)");
        System.out.println("MST Edges: " + res.mstEdges);
    }
}
