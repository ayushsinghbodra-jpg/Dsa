/*
 * Learning perspective for BinaryIndexedTree
 *
 * 1. Core idea:
 *    The Fenwick tree (Binary Indexed Tree) is an array `tree` where index `i`
 *    owns the partial sum of the segment `[i - (i & -i) + 1, i]`. Updates and
 *    prefix-sum queries both climb the tree by toggling the least significant bit:
 *    `add()` walks `i += (i & -i)`, `queryPrefix()` walks `i -= (i & -i)`, so a
 *    single point update or prefix query costs O(log n). This file implements:
 *      - FenwickTree: the classic 1D point-update / range-query BIT.
 *      - RangeUpdateRangeQueryBIT: wraps TWO Fenwicks (bit1, bit2) so adding a
 *        value to a whole range [l..r] becomes two point updates per BIT, and a
 *        range sum is derived from the formula prefix(D1)*i - prefix(D2).
 *      - FenwickTree2D: a 2D BIT where each add/query loops over rows then
 *        columns, answering submatrix sums via inclusion-exclusion.
 *
 * 2. Why it matters:
 *    Naively, range sums and updates take O(n) per operation. A BIT answers both
 *    in O(log n) with tiny constant factors and O(n) memory, and supports offline
 *    problems like counting inversions, prefix frequencies, and 2D grid sums. It
 *    works only for functions with an inverse (sum, xor, product), which is why
 *    min/max queries use a segment tree or sparse table instead.
 *
 * 3. Step-by-step walkthrough:
 *    - The main method builds a FenwickTree from `{3, 2, -1, 6, 5, 4, -3, 3, 7, 2}`.
 *      The array constructor first copies the values into `tree[i + 1]`, then loops
 *      `i = 1..n` adding `tree[i]` into its parent `i + (i & -i)`, producing a tree
 *      built in O(n) instead of O(n log n).
 *    - `queryRange(2, 6)` = `queryPrefix(6) - queryPrefix(1)`. Each queryPrefix
 *      accumulates tree nodes by walking `i -= (i & -i)`, which jumps directly to the
 *      next responsible node, giving 11.
 *    - `add(3, 4)` walks i = 4, 8 passing through parent nodes and adds +4 to each,
 *      so the next `queryRange(2, 6)` becomes 15.
 *    - The RangeUpdateRangeQueryBIT demo issues `rangeUpdate(2, 5, 10)` and
 *      `rangeUpdate(4, 7, 5)`. Each call touches bit1 at l and r+1 and bit2 at the
 *      same positions with adjusted multipliers `delta*(l-1)` and `-delta*r`. Then
 *      `queryRange` reconstructs the true prefix via `bit1.prefix(idx)*idx - bit2.prefix(idx)`.
 *    - The 2D demo adds (1,1)+5 and (2,2)+10, then `querySubmatrix(0,0,2,2)`
 *      combines four queryPrefix calls (inclusion-exclusion) to yield 15.
 *
 * 4. Time & space complexity:
 *    - Build from array: O(n). Single update or prefix/range query: O(log n).
 *      RangeUpdateRangeQueryBIT: O(log n) per update and per query. 2D BIT:
 *      O(log R * log C) per update/query.
 *    - Space: O(n) for 1D variants, O(R*C) for the 2D version.
 */

import java.util.Arrays;

/**
 * Binary Indexed Tree (Fenwick Tree).
 *
 * <h2>Core Invariant & Mechanism</h2>
 * A Fenwick Tree stores partial sums in an array where index {@code i} is responsible
 * for the range {@code [i - LSB(i) + 1, i]}, where {@code LSB(i) = i & -i} (Least Significant Bit).
 *
 * <h2>Techniques Implemented:</h2>
 * <ol>
 *   <li><b>Point Update, Range Query:</b> Classic 1D BIT.</li>
 *   <li><b>Range Update, Point Query:</b> Using difference array inside BIT.</li>
 *   <li><b>Range Update, Range Query:</b> Using two BITs: &sum; arr[i] = prefix(D1)*i - prefix(D2).</li>
 *   <li><b>2D Fenwick Tree:</b> 2D point updates and 2D submatrix range sum queries in O(log R * log C).</li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Build Time:</b> O(n) linear constructor.</li>
 *   <li><b>Update Time:</b> O(log n)</li>
 *   <li><b>Query Time:</b> O(log n)</li>
 *   <li><b>Space Complexity:</b> &Theta;(n)</li>
 * </ul>
 */
public class BinaryIndexedTree {

    // ==========================================
    // 1. CLASSIC 1D FENWICK TREE (Point Update, Range Sum)
    // ==========================================
    public static class FenwickTree {
        private final int n;
        private final long[] tree;

        public FenwickTree(int n) {
            this.n = n;
            this.tree = new long[n + 1];
        }

