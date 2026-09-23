/*
 * Learning perspective for BiconnectedComponents
 *
 * 1. Core idea:
 *    Where BridgesAndArticulationPoints found cut structures, this file decomposes the graph
 *    into maximal 2-vertex-connected blocks (BCCs) that may share only articulation points. The
 *    same Tarjan DFS (tin[], low[]) runs, but the key detail is a Deque<Edge> stack: whenever a
 *    subtree is cut off from its parent (low[v] >= tin[u]), every edge popped off the stack down
 *    to the tree edge (u, v) forms exactly ONE biconnected component.
 *
 * 2. Why it matters:
 *    - Network/transport design groups routers or roads into redundant clusters: inside one
 *      block any single vertex can fail and connectivity survives (there is no cut vertex inside).
 *    - BCCs power the block-cut tree used for 2-vertex-connectivity queries and certain tree-DP
 *      problems; detection is linear O(V + E), so large graphs are tractable.
 *
 * 3. Step-by-step walk-through:
 *    1) main() builds triangle 0-1-2-0 plus the path 1-3-4, so we expect three blocks: the
 *       triangle {0,1,2}, the bridge edge (1,3), and the single edge (3,4).
 *    2) findBiconnectedComponents(...) sets up tin[] = -1, low[], the Edge stack, a
 *       List<List<Edge>> bccs result, and an int[] timer. Each unvisited root calls dfs(i, -1, ...)
 *       and afterwards the caller flushes any remaining edges on the stack as a trailing block.
 *    3) dfs(u, p, ...) sets tin[u] = low[u] = ++timer, then scans adj.get(u):
 *       - v == p: skip.
 *       - Already visited (tin[v] != -1): back edge; relax low[u] and, only when tin[v] < tin[u],
 *         push Edge(u, v) so each undirected edge lands on the stack exactly once.
 *       - Not visited: push the tree edge (u, v), recurse into v, pull up low[u] = min(low[u],
 *         low[v]). If low[v] >= tin[u], pop edges until (u, v) is popped; that whole batch is one
 *         complete BCC appended to bccs.
 *    4) main() prints the discovered blocks; on this graph they should come out as the triangle
 *       and the two single bridge edges.
 *
 * 4. Time & space complexity:
 *    - O(V + E) time (single Tarjan DFS; each edge pushed and popped at most once).
 *    - O(V + E) space: adjacency list, tin[]/low[], and the edge stack.
 */

import java.util.*;

/**
 * Biconnected Components (BCC / 2-Vertex-Connected Components) and Block-Cut Tree.
 *
 * <h2>Core Concept & Invariant</h2>
 * A 2-vertex-connected graph has no articulation points (remains connected after removing any single vertex).
 * Every connected undirected graph can be uniquely decomposed into maximal 2-vertex-connected subgraphs (blocks)
 * joined at articulation points (cut vertices).
 *
 * <h2>Algorithm:</h2>
 * Uses a stack of edges during Tarjan's DFS. Whenever {@code low[v] >= tin[u]}, all edges popped from
 * the stack down to edge {@code (u, v)} form a distinct Biconnected Component.
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time:</b> &Theta;(V + E) linear time.</li>
 *   <li><b>Space:</b> &Theta;(V + E).</li>
 * </ul>
 */
public class BiconnectedComponents {

    public static class Edge {
        public final int u, v;
        public Edge(int u, int v) { this.u = u; this.v = v; }
        public String toString() { return String.format("(%d-%d)", u, v); }
    }

    public static List<List<Edge>> findBiconnectedComponents(int n, List<List<Integer>> adj) {
        int[] tin = new int[n];
        int[] low = new int[n];
        Arrays.fill(tin, -1);

        Deque<Edge> stack = new ArrayDeque<>();
        List<List<Edge>> bccs = new ArrayList<>();
        int[] timer = {0};

        for (int i = 0; i < n; i++) {
            if (tin[i] == -1) {
                dfs(i, -1, adj, tin, low, stack, bccs, timer);
                // Flush any remaining edges for this connected component
                if (!stack.isEmpty()) {
                    List<Edge> bcc = new ArrayList<>();
                    while (!stack.isEmpty()) bcc.add(stack.pop());
                    bccs.add(bcc);
                }
            }
        }

        return bccs;
    }

    private static void dfs(int u, int p, List<List<Integer>> adj, int[] tin, int[] low,
                            Deque<Edge> stack, List<List<Edge>> bccs, int[] timer) {
        tin[u] = low[u] = ++timer[0];

        for (int v : adj.get(u)) {
            if (v == p) continue;

            if (tin[v] != -1) {
                // Back-edge
                low[u] = Math.min(low[u], tin[v]);
                if (tin[v] < tin[u]) {
                    stack.push(new Edge(u, v));
                }
            } else {
                // Tree-edge
                stack.push(new Edge(u, v));
                dfs(v, u, adj, tin, low, stack, bccs, timer);
                low[u] = Math.min(low[u], low[v]);

                if (low[v] >= tin[u]) {
                    List<Edge> bcc = new ArrayList<>();
                    while (true) {
                        Edge e = stack.pop();
                        bcc.add(e);
                        if (e.u == u && e.v == v) break;
                    }
                    bccs.add(bcc);
                }
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Biconnected Components (BCC) Demonstration ===");

        // Graph:
        // Triangle 0-1-2-0, Bridge 1-3, Edge 3-4
        int n = 5;
        List<List<Integer>> adj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        adj.get(0).add(1); adj.get(1).add(0);
        adj.get(1).add(2); adj.get(2).add(1);
        adj.get(2).add(0); adj.get(0).add(2);
        adj.get(1).add(3); adj.get(3).add(1);
        adj.get(3).add(4); adj.get(4).add(3);

        List<List<Edge>> bccs = findBiconnectedComponents(n, adj);
        System.out.println("Discovered " + bccs.size() + " Biconnected Components (Blocks):");
        for (int i = 0; i < bccs.size(); i++) {
            System.out.printf("  Block %d: %s%n", i + 1, bccs.get(i));
        }
    }
}
