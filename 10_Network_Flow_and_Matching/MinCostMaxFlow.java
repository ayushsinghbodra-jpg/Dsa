/*
 * Learning perspective for MinCostMaxFlow
 *
 * 1. Core idea:
 *    Combines maximum flow with minimum total cost. Each Edge carries {to, rev, cap, flow, cost};
 *    addEdge also inserts a residual reverse edge with capacity 0 and negated cost (-cost) so pushing
 *    flow back is possible and correctly "undoes" cost. The Network class repeatedly finds the cheapest
 *    (shortest by cost) augmenting path from source to sink in the residual graph using SPFA, then
 *    pushes the bottleneck amount along it. Because every step augments along a minimum-cost path, the
 *    accumulated flow is a minimum-cost flow at every value of flow - this is the Successive Shortest
 *    Path algorithm.
 *
 * 2. Why it matters:
 *    - Plain max flow ignores edge costs; real problems optimize while they transport - shipping goods,
 *      routing with per-unit tolls, and scheduling where each unit of work has a marginal price.
 *    - MinCostMaxFlow is the unified solver for many hard-looking problems (minimum-cost bipartite
 *      matching, min-cost circulations) that reduce to one network.
 *    - SPFA handles negative residual costs gracefully (there are no negative cycles initially, and
 *      reverse-edge construction keeps the invariant after each augmentation).
 *
 * 3. How the code runs (follow minCostMaxFlow(0, 3) in main):
 *    - main builds a 4-node network (0 -> 1, 0 -> 2, 1 -> 2, 1 -> 3, 2 -> 3 with caps/costs).
 *    - The outer while(true) loop runs one SPFA per augmentation:
 *        * dist[] resets to "infinity" (Long.MAX_VALUE / 2), parentNode[] and parentEdge[] to -1.
 *          dist[0] = 0, source enters the queue and inQueue marks it.
 *        * SPFA relaxes every residual edge (cap - flow > 0): if dist[u] + e.cost < dist[e.to], it
 *          records parentNode[e.to] = u and parentEdge[e.to] = index i (where the edge lives in u's list)
 *          and re-queues the target. The queue keeps re-relaxing until no improvement is found.
 *        * If dist[t] is still "infinity", no path exists and the loop breaks.
 *        * The bottleneck push is the min of (cap - flow) over every edge on the recovered path
 *          (walked backward from t to s using parentNode[]/parentEdge[] arrays).
 *        * The second walk applies flow: e.flow += push on the forward edge and the reverse twin
 *          adj.get(v).get(e.rev).flow -= push.
 *        * totalFlow += push and totalCost += push * dist[t] (dist[t] is the path cost).
 *    - main prints totalFlow = 4 and totalCost = 18 for the sample network.
 *
 * 4. Time & space complexity:
 *    - Each shortest-path run is O(V * E) with SPFA (worst case), and there are up to F augmentations,
 *      so O(F * V * E) where F is the max-flow value. Space is O(V + E).
 */

import java.util.*;

/**
 * Minimum Cost Maximum Flow (MCMF) via Successive Shortest Path (SPFA).
 *
 * <h2>Core Concept & Invariant</h2>
 * Finds the flow configuration from source $S$ to sink $T$ that achieves maximum flow while minimizing total cost:
 * <pre>
 *   totalCost = &sum; f(e) &times; cost(e)
 * </pre>
 *
 * <h3>Algorithm:</h3>
 * <ol>
 *   <li>In each step, find the shortest augmenting path from $S$ to $T$ in the residual network with respect to edge costs (using SPFA).</li>
 *   <li>Push the bottleneck capacity along the shortest path.</li>
 *   <li>Update residual capacities and reverse costs ($cost(\text{rev}) = -cost(e)$).</li>
 *   <li>Repeat until no augmenting path exists.</li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time:</b> O(F \times (V \times E)) where F is the maximum flow value.</li>
 *   <li><b>Space:</b> &Theta;(V + E).</li>
 * </ul>
 */
