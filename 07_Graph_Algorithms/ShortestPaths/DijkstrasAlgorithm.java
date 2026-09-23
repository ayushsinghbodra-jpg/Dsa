/*
 * Learning perspective for DijkstrasAlgorithm
 *
 * 1. Core idea:
 *    Dijkstra computes single-source shortest paths when every edge weight is non-negative. It
 *    keeps dist[] (best known cost) and parent[] (previous hop on the best path), and a
 *    PriorityQueue<NodeDist> that always hands back the unsettled vertex with the smallest dist.
 *    Because all weights are >= 0, the moment a node is polled its distance is FINAL and every
 *    outgoing edge is eligible to relax its neighbours (dist[u] + e.weight < dist[e.to]).
 *
 * 2. Why it matters:
 *    - It is the standard for GPS/navigation, network routing protocols (OSPF), and any weighted
 *      graph with no negative edges; heap-based Dijkstra is O((V + E) log V) against O(V^2) naive.
 *    - The stale-entry guard `if (d > dist[u]) continue;` is THE competitive-programming pattern
 *      for heap Dijkstra, and parent[] reconstruction is the canonical path-printing technique.
 *
 * 3. Step-by-step walk-through:
 *    1) main() builds the directed edge list (0-1:4, 0-2:2, 2-1:1, 1-3:5, 2-3:8, 2-4:10, 3-4:2);
 *       note how 0 -> 2 -> 1 costs 2 + 1 = 3, beating the direct edge 0 -> 1 of 4.
 *    2) dijkstra(adj, source) fills dist[] with Long.MAX_VALUE and parent[] with -1, sets
 *       dist[source] = 0, pushes NodeDist(source, 0), and enters the PQ loop.
 *    3) Each iteration polls the cheapest NodeDist(top). If top.d > dist[top.u] it is a stale
 *       entry from an older, worse estimate -- skip it. Otherwise scan adj.get(u); whenever
 *       dist[u] + e.weight improves dist[e.to], update dist, set parent[e.to] = u, and push the
 *       new NodeDist(e.to, dist[e.to]).
 *    4) The returned DijkstraResult bundles the settled dist[] and parent[]. reconstructPath
 *       walks parent[] backwards from the target, addFirst-ing each hop so the LinkedList holds
 *       the path source -> ... -> target (empty if the node is unreachable, dist == MAX_VALUE).
 *
 * 4. Time & space complexity:
 *    - O((V + E) log V) with a binary heap (every edge can trigger one heap insert).
 *    - O(V + E) space: dist[]/parent[] plus up to O(E) NodeDist entries in the PQ.
 */

import java.util.*;

/**
 * Dijkstra's Single-Source Shortest Path Algorithm with Path Reconstruction.
 *
 * <h2>Core Concept & Invariant</h2>
 * Dijkstra's algorithm finds the shortest path from a starting node to all other nodes in a weighted graph
 * with <b>non-negative edge weights</b>.
 *
 * <p><b>Greedy Choice Property:</b> At each step, extract the unvisited vertex {@code u} with minimum distance {@code dist[u]}.
 * Since all edge weights are non-negative, this distance is guaranteed to be optimal.</p>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time Complexity:</b> &Theta;((V + E) log V) with PriorityQueue / Binary Heap.</li>
 *   <li><b>Space Complexity:</b> &Theta;(V + E).</li>
 * </ul>
 */
public class DijkstrasAlgorithm {

    public static class Edge {
        public final int to, weight;
        public Edge(int to, int weight) { this.to = to; this.weight = weight; }
    }

    public static class DijkstraResult {
        public final long[] dist;
        public final int[] parent;

        public DijkstraResult(long[] dist, int[] parent) {
            this.dist = dist;
            this.parent = parent;
        }

        public List<Integer> reconstructPath(int target) {
            if (dist[target] == Long.MAX_VALUE) return Collections.emptyList();
            LinkedList<Integer> path = new LinkedList<>();
            for (int at = target; at != -1; at = parent[at]) {
                path.addFirst(at);
            }
            return path;
        }
    }

    private static class NodeDist implements Comparable<NodeDist> {
        final int u;
        final long d;
        NodeDist(int u, long d) { this.u = u; this.d = d; }
        public int compareTo(NodeDist o) { return Long.compare(this.d, o.d); }
    }

    /** Computes shortest paths from source to all vertices. */
    public static DijkstraResult dijkstra(List<List<Edge>> adj, int source) {
        int n = adj.size();
        long[] dist = new long[n];
        int[] parent = new int[n];
        Arrays.fill(dist, Long.MAX_VALUE);
        Arrays.fill(parent, -1);

        PriorityQueue<NodeDist> pq = new PriorityQueue<>();
        dist[source] = 0;
        pq.offer(new NodeDist(source, 0));

        while (!pq.isEmpty()) {
            NodeDist top = pq.poll();
            int u = top.u;
            long d = top.d;

            if (d > dist[u]) continue; // Stale queue entry

            for (Edge e : adj.get(u)) {
                if (dist[u] + e.weight < dist[e.to]) {
                    dist[e.to] = dist[u] + e.weight;
                    parent[e.to] = u;
                    pq.offer(new NodeDist(e.to, dist[e.to]));
                }
            }
        }

        return new DijkstraResult(dist, parent);
    }

    public static void main(String[] args) {
        System.out.println("=== Dijkstra's Shortest Path Demonstration ===");

        int n = 5;
        List<List<Edge>> adj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());

        adj.get(0).add(new Edge(1, 4));
        adj.get(0).add(new Edge(2, 2));
        adj.get(2).add(new Edge(1, 1));
        adj.get(1).add(new Edge(3, 5));
        adj.get(2).add(new Edge(3, 8));
        adj.get(2).add(new Edge(4, 10));
        adj.get(3).add(new Edge(4, 2));

        DijkstraResult res = dijkstra(adj, 0);

        System.out.println("Shortest distances from source 0:");
        for (int i = 0; i < n; i++) {
            System.out.printf("  To Node %d: Distance = %d, Path = %s%n", i, res.dist[i], res.reconstructPath(i));
        }
        // Expected:
        // Node 0: dist 0, path [0]
        // Node 1: dist 3 (0 -> 2 -> 1), path [0, 2, 1]
        // Node 2: dist 2 (0 -> 2), path [0, 2]
        // Node 3: dist 8 (0 -> 2 -> 1 -> 3), path [0, 2, 1, 3]
        // Node 4: dist 10 (0 -> 2 -> 1 -> 3 -> 4), path [0, 2, 1, 3, 4]
    }
}
