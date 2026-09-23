/*
 * Learning perspective for SccTarjanAndKosaraju
 *
 * 1. Core idea:
 *    A strongly connected component (SCC) is a maximal set of directed-graph vertices where
 *    every vertex can reach every other vertex by following edges. This file implements the
 *    two classic linear-time SCC hunters: Tarjan (one DFS pass maintaining tin[u] / low[u] and
 *    an explicit stack, popping a component whenever low[u] == tin[u]) and Kosaraju (two DFS
 *    passes: order nodes by finishing time, then re-DFS on the reversed graph to collect SCCs).
 *
 * 2. Why it matters:
 *    - SCCs tell you where flow can circulate and condense any directed graph into a DAG; that
 *      condensation is the launching pad for the TwoSat solver in this folder, dominator and
 *      dataflow analysis in compilers, and community detection in social graphs.
 *    - Naive all-pairs reachability is O(V * (V + E)); both implementations here run in O(V + E).
 *
 * 3. Step-by-step walk-through:
 *    1) Tarjan: the TarjanSCC constructor loops over all nodes with tin -1 and calls dfs(i).
 *       dfs(u) sets tin[u] = low[u] = ++timer, pushes u onto the stack, and for each neighbour v
 *       either recurses (tin[v] == -1) then pulls low[u] = min(low[u], low[v]), or treats a
 *       stack-resident v as a back edge (low[u] = min(low[u], tin[v])). When low[u] == tin[u],
 *       u roots an SCC: pop everything down to u into a component and add it to sccs.
 *    2) Kosaraju: dfs1 marks visited and pushes nodes onto the order Deque AFTER finishing them
 *       (finishing-time order). A transpose revAdj is built by reversing each edge (revAdj.get(v)
 *       .add(u)). Pass 2 pops order tops and, for each unvisited one, dfs2 over the transpose
 *       collects an entire SCC -- the reverse finishing order guarantees maximal components.
 *    3) main() runs both on 0->2, 2->1, 1->0 (one SCC {0,1,2}) plus 0->3, 3->4 (singletons {3},
 *       {4}); both algorithms should print the same grouping.
 *
 * 4. Time & space complexity:
 *    - Tarjan: O(V + E) time, O(V) auxiliary (stack + tin/low/inStack) besides the graph.
 *    - Kosaraju: O(V + E) time, O(V + E) space because it materialises the transpose graph.
 */

import java.util.*;

/**
 * Strongly Connected Components (SCC): Tarjan's Algorithm & Kosaraju's Algorithm.
 *
 * <h2>1. Tarjan's Algorithm (Single DFS Pass)</h2>
 * <ul>
 *   <li>Maintains {@code tin[u]} (discovery time), {@code low[u]} (lowest discovery time reachable via subtree / back-edges),
 *       and an explicit stack containing visited nodes in current SCC candidate components.</li>
 *   <li>When {@code low[u] == tin[u]}, {@code u} is the root of an SCC. Pop all nodes from stack down to {@code u}.</li>
 * </ul>
 *
 * <h2>2. Kosaraju's Algorithm (Two DFS Passes)</h2>
 * <ul>
 *   <li><b>Pass 1:</b> DFS on original graph, recording nodes by finishing time into a stack.</li>
 *   <li><b>Pass 2:</b> Transpose graph (reverse all directed edges). DFS from stack tops extracts SCCs.</li>
 * </ul>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time Complexity:</b> &Theta;(V + E) linear time.</li>
 *   <li><b>Space Complexity:</b> &Theta;(V + E).</li>
 * </ul>
 */
public class SccTarjanAndKosaraju {

    public static class TarjanSCC {
        private final int n;
        private final List<List<Integer>> adj;
        private final int[] tin, low;
        private final boolean[] inStack;
        private final Deque<Integer> stack;
        private final List<List<Integer>> sccs;
        private int timer = 0;

        public TarjanSCC(int n, List<List<Integer>> adj) {
            this.n = n;
            this.adj = adj;
            this.tin = new int[n];
            this.low = new int[n];
            this.inStack = new boolean[n];
            this.stack = new ArrayDeque<>();
            this.sccs = new ArrayList<>();
            Arrays.fill(tin, -1);

            for (int i = 0; i < n; i++) {
                if (tin[i] == -1) {
                    dfs(i);
                }
            }
        }

        private void dfs(int u) {
            tin[u] = low[u] = ++timer;
            stack.push(u);
            inStack[u] = true;

            for (int v : adj.get(u)) {
                if (tin[v] == -1) {
                    dfs(v);
                    low[u] = Math.min(low[u], low[v]);
                } else if (inStack[v]) {
                    low[u] = Math.min(low[u], tin[v]);
                }
            }

            if (low[u] == tin[u]) {
                List<Integer> component = new ArrayList<>();
                while (true) {
                    int node = stack.pop();
                    inStack[node] = false;
                    component.add(node);
                    if (node == u) break;
                }
                sccs.add(component);
            }
        }

        public List<List<Integer>> getSCCs() {
            return sccs;
        }
    }

    public static class KosarajuSCC {
        public static List<List<Integer>> findSCCs(int n, List<List<Integer>> adj) {
            boolean[] visited = new boolean[n];
            Deque<Integer> order = new ArrayDeque<>();

            // Pass 1: Order by finishing time
            for (int i = 0; i < n; i++) {
                if (!visited[i]) {
                    dfs1(i, adj, visited, order);
                }
            }

            // Build transpose graph
            List<List<Integer>> revAdj = new ArrayList<>(n);
            for (int i = 0; i < n; i++) revAdj.add(new ArrayList<>());
            for (int u = 0; u < n; u++) {
                for (int v : adj.get(u)) {
                    revAdj.get(v).add(u);
                }
            }

            // Pass 2: Extract SCCs from transposed graph
            Arrays.fill(visited, false);
            List<List<Integer>> sccs = new ArrayList<>();

            while (!order.isEmpty()) {
                int u = order.pop();
                if (!visited[u]) {
                    List<Integer> component = new ArrayList<>();
                    dfs2(u, revAdj, visited, component);
                    sccs.add(component);
                }
            }

            return sccs;
        }

        private static void dfs1(int u, List<List<Integer>> adj, boolean[] visited, Deque<Integer> order) {
            visited[u] = true;
            for (int v : adj.get(u)) {
                if (!visited[v]) dfs1(v, adj, visited, order);
            }
            order.push(u);
        }

        private static void dfs2(int u, List<List<Integer>> revAdj, boolean[] visited, List<Integer> component) {
            visited[u] = true;
            component.add(u);
            for (int v : revAdj.get(u)) {
                if (!visited[v]) dfs2(v, revAdj, visited, component);
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Strongly Connected Components (Tarjan & Kosaraju) Demonstration ===");

        // Graph:
        // 0 -> 2, 2 -> 1, 1 -> 0 (SCC: {0, 1, 2})
        // 0 -> 3, 3 -> 4 (SCCs: {3}, {4})
        int n = 5;
        List<List<Integer>> adj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        adj.get(0).add(2); adj.get(2).add(1); adj.get(1).add(0);
        adj.get(0).add(3); adj.get(3).add(4);

        TarjanSCC tarjan = new TarjanSCC(n, adj);
        System.out.println("1. Tarjan SCCs:   " + tarjan.getSCCs());

        List<List<Integer>> kosaraju = KosarajuSCC.findSCCs(n, adj);
        System.out.println("2. Kosaraju SCCs: " + kosaraju);
    }
}
