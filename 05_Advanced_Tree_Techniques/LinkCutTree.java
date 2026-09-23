/*
 * Learning perspective for LinkCutTree
 *
 * 1. Core idea:
 *    A Link-Cut Tree represents a dynamic forest (edges can be added with link and
 *    removed with cut) using auxiliary Splay Trees. Each node (Node with val, sum,
 *    parent, left, right, rev) is part of a preferred path; the splay operations
 *    rotate/access restructure which edges are "preferred". access(x) splays along
 *    the path from the represented root to x, exposing root..x as one splay tree;
 *    makeRoot(x) adds a lazy reverse flag rev (swapped in pushDown) to flip x to
 *    the top; path queries work by makeRoot(u), access(v), splay(v), then reading
 *    tree[v].sum (val + subtree sums pushed by pushUp). Everything is index-based
 *    into the tree[] array with 0 as a dummy null node (isRoot checks parent-child
 *    links to tell if x is a splay root).
 *
 * 2. Why it matters:
 *    Static tree techniques can't handle edge insertions/deletions. LCT supports
 *    link, cut, makeRoot, findRoot, isConnected and path sum queries each in
 *    amortized O(log n) -- the classic "dynamic connectivity / dynamic trees"
 *    tool. Path operations are O(log n) per operation, so even large dynamic
 *    forests scale.
 *
 * 3. Step-by-step "how the code runs":
 *    main() creates 6 isolated nodes (vals 0,10..60). link(1,2) runs makeRoot(1)
 *    (access+reverse) then attaches parent[1]=2 if they're not already connected;
 *    link(2,3), link(4,5) similarly build two chains. queryPathSum(1,3):
 *    makeRoot(1) first, then access(3) makes 1..2..3 one preferred path with 3 at
 *    the splay root, splay(3), and tree[3].sum aggregates val 10+20+30 = 60 via
 *    pushUp. After link(3,4), path 1..5 becomes 10+20+30+40+50 = 150. cut(2,3)
 *    calls makeRoot(2), verifies v=3 has parent u and no left child (so 2 and 3
 *    are adjacent), then detaches: parent[3]=0, right[2]=0, pushUp(2). Re-running
 *    isConnected(1,5) now follows findRoot to different roots -> false.
 *
 * 4. Time & space complexity:
 *    Each operation (access, makeRoot, findRoot, link, cut, queryPathSum) is
 *    amortized O(log n) due to splay-tree restructuring. Memory is O(n): the
 *    tree[] array of n+1 Node objects (val, sum, parent, left, right, rev).
 */

import java.util.Arrays;

/**
 * Link-Cut Tree (Dynamic Trees via Splay Trees).
 *
 * <h2>Core Concept & Invariant</h2>
 * A Link-Cut Tree (Sleator & Tarjan) maintains a forest of rooted trees under dynamic edge insertions (link),
 * edge deletions (cut), and path aggregation / path modifications in <b>amortized O(log N)</b> time.
 *
 * <h3>Decomposition Mechanism:</h3>
 * <ul>
 *   <li>The tree is partitioned into disjoint <b>preferred paths</b>.</li>
 *   <li>Each preferred path is represented by an auxiliary <b>Splay Tree</b> ordered by node depths.</li>
 *   <li><b>Access(u):</b> Restructures preferred paths such that the path from root to {@code u} becomes a single preferred path in a splay tree with {@code u} at the root.</li>
 *   <li><b>MakeRoot(u):</b> Reverses path to make {@code u} the overall root of the represented tree.</li>
 *   <li><b>Link(u, v):</b> Connects tree rooted at {@code u} as a child of {@code v}.</li>
 *   <li><b>Cut(u, v):</b> Removes the edge between {@code u} and {@code v}.</li>
 * </ul>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Amortized Time:</b> O(log N) per access, makeRoot, link, cut, pathQuery.</li>
 *   <li><b>Space Complexity:</b> &Theta;(N).</li>
 * </ul>
 */
public class LinkCutTree {

    public static class LCT {
        private static class Node {
            int val, sum;
            int parent, left, right;
            boolean rev;

            Node(int val) {
                this.val = val;
                this.sum = val;
                this.parent = 0;
                this.left = 0;
                this.right = 0;
                this.rev = false;
            }
        }

        private final Node[] tree;

        public LCT(int n, int[] initialValues) {
            this.tree = new Node[n + 1];
            tree[0] = new Node(0); // Dummy null node
            for (int i = 1; i <= n; i++) {
                tree[i] = new Node(initialValues[i]);
            }
        }

        private boolean isRoot(int x) {
            int p = tree[x].parent;
            return tree[p].left != x && tree[p].right != x;
        }

