/*
 * Learning perspective for DsuWeightedPotentialized
 *
 * 1. Core idea:
 *    A weighted/potentialized DSU stores extra information on top of connectivity:
 *    each node u keeps potential[u] = val[u] - val[parent[u]] (a difference between
 *    u and its parent). Path compression is still used, but find() must accumulate
 *    potentials while flattening (potential[u] += potential[parent[u]]) so that
 *    potential[u] finally means val[u] - val[root]. addRelation(u, v, delta) asserts
 *    val[u] - val[v] == delta: if u and v already share a root it checks
 *    potential[u] - potential[v] == delta for consistency, otherwise it unions the
 *    two roots and sets the root's potential to make the relation true. queryDifference
 *    returns val[u] - val[v] only when u and v are in the same component.
 *
 * 2. Why it matters:
 *    Classical DSU only answers boolean connectivity, but many problems carry numeric
 *    relations along edges: parity (bipartiteness / odd-cycle detection with
 *    val[u] - val[v] = 0 or 1), relative weight equations (A - B = W), or "who is
 *    heavier" puzzles. Naively recomputing differences takes O(n) per query; this
 *    structure answers them in near-constant time and detects contradictions the
 *    moment they are added.
 *
 * 3. Step-by-step run:
 *    1. PotentialDSU(5): parent[i] = i, potential[i] = 0, size[i] = 1.
 *    2. addRelation(0, 1, 5): both are roots and size ties; rootV=1 attaches under 0
 *       with potential[1] = -delta + potential[0] - potential[1] = -5, meaning
 *       val[1] - val[0] = -5, i.e. val[0] - val[1] = 5.
 *    3. addRelation(1, 2, 3): find(1) path-compresses 1 -> 0 and also posts the -5
 *       potential; 2 (size 1) attaches under 0 (size 2) with potential[2] =
 *       -delta + potential[1] - potential[2] = -3 + (-5) = -8, i.e. val[0]-val[2]=8.
 *    4. queryDifference(0, 2) = potential[0] - potential[2] = 0 - (-8) = 8 (correct:
 *       5 + 3). queryDifference(0, 3) = null (different components).
 *    5. addRelation(0, 2, 10): same root 0, check potential[0] - potential[2] = 8
 *       against delta 10 -> 8 != 10, so the relation is rejected as contradictory.
 *
 * 4. Time & space:
 *    find/addRelation/queryDifference: O(alpha(n)) amortized with potential-aware
 *    path compression and union by size. Space: O(n) for parent[], potential[], size[].
 */

import java.util.Arrays;

/**
 * Potentialized / Weighted Disjoint Set Union (DSU with Distances or Parity).
 *
 * <h2>Core Concept & Invariant</h2>
 * Maintains relative potentials/differences {@code weight[u] = val[u] - val[root[u]]} between elements
 * within each connected component.
 *
 * <h3>Key Applications:</h3>
 * <ol>
 *   <li><b>Online Bipartiteness / 2-Coloring Check:</b> Parity relations ({@code weight[u] &isin; {0, 1}}).
 *       If an added edge between u and v requires {@code weight[u] ^ weight[v] == 1}, we can detect odd cycles instantly.</li>
 *   <li><b>Relative Equations:</b> Given relations of type {@code A - B = W}, determines consistency and answers {@code query(A, B) = A - B}.</li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Find & Union:</b> &Theta;(&alpha;(n)) with potential-aware path compression.</li>
 *   <li><b>Space:</b> &Theta;(n).</li>
 * </ul>
 */
public class DsuWeightedPotentialized {

    public static class PotentialDSU {
        private final int[] parent;
        private final long[] potential; // potential[u] = val[u] - val[parent[u]]
        private final int[] size;

        public PotentialDSU(int n) {
            this.parent = new int[n];
            this.potential = new long[n];
            this.size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                potential[i] = 0;
                size[i] = 1;
            }
        }

        /** Path compression maintaining accumulated potentials: potential[u] becomes relative to root. */
        public int find(int u) {
            if (parent[u] == u) return u;
            int root = find(parent[u]);
            potential[u] += potential[parent[u]];
            return parent[u] = root;
        }

        /**
         * Asserts relation {@code val[u] - val[v] = delta}.
         * Returns false if the new relation contradicts previously established relations.
         */
        public boolean addRelation(int u, int v, long delta) {
            int rootU = find(u);
            int rootV = find(v);

            if (rootU == rootV) {
                // Check consistency: val[u] - val[root] - (val[v] - val[root]) == delta
                return (potential[u] - potential[v]) == delta;
            }

            // Union roots: we want val[rootU] - val[rootV] = delta + potential[v] - potential[u]
            if (size[rootU] < size[rootV]) {
                parent[rootU] = rootV;
                potential[rootU] = delta + potential[v] - potential[u];
                size[rootV] += size[rootU];
            } else {
                parent[rootV] = rootU;
                potential[rootV] = -delta + potential[u] - potential[v];
                size[rootU] += size[rootV];
            }
            return true;
        }

        /**
         * Queries {@code val[u] - val[v]}.
         * Returns {@code null} if u and v are in different components (no relation known).
         */
        public Long queryDifference(int u, int v) {
            if (find(u) != find(v)) return null;
            return potential[u] - potential[v];
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Potentialized (Weighted) DSU Demonstration ===");

        // Relations:
        // A - B = 5 (indices 0 and 1)
        // B - C = 3 (indices 1 and 2)
        // D - E = 7 (indices 3 and 4)
        PotentialDSU dsu = new PotentialDSU(5);
        dsu.addRelation(0, 1, 5); // 0 - 1 = 5
        dsu.addRelation(1, 2, 3); // 1 - 2 = 3
        dsu.addRelation(3, 4, 7); // 3 - 4 = 7

        System.out.println("1. Query diff (0 - 2): " + dsu.queryDifference(0, 2) + " (Expected: 8 [5 + 3])");
        System.out.println("2. Query diff (2 - 0): " + dsu.queryDifference(2, 0) + " (Expected: -8)");
        System.out.println("3. Query diff (0 - 3): " + dsu.queryDifference(0, 3) + " (Expected: null [different components])");

        // Try adding contradictory relation: 0 - 2 = 10
        boolean valid = dsu.addRelation(0, 2, 10);
        System.out.println("4. Adding contradictory relation (0 - 2 = 10): Valid? " + valid + " (Expected: false)");
    }
}
