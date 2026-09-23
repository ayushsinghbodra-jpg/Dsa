/*
 * Learning perspective for DinicsMaxFlow
 *
 * 1. Core idea:
 *    Dinic's algorithm computes the maximum flow from source S to sink T in a network.
 *    Each Edge stores {to, rev, cap, flow}; every addEdge(from, to, cap) call also inserts a
 *    residual reverse edge with capacity 0 so flow can be cancelled later. The FlowNetwork keeps
 *    a level[] array (shortest hop distance from S along residual edges) and a work[] pointer
 *    (the next adjacency slot worth trying). maxFlow() alternates two phases:
 *      - BFS builds the level graph, layer by layer, over edges that still have spare capacity.
 *      - DFS walks only edges that step forward exactly one level, pushing as much flow as the
 *        residual bottleneck allows, while work[] guarantees each dead-end edge is tried once.
 *
 * 2. Why it matters:
 *    - Edmonds-Karp (BFS augmenting paths) is O(V * E^2); Dinic beats it with O(V^2 * E) in general
 *      networks and O(E * sqrt(V)) on unit-capacity / bipartite networks (very common in contest problems).
 *    - The final level[] structure even gives the minimum S-T cut for free: nodes still reachable
 *      from S in the residual graph are the S-side of the cut (min-cut value = max-flow value).
 *    - It is the workhorse behind bipartite matching, project selection, and edge-disjoint path problems.
 *
 * 3. How the code runs (follow maxFlow(0, 5) in main):
 *    - main builds a 6-node graph: source 0 -> {1, 2} (capacity 10 each), plus internal links to sink 5.
 *    - maxFlow() loops: "while bfs(0, 5) succeeds".
 *        * bfs fills level[] via a queue; it only relaxes edges with cap - flow > 0 and unvisited targets.
 *          If the sink is unreachable, no augmenting path exists -> the while loop ends.
 *        * work[] is reset to 0 for the current level graph.
 *        * The inner loop repeatedly calls dfs(0, 5, Long.MAX_VALUE). dfs follows only edges where
 *          level[to] == level[u] + 1, takes the bottleneck min(pushed, cap - flow), increments e.flow,
 *          and decrements the twin edge (e.rev) so residual capacity is updated on both sides. A call
 *          returning 0 means "no more blocking flow"; the for-loop's work[u] index scan prevents that
 *          edge from being re-examined.
 *        * Every successful dfs adds delta to the running flow total.
 *    - After flow stops, minCut(0) does one more residual BFS; visited[] marks the S-side. In main the
 *      output prints max flow (14) and each node's side of the min cut.
 *
 * 4. Time & space complexity:
 *    - At most O(V) phases, each phase O(V * E), so O(V^2 * E) worst case; faster on unit/bipartite nets.
 *    - Space: O(V + E) for the adjacency lists plus O(V) for level[] and work[].
 */

import java.util.*;

/**
 * Dinic's Algorithm for Maximum Network Flow and Minimum Cut.
 *
 * <h2>Core Concept & Invariant</h2>
 * Dinic's algorithm finds the maximum flow from source $S$ to sink $T$ by repeatedly:
 * <ol>
 *   <li><b>Level Graph Construction (BFS):</b> Computes shortest unit distances from source to all reachable vertices in the residual network.</li>
 *   <li><b>Blocking Flow (DFS with Work Pointer):</b> Pushes flow along shortest augmenting paths using a dead-end pointer table ({@code work[u]}), ensuring no edges are explored uselessly twice.</li>
 * </ol>
 *
 * <h2>Max-Flow Min-Cut Theorem:</h2>
 * The maximum flow value equals the capacity of the minimum $S-T$ cut.
 * Vertices reachable from $S$ in the residual graph form the source set $S_{\text{cut}}$.
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>General Networks:</b> &Theta;(V^2 &times; E).</li>
 *   <li><b>Unit Networks / Bipartite Graphs:</b> &Theta;(E &radic;V) - faster than Edmond-Karp.</li>
 *   <li><b>Space:</b> &Theta;(V + E).</li>
 * </ul>
 */
