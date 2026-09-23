/*
 * Learning perspective for ZeroOneBfs
 *
 * 1. Core idea:
 *    When every edge weight is exactly 0 or 1, only two "distance classes" exist, so Dijkstra's
 *    heap is overkill. A Deque<Integer> keeps the frontier sorted by distance for free: relaxing
 *    a 0-weight edge pushes its target to the FRONT (addFirst -- same distance layer as the
 *    popped node), and relaxing a 1-weight edge pushes to the BACK (addLast -- exactly one layer
 *    deeper). This makes BFS generalised to two weight classes, running in strictly linear time.
 *
 * 2. Why it matters:
 *    - Cost structures like "free moves + paid moves" abound: toggling a switch, buying a token,
 *      riding a shortcut escalator, upgrading a grid cell. 0-1 BFS solves all of them in O(V + E)
 *      instead of Dijkstra's O((V + E) log V).
 *    - It is a recurring trick in competitive-programming grid problems with 0/1 costs.
 *
 * 3. Step-by-step walk-through:
 *    1) main() graphs 5 nodes and marks 1->3 and 3->4 as 0-weight shortcuts; the important one,
 *       1->3, lets node 3 be reached at cost 1 (0->1, then free) instead of 2 via 0->2->3.
 *    2) zeroOneBfs(adj, source) fills dist[] with Integer.MAX_VALUE, sets dist[source] = 0, and
 *       seeds the deque with addFirst(source).
 *    3) Loop: pollFirst() gives the node with the best unsettled distance. For each outgoing
 *       Edge e, if dist[u] + e.weight improves dist[e.to], update it and push e.to with addFirst
 *       when e.weight == 0, addLast otherwise.
 *    4) The addFirst/addLast discipline guarantees the deque front always holds the smallest
 *       distance, so a node is popped exactly once with its final answer -- no re-processing, just
 *       like plain BFS. Expected output: Node1 = 1, Node2 = 1, Node3 = 1, Node4 = 1.
 *
 * 4. Time & space complexity:
 *    - O(V + E) time: every vertex popped once, every edge relaxed once.
 *    - O(V + E) space: dist[] plus the deque (worst case O(V) entries).
 */

import java.util.*;

/**
 * 0-1 BFS: Shortest Path on Graphs with Edge Weights in {0, 1}.
 *
 * <h2>Core Concept & Invariant</h2>
 * When edges have weights only 0 or 1, standard Dijkstra's O((V + E) log V) is suboptimal.
 * Instead, use a <b>Double-Ended Queue (Deque)</b>:
 * <ul>
 *   <li>If traversing an edge of weight <b>0</b>: push to the <b>front</b> of the deque ({@code addFirst}).</li>
 *   <li>If traversing an edge of weight <b>1</b>: push to the <b>back</b> of the deque ({@code addLast}).</li>
 * </ul>
 *
 * <p>This guarantees that elements in the deque are always sorted by distance at all times!</p>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time Complexity:</b> &Theta;(V + E) - strictly linear time!</li>
 *   <li><b>Space Complexity:</b> &Theta;(V + E).</li>
 * </ul>
 */
public class ZeroOneBfs {

    public static class Edge {
        public final int to, weight;
        public Edge(int to, int weight) { this.to = to; this.weight = weight; }
    }

    public static int[] zeroOneBfs(List<List<Edge>> adj, int source) {
        int n = adj.size();
        int[] dist = new int[n];
        Arrays.fill(dist, Integer.MAX_VALUE);

        Deque<Integer> deque = new ArrayDeque<>();
        dist[source] = 0;
        deque.addFirst(source);

        while (!deque.isEmpty()) {
            int u = deque.pollFirst();

            for (Edge e : adj.get(u)) {
                if (dist[u] + e.weight < dist[e.to]) {
                    dist[e.to] = dist[u] + e.weight;
                    if (e.weight == 0) {
                        deque.addFirst(e.to); // 0-cost edge: highest priority
                    } else {
                        deque.addLast(e.to);  // 1-cost edge: standard priority
                    }
                }
            }
        }

        return dist;
    }

    public static void main(String[] args) {
        System.out.println("=== 0-1 BFS Linear-Time Shortest Path Demonstration ===");

        // Graph with 0/1 weights
        int n = 5;
        List<List<Edge>> adj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());

        adj.get(0).add(new Edge(1, 1));
        adj.get(0).add(new Edge(2, 1));
        adj.get(1).add(new Edge(3, 0)); // 0-weight shortcut
        adj.get(2).add(new Edge(3, 1));
        adj.get(3).add(new Edge(4, 0));

        int[] dist = zeroOneBfs(adj, 0);

        System.out.println("Shortest distances from node 0 (computed in O(V+E)):");
        for (int i = 0; i < n; i++) {
            System.out.printf("  To Node %d: Distance = %d%n", i, dist[i]);
        }
        // Expected: Node 0: 0, Node 1: 1, Node 2: 1, Node 3: 1, Node 4: 1
    }
}
