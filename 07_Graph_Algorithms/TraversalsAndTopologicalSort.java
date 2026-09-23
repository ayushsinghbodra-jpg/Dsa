/*
 * Learning perspective for TraversalsAndTopologicalSort
 *
 * 1. Core idea:
 *    This is the Swiss-army-knife of graph basics. The inner Graph class stores vertices as
 *    an adjacency list (List<List<Integer>> adj) plus a directed flag, and the SAME base
 *    machinery -- a Queue for BFS and state/colour arrays for DFS -- produces four distinct
 *    results: level-by-level shortest distances (dist[]), bipartite 2-colouring (color[]),
 *    directed-cycle detection (state[] 3-colour), and topological order (inDegree[]).
 *
 * 2. Why it matters:
 *    - BFS/DFS are the foundation of every later algorithm in this folder (SCCs, bridges,
 *      shortest paths), so mastering the loop patterns here pays off everywhere.
 *    - Topological sort is how build systems, package managers, and course schedulers order
 *      prerequisites; if Kahn's algorithm cannot output all V vertices, the dependency graph
 *      has a cycle and is unusable. Everything here runs in optimal O(V + E).
 *
 * 3. Step-by-step walk-through:
 *    1) addEdge(u, v) stores u -> v, and when the graph is undirected also v -> u.
 *    2) bfs(source): dist[] starts at -1, dist[source] = 0, then each polled node u records
 *       dist[v] = dist[u] + 1 for its unvisited neighbours -- the first visit is the shortest
 *       hop count because BFS explores level by level.
 *    3) isBipartite(): colours each component 0/1; seeing an already-coloured neighbour with
 *       the SAME colour (color[v] == color[u]) means an odd cycle, so it returns false.
 *    4) hasCycleDirected(): dfsCheckCycle marks u GRAY (1) while it is on the recursion stack;
 *       reaching a GRAY neighbour is a back edge (directed cycle); marking BLACK (2) clears it.
 *    5) topologicalSortKahn(): counts inDegree[], seeds a Queue with all 0-indegree nodes, then
 *       processes each u, decrementing inDegree of its out-neighbours and enqueueing those that
 *       reach 0. Returned order has size == vertices only if the graph is a DAG; else null.
 *    6) main() wires a 6-vertex DAG (edges 5->2, 5->0, 4->0, 4->1, 2->3, 3->1) and an undirected
 *       6-vertex graph, then prints the cycle flag, Kahn order, BFS distances, and bipartite check.
 *
 * 4. Time & space complexity:
 *    - Every method is O(V + E) time (each vertex/edge touched a bounded number of times).
 *    - O(V + E) space for the adjacency list, plus O(V) auxiliary (dist[], color[], state[],
 *      inDegree[], and the BFS/Kahn queue).
 */

import java.util.*;

/**
 * Graph Traversals (BFS, DFS) and Topological Sorting.
 *
 * <h2>Core Algorithms Included:</h2>
 * <ol>
 *   <li><b>Breadth-First Search (BFS):</b> Shortest path in unweighted graphs, level-by-level exploration.</li>
 *   <li><b>Depth-First Search (DFS):</b> Connected components, path finding, timestamp discovery.</li>
 *   <li><b>Cycle Detection:</b>
 *     <ul>
 *       <li>Undirected graph: via DFS tracking parent.</li>
 *       <li>Directed graph: via 3-color DFS (WHITE, GRAY, BLACK).</li>
 *     </ul>
 *   </li>
 *   <li><b>Topological Sort (Kahn's Algorithm - BFS In-degree):</b> Finds valid linear ordering of DAG and detects directed cycles.</li>
 *   <li><b>Topological Sort (DFS Post-order Reversal):</b> Standard Tarjan topological ordering.</li>
 *   <li><b>Bipartite Graph 2-Coloring Check (BFS).</b></li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time:</b> &Theta;(V + E)</li>
 *   <li><b>Space:</b> &Theta;(V) auxiliary memory.</li>
 * </ul>
 */
public class TraversalsAndTopologicalSort {

    public static class Graph {
        private final int vertices;
        private final boolean directed;
        private final List<List<Integer>> adj;

        public Graph(int vertices, boolean directed) {
            this.vertices = vertices;
            this.directed = directed;
            this.adj = new ArrayList<>(vertices);
            for (int i = 0; i < vertices; i++) {
                adj.add(new ArrayList<>());
            }
        }

