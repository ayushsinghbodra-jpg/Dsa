/*
 * Learning perspective for HeavyLightDecomposition
 *
 * 1. Core idea:
 *    HLD splits the tree into heavy chains. dfsSize computes parent[], depth[],
 *    subtreeSize[] and picks heavyChild[u] = the largest child subtree. dfsHld then
 *    assigns pos[u] (a 1..n linear number) visiting the heavy child first so every
 *    heavy chain occupies consecutive positions in the segment tree; a light child
 *    starts its own chain (head = itself). head[u] stores the top of u's chain.
 *    Now any root-to-node path crosses O(log n) chains, so updatePath/queryPathSum
 *    repeatedly take the deeper head, operate on segment range [pos[head[u]],
 *    pos[u]], and jump u to parent[head[u]] until both nodes share a chain. The
 *    segment tree (segTree, segLazy with lazy propagation) does range add + range sum.
 *
 * 2. Why it matters:
 *    A path query on a plain tree requires walking O(n) nodes. HLD guarantees each
 *    path is <= O(log n) contiguous segment-tree ranges, giving path updates and
 *    queries in O(log^2 n) and subtree operations in O(log n). This is the standard
 *    tool for path sum / max / min + path add problems ("tree path queries") that
 *    appear in many contests.
 *
 * 3. Step-by-step "how the code runs":
 *    main() builds the sample tree, then preprocess(1, values) runs dfsSize then
 *    dfsHld, flattens initialValues into flatArr[pos[u]] and builds the seg tree.
 *    queryPathSum(4,3): both chains start at their node (4,3 are light children of
 *    2/1). head[4]=4 (depth 0 chain top), head[3]=3 (depth 0 chain top) -- equal?
 *    no; depth[head[4]] >= depth[head[3]] (equal, no swap needed), so add range
 *    [pos[4],pos[4]] = value 2 and move u = parent[head[4]] = 2. Now head[2]=2 and
 *    head[3]=3 still differ, so add [pos[2],pos[2]] = 5, u = parent[2] = 1.
 *    head[1]=1, head[3]=3 differ, swap so deeper is u=3: add [pos[3],pos[3]] = 8,
 *    v = parent[3] = 1. Now head[1]==head[1]; final range [pos[1],pos[1]] adds 10.
 *    Total 2+5+8+10 = 25. updatePath similarly inserts lazy range adds:
 *    +100 to path 4->3 increments 4, 2, 1, 3, so later queries include it.
 *
 * 4. Time & space complexity:
 *    dfsSize + dfsHld are O(n); segment tree build is O(n). Each path op walks
 *    O(log n) chains and each chain does an O(log n) segment update/query, so
 *    O(log^2 n) per path op; subtree ops are O(log n). Space O(n).
 */

import java.util.*;

/**
 * Heavy-Light Decomposition (HLD) with Segment Tree.
 *
 * <h2>Core Concept & Invariant</h2>
 * HLD partitions tree edges into:
 * <ul>
 *   <li><b>Heavy edge:</b> Edge to the child with the largest subtree size (ties broken arbitrarily).</li>
 *   <li><b>Light edges:</b> Edges to all other children.</li>
 * </ul>
 *
 * <p><b>Key Guarantee:</b> Any simple path between two nodes in a tree of size N crosses at most
 * <b>O(log N)</b> light edges, and consists of at most <b>O(log N) contiguous heavy chain segments</b>.</p>
 *
 * <p>By numbering nodes so that heavy chains are contiguous in DFS order, a Segment Tree can perform
 * path updates and path queries in <b>O(log^2 N)</b> time, and subtree queries in <b>O(log N)</b> time.</p>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Preprocessing Time:</b> &Theta;(N) via two DFS passes.</li>
 *   <li><b>Path Query / Update:</b> O(log^2 N)</li>
 *   <li><b>Subtree Query / Update:</b> O(log N)</li>
 *   <li><b>Space Complexity:</b> &Theta;(N)</li>
 * </ul>
 */
public class HeavyLightDecomposition {

    public static class HLDTree {
        private final int n;
        private final List<List<Integer>> adj;
        private final int[] parent, depth, subtreeSize, heavyChild, head, pos;
        private int curPos;

        // Segment tree fields
        private final long[] segTree;
        private final long[] segLazy;

        public HLDTree(int n) {
            this.n = n;
            this.adj = new ArrayList<>(n + 1);
            for (int i = 0; i <= n; i++) adj.add(new ArrayList<>());
            this.parent = new int[n + 1];
            this.depth = new int[n + 1];
            this.subtreeSize = new int[n + 1];
            this.heavyChild = new int[n + 1];
            this.head = new int[n + 1];
            this.pos = new int[n + 1];
            this.segTree = new long[4 * (n + 1)];
            this.segLazy = new long[4 * (n + 1)];
        }

        public void addEdge(int u, int v) {
            adj.get(u).add(v);
            adj.get(v).add(u);
        }

        public void preprocess(int root, long[] initialValues) {
            curPos = 0;
            dfsSize(root, 0, 0);
            dfsHld(root, root);

            // Build segment tree
            long[] flatArr = new long[n + 1];
            for (int u = 1; u <= n; u++) {
                flatArr[pos[u]] = initialValues[u];
            }
            buildSeg(1, 1, n, flatArr);
        }