        private void pushUp(int x) {
            if (x == 0) return;
            tree[x].sum = tree[x].val + tree[tree[x].left].sum + tree[tree[x].right].sum;
        }

        private void pushDown(int x) {
            if (x != 0 && tree[x].rev) {
                int l = tree[x].left;
                int r = tree[x].right;
                tree[x].left = r;
                tree[x].right = l;
                if (l != 0) tree[l].rev = !tree[l].rev;
                if (r != 0) tree[r].rev = !tree[r].rev;
                tree[x].rev = false;
            }
        }

        private void pushAll(int x) {
            if (!isRoot(x)) pushAll(tree[x].parent);
            pushDown(x);
        }

        private void rotate(int x) {
            int y = tree[x].parent, z = tree[y].parent;
            int k = (tree[y].right == x) ? 1 : 0;
            if (!isRoot(y)) {
                if (tree[z].left == y) tree[z].left = x;
                else tree[z].right = x;
            }
            tree[x].parent = z;

            int child = (k == 1) ? tree[x].left : tree[x].right;
            if (k == 1) {
                tree[y].right = child;
                tree[x].left = y;
            } else {
                tree[y].left = child;
                tree[x].right = y;
            }
            if (child != 0) tree[child].parent = y;
            tree[y].parent = x;

            pushUp(y);
            pushUp(x);
        }

        private void splay(int x) {
            pushAll(x);
            while (!isRoot(x)) {
                int y = tree[x].parent, z = tree[y].parent;
                if (!isRoot(y)) {
                    if ((tree[y].right == x) ^ (tree[z].right == y)) rotate(x);
                    else rotate(y);
                }
                rotate(x);
            }
        }

        /** Makes path from represented root to x a single preferred path. */
        public void access(int x) {
            for (int t = 0; x != 0; t = x, x = tree[x].parent) {
                splay(x);
                tree[x].right = t;
                pushUp(x);
            }
        }

        /** Makes x the root of its represented tree. */
        public void makeRoot(int x) {
            access(x);
            splay(x);
            tree[x].rev = !tree[x].rev;
        }

        /** Finds the root of the tree containing x. */
        public int findRoot(int x) {
            access(x);
            splay(x);
            pushDown(x);
            while (tree[x].left != 0) {
                x = tree[x].left;
                pushDown(x);
            }
            splay(x);
            return x;
        }

        /** Checks if u and v are connected in the forest. */
        public boolean isConnected(int u, int v) {
            return findRoot(u) == findRoot(v);
        }

        /** Links node u to node v (makes u a child of v). */
        public void link(int u, int v) {
            makeRoot(u);
            if (findRoot(v) != u) {
                tree[u].parent = v;
            }
        }

        /** Cuts edge between u and v if it exists. */
        public void cut(int u, int v) {
            makeRoot(u);
            if (findRoot(v) == u && tree[v].parent == u && tree[v].left == 0) {
                tree[v].parent = 0;
                tree[u].right = 0;
                pushUp(u);
            }
        }

        /** Queries path sum between u and v. */
        public int queryPathSum(int u, int v) {
            makeRoot(u);
            access(v);
            splay(v);
            return tree[v].sum;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Link-Cut Tree (Dynamic Connectivity & Path Sum) Demo ===");

        int n = 6;
        int[] vals = {0, 10, 20, 30, 40, 50, 60};
        LCT lct = new LCT(n, vals);

        System.out.println("1. Linking edges (1-2), (2-3), (4-5)...");
        lct.link(1, 2);
        lct.link(2, 3);
        lct.link(4, 5);

        System.out.println("   Is 1 connected to 3? " + lct.isConnected(1, 3) + " (Expected: true)");
        System.out.println("   Is 1 connected to 4? " + lct.isConnected(1, 4) + " (Expected: false)");

        System.out.println("2. Path sum between 1 and 3 (10 + 20 + 30): " + lct.queryPathSum(1, 3) + " (Expected: 60)");

        System.out.println("\n3. Linking 3 to 4 (connecting the two components)...");
        lct.link(3, 4);
        System.out.println("   Is 1 connected to 5? " + lct.isConnected(1, 5) + " (Expected: true)");
        System.out.println("   Path sum between 1 and 5 (10+20+30+40+50): " + lct.queryPathSum(1, 5) + " (Expected: 150)");

        System.out.println("\n4. Cutting edge (2, 3)...");
        lct.cut(2, 3);
        System.out.println("   Is 1 connected to 5 after cut? " + lct.isConnected(1, 5) + " (Expected: false)");
        System.out.println("   Path sum 3 to 5 (30+40+50): " + lct.queryPathSum(3, 5) + " (Expected: 120)");
    }
}
