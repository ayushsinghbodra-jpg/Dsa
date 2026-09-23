/*
 * Learning perspective for VirtualTree
 *
 * 1. Core idea:
 *    When only k nodes of a large tree matter, a virtual tree keeps just those
 *    query nodes and the LCAs between consecutive ones (sorted by tin[]), giving
 *    at most 2k-1 vertices. preprocess() runs one DFS that fills tin[], tout[],
 *    depth[] and the binary-lifting table up[][]; getLca and isAncestor use those.
 *    buildVirtualTree sorts the query nodes by tin, then uses a monotonic stack
 *    (the growing rightmost path of the virtual tree). For each node u it computes
 *    lca = getLca(stack[top], u), pops ancestors from the stack while
 *    depth[stack[top-1]] > depth[lca], and links lca to the popped node; then it
 *    pushes u. The final while-loop drains the stack, linking each node to the one
 *    below it. Returns stack[0], the virtual tree root.
 *
 * 2. Why it matters:
 *    Running a tree algorithm on k query nodes right on the full N-node tree costs
 *    O(N) per batch. A virtual tree compresses the whole relevant structure to
 *    O(k) nodes so the per-batch algorithm costs O(k log k) to build plus whatever
 *    you do on the compressed tree. Classic uses: sum of distances from a set of
 *    special nodes, DP over marked nodes, and many "special nodes" problems on
 *    large planted trees.
 *
 * 3. Step-by-step "how the code runs":
 *    main() builds a perfect binary tree (1 with children 2,3; 2 has 4,5; 3 has
 *    6,7) and preprocesses from root 1. For subset {4,5,7} (tins 3,4,7 in DFS
 *    order), buildVirtualTree sorts and starts stack = [4]. For u=5: lca(4,5)=2;
 *    clear vTree[2]; since lca != stack[0]=4, the inner pops and links cause
 *    vTree[2]=[4] and stack becomes [2,5]. For u=7: lca(5,7)=1; depth[stack[top-1]=2]
 *    (depth 1) > depth[1]=0, so link vTree[2]=[5], pop; then 2 != 1, so link
 *    vTree[1]=[2] and stack = [1,7]. Finally the drain link vTree[1]=[7]. The
 *    virtual tree is 1 -> {2,7}, 2 -> {4,5}: exactly the query nodes plus LCAs 1,2.
 *
 * 4. Time & space complexity:
 *    Preprocessing is O(N log N) (DFS + building up[][]), and each LCA is O(log N).
 *    Building one virtual tree is O(k log k) for the sort plus O(k) stack work, and
 *    it uses O(k) extra space for the stack and cleared adjacency lists. vTree is an
 *    O(N) container reused across queries.
 */

import java.util.*;

/**
 * Virtual Tree (Auxiliary / Compressed Tree for Subset Queries).
 *
 * <h2>Core Concept & Invariant</h2>
 * When querying a small subset of {@code k} nodes on a large tree of size {@code N}, building the full tree
 * is too slow (O(N)). The <b>Virtual Tree</b> preserves only the {@code k} query nodes and their mutual LCAs,
 * creating a compressed tree of at most {@code 2k - 1} vertices in <b>O(k log k)</b> time.
 *
 * <h3>Construction Algorithm using Monotonic Stack:</h3>
 * <ol>
 *   <li>Sort the {@code k} query nodes by DFS entry timestamp ({@code tin}).</li>
 *   <li>Maintain a stack representing the current path in the virtual tree.</li>
 *   <li>For each node {@code u}:
 *     <ul>
 *       <li>Compute {@code l = lca(stack.peek(), u)}.</li>
 *       <li>Pop stack until the top is an ancestor of {@code l}, adding virtual tree edges.</li>
 *       <li>If {@code l} is not on stack, push {@code l} and link.</li>
 *       <li>Push {@code u} onto stack.</li>
 *     </ul>
 *   </li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Tree Preprocessing:</b> &Theta;(N log N) for LCA/DFS timestamps.</li>
 *   <li><b>Virtual Tree Build:</b> &Theta;(k log k) per query set.</li>
 *   <li><b>Space Complexity:</b> O(N) global, O(k) per query.</li>
 * </ul>
 */