        /** Builds BIT in O(n) time from 0-indexed array. */
        public FenwickTree(long[] arr) {
            this.n = arr.length;
            this.tree = new long[n + 1];
            for (int i = 0; i < n; i++) {
                tree[i + 1] = arr[i];
            }
            for (int i = 1; i <= n; i++) {
                int parent = i + (i & -i);
                if (parent <= n) {
                    tree[parent] += tree[i];
                }
            }
        }

        /** Adds delta to 0-indexed position idx. */
        public void add(int idx, long delta) {
            for (int i = idx + 1; i <= n; i += (i & -i)) {
                tree[i] += delta;
            }
        }

        /** Returns prefix sum arr[0..idx] (0-indexed). */
        public long queryPrefix(int idx) {
            long sum = 0;
            for (int i = idx + 1; i > 0; i -= (i & -i)) {
                sum += tree[i];
            }
            return sum;
        }

        /** Returns range sum arr[left..right] (0-indexed). */
        public long queryRange(int left, int right) {
            if (left > right) return 0;
            return queryPrefix(right) - (left > 0 ? queryPrefix(left - 1) : 0);
        }
    }

    // ==========================================
    // 2. RANGE UPDATE, RANGE QUERY FENWICK TREE
    // ==========================================
    public static class RangeUpdateRangeQueryBIT {
        private final FenwickTree bit1;
        private final FenwickTree bit2;
        private final int n;

        public RangeUpdateRangeQueryBIT(int n) {
            this.n = n;
            this.bit1 = new FenwickTree(n);
            this.bit2 = new FenwickTree(n);
        }

        /** Adds delta to range [l..r] (0-indexed). */
        public void rangeUpdate(int l, int r, long delta) {
            bit1.add(l, delta);
            bit1.add(r + 1, -delta);
            bit2.add(l, delta * (l - 1));
            bit2.add(r + 1, -delta * r);
        }

        /** Queries prefix sum [0..idx]. */
        public long queryPrefix(int idx) {
            return bit1.queryPrefix(idx) * idx - bit2.queryPrefix(idx);
        }

        /** Queries range sum [l..r]. */
        public long queryRange(int l, int r) {
            if (l > r) return 0;
            return queryPrefix(r) - (l > 0 ? queryPrefix(l - 1) : 0);
        }
    }

    // ==========================================
    // 3. 2D FENWICK TREE (Point Update, 2D Submatrix Query)
    // ==========================================
    public static class FenwickTree2D {
        private final int rows, cols;
        private final long[][] tree;

        public FenwickTree2D(int rows, int cols) {
            this.rows = rows;
            this.cols = cols;
            this.tree = new long[rows + 1][cols + 1];
        }

        public void add(int r, int c, long delta) {
            for (int i = r + 1; i <= rows; i += (i & -i)) {
                for (int j = c + 1; j <= cols; j += (j & -j)) {
                    tree[i][j] += delta;
                }
            }
        }

        public long queryPrefix(int r, int c) {
            long sum = 0;
            for (int i = r + 1; i > 0; i -= (i & -i)) {
                for (int j = c + 1; j > 0; j -= (j & -j)) {
                    sum += tree[i][j];
                }
            }
            return sum;
        }

        public long querySubmatrix(int r1, int c1, int r2, int c2) {
            return queryPrefix(r2, c2)
                 - (r1 > 0 ? queryPrefix(r1 - 1, c2) : 0)
                 - (c1 > 0 ? queryPrefix(r2, c1 - 1) : 0)
                 + (r1 > 0 && c1 > 0 ? queryPrefix(r1 - 1, c1 - 1) : 0);
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Binary Indexed Tree (Fenwick) Demonstration ===");

        long[] arr = {3, 2, -1, 6, 5, 4, -3, 3, 7, 2};
        System.out.println("1. Initial Array: " + Arrays.toString(arr));
        FenwickTree bit = new FenwickTree(arr);
        System.out.println("   Range sum [2..6] (expected 11): " + bit.queryRange(2, 6));

        System.out.println("   Updating index 3 by +4...");
        bit.add(3, 4);
        System.out.println("   New range sum [2..6] (expected 15): " + bit.queryRange(2, 6));

        System.out.println("\n2. Range Update, Range Query BIT:");
        RangeUpdateRangeQueryBIT rbit = new RangeUpdateRangeQueryBIT(10);
        rbit.rangeUpdate(2, 5, 10);
        rbit.rangeUpdate(4, 7, 5);
        System.out.println("   Range sum [0..3]: " + rbit.queryRange(0, 3) + " (indices 2,3 have 10 each = 20)");
        System.out.println("   Range sum [2..7]: " + rbit.queryRange(2, 7) + " (2..3: 10*2, 4..5: 15*2, 6..7: 5*2 = 60)");

        System.out.println("\n3. 2D Fenwick Tree:");
        FenwickTree2D bit2d = new FenwickTree2D(4, 4);
        bit2d.add(1, 1, 5);
        bit2d.add(2, 2, 10);
        System.out.println("   Submatrix [0..2, 0..2] sum: " + bit2d.querySubmatrix(0, 0, 2, 2) + " (expected 15)");
    }
}
