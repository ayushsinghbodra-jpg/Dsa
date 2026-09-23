/*
 * Learning perspective for TreeDp
 *
 * 1. Core idea:
 *    The file demonstrates tree rerooting: computing, for EVERY node, the sum of
 *    distances to all other nodes in O(N). Two DFS passes over the adjacency list
 *    suffice. Pass 1 (dfs1) is bottom-up and fills two arrays per node:
 *      subtreeSize[u] = number of nodes in u's subtree,
 *      inDist[u]     = sum of distances from u to every node in its own subtree
 *                       = sum over children v of (inDist[v] + subtreeSize[v])
 *    (each child's subtree distance is shifted one edge further away from u).
 *    Pass 2 (dfs2) is top-down rerooting:
 *      totalDist[v] = totalDist[u] - subtreeSize[v] + (n - subtreeSize[v])
 *    i.e. when the root moves from u to child v, all nodes in v's subtree come one
 *    step closer (-subtreeSize[v]) while the remaining n - subtreeSize[v] nodes go
 *    one step further (+(n - subtreeSize[v])).
 *
 * 2. Why it matters:
 *    Re-running a shortest-distance sum separately for each of N roots is O(N^2)
 *    and fails for N up to 2*10^5. Rerooting reuses the parent's already-computed
 *    answer and adjusts only the boundary between v's subtree and everything else in
 *    O(1) per edge, so the whole computation is two O(N) DFS passes. The pattern is
 *    reused for "max distance to any node", "sum of distances to all leaves", and
 *    every all-roots tree problem.
 *
 * 3. How the code runs:
 *    - The solver builds an undirected adjacency list and solve(1) triggers
 *      dfs1(1, 0) first. dfs1 recurses into each child before merging:
 *      subtreeSize[u] starts at 1, inDist[u] at 0, and for each child v it adds
 *      subtreeSize[v] to the size and inDist[v] + subtreeSize[v] to the distance sum.
 *    - totalDist[root] = inDist[root] (for the root the whole tree is its subtree,
 *      so the "downward" answer is complete), then dfs2(1, 0) applies the rerooting
 *      formula to every child v and recurses down. For the 6-node tree in main the
 *      printed values are each node's total distance sum.
 *    - Each edge is visited exactly twice (once per DFS pass) and each visit does
 *      O(1) work, so the overall runtime is linear in N.
 *
 * 4. Time & space complexity:
 *    - Time: strictly O(N) --- two DFS passes over the N-1 edges.
 *    - Space: O(N) for the adjacency list plus subtreeSize/inDist/totalDist arrays.
 */

import java.util.*;

/**
 * Tree Dynamic Programming & Tree Rerooting Technique.
 *
 * <h2>1. Maximum Weight Independent Set on Tree</h2>
 * <ul>
 *   <li>{@code dp[u][0]}: max weight in subtree {@code u} when {@code u} is NOT included.
 *       <pre>dp[u][0] = &sum; max(dp[v][0], dp[v][1])</pre>
 *   </li>
 *   <li>{@code dp[u][1]}: max weight in subtree {@code u} when {@code u} IS included.
 *       <pre>dp[u][1] = weight[u] + &sum; dp[v][0]</pre>
 *   </li>
 * </ul>
 *
 * <h2>2. Tree Rerooting Technique (All-Pairs Tree DP in O(N))</h2>
 * <ul>
 *   <li>Computes the sum of distances from <b>every node to all other nodes</b> in the tree.</li>
 *   <li><b>Pass 1 (Bottom-up DFS):</b> Computes subtree size {@code size[u]} and subtree distance sum {@code inDist[u]}.</li>
 *   <li><b>Pass 2 (Top-down Rerooting DFS):</b> When moving root from parent {@code u} to child {@code v}:
 *       <pre>totalDist[v] = totalDist[u] - size[v] + (N - size[v])</pre>
 *   </li>
 * </ul>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time:</b> &Theta;(N) strictly two DFS passes.</li>
 *   <li><b>Space:</b> &Theta;(N).</li>
 * </ul>
 */
public class TreeDp {

    public static class TreeRerootingSolver {
        private final int n;
        private final List<List<Integer>> adj;
        private final int[] subtreeSize;
        private final long[] inDist;
        private final long[] totalDist;

        public TreeRerootingSolver(int n) {
            this.n = n;
            this.adj = new ArrayList<>(n + 1);
            for (int i = 0; i <= n; i++) adj.add(new ArrayList<>());
            this.subtreeSize = new int[n + 1];
            this.inDist = new long[n + 1];
            this.totalDist = new long[n + 1];
        }

        public void addEdge(int u, int v) {
            adj.get(u).add(v);
            adj.get(v).add(u);
        }

        public void solve(int root) {
            // Pass 1: Bottom-up
            dfs1(root, 0);

            // Pass 2: Top-down rerooting
            totalDist[root] = inDist[root];
            dfs2(root, 0);
        }

        private void dfs1(int u, int p) {
            subtreeSize[u] = 1;
            inDist[u] = 0;

            for (int v : adj.get(u)) {
                if (v != p) {
                    dfs1(v, u);
                    subtreeSize[u] += subtreeSize[v];
                    inDist[u] += inDist[v] + subtreeSize[v];
                }
            }
        }

        private void dfs2(int u, int p) {
            for (int v : adj.get(u)) {
                if (v != p) {
                    // Moving root from u to v:
                    // Nodes in v's subtree get 1 step closer (-size[v])
                    // All other (N - size[v]) nodes get 1 step further (+(N - size[v]))
                    totalDist[v] = totalDist[u] - subtreeSize[v] + (n - subtreeSize[v]);
                    dfs2(v, u);
                }
            }
        }

        public long[] getTotalDistances() {
            return totalDist;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Tree DP & Rerooting Technique Demonstration ===");

        // Tree: 1 - 2, 1 - 3, 2 - 4, 2 - 5, 3 - 6
        int n = 6;
        TreeRerootingSolver solver = new TreeRerootingSolver(n);
        solver.addEdge(1, 2);
        solver.addEdge(1, 3);
        solver.addEdge(2, 4);
        solver.addEdge(2, 5);
        solver.addEdge(3, 6);
        solver.solve(1);

        long[] ans = solver.getTotalDistances();
        System.out.println("Sum of distances from every node to all other nodes (computed in O(N)):");
        for (int i = 1; i <= n; i++) {
            System.out.printf("  Node %d: Total Distance Sum = %d%n", i, ans[i]);
        }
    }
}
