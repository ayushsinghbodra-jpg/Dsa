/*
 * Learning perspective for PrimsAlgorithm
 *
 * 1. Core idea:
 *    Prim grows a single MST tree from one vertex. The boolean inMST[] marks vertices already
 *    attached, and every edge crossing the cut between the tree and the outside is pushed into a
 *    PriorityQueue of CutEdge (sorted by weight). Each poll takes the cheapEST crossing edge, so
 *    the tree expands one vertex at a time -- the same greedy "minimum cut edge first" idea as
 *    Dijkstra, but accumulating a spanning tree instead of shortest distances.
 *
 * 2. Why it matters:
 *    - The MST is the cheapest connected backbone (wiring a circuit board, fibre rollout, power
 *      grids); with an adjacency list + heap Prim runs in O((V + E) log V), and on dense graphs
 *      an adjacency-matrix variant reaches O(V^2), often the best MST choice there.
 *    - It is one of the cleanest greedy-algorithm templates and is asked directly in interviews.
 *
 * 3. Step-by-step walk-through:
 *    1) main() builds an undirected adjacency list adj where Edge holds {to, weight}; the same
 *       seven edges are stored in both directions (adj.get(u).add(new Edge(v, w)) and vice versa).
 *    2) primMST(adj) marks inMST[0] = true and seeds the PQ by offering CutEdge(0, e.to,
 *       e.weight) for every neighbour of vertex 0.
 *    3) The main loop runs while the PQ is non-empty and mstEdges still has room (size < n - 1):
 *       poll the lightest CutEdge; if edge.v is already inMST, skip (stale or cycle-closing edge).
 *       Otherwise accept it: inMST[edge.v] = true, add the formatted edge string to mstEdges, add
 *       its weight to totalWeight, and offer CutEdges from the newly added vertex v to every
 *       neighbour not yet inMST.
 *    4) Once n - 1 edges are taken (the size of any spanning tree), the loop exits and the demo
 *       graph's MST correctly totals 16.
 *
 * 4. Time & space complexity:
 *    - O((V + E) log V) with a binary heap; each of the O(E) heap entries costs O(log V).
 *    - O(V + E) space: adjacency list plus inMST[] and the priority queue.
 */

import java.util.*;

/**
 * Prim's Minimum Spanning Tree (MST) Algorithm.
 *
 * <h2>Core Concept & Invariant</h2>
 * Prim's algorithm starts from an arbitrary source vertex and grows the MST one vertex at a time,
 * always choosing the minimum weight cut edge connecting a vertex in the MST to a vertex outside the MST.
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time Complexity:</b> &Theta;((V + E) log V) with PriorityQueue / Binary Heap.</li>
 *   <li><b>Dense Graphs (Adjacency Matrix):</b> &Theta;(V^2) without heap.</li>
 *   <li><b>Space Complexity:</b> &Theta;(V + E).</li>
 * </ul>
 */
public class PrimsAlgorithm {

    public static class Edge {
        public final int to, weight;
        public Edge(int to, int weight) { this.to = to; this.weight = weight; }
    }

    private static class CutEdge implements Comparable<CutEdge> {
        final int u, v, weight;
        CutEdge(int u, int v, int weight) { this.u = u; this.v = v; this.weight = weight; }
        public int compareTo(CutEdge o) { return Integer.compare(this.weight, o.weight); }
    }

    public static class MSTResult {
        public final long totalWeight;
        public final List<String> mstEdges;

        public MSTResult(long totalWeight, List<String> mstEdges) {
            this.totalWeight = totalWeight;
            this.mstEdges = mstEdges;
        }
    }

    public static MSTResult primMST(List<List<Edge>> adj) {
        int n = adj.size();
        boolean[] inMST = new boolean[n];
        PriorityQueue<CutEdge> pq = new PriorityQueue<>();
        List<String> mstEdges = new ArrayList<>();
        long totalWeight = 0;

        // Start from vertex 0
        inMST[0] = true;
        for (Edge e : adj.get(0)) {
            pq.offer(new CutEdge(0, e.to, e.weight));
        }

        while (!pq.isEmpty() && mstEdges.size() < n - 1) {
            CutEdge edge = pq.poll();
            if (inMST[edge.v]) continue;

            inMST[edge.v] = true;
            mstEdges.add(String.format("(%d - %d, wt: %d)", edge.u, edge.v, edge.weight));
            totalWeight += edge.weight;

            for (Edge e : adj.get(edge.v)) {
                if (!inMST[e.to]) {
                    pq.offer(new CutEdge(edge.v, e.to, e.weight));
                }
            }
        }

        return new MSTResult(totalWeight, mstEdges);
    }

    public static void main(String[] args) {
        System.out.println("=== Prim's MST Demonstration ===");

        int n = 5;
        List<List<Edge>> adj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());

        // Undirected edges
        int[][] edges = {
            {0, 1, 2}, {0, 3, 6}, {1, 2, 3}, {1, 3, 8}, {1, 4, 5}, {2, 4, 7}, {3, 4, 9}
        };
        for (int[] e : edges) {
            adj.get(e[0]).add(new Edge(e[1], e[2]));
            adj.get(e[1]).add(new Edge(e[0], e[2]));
        }

        MSTResult res = primMST(adj);
        System.out.println("Total MST Weight: " + res.totalWeight + " (Expected: 16)");
        System.out.println("MST Edges: " + res.mstEdges);
    }
}