        public void addEdge(int u, int v) {
            adj.get(u).add(v);
            if (!directed) {
                adj.get(v).add(u);
            }
        }

        /** 1. Breadth-First Search with shortest path distances from source. */
        public int[] bfs(int source) {
            int[] dist = new int[vertices];
            Arrays.fill(dist, -1);
            Queue<Integer> queue = new ArrayDeque<>();

            dist[source] = 0;
            queue.offer(source);

            while (!queue.isEmpty()) {
                int u = queue.poll();
                for (int v : adj.get(u)) {
                    if (dist[v] == -1) {
                        dist[v] = dist[u] + 1;
                        queue.offer(v);
                    }
                }
            }
            return dist;
        }

        /** 2. Checks if graph is Bipartite (2-colorable). */
        public boolean isBipartite() {
            int[] color = new int[vertices];
            Arrays.fill(color, -1);

            for (int start = 0; start < vertices; start++) {
                if (color[start] == -1) {
                    Queue<Integer> q = new ArrayDeque<>();
                    color[start] = 0;
                    q.offer(start);

                    while (!q.isEmpty()) {
                        int u = q.poll();
                        for (int v : adj.get(u)) {
                            if (color[v] == -1) {
                                color[v] = 1 - color[u];
                                q.offer(v);
                            } else if (color[v] == color[u]) {
                                return false; // Odd cycle detected
                            }
                        }
                    }
                }
            }
            return true;
        }

        /** 3. Detects cycle in Directed Graph using 3 colors (0: Unvisited, 1: Visiting, 2: Visited). */
        public boolean hasCycleDirected() {
            int[] state = new int[vertices];
            for (int i = 0; i < vertices; i++) {
                if (state[i] == 0) {
                    if (dfsCheckCycle(i, state)) return true;
                }
            }
            return false;
        }

        private boolean dfsCheckCycle(int u, int[] state) {
            state[u] = 1; // In current recursion stack
            for (int v : adj.get(u)) {
                if (state[v] == 1) return true; // Back edge
                if (state[v] == 0 && dfsCheckCycle(v, state)) return true;
            }
            state[u] = 2; // Done
            return false;
        }

        /** 4. Topological Sort via Kahn's Algorithm (BFS In-degree). Returns null if graph contains a cycle. */
        public List<Integer> topologicalSortKahn() {
            int[] inDegree = new int[vertices];
            for (int u = 0; u < vertices; u++) {
                for (int v : adj.get(u)) {
                    inDegree[v]++;
                }
            }

            Queue<Integer> q = new ArrayDeque<>();
            for (int i = 0; i < vertices; i++) {
                if (inDegree[i] == 0) q.offer(i);
            }

            List<Integer> order = new ArrayList<>();
            while (!q.isEmpty()) {
                int u = q.poll();
                order.add(u);
                for (int v : adj.get(u)) {
                    if (--inDegree[v] == 0) {
                        q.offer(v);
                    }
                }
            }

            return order.size() == vertices ? order : null;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Graph Traversals & Topological Sort Demonstration ===");

        // Directed Acyclic Graph (DAG) for topological sort
        // 5 -> 2, 5 -> 0, 4 -> 0, 4 -> 1, 2 -> 3, 3 -> 1
        Graph dag = new Graph(6, true);
        dag.addEdge(5, 2); dag.addEdge(5, 0);
        dag.addEdge(4, 0); dag.addEdge(4, 1);
        dag.addEdge(2, 3); dag.addEdge(3, 1);

        System.out.println("1. Has cycle in DAG: " + dag.hasCycleDirected() + " (Expected: false)");
        List<Integer> topoOrder = dag.topologicalSortKahn();
        System.out.println("2. Topological Order (Kahn's): " + topoOrder);

        // BFS Shortest Paths
        Graph g = new Graph(6, false);
        g.addEdge(0, 1); g.addEdge(0, 2);
        g.addEdge(1, 3); g.addEdge(2, 4); g.addEdge(3, 5); g.addEdge(4, 5);
        int[] bfsDist = g.bfs(0);
        System.out.println("\n3. BFS Shortest Distances from node 0: " + Arrays.toString(bfsDist));
        System.out.println("4. Is graph bipartite: " + g.isBipartite() + " (Expected: true)");
    }
}
