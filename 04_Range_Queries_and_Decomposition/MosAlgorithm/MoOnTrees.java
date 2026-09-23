/*
 * Learning perspective for MoOnTrees
 *
 * 1. Core idea:
 *    Mo's algorithm answers range queries offline by reordering them so two sliding
 *    pointers move as little as possible. On trees, a path between u and v is first
 *    flattened into a 2N-length Euler tour: dfs() records entry in[u] and exit out[u]
 *    into the euler[] array. For each path query, if u is an ancestor of v the path is
 *    exactly the nodes appearing an odd number of times in [in[u], in[v]]; otherwise it
 *    is the odd-frequency nodes in [out[u], in[v]] plus lca(u, v). The solver keeps
 *    freq[] per value and inPath[] per node; toggling a node
 *    (inPath[node] = !inPath[node]) flips its value's contribution to distinctCount
 *    in O(1).
 *
 * 2. Why it matters:
 *    A naive per-query DFS over a tree path is O(N) each. Flattening turns a path
 *    query into a range query, and reordering with block decomposition gives
 *    O((N + Q) * sqrt(N)) total work - fast enough for competitive problems about
 *    distinct values on many tree paths. Binary lifting (up[][], getLca) makes
 *    ancestor checks and LCA computation O(log N).
 *
 * 3. Step-by-step walkthrough:
 *    - main() builds the tree 1-2, 1-3, 2-4, 2-5 with values {0,10,20,10,20,30},
 *      then preprocess(1) runs dfs(1, 1, 0) to fill in[], out[], euler[], depth[],
 *      and the binary-lifting table up[][], tracking the timer on entry and exit.
 *    - solveDistinctValuesOnPaths picks blockSize = 2n/sqrt(q), and for each path
 *      query swaps so in[u] <= in[v], computes lca = getLca(u, v), then maps the path
 *      to (in[u], in[v]) with lca field 0 when lca == u, or (out[u], in[v], lca)
 *      otherwise. TreeQuery.compareTo sorts by (block, r) with the snake alternation.
 *    - Pointers curL=1, curR=0 slide to each query's [l, r]; every step toggles the
 *      node at euler[curL/curR]: if inPath[node] was true, decrement freq[value] and
 *      shrink distinctCount when it reaches 0, otherwise increment; then flip inPath[node].
 *    - The answer is distinctCount, plus +1 when tq.lca != 0 and the LCA's value
 *      currently has freq 0 (the LCA node is not inside the interval). Results are
 *      written to ans[tq.id], giving {2, 2, 3} for the three demo paths.
 *
 * 4. Time & space complexity:
 *    - O((N + Q) * sqrt(N)) time for the Mo phase (amortized pointer moves over the
 *      sorted queries), plus O(log N) per LCA in query preprocessing.
 *    - Space: O(N log N) for the up[] table plus O(N + Q) for euler/freq/answers.
 */

import java.util.*;

/**
 * Mo's Algorithm on Trees (Path Queries via Euler Tour Flattening).
 *
 * <h2>Core Concept & Invariant</h2>
 * To answer path queries between node {@code u} and node {@code v} on a tree using Mo's algorithm:
 * <ol>
 *   <li>Flatten the tree into an array of length 2N using Euler Tour (recording entry {@code in[u]} and exit {@code out[u]}).</li>
 *   <li>Assume {@code in[u] <= in[v]}:
 *     <ul>
 *       <li><b>Case 1 (u is ancestor of v):</b> The path contains all nodes that appear an <i>odd</i> number of times
 *           in the range {@code [in[u], in[v]]}.</li>
 *       <li><b>Case 2 (u is not ancestor of v):</b> The path contains nodes with odd frequencies in {@code [out[u], in[v]]}
 *           <b>plus</b> the LCA node {@code lca(u, v)}.</li>
 *     </ul>
 *   </li>
 *   <li>Toggling a node's inclusion takes O(1) by maintaining a boolean {@code inPath[node]} array.</li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time Complexity:</b> O((N + Q) &radic;N)</li>
 *   <li><b>Space Complexity:</b> &Theta;(N + Q)</li>
 * </ul>
 */
public class MoOnTrees {

    public static class TreeMoSolver {
        private final int n;
        private final List<List<Integer>> adj;
        private final int[] values;
        private final int[] in, out, euler;
        private final int[][] up;
        private final int[] depth;
        private int timer = 0;
        private final int maxLog;

        public TreeMoSolver(int n, int[] values) {
            this.n = n;
            this.values = values;
            this.adj = new ArrayList<>(n + 1);
            for (int i = 0; i <= n; i++) adj.add(new ArrayList<>());
            this.in = new int[n + 1];
            this.out = new int[n + 1];
            this.euler = new int[2 * n + 2];
            this.maxLog = (int) (Math.log(n + 1) / Math.log(2)) + 2;
            this.up = new int[maxLog][n + 1];
            this.depth = new int[n + 1];
        }

        public void addEdge(int u, int v) {
            adj.get(u).add(v);
            adj.get(v).add(u);
        }

        public void preprocess(int root) {
            timer = 0;
            dfs(root, root, 0);
        }