        private void dfsSize(int u, int p, int d) {
            parent[u] = p;
            depth[u] = d;
            subtreeSize[u] = 1;
            heavyChild[u] = 0;
            int maxChildSize = 0;

            for (int v : adj.get(u)) {
                if (v != p) {
                    dfsSize(v, u, d + 1);
                    subtreeSize[u] += subtreeSize[v];
                    if (subtreeSize[v] > maxChildSize) {
                        maxChildSize = subtreeSize[v];
                        heavyChild[u] = v;
                    }
                }
            }
        }

        private void dfsHld(int u, int h) {
            head[u] = h;
            pos[u] = ++curPos;

            // Heavy child first to keep chain continuous in segment tree
            if (heavyChild[u] != 0) {
                dfsHld(heavyChild[u], h);
            }

            for (int v : adj.get(u)) {
                if (v != parent[u] && v != heavyChild[u]) {
                    dfsHld(v, v); // Light child starts new chain head
                }
            }
        }

        // ==========================================
        // Path Operations via HLD Chains
        // ==========================================

        /** Adds delta to all nodes on the simple path between u and v in O(log^2 N). */
        public void updatePath(int u, int v, long delta) {
            while (head[u] != head[v]) {
                if (depth[head[u]] < depth[head[v]]) {
                    int t = u; u = v; v = t;
                }
                updateSeg(1, 1, n, pos[head[u]], pos[u], delta);
                u = parent[head[u]];
            }
            if (depth[u] > depth[v]) {
                int t = u; u = v; v = t;
            }
            updateSeg(1, 1, n, pos[u], pos[v], delta);
        }

        /** Queries the sum of all nodes on the path between u and v in O(log^2 N). */
        public long queryPathSum(int u, int v) {
            long total = 0;
            while (head[u] != head[v]) {
                if (depth[head[u]] < depth[head[v]]) {
                    int t = u; u = v; v = t;
                }
                total += querySeg(1, 1, n, pos[head[u]], pos[u]);
                u = parent[head[u]];
            }
            if (depth[u] > depth[v]) {
                int t = u; u = v; v = t;
            }
            total += querySeg(1, 1, n, pos[u], pos[v]);
            return total;
        }

        // ==========================================
        // Segment Tree Internals
        // ==========================================
        private void buildSeg(int node, int l, int r, long[] flatArr) {
            if (l == r) {
                segTree[node] = flatArr[l];
                return;
            }
            int mid = l + (r - l) / 2;
            buildSeg(2 * node, l, mid, flatArr);
            buildSeg(2 * node + 1, mid + 1, r, flatArr);
            segTree[node] = segTree[2 * node] + segTree[2 * node + 1];
        }

        private void pushSeg(int node, int l, int r) {
            if (segLazy[node] != 0) {
                int mid = l + (r - l) / 2;
                segTree[2 * node] += segLazy[node] * (mid - l + 1);
                segLazy[2 * node] += segLazy[node];
                segTree[2 * node + 1] += segLazy[node] * (r - mid);
                segLazy[2 * node + 1] += segLazy[node];
                segLazy[node] = 0;
            }
        }

        private void updateSeg(int node, int l, int r, int ql, int qr, long val) {
            if (ql <= l && r <= qr) {
                segTree[node] += val * (r - l + 1);
                segLazy[node] += val;
                return;
            }
            pushSeg(node, l, r);
            int mid = l + (r - l) / 2;
            if (ql <= mid) updateSeg(2 * node, l, mid, ql, qr, val);
            if (qr > mid) updateSeg(2 * node + 1, mid + 1, r, ql, qr, val);
            segTree[node] = segTree[2 * node] + segTree[2 * node + 1];
        }

        private long querySeg(int node, int l, int r, int ql, int qr) {
            if (ql <= l && r <= qr) return segTree[node];
            pushSeg(node, l, r);
            int mid = l + (r - l) / 2;
            long sum = 0;
            if (ql <= mid) sum += querySeg(2 * node, l, mid, ql, qr);
            if (qr > mid) sum += querySeg(2 * node + 1, mid + 1, r, ql, qr);
            return sum;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Heavy-Light Decomposition (HLD) Demonstration ===");

        // Tree:
        //       1 (val: 10)
        //     /   \
        //    2(5)  3(8)
        //   / \
        //  4(2) 5(4)
        int n = 5;
        long[] values = {0, 10, 5, 8, 2, 4};
        HLDTree hld = new HLDTree(n);
        hld.addEdge(1, 2);
        hld.addEdge(1, 3);
        hld.addEdge(2, 4);
        hld.addEdge(2, 5);
        hld.preprocess(1, values);

        System.out.println("1. Initial Path Sum 4 -> 3 (4 + 2 + 1 + 3 = 2 + 5 + 10 + 8): " + hld.queryPathSum(4, 3) + " (Expected: 25)");
        System.out.println("2. Initial Path Sum 4 -> 5 (4 + 2 + 5 = 2 + 5 + 4): " + hld.queryPathSum(4, 5) + " (Expected: 11)");

        System.out.println("\n3. Adding +100 to path 4 -> 3...");
        hld.updatePath(4, 3, 100);

        System.out.println("4. New Path Sum 4 -> 3: " + hld.queryPathSum(4, 3) + " (Expected: 425)");
        System.out.println("5. New Path Sum 4 -> 5: " + hld.queryPathSum(4, 5) + " (Expected: 211 [nodes 4,2 updated +100])");
    }
}
