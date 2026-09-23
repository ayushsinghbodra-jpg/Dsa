/*
 * Learning perspective for PushRelabelAlgorithm
 *
 * 1. Core idea:
 *    Instead of searching for one s-t path at a time (like augmenting-path algorithms), push-relabel
 *    works locally: it saturates edges out of the source to create a preflow, then repeatedly
 *    "pushes" excess toward the sink and "relabels" (raises heights) vertices that are stuck until
 *    all excess is drained into the sink or back toward the source. The state lives in three matrices /
 *    arrays: capacity[u][v] (original capacities), flow[u][v] (signed current flow, so flow[v][u] = -flow
 *    implicitly), excess[u] (flow into u minus flow out of u), and height[u]. The height function obeys
 *    height[u] = height[v] + 1 on pushed edges, which is what guarantees monotone progress: a vertex
 *    can only push to a neighbor exactly one level below it.
 *
 * 2. Why it matters:
 *    - Generic push-relabel is O(V^3), beating Edmonds-Karp's O(V * E^2) on dense graphs, and the
 *      highest-label variant reaches O(V^2 * sqrt(E)). In practice push-relabel is one of the fastest
 *      max-flow algorithms, so it powers high-performance planarity / network solvers.
 *    - The preflow + height idea is also the foundation of algorithms for minimum cuts and circulations.
 *
 * 3. How the code runs (follow maxFlow(0, 5) in main):
 *    - main creates a 6-node graph with capacities mirroring the Dinic demo (0 -> 1/2 of 10, ... -> 5).
 *    - maxFlow(0, 5) sets height[s] = n (source dominates everything) and a huge excess on s so the
 *      first pushes are unconstrained. The initial preflow saturates every outgoing edge of the source
 *      via push(0, v), which sends min(excess[0], capacity - flow) into v.
 *    - Every vertex that now holds excess (and is not s or t) is enqueued (FIFO order).
 *    - The main while loop drains the queue:
 *        * For vertex u, it scans all v and, whenever residual capacity exists AND height[u] == height[v] + 1,
 *          performs push(u, v): transfer send = min(excess[u], capacity[u][v] - flow[u][v]), update both
 *          the forward and reverse flow entries, and reduce/increase excess accordingly. If v picked up
 *          excess and is an internal vertex, it is enqueued.
 *        * If u still has excess after every neighbor, no push was possible -> relabel(u) raises height[u]
 *          to 1 + min height of any residual neighbor, then u is re-enqueued for another attempt.
 *    - The loop ends when every queue item is resolved. All remaining excess that could not be forwarded
 *      has flowed back to the source; the amount that reached the sink is excess[t], which is returned
 *      as the max-flow value (14 in main).
 *
 * 4. Time & space complexity:
 *    - FIFO/generic push-relabel runs in O(V^3) time; space is O(V^2) for the two n x n matrices plus
 *      O(V) for excess[] and height[] (an adjacency-list version uses O(V + E)).
 */

import java.util.*;

/**
 * Push-Relabel (Preflow-Push) Maximum Network Flow Algorithm.
 *
 * <h2>Core Concept & Invariant</h2>
 * Push-Relabel algorithms maintain a <b>preflow</b> (flow into a vertex can exceed flow out, creating an <b>excess</b> $e[u]$)
 * and a <b>height function</b> $h[u]$ that satisfies $h[u] \le h[v] + 1$ for all residual edges $(u, v)$.
 *
 * <h3>Two Local Operations:</h3>
 * <ol>
 *   <li><b>Push(u, v):</b> When $e[u] > 0$, $(u, v)$ is residual, and $h[u] = h[v] + 1$. Push $\min(e[u], c(u, v) - f(u, v))$ flow.</li>
 *   <li><b>Relabel(u):</b> When $e[u] > 0$ and no push is possible to any residual neighbor, raise $h[u] = 1 + \min_{(u, v) \in E_f} h[v]$.</li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>FIFO / Generic Push-Relabel:</b> &Theta;(V^3).</li>
 *   <li><b>Highest-Label Push-Relabel:</b> &Theta;(V^2 &radic;E).</li>
 *   <li><b>Space:</b> &Theta;(V + E).</li>
 * </ul>
 */
public class PushRelabelAlgorithm {

    public static class PushRelabelFlow {
        private final int n;
        private final long[][] capacity;
        private final long[][] flow;
        private final long[] excess;
        private final int[] height;

        public PushRelabelFlow(int n) {
            this.n = n;
            this.capacity = new long[n][n];
            this.flow = new long[n][n];
            this.excess = new long[n];
            this.height = new int[n];
        }

        public void addEdge(int u, int v, long cap) {
            capacity[u][v] += cap;
        }

        private void push(int u, int v) {
            long send = Math.min(excess[u], capacity[u][v] - flow[u][v]);
            flow[u][v] += send;
            flow[v][u] -= send;
            excess[u] -= send;
            excess[v] += send;
        }

        private void relabel(int u) {
            int minHeight = Integer.MAX_VALUE / 2;
            for (int v = 0; v < n; v++) {
                if (capacity[u][v] - flow[u][v] > 0) {
                    minHeight = Math.min(minHeight, height[v]);
                }
            }
            if (minHeight < Integer.MAX_VALUE / 2) {
                height[u] = minHeight + 1;
            }
        }

        public long maxFlow(int s, int t) {
            height[s] = n;
            excess[s] = Long.MAX_VALUE / 2;

            // Initial preflow: saturate all edges out of source s
            for (int v = 0; v < n; v++) {
                if (capacity[s][v] > 0) {
                    push(s, v);
                }
            }

            Queue<Integer> queue = new ArrayDeque<>();
            boolean[] inQueue = new boolean[n];
            for (int i = 0; i < n; i++) {
                if (i != s && i != t && excess[i] > 0) {
                    queue.offer(i);
                    inQueue[i] = true;
                }
            }

            while (!queue.isEmpty()) {
                int u = queue.poll();
                inQueue[u] = false;

                // Try pushing to neighbors
                for (int v = 0; v < n && excess[u] > 0; v++) {
                    if (capacity[u][v] - flow[u][v] > 0 && height[u] == height[v] + 1) {
                        push(u, v);
                        if (v != s && v != t && !inQueue[v] && excess[v] > 0) {
                            queue.offer(v);
                            inQueue[v] = true;
                        }
                    }
                }

                if (excess[u] > 0) {
                    relabel(u);
                    queue.offer(u);
                    inQueue[u] = true;
                }
            }

            return excess[t];
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Push-Relabel Max Flow Demonstration ===");

        PushRelabelFlow pr = new PushRelabelFlow(6);
        pr.addEdge(0, 1, 10);
        pr.addEdge(0, 2, 10);
        pr.addEdge(1, 2, 2);
        pr.addEdge(1, 3, 4);
        pr.addEdge(1, 4, 8);
        pr.addEdge(2, 4, 9);
        pr.addEdge(3, 5, 10);
        pr.addEdge(4, 5, 10);

        long maxFlow = pr.maxFlow(0, 5);
        System.out.println("Max Flow from 0 to 5 via Push-Relabel: " + maxFlow + " (Expected: 14)");
    }
}