        private void dfs(int u, int p, int d) {
            up[0][u] = p;
            depth[u] = d;
            for (int i = 1; i < maxLog; i++) {
                up[i][u] = up[i - 1][up[i - 1][u]];
            }
            in[u] = ++timer;
            euler[timer] = u;

            for (int v : adj.get(u)) {
                if (v != p) dfs(v, u, d + 1);
            }

            out[u] = ++timer;
            euler[timer] = u;
        }

        public int getLca(int u, int v) {
            if (depth[u] < depth[v]) { int t = u; u = v; v = t; }
            for (int i = maxLog - 1; i >= 0; i--) {
                if (depth[u] - (1 << i) >= depth[v]) u = up[i][u];
            }
            if (u == v) return u;
            for (int i = maxLog - 1; i >= 0; i--) {
                if (up[i][u] != up[i][v]) {
                    u = up[i][u];
                    v = up[i][v];
                }
            }
            return up[0][u];
        }

        public int[] solveDistinctValuesOnPaths(int[][] pathQueries) {
            int q = pathQueries.length;
            int blockSize = Math.max(1, (int) (2 * n / Math.sqrt(Math.max(1, q))));

            class TreeQuery implements Comparable<TreeQuery> {
                int id, l, r, lca, block;
                TreeQuery(int id, int l, int r, int lca) {
                    this.id = id; this.l = l; this.r = r; this.lca = lca;
                    this.block = l / blockSize;
                }
                public int compareTo(TreeQuery o) {
                    if (this.block != o.block) return Integer.compare(this.block, o.block);
                    return (this.block % 2 == 1) ? Integer.compare(this.r, o.r) : Integer.compare(o.r, this.r);
                }
            }

            TreeQuery[] tQueries = new TreeQuery[q];
            for (int i = 0; i < q; i++) {
                int u = pathQueries[i][0];
                int v = pathQueries[i][1];
                if (in[u] > in[v]) { int t = u; u = v; v = t; }
                int lca = getLca(u, v);
                if (lca == u) {
                    tQueries[i] = new TreeQuery(i, in[u], in[v], 0);
                } else {
                    tQueries[i] = new TreeQuery(i, out[u], in[v], lca);
                }
            }
            Arrays.sort(tQueries);

            int maxVal = 100000;
            int[] freq = new int[maxVal + 1];
            boolean[] inPath = new boolean[n + 1];
            int distinctCount = 0;
            int[] ans = new int[q];

            int curL = 1, curR = 0;

            for (TreeQuery tq : tQueries) {
                while (curL > tq.l) {
                    curL--;
                    int node = euler[curL];
                    int val = values[node];
                    if (inPath[node]) {
                        if (--freq[val] == 0) distinctCount--;
                    } else {
                        if (++freq[val] == 1) distinctCount++;
                    }
                    inPath[node] = !inPath[node];
                }
                while (curR < tq.r) {
                    curR++;
                    int node = euler[curR];
                    int val = values[node];
                    if (inPath[node]) {
                        if (--freq[val] == 0) distinctCount--;
                    } else {
                        if (++freq[val] == 1) distinctCount++;
                    }
                    inPath[node] = !inPath[node];
                }
                while (curL < tq.l) {
                    int node = euler[curL];
                    int val = values[node];
                    if (inPath[node]) {
                        if (--freq[val] == 0) distinctCount--;
                    } else {
                        if (++freq[val] == 1) distinctCount++;
                    }
                    inPath[node] = !inPath[node];
                    curL++;
                }
                while (curR > tq.r) {
                    int node = euler[curR];
                    int val = values[node];
                    if (inPath[node]) {
                        if (--freq[val] == 0) distinctCount--;
                    } else {
                        if (++freq[val] == 1) distinctCount++;
                    }
                    inPath[node] = !inPath[node];
                    curR--;
                }

                // If LCA is not ancestor, include LCA separately
                int curAns = distinctCount;
                if (tq.lca != 0) {
                    int lcaVal = values[tq.lca];
                    if (freq[lcaVal] == 0) curAns++;
                }
                ans[tq.id] = curAns;
            }

            return ans;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Mo's Algorithm on Trees Demonstration ===");

        // Tree: 1 - 2, 1 - 3, 2 - 4, 2 - 5
        // Node values: 1:10, 2:20, 3:10, 4:20, 5:30
        int n = 5;
        int[] values = {0, 10, 20, 10, 20, 30};
        TreeMoSolver solver = new TreeMoSolver(n, values);
        solver.addEdge(1, 2);
        solver.addEdge(1, 3);
        solver.addEdge(2, 4);
        solver.addEdge(2, 5);
        solver.preprocess(1);

        int[][] pathQueries = {
            {4, 5}, // Path 4 -> 2 -> 5 (values 20, 20, 30) -> distinct: 2
            {3, 4}, // Path 3 -> 1 -> 2 -> 4 (values 10, 10, 20, 20) -> distinct: 2
            {3, 5}  // Path 3 -> 1 -> 2 -> 5 (values 10, 10, 20, 30) -> distinct: 3
        };

        int[] results = solver.solveDistinctValuesOnPaths(pathQueries);
        System.out.println("Distinct values on paths: " + Arrays.toString(results) + " (Expected: [2, 2, 3])");
    }
}