public class MinCostMaxFlow {

    public static class Edge {
        public final int to, rev;
        public long cap, flow, cost;

        public Edge(int to, int rev, long cap, long cost) {
            this.to = to;
            this.rev = rev;
            this.cap = cap;
            this.cost = cost;
            this.flow = 0;
        }
    }

    public static class MCMFResult {
        public final long flow;
        public final long cost;

        public MCMFResult(long flow, long cost) {
            this.flow = flow;
            this.cost = cost;
        }
    }

    public static class Network {
        private final int n;
        private final List<List<Edge>> adj;

        public Network(int n) {
            this.n = n;
            this.adj = new ArrayList<>(n);
            for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        }

        public void addEdge(int from, int to, long cap, long cost) {
            Edge a = new Edge(to, adj.get(to).size(), cap, cost);
            Edge b = new Edge(from, adj.get(from).size(), 0, -cost);
            adj.get(from).add(a);
            adj.get(to).add(b);
        }

        public MCMFResult minCostMaxFlow(int s, int t) {
            long totalFlow = 0;
            long totalCost = 0;

            long[] dist = new long[n];
            int[] parentNode = new int[n];
            int[] parentEdge = new int[n];
            boolean[] inQueue = new boolean[n];
            Queue<Integer> q = new ArrayDeque<>();

            while (true) {
                Arrays.fill(dist, Long.MAX_VALUE / 2);
                Arrays.fill(parentNode, -1);
                dist[s] = 0;
                q.offer(s);
                inQueue[s] = true;

                while (!q.isEmpty()) {
                    int u = q.poll();
                    inQueue[u] = false;

                    for (int i = 0; i < adj.get(u).size(); i++) {
                        Edge e = adj.get(u).get(i);
                        if (e.cap - e.flow > 0 && dist[u] + e.cost < dist[e.to]) {
                            dist[e.to] = dist[u] + e.cost;
                            parentNode[e.to] = u;
                            parentEdge[e.to] = i;

                            if (!inQueue[e.to]) {
                                inQueue[e.to] = true;
                                q.offer(e.to);
                            }
                        }
                    }
                }

                if (dist[t] >= Long.MAX_VALUE / 2) break; // No augmenting path

                // Find bottleneck along path
                long push = Long.MAX_VALUE;
                for (int v = t; v != s; v = parentNode[v]) {
                    int u = parentNode[v];
                    Edge e = adj.get(u).get(parentEdge[v]);
                    push = Math.min(push, e.cap - e.flow);
                }

                // Apply flow
                for (int v = t; v != s; v = parentNode[v]) {
                    int u = parentNode[v];
                    Edge e = adj.get(u).get(parentEdge[v]);
                    e.flow += push;
                    adj.get(v).get(e.rev).flow -= push;
                }

                totalFlow += push;
                totalCost += push * dist[t];
            }

            return new MCMFResult(totalFlow, totalCost);
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Min-Cost Max-Flow (MCMF) Demonstration ===");

        // Network:
        // 0 -> 1 (cap 3, cost 1)
        // 0 -> 2 (cap 2, cost 2)
        // 1 -> 2 (cap 1, cost 1)
        // 1 -> 3 (cap 2, cost 4)
        // 2 -> 3 (cap 2, cost 2)
        Network net = new Network(4);
        net.addEdge(0, 1, 3, 1);
        net.addEdge(0, 2, 2, 2);
        net.addEdge(1, 2, 1, 1);
        net.addEdge(1, 3, 2, 4);
        net.addEdge(2, 3, 2, 2);

        MCMFResult res = net.minCostMaxFlow(0, 3);
        System.out.println("1. Max Flow from 0 to 3: " + res.flow + " (Expected: 4)");
        System.out.println("2. Total Minimum Cost:   " + res.cost + " (Expected: 18)");
    }
}
