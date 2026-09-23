/*
 * Learning perspective for BellmanFordAndSpfa
 *
 * 1. Core idea:
 *    Bellman-Ford solves single-source shortest paths where Dijkstra cannot (negative edge
 *    weights are allowed) and detects negative cycles. Any shortest path uses at most V - 1
 *    edges, so it relaxes every edge V - 1 times (try dist[e.u] + e.weight < dist[e.v]); if a
 *    final extra pass still improves an edge, a negative cycle exists. SPFA is its queue
 *    optimisation: only the neighbours of vertices whose distance just improved are revisited,
 *    and a vertex entering the queue V or more times also proves a negative cycle.
 *
 * 2. Why it matters:
 *    - Negative weights model arbitrage (currency graphs), rewards, and "penalty or bonus"
 *      costs; a negative cycle makes the answer undefined (unbounded benefit), so detecting it is
 *      non-negotiable. Bellman-Ford's O(V * E) is the safe baseline; SPFA is easy to write,
 *      fast on many real graphs, and both are common interview/contest items.
 *
 * 3. Step-by-step walk-through:
 *    1) bellmanFord(n, edges, source): fills dist[] with Long.MAX_VALUE / 2 (a safe INF that
 *       won't overflow when weights are added), parent[] = -1, dist[source] = 0.
 *    2) It runs n - 1 passes over the edge list; each pass sets a `relaxed` flag and breaks early
 *       when nothing changed (distances already final).
 *    3) The V-th check scan again relaxes every reachable edge; any success sets hasNegCycle.
 *       The demo graph contains 1->4 (-3 via 4->3) forming a negative cycle, which BF reports.
 *    4) spfa(n, adj, source) keeps inQueue[] (vertex already scheduled), count[] (times queued),
 *       and a FIFO Queue. Poll u, relax all adj.get(u) edges; whenever e.v improves and is not
 *       queued, enqueue it and bump count[e.v]; count[e.v] >= n signals a negative cycle.
 *
 * 4. Time & space complexity:
 *    - Bellman-Ford: O(V * E) time, O(V) space (dist[]/parent[]).
 *    - SPFA: O(V * E) worst case, average O(E) on many graphs; O(V) space plus its queue.
 */

import java.util.*;

/**
 * Bellman-Ford and SPFA (Shortest Path Faster Algorithm) with Negative Cycle Detection.
 *
 * <h2>1. Bellman-Ford Algorithm</h2>
 * <ul>
 *   <li>Relaxes all {@code E} edges {@code V - 1} times.</li>
 *   <li>On the {@code V}-th iteration, if any edge can still be relaxed, a <b>negative weight cycle</b> exists.</li>
 *   <li><b>Complexity:</b> &Theta;(V &times; E) time, &Theta;(V) space.</li>
 * </ul>
 *
 * <h2>2. SPFA (Shortest Path Faster Algorithm)</h2>
 * <ul>
 *   <li>Queue-optimized Bellman-Ford: only relaxes neighbors of vertices whose distances improved.</li>
 *   <li>Maintains {@code inQueue[u]} and relaxation counts {@code count[u]}. If {@code count[u] >= V}, negative cycle is found.</li>
 *   <li><b>Complexity:</b> Average: O(E) on random graphs; Worst: O(V &times; E).</li>
 * </ul>
 */
public class BellmanFordAndSpfa {

    public static class Edge {
        public final int u, v, weight;
        public Edge(int u, int v, int weight) { this.u = u; this.v = v; this.weight = weight; }
    }

    public static class Result {
        public final boolean hasNegativeCycle;
        public final long[] dist;
        public final int[] parent;

        public Result(boolean hasNegativeCycle, long[] dist, int[] parent) {
            this.hasNegativeCycle = hasNegativeCycle;
            this.dist = dist;
            this.parent = parent;
        }
    }

    /** 1. Classic Bellman-Ford Algorithm with negative cycle detection. */
    public static Result bellmanFord(int n, List<Edge> edges, int source) {
        long[] dist = new long[n];
        int[] parent = new int[n];
        Arrays.fill(dist, Long.MAX_VALUE / 2);
        Arrays.fill(parent, -1);
        dist[source] = 0;

        for (int i = 1; i < n; i++) {
            boolean relaxed = false;
            for (Edge e : edges) {
                if (dist[e.u] != Long.MAX_VALUE / 2 && dist[e.u] + e.weight < dist[e.v]) {
                    dist[e.v] = dist[e.u] + e.weight;
                    parent[e.v] = e.u;
                    relaxed = true;
                }
            }
            if (!relaxed) break;
        }

        // Check for negative weight cycles
        boolean hasNegCycle = false;
        for (Edge e : edges) {
            if (dist[e.u] != Long.MAX_VALUE / 2 && dist[e.u] + e.weight < dist[e.v]) {
                hasNegCycle = true;
                break;
            }
        }

        return new Result(hasNegCycle, dist, parent);
    }

    /** 2. SPFA (Shortest Path Faster Algorithm). */
    public static Result spfa(int n, List<List<Edge>> adj, int source) {
        long[] dist = new long[n];
        int[] parent = new int[n];
        int[] count = new int[n];
        boolean[] inQueue = new boolean[n];

        Arrays.fill(dist, Long.MAX_VALUE / 2);
        Arrays.fill(parent, -1);

        Queue<Integer> queue = new ArrayDeque<>();
        dist[source] = 0;
        queue.offer(source);
        inQueue[source] = true;

        boolean hasNegCycle = false;

        while (!queue.isEmpty()) {
            int u = queue.poll();
            inQueue[u] = false;

            for (Edge e : adj.get(u)) {
                if (dist[u] + e.weight < dist[e.v]) {
                    dist[e.v] = dist[u] + e.weight;
                    parent[e.v] = u;

                    if (!inQueue[e.v]) {
                        queue.offer(e.v);
                        inQueue[e.v] = true;
                        count[e.v]++;
                        if (count[e.v] >= n) {
                            hasNegCycle = true;
                            break;
                        }
                    }
                }
            }
            if (hasNegCycle) break;
        }

        return new Result(hasNegCycle, dist, parent);
    }

    public static void main(String[] args) {
        System.out.println("=== Bellman-Ford and SPFA Demonstration ===");

        int n = 5;
        List<Edge> edges = new ArrayList<>();
        edges.add(new Edge(0, 1, -1));
        edges.add(new Edge(0, 2, 4));
        edges.add(new Edge(1, 2, 3));
        edges.add(new Edge(1, 3, 2));
        edges.add(new Edge(1, 4, 2));
        edges.add(new Edge(3, 2, 5));
        edges.add(new Edge(3, 1, 1));
        edges.add(new Edge(4, 3, -3));

        Result resBF = bellmanFord(n, edges, 0);
        System.out.println("1. Bellman-Ford Negative Cycle Detected: " + resBF.hasNegativeCycle);
        System.out.println("   Distances from source 0: " + Arrays.toString(resBF.dist));

        List<List<Edge>> adj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (Edge e : edges) adj.get(e.u).add(e);

        Result resSPFA = spfa(n, adj, 0);
        System.out.println("\n2. SPFA Negative Cycle Detected: " + resSPFA.hasNegativeCycle);
        System.out.println("   SPFA Distances: " + Arrays.toString(resSPFA.dist));
    }
}
