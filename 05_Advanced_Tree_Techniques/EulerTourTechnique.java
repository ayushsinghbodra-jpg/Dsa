/*
 * Learning perspective for EulerTourTechnique
 *
 * 1. Core idea:
 *    A DFS assigns each node u a tin[u] (entry timestamp) and tout[u] (exit
 *    timestamp), stored by the dfs() method. Because DFS finishes a node's whole
 *    subtree before leaving it, the subtree of u is exactly the contiguous range
 *    [tin[u], tout[u]]. The tourOrder[] array maps each timestamp back to its node.
 *    That invariant turns "sum/update all nodes in a subtree" into "sum/update an
 *    interval of an array", which the Fenwick tree bit[] handles via addBit and
 *    queryBit (prefix sums). isAncestor(u, v) is then just the O(1) check
 *    tin[u] <= tin[v] && tout[u] >= tout[v].
 *
 * 2. Why it matters:
 *    Without this, subtree queries cost O(size of subtree), which is O(n^2) total
 *    in the worst case. Flattening makes each subtree one interval, so with a
 *    Fenwick/segment tree a subtree sum query or single-node update is O(log n).
 *    The ancestor check collapses to O(1). These are the building blocks of many
 *    tree problems (subtree updates, LCA helpers, path queries via HLD).
 *
 * 3. Step-by-step "how the code runs":
 *    main() builds the tree (root 1; 2 and 3 are children of 1; 4 and 5 children
 *    of 2), then preprocess(1, values) resets timer and runs dfs, which sets tin,
 *    records tourOrder, recurses into children, then records tout -- for example
 *    tin[2]=2, tin[4]=3, tin[5]=4, tout[2]=4, so subtree 2 = [2,4]. preprocess then
 *    seeds the Fenwick tree by calling addBit(tin[u], value[u]) for every u.
 *    - isAncestor(2,5): tin[2]=2 <= tin[5]=4 and tout[2]=4 >= tout[5]=4 -> true.
 *    - querySubtreeSum(2) = queryBit(tout[2]) - queryBit(tin[2]-1), i.e. prefix up
 *      to 4 minus prefix up to 1, summing exactly the [2,4] interval (5+2+3=10).
 *    - updateNodeValue(4, +20) does addBit(tin[4]=3, 20); the subtree sum of 2
 *      becomes 30 because interval [2,4] now contains the updated value.
 *
 * 4. Time & space complexity:
 *    DFS preprocessing is O(n). Each Fenwick prefix query or update is O(log n),
 *    so isAncestor is O(1) and each subtree query / point update is O(log n).
 *    Space is O(n + maxN) for tin/tout/tourOrder and the bit array.
 */

import java.util.*;

/**
 * Euler Tour Technique (Tree Flattening for Subtree Range Queries).
 *
 * <h2>Core Concept & Invariant</h2>
 * The Euler Tour technique records the DFS entry time ({@code tin[u]}) and exit time ({@code tout[u]})
 * for each node {@code u}.
 *
 * <p><b>Fundamental Invariant:</b> The entire subtree of node {@code u} occupies the contiguous array
 * range {@code [tin[u], tout[u]]}.</p>
 *
 * <h2>Applications:</h2>
 * <ol>
 *   <li><b>Subtree Update:</b> Update all nodes in {@code u}'s subtree by updating interval {@code [tin[u], tout[u]]} in a Segment Tree / Fenwick Tree in O(log n).</li>
 *   <li><b>Subtree Query:</b> Query sum / min / max of {@code u}'s subtree in O(log n).</li>
 *   <li><b>Is Ancestor Check:</b> {@code u} is ancestor of {@code v} &iff; {@code tin[u] <= tin[v] && tout[u] >= tout[v]} in O(1) time!</li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Euler Tour DFS:</b> &Theta;(n)</li>
 *   <li><b>Ancestor check:</b> &Theta;(1)</li>
 *   <li><b>Subtree update / query:</b> &Theta;(log n) with Fenwick Tree.</li>
 *   <li><b>Space Complexity:</b> &Theta;(n)</li>
 * </ul>
 */
public class EulerTourTechnique {

    public static class SubtreeQueryTree {
        private final int n;
        private final List<List<Integer>> adj;
        private final int[] tin, tout;
        private final int[] tourOrder;
        private int timer = 0;
        private final long[] bit;

        public SubtreeQueryTree(int n) {
            this.n = n;
            this.adj = new ArrayList<>(n + 1);
            for (int i = 0; i <= n; i++) adj.add(new ArrayList<>());
            this.tin = new int[n + 1];
            this.tout = new int[n + 1];
            this.tourOrder = new int[n + 1];
            this.bit = new long[n + 2];
        }

        public void addEdge(int u, int v) {
            adj.get(u).add(v);
            adj.get(v).add(u);
        }

        public void preprocess(int root, long[] initialNodeValues) {
            timer = 0;
            dfs(root, 0);

            // Initialize Fenwick tree
            for (int u = 1; u <= n; u++) {
                addBit(tin[u], initialNodeValues[u]);
            }
        }

        private void dfs(int u, int p) {
            tin[u] = ++timer;
            tourOrder[timer] = u;

            for (int v : adj.get(u)) {
                if (v != p) dfs(v, u);
            }

            tout[u] = timer;
        }

        /** Checks if u is an ancestor of v in O(1) time. */
        public boolean isAncestor(int u, int v) {
            return tin[u] <= tin[v] && tout[u] >= tout[v];
        }

        /** Updates single node value by +delta in O(log n). */
        public void updateNodeValue(int u, long delta) {
            addBit(tin[u], delta);
        }

        /** Queries the sum of all nodes in u's subtree in O(log n). */
        public long querySubtreeSum(int u) {
            return queryBit(tout[u]) - queryBit(tin[u] - 1);
        }

        private void addBit(int idx, long delta) {
            for (int i = idx; i <= n; i += (i & -i)) {
                bit[i] += delta;
            }
        }

        private long queryBit(int idx) {
            long sum = 0;
            for (int i = idx; i > 0; i -= (i & -i)) {
                sum += bit[i];
            }
            return sum;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Euler Tour Technique & Subtree Queries Demonstration ===");

        // Tree:
        //       1 (val: 10)
        //     /   \
        //    2(5)  3(8)
        //   / \
        //  4(2) 5(3)
        int n = 5;
        long[] values = {0, 10, 5, 8, 2, 3};
        SubtreeQueryTree tree = new SubtreeQueryTree(n);
        tree.addEdge(1, 2);
        tree.addEdge(1, 3);
        tree.addEdge(2, 4);
        tree.addEdge(2, 5);
        tree.preprocess(1, values);

        System.out.println("1. Is node 2 ancestor of node 5? " + tree.isAncestor(2, 5) + " (Expected: true)");
        System.out.println("2. Is node 3 ancestor of node 4? " + tree.isAncestor(3, 4) + " (Expected: false)");

        System.out.println("\n3. Initial Subtree Sum of node 2 (2 + 4 + 5 = 5 + 2 + 3): " + tree.querySubtreeSum(2) + " (Expected: 10)");
        System.out.println("4. Initial Subtree Sum of root 1 (10 + 5 + 8 + 2 + 3): " + tree.querySubtreeSum(1) + " (Expected: 28)");

        System.out.println("\n5. Updating node 4 with +20...");
        tree.updateNodeValue(4, 20);

        System.out.println("6. New Subtree Sum of node 2: " + tree.querySubtreeSum(2) + " (Expected: 30)");
        System.out.println("7. New Subtree Sum of root 1: " + tree.querySubtreeSum(1) + " (Expected: 48)");
    }
}
