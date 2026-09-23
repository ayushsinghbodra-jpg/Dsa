/*
 * Learning perspective for CentroidDecomposition
 *
 * 1. Core idea:
 *    A centroid is a node whose removal splits the tree into components each of
 *    size at most half the total. This file repeatedly finds the centroid of the
 *    current component, marks it removed in isRemoved[centroid], records who its
 *    parent is in centroidParent[centroid], and recurses into each surviving
 *    neighbor. The result is a centroid tree whose height is guaranteed O(log n)
 *    -- every level of recursion removes a node and leaves components of at most
 *    half the size. The workhorses are calculateSubtreeSize (fills subtreeSize[])
 *    and findCentroid (walks towards the child whose subtree size exceeds
 *    totalSize / 2).
 *
 * 2. Why it matters:
 *    Many path-counting / path-cost problems ask "how many paths satisfy property P"
 *    or "what is the closest pair with property P". Iterating over all pairs is
 *    O(n^2). Centroid decomposition instead counts paths that pass through each
 *    centroid (charging the path to the topmost centroid on its centroid-tree
 *    path), turning the job into O(log n) "focus on this centroid" rounds, so the
 *    whole algorithm is O(n log n) or O(n log^2 n).
 *
 * 3. Step-by-step "how the code runs":
 *    main() builds a line tree 1-2-...-7 and calls build(), which calls
 *    decompose(1, 0). decompose first calls calculateSubtreeSize(u, 0) to get the
 *    total component size (skipping already-removed nodes), then findCentroid
 *    descends into any neighbor whose subtreeSize[v] > total/2, stopping when no
 *    such child remains -- that node is the centroid. It marks isRemoved[centroid],
 *    sets centroidParent[centroid] = p, and recurses on each non-removed neighbor
 *    with the centroid as parent. On the line graph, the first centroid is 4
 *    (subtree sizes 7,6,5,4 on one side and 3,2,1 on the other), then decompose
 *    recurses left (1-2-3) and right (5-6-7) independently.
 *
 * 4. Time & space complexity:
 *    Each recursive level visits every not-yet-removed node once to compute sizes
 *    and find the centroid, and there are O(log n) levels, so construction is
 *    O(n log n) time. Space is O(n): adj, isRemoved, subtreeSize, centroidParent.
 */

import java.util.*;

/**
 * Centroid Decomposition: Divide and Conquer on Trees.
 *
 * <h2>Core Concept & Invariant</h2>
 * A <b>centroid</b> of a tree of size {@code S} is a node whose removal divides the tree
 * into subtrees, each of size at most {@code S / 2}. Every tree has at least one centroid.
 *
 * <p>By recursively finding the centroid, solving path problems passing through the centroid,
 * and decomposing each component, we build the <b>Centroid Tree</b>.</p>
 *
 * <h2>Centroid Tree Properties:</h2>
 * <ol>
 *   <li>The height of the centroid tree is bounded by <b>O(log N)</b>.</li>
 *   <li>Any path between two nodes u and v in the original tree passes through their LCA in the centroid tree.</li>
 *   <li>Allows dynamic distance queries and updates in O(log^2 N) or O(log N).</li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Centroid Tree Construction:</b> &Theta;(N log N)</li>
 *   <li><b>Tree Height:</b> &le; log_2(N)</li>
 *   <li><b>Space Complexity:</b> &Theta;(N)</li>
 * </ul>
 */
public class CentroidDecomposition {

    public static class CentroidTree {
        private final int n;
        private final List<List<Integer>> adj;
        private final boolean[] isRemoved;
        private final int[] subtreeSize;
        private final int[] centroidParent;
        private int centroidRoot;

        public CentroidTree(int n) {
            this.n = n;
            this.adj = new ArrayList<>(n + 1);
            for (int i = 0; i <= n; i++) adj.add(new ArrayList<>());
            this.isRemoved = new boolean[n + 1];
            this.subtreeSize = new int[n + 1];
            this.centroidParent = new int[n + 1];
        }

        public void addEdge(int u, int v) {
            adj.get(u).add(v);
            adj.get(v).add(u);
        }

        public void build() {
            centroidRoot = decompose(1, 0);
        }

        private int decompose(int u, int p) {
            int totalSize = calculateSubtreeSize(u, 0);
            int centroid = findCentroid(u, 0, totalSize);
            isRemoved[centroid] = true;
            centroidParent[centroid] = p;

            for (int v : adj.get(centroid)) {
                if (!isRemoved[v]) {
                    decompose(v, centroid);
                }
            }
            return centroid;
        }

        private int calculateSubtreeSize(int u, int p) {
            subtreeSize[u] = 1;
            for (int v : adj.get(u)) {
                if (v != p && !isRemoved[v]) {
                    subtreeSize[u] += calculateSubtreeSize(v, u);
                }
            }
            return subtreeSize[u];
        }

        private int findCentroid(int u, int p, int totalSize) {
            for (int v : adj.get(u)) {
                if (v != p && !isRemoved[v] && subtreeSize[v] > totalSize / 2) {
                    return findCentroid(v, u, totalSize);
                }
            }
            return u;
        }

        public int getCentroidRoot() {
            return centroidRoot;
        }

        public int getCentroidParent(int u) {
            return centroidParent[u];
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Centroid Decomposition Demonstration ===");

        // Tree: Line tree 1 - 2 - 3 - 4 - 5 - 6 - 7
        CentroidTree ct = new CentroidTree(7);
        for (int i = 1; i <= 6; i++) {
            ct.addEdge(i, i + 1);
        }
        ct.build();

        System.out.println("Centroid Root of line graph [1..7]: " + ct.getCentroidRoot() + " (Expected: 4)");
        for (int i = 1; i <= 7; i++) {
            System.out.printf("Node %d Centroid Parent: %d%n", i, ct.getCentroidParent(i));
        }
    }
}