public class DinicsMaxFlow {

    public static class Edge {
        public final int to;
        public final int rev;
        public long cap;
        public long flow;

        public Edge(int to, int rev, long cap) {
            this.to = to;
            this.rev = rev;
            this.cap = cap;
            this.flow = 0;
        }
    }

    public static class FlowNetwork {
        private final int n;
        private final List<List<Edge>> adj;
        private final int[] level;
        private final int[] work;

        public FlowNetwork(int n) {
            this.n = n;
            this.adj = new ArrayList<>(n);
            for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
            this.level = new int[n];
            this.work = new int[n];
        }

        public void addEdge(int from, int to, long cap) {
            Edge a = new Edge(to, adj.get(to).size(), cap);
            Edge b = new Edge(from, adj.get(from).size(), 0); // Residual reverse edge
            adj.get(from).add(a);
            adj.get(to).add(b);
        }

        private boolean bfs(int s, int t) {
            Arrays.fill(level, -1);
            level[s] = 0;
            Queue<Integer> q = new ArrayDeque<>();
            q.offer(s);

            while (!q.isEmpty()) {
                int u = q.poll();
                for (Edge e : adj.get(u)) {
                    if (e.cap - e.flow > 0 && level[e.to] == -1) {
                        level[e.to] = level[u] + 1;
                        q.offer(e.to);
                    }
                }
            }
            return level[t] != -1;
        }

        private long dfs(int u, int t, long pushed) {
            if (u == t || pushed == 0) return pushed;

            for (int i = work[u]; i < adj.get(u).size(); i = ++work[u]) {
                Edge e = adj.get(u).get(i);
                if (level[e.to] == level[u] + 1 && e.cap - e.flow > 0) {
                    long tr = dfs(e.to, t, Math.min(pushed, e.cap - e.flow));
                    if (tr > 0) {
                        e.flow += tr;
                        adj.get(e.to).get(e.rev).flow -= tr;
                        return tr;
                    }
                }
            }
            return 0;
        }

        /** Computes maximum flow from s to t. */
        public long maxFlow(int s, int t) {
            long flow = 0;
            while (bfs(s, t)) {
                Arrays.fill(work, 0);
                while (true) {
                    long delta = dfs(s, t, Long.MAX_VALUE);
                    if (delta == 0) break;
                    flow += delta;
                }
            }
            return flow;
        }

        /** Returns boolean array indicating vertices in S-cut (reachable from s in residual graph). */
        public boolean[] minCut(int s) {
            boolean[] visited = new boolean[n];
            Queue<Integer> q = new ArrayDeque<>();
            visited[s] = true;
            q.offer(s);

            while (!q.isEmpty()) {
                int u = q.poll();
                for (Edge e : adj.get(u)) {
                    if (e.cap - e.flow > 0 && !visited[e.to]) {
                        visited[e.to] = true;
                        q.offer(e.to);
                    }
                }
            }
            return visited;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Dinic's Maximum Flow & Min-Cut Demonstration ===");

        // Graph with 6 nodes (0: Source S, 5: Sink T)
        FlowNetwork fn = new FlowNetwork(6);
        fn.addEdge(0, 1, 10);
        fn.addEdge(0, 2, 10);
        fn.addEdge(1, 2, 2);
        fn.addEdge(1, 3, 4);
        fn.addEdge(1, 4, 8);
        fn.addEdge(2, 4, 9);
        fn.addEdge(3, 5, 10);
        fn.addEdge(4, 5, 10);

        long maxFlow = fn.maxFlow(0, 5);
        System.out.println("1. Max Flow from S(0) to T(5): " + maxFlow + " (Expected: 14)");

        boolean[] inSCut = fn.minCut(0);
        System.out.println("2. Min-Cut Partition (S-side vertices):");
        for (int i = 0; i < 6; i++) {
            System.out.printf("   Node %d: %s%n", i, inSCut[i] ? "S-side" : "T-side");
        }
    }
}
