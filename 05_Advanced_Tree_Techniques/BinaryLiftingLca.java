/*
 * Learning perspective for BinaryLiftingLca
 *
 * 1. Core idea:
 *    Binary lifting precomputes a 2D table up[k][u] = the 2^k-th ancestor of node u.
 *    up[0][u] is the direct parent, and up[k][u] = up[k-1][ up[k-1][u] ] (two
 *    2^(k-1) jumps make one 2^k jump). This turns "walk up one node at a time"
 *    into "jump by powers of two", so any distance is handled in O(log n) steps
 *    by reading the bits of the distance. The TreeLifting class also keeps a
 *    parallel maxWeight[k][u] table so it can report the maximum edge weight on
 *    a path (via queryMaxToAncestor), and the depth[] array to measure distances.
 *
 * 2. Why it matters:
 *    Naively walking up parent pointers costs O(depth) = O(n) per query (n^2 on
 *    a chain). Binary lifting answers LCA, k-th ancestor, path distance, and path
 *    max-weight queries in O(log n) each after O(n log n) preprocessing. LCA is a
 *    building block for tree path queries, tree DP on paths, and many competitive
 *    programming problems.
 *
 * 3. Step-by-step "how the code runs":
 *    Build phase: main() calls preprocess(1), which runs dfs(). For each node u the
 *    DFS sets depth[u], up[0][u], maxWeight[0][u], then fills up[k][u] and
 *    maxWeight[k][u] for all k using the already-computed ancestor tables. It then
 *    recurses into every child except the parent, so each node is visited once.
 *    Query phase:
 *      - getKthAncestor(u, k): checks the bits of k from high to low and walks
 *        up[i][u] only for set bits.
 *      - getLca(u,v): first lifts the deeper node up until both depths match
 *        (loop condition depth[u] - (1<<i) >= depth[v]), then jumps both nodes
 *        together only when their 2^i-th ancestors differ, finally returning
 *        up[0][u]. This leaves u and v directly below the LCA.
 *      - queryMaxEdgeOnPath uses getLca + queryMaxToAncestor twice, combining the
 *        max weights on each leg. getDistance combines depths with the LCA.
 *
 * 4. Time & space complexity:
 *    Preprocessing: O(n log n) time (n nodes * maxLog levels), O(n log n) space
 *    for the up[][] and maxWeight[][] tables. Each query (k-th ancestor, LCA,
 *    path max) is O(log n). getDistance is O(log n) dominated by the LCA call.
 */

import java.util.*;

/**
 * Binary Lifting: LCA, K-th Ancestor, and Path Queries on Trees.
 *
 * <h2>Core Concept & Invariant</h2>
 * Binary Lifting precomputes a 2D table {@code up[k][u]} representing the {@code 2^k}-th ancestor
 * of node {@code u}.
 * <pre>
 *   up[0][u] = parent[u]
 *   up[k][u] = up[k - 1][up[k - 1][u]]
 * </pre>
 * Any distance D can be decomposed into binary powers (bits).
 *
 * <h2>Queries Supported:</h2>
 * <ol>
 *   <li><b>K-th Ancestor of u:</b> Jump up in O(log n) steps.</li>
 *   <li><b>LCA(u, v):</b> Equalize depths using binary jumps, then jump together to find the node immediately below LCA.</li>
 *   <li><b>Path Distance:</b> {@code dist(u, v) = depth[u] + depth[v] - 2 * depth[lca(u, v)]}.</li>
 *   <li><b>Path Max / Min Weight:</b> Extends binary lifting table with {@code maxEdge[k][u]}.</li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Preprocessing Time:</b> &Theta;(n log n)</li>
 *   <li><b>Query Time:</b> &Theta;(log n) per LCA / K-th ancestor / path max query.</li>
 *   <li><b>Space Complexity:</b> &Theta;(n log n)</li>
 * </ul>
 */
public class BinaryLiftingLca {

    public static class TreeLifting {
        private final int n;
        private final int maxLog;
        private final List<List<int[]>> adj; // {neighbor, weight}
        private final int[][] up;
        private final int[][] maxWeight;
        private final int[] depth;

