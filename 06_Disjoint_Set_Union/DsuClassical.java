/*
 * Learning perspective for DsuClassical
 *
 * 1. Core idea:
 *    DSU (Union-Find) keeps disjoint sets as rooted trees. Every node stores its
 *    parent in the int[] parent array (parent[i] == i marks a root), and every root
 *    stores the size of its tree in the int[] size array. Two tricks make it fast:
 *    find() uses path compression (parent[i] = find(parent[i]) flattens the tree on
 *    every lookup), and union(i, j) uses union by size (the smaller tree is always
 *    attached under the larger root). componentCount tracks how many sets remain.
 *
 * 2. Why it matters:
 *    Connectivity questions ("are u and v in the same set?") appear constantly in
 *    graph algorithms (Kruskal MST, cycle detection), image segmentation, and puzzle
 *    grouping. A flat scan of all edges is O(n) per check; path compression plus
 *    union by size makes every find/union amortized O(alpha(n)) ~ constant, so even
 *    millions of operations run in near-linear time.
 *
 * 3. Step-by-step run:
 *    1. DSU(7) initializes parent[i] = i, size[i] = 1, componentCount = 7.
 *    2. union(0, 1): find returns 0 and 1, sizes are equal, so 1 is attached under 0
 *       and size[0] becomes 2; componentCount drops to 6.
 *    3. union(1, 2): find(1) compresses path 1 -> 0 first, then 2 is attached under 0.
 *    4. union(3, 4): creates {3,4}; now isConnected(0,2)=true but isConnected(0,3)=false.
 *    5. union(2, 4): merges the two groups; find(2)=0 and find(4)=3, so the smaller
 *       tree rooted at 3 goes under 0 and size[0] becomes 5.
 *    Each isConnected call re-walks (and flattens) the parent chain.
 *
 * 4. Time & space:
 *    find/union/isConnected: O(alpha(n)) amortized (inverse Ackermann, essentially
 *    constant). Space: O(n) for parent[] and size[].
 */

import java.util.Arrays;

/**
 * Disjoint Set Union (DSU / Union-Find) - Classical.
 *
 * <h2>Core Concept & Invariant</h2>
 * DSU maintains a collection of disjoint sets, supporting near-constant time operations:
 * <ol>
 *   <li><b>Find(u):</b> Finds the representative/root of the set containing {@code u}, applying <b>Path Compression</b>.</li>
 *   <li><b>Union(u, v):</b> Merges sets containing {@code u} and {@code v} using <b>Union by Rank / Size</b>.</li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time per Operation:</b> &Theta;(&alpha;(n)) &approx; O(1) amortized, where &alpha; is the Inverse Ackermann function (&alpha;(10^80) &le; 4).</li>
 *   <li><b>Space Complexity:</b> &Theta;(n).</li>
 * </ul>
 */
public class DsuClassical {

    public static class DSU {
        private final int[] parent;
        private final int[] size;
        private int componentCount;

        public DSU(int n) {
            this.parent = new int[n];
            this.size = new int[n];
            this.componentCount = n;
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        /** Find with full Path Compression: parent[i] = find(parent[i]). */
        public int find(int i) {
            if (parent[i] == i) return i;
            return parent[i] = find(parent[i]);
        }

        /** Union by Size. Returns true if sets were merged, false if already in same set. */
        public boolean union(int i, int j) {
            int rootI = find(i);
            int rootJ = find(j);
            if (rootI == rootJ) return false;

            // Attach smaller tree under root of larger tree
            if (size[rootI] < size[rootJ]) {
                parent[rootI] = rootJ;
                size[rootJ] += size[rootI];
            } else {
                parent[rootJ] = rootI;
                size[rootI] += size[rootJ];
            }
            componentCount--;
            return true;
        }

        public boolean isConnected(int i, int j) {
            return find(i) == find(j);
        }

        public int getComponentSize(int i) {
            return size[find(i)];
        }

        public int getComponentCount() {
            return componentCount;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Classical Disjoint Set Union (DSU) Demonstration ===");

        int n = 7;
        DSU dsu = new DSU(n);
        System.out.printf("Initial component count: %d%n", dsu.getComponentCount());

        System.out.println("Union(0, 1), Union(1, 2), Union(3, 4)...");
        dsu.union(0, 1);
        dsu.union(1, 2);
        dsu.union(3, 4);

        System.out.println("1. Is 0 connected to 2? " + dsu.isConnected(0, 2) + " (Expected: true)");
        System.out.println("2. Is 0 connected to 3? " + dsu.isConnected(0, 3) + " (Expected: false)");
        System.out.println("3. Component size of node 0: " + dsu.getComponentSize(0) + " (Expected: 3 [0, 1, 2])");
        System.out.println("4. Remaining component count: " + dsu.getComponentCount() + " (Expected: 4)");

        System.out.println("\nUnion(2, 4) (merging {0,1,2} and {3,4})...");
        dsu.union(2, 4);
        System.out.println("5. Is 0 connected to 3 now? " + dsu.isConnected(0, 3) + " (Expected: true)");
        System.out.println("6. Component size of 3: " + dsu.getComponentSize(3) + " (Expected: 5)");
    }
}