public class VirtualTree {

    public static class VirtualTreeBuilder {
        private final int n;
        private final List<List<Integer>> adj;
        private final int[] tin, tout, depth;
        private final int[][] up;
        private final int maxLog;
        private int timer = 0;

        // Virtual tree adjacency list
        private final List<List<Integer>> vTree;

        public VirtualTreeBuilder(int n) {
            this.n = n;
            this.adj = new ArrayList<>(n + 1);
            this.vTree = new ArrayList<>(n + 1);
            for (int i = 0; i <= n; i++) {
                adj.add(new ArrayList<>());
                vTree.add(new ArrayList<>());
            }
            this.tin = new int[n + 1];
            this.tout = new int[n + 1];
            this.depth = new int[n + 1];
            this.maxLog = (int) (Math.log(n + 1) / Math.log(2)) + 2;
            this.up = new int[maxLog][n + 1];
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
            tin[u] = ++timer;
            depth[u] = d;
            up[0][u] = p;
            for (int i = 1; i < maxLog; i++) {
                up[i][u] = up[i - 1][up[i - 1][u]];
            }
            for (int v : adj.get(u)) {
                if (v != p) dfs(v, u, d + 1);
            }
            tout[u] = timer;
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

        public boolean isAncestor(int u, int v) {
            return tin[u] <= tin[v] && tout[u] >= tout[v];
        }

        /**
         * Builds the virtual tree for the subset of nodes and returns the root of the virtual tree.
         * The adjacency list {@code vTree} contains the directed tree edges.
         */
        public int buildVirtualTree(List<Integer> queryNodes) {
            if (queryNodes.isEmpty()) return 0;

            // 1. Sort by DFS entry time
            List<Integer> nodes = new ArrayList<>(queryNodes);
            nodes.sort(Comparator.comparingInt(u -> tin[u]));

            // Clear virtual tree for reused nodes
            for (int u : nodes) vTree.get(u).clear();

            int[] stack = new int[2 * nodes.size() + 5];
            int top = 0;
            stack[top] = nodes.get(0);

            for (int i = 1; i < nodes.size(); i++) {
                int u = nodes.get(i);
                int lca = getLca(stack[top], u);
                vTree.get(lca).clear();

                if (lca != stack[top]) {
                    while (top > 0 && depth[stack[top - 1]] > depth[lca]) {
                        vTree.get(stack[top - 1]).add(stack[top]);
                        top--;
                    }
                    if (top > 0 && stack[top - 1] == lca) {
                        vTree.get(lca).add(stack[top]);
                        top--;
                    } else {
                        vTree.get(lca).add(stack[top]);
                        stack[top] = lca;
                    }
                }
                stack[++top] = u;
            }

            while (top > 0) {
                vTree.get(stack[top - 1]).add(stack[top]);
                top--;
            }

            return stack[0];
        }

        public List<List<Integer>> getVirtualTreeAdj() {
            return vTree;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Virtual Tree (Auxiliary Compressed Tree) Demonstration ===");

        // Tree:
        //       1
        //     /   \
        //    2     3
        //   / \   / \
        //  4   5 6   7
        int n = 7;
        VirtualTreeBuilder vtb = new VirtualTreeBuilder(n);
        vtb.addEdge(1, 2); vtb.addEdge(1, 3);
        vtb.addEdge(2, 4); vtb.addEdge(2, 5);
        vtb.addEdge(3, 6); vtb.addEdge(3, 7);
        vtb.preprocess(1);

        // Query subset: {4, 5, 7}
        List<Integer> subset = Arrays.asList(4, 5, 7);
        int vRoot = vtb.buildVirtualTree(subset);
        System.out.println("Query subset: " + subset);
        System.out.println("Virtual Tree Root: " + vRoot + " (Expected: 1, mutual LCA of 4,5 and 7)");

        List<List<Integer>> vAdj = vtb.getVirtualTreeAdj();
        System.out.println("Virtual Tree Edges:");
        for (int u = 1; u <= n; u++) {
            for (int v : vAdj.get(u)) {
                System.out.printf("  %d -> %d%n", u, v);
            }
        }
    }
}