        public TreeLifting(int n) {
            this.n = n;
            this.maxLog = (int) (Math.log(n) / Math.log(2)) + 2;
            this.adj = new ArrayList<>(n + 1);
            for (int i = 0; i <= n; i++) adj.add(new ArrayList<>());
            this.up = new int[maxLog][n + 1];
            this.maxWeight = new int[maxLog][n + 1];
            this.depth = new int[n + 1];
        }

        public void addEdge(int u, int v, int weight) {
            adj.get(u).add(new int[]{v, weight});
            adj.get(v).add(new int[]{u, weight});
        }

        public void preprocess(int root) {
            dfs(root, root, 0, 0);
        }

        private void dfs(int u, int p, int d, int edgeWeightToP) {
            depth[u] = d;
            up[0][u] = p;
            maxWeight[0][u] = edgeWeightToP;

            for (int k = 1; k < maxLog; k++) {
                int midNode = up[k - 1][u];
                up[k][u] = up[k - 1][midNode];
                maxWeight[k][u] = Math.max(maxWeight[k - 1][u], maxWeight[k - 1][midNode]);
            }

            for (int[] edge : adj.get(u)) {
                int v = edge[0];
                int w = edge[1];
                if (v != p) {
                    dfs(v, u, d + 1, w);
                }
            }
        }

        /** Returns the k-th ancestor of node u (or root if k >= depth[u]). */
        public int getKthAncestor(int u, int k) {
            for (int i = maxLog - 1; i >= 0; i--) {
                if (((k >> i) & 1) != 0) {
                    u = up[i][u];
                }
            }
            return u;
        }

        /** Returns Lowest Common Ancestor of u and v in O(log n). */
        public int getLca(int u, int v) {
            if (depth[u] < depth[v]) { int t = u; u = v; v = t; }

            // 1. Equalize depth
            for (int i = maxLog - 1; i >= 0; i--) {
                if (depth[u] - (1 << i) >= depth[v]) {
                    u = up[i][u];
                }
            }
            if (u == v) return u;

            // 2. Binary jump upwards together
            for (int i = maxLog - 1; i >= 0; i--) {
                if (up[i][u] != up[i][v]) {
                    u = up[i][u];
                    v = up[i][v];
                }
            }
            return up[0][u];
        }

        /** Returns the maximum edge weight on the unique simple path between u and v in O(log n). */
        public int queryMaxEdgeOnPath(int u, int v) {
            int lca = getLca(u, v);
            return Math.max(queryMaxToAncestor(u, depth[u] - depth[lca]),
                            queryMaxToAncestor(v, depth[v] - depth[lca]));
        }

        private int queryMaxToAncestor(int u, int steps) {
            int res = 0;
            for (int i = maxLog - 1; i >= 0; i--) {
                if (((steps >> i) & 1) != 0) {
                    res = Math.max(res, maxWeight[i][u]);
                    u = up[i][u];
                }
            }
            return res;
        }

        public int getDistance(int u, int v) {
            return depth[u] + depth[v] - 2 * depth[getLca(u, v)];
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Binary Lifting (LCA & Path Queries) Demonstration ===");

        // Tree structure:
        //       1
        //     /   \ (wt=7)
        //   2       3
        //  / \ (wt=4)
        // 4   5
        TreeLifting tree = new TreeLifting(5);
        tree.addEdge(1, 2, 5);
        tree.addEdge(1, 3, 7);
        tree.addEdge(2, 4, 3);
        tree.addEdge(2, 5, 4);
        tree.preprocess(1);

        System.out.println("1. LCA(4, 5): " + tree.getLca(4, 5) + " (Expected: 2)");
        System.out.println("2. LCA(4, 3): " + tree.getLca(4, 3) + " (Expected: 1)");
        System.out.println("3. 2nd ancestor of node 4: " + tree.getKthAncestor(4, 2) + " (Expected: 1)");
        System.out.println("4. Path Distance between 4 and 3: " + tree.getDistance(4, 3) + " edges");
        System.out.println("5. Max edge weight on path 4 -> 3: " + tree.queryMaxEdgeOnPath(4, 3) + " (Expected: 7 [path 4-2(3), 2-1(5), 1-3(7)])");
    }
}
