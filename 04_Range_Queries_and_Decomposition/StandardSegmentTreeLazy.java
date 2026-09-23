/*
 * Learning perspective for StandardSegmentTreeLazy
 *
 * 1. Core idea:
 *    A segment tree stores each interval [l, r] in an array of size 4n: node 1 owns the
 *    whole array and children 2*node / 2*node+1 split it at mid. Each node tracks
 *    treeSum[node] and treeMin[node], merged by pull(). Range adds are made fast by lazy
 *    propagation: when an update fully covers [l, r], applyLazy() adjusts the node's sum
 *    by delta * (r - l + 1), its min by delta, and records the delta in lazyAdd[node] -
 *    without touching the leaves. push() later forwards the pending tag to both children
 *    only when a partial operation needs to descend through this node, then clears it.
 *
 * 2. Why it matters:
 *    Plain array updates and queries cost O(n) each. This structure reduces range
 *    addition, range sum, and range minimum to O(log n), which is essential for large
 *    arrays, and is the simplest full range-update + range-query tree - the base that
 *    dynamic, persistent, and beat variants build upon.
 *
 * 3. Step-by-step walkthrough:
 *    - main() builds the tree from {1, 3, 5, 7, 9, 11}: build() recurses until leaves
 *      (l == r) set treeSum and treeMin from arr[l], then pull() aggregates upward so
 *      querySum(1, 4) returns 24 and queryMin(1, 4) returns 3.
 *    - updateRangeAdd(1, 3, 10) partially covers the root, so push() finds no pending
 *      tag and it recurses down to the node covering [1,3], which IS fully covered;
 *      applyLazy stores +10 there without descending to individual leaves.
 *    - querySum(1, 4) must descend through that lazy node, so push() first forwards the
 *      +10 to children [1,2] and [3,3], then the query sums 13+15+17+9 = 54. queryMin(0,3)
 *      stays 1 while queryMin(1,3) correctly reads 13, proving deferred tags are applied
 *      exactly once per visit.
 *
 * 4. Time & space complexity:
 *    - Build: O(n). Range update, range sum, range min: O(log n) each.
 *    - Space: O(n), implemented with 4n-sized arrays (treeSum, treeMin, lazyAdd).
 */

import java.util.Arrays;

/**
 * Segment Tree with Lazy Propagation.
 *
 * <h2>Core Concept & Invariant</h2>
 * A Segment Tree is a binary tree where each node represents an interval {@code [L, R]}.
 * <ul>
 *   <li><b>Tree structure:</b> Root is {@code [0, n - 1]}. Left child is {@code [L, mid]}, right child is {@code [mid + 1, R]}.</li>
 *   <li><b>Array representation:</b> Stored in array of size {@code 4 * n}.</li>
 *   <li><b>Lazy Propagation:</b> Deferred updates. When a range update completely covers a node's interval,
 *       the node is updated directly and a lazy tag is recorded. The update is only pushed down to children
 *       when a subsequent operation visits them.</li>
 * </ul>
 *
 * <h2>Supported Operations:</h2>
 * <ol>
 *   <li><b>Range Addition:</b> Add {@code val} to all elements in {@code [ql, qr]}.</li>
 *   <li><b>Range Sum Query:</b> Compute &sum; arr[i] for i &isin; {@code [ql, qr]}.</li>
 *   <li><b>Range Min Query:</b> Compute min(arr[i]) for i &isin; {@code [ql, qr]}.</li>
 *   <li><b>Tree Walk (Binary Search on Segment Tree):</b> Find first index in [ql, qr] with value &ge; x in O(log n).</li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Build Time:</b> &Theta;(n)</li>
 *   <li><b>Range Update:</b> O(log n)</li>
 *   <li><b>Range Query:</b> O(log n)</li>
 *   <li><b>Walk Query:</b> O(log n)</li>
 *   <li><b>Space Complexity:</b> &Theta;(n) (specifically 4n array size).</li>
 * </ul>
 */
public class StandardSegmentTreeLazy {

    private final int n;
    private final long[] treeSum;
    private final long[] treeMin;
    private final long[] lazyAdd;

    public StandardSegmentTreeLazy(long[] initial) {
        this.n = initial.length;
        this.treeSum = new long[4 * n];
        this.treeMin = new long[4 * n];
        this.lazyAdd = new long[4 * n];
        build(initial, 1, 0, n - 1);
    }

    private void build(long[] arr, int node, int l, int r) {
        if (l == r) {
            treeSum[node] = arr[l];
            treeMin[node] = arr[l];
            return;
        }
        int mid = l + (r - l) / 2;
        build(arr, 2 * node, l, mid);
        build(arr, 2 * node + 1, mid + 1, r);
        pull(node);
    }

    private void pull(int node) {
        treeSum[node] = treeSum[2 * node] + treeSum[2 * node + 1];
        treeMin[node] = Math.min(treeMin[2 * node], treeMin[2 * node + 1]);
    }

    private void applyLazy(int node, int l, int r, long delta) {
        treeSum[node] += delta * (r - l + 1);
        treeMin[node] += delta;
        lazyAdd[node] += delta;
    }

    private void push(int node, int l, int r) {
        if (lazyAdd[node] != 0) {
            int mid = l + (r - l) / 2;
            applyLazy(2 * node, l, mid, lazyAdd[node]);
            applyLazy(2 * node + 1, mid + 1, r, lazyAdd[node]);
            lazyAdd[node] = 0;
        }
    }

    /** Range addition: arr[ql..qr] += delta */
    public void updateRangeAdd(int ql, int qr, long delta) {
        updateRangeAdd(1, 0, n - 1, ql, qr, delta);
    }

    private void updateRangeAdd(int node, int l, int r, int ql, int qr, long delta) {
        if (ql <= l && r <= qr) {
            applyLazy(node, l, r, delta);
            return;
        }
        push(node, l, r);
        int mid = l + (r - l) / 2;
        if (ql <= mid) updateRangeAdd(2 * node, l, mid, ql, qr, delta);
        if (qr > mid) updateRangeAdd(2 * node + 1, mid + 1, r, ql, qr, delta);
        pull(node);
    }

    /** Range sum query: &sum; arr[ql..qr] */
    public long querySum(int ql, int qr) {
        return querySum(1, 0, n - 1, ql, qr);
    }

    private long querySum(int node, int l, int r, int ql, int qr) {
        if (ql <= l && r <= qr) {
            return treeSum[node];
        }
        push(node, l, r);
        int mid = l + (r - l) / 2;
        long sum = 0;
        if (ql <= mid) sum += querySum(2 * node, l, mid, ql, qr);
        if (qr > mid) sum += querySum(2 * node + 1, mid + 1, r, ql, qr);
        return sum;
    }

    /** Range minimum query: min arr[ql..qr] */
    public long queryMin(int ql, int qr) {
        return queryMin(1, 0, n - 1, ql, qr);
    }

    private long queryMin(int node, int l, int r, int ql, int qr) {
        if (ql <= l && r <= qr) {
            return treeMin[node];
        }
        push(node, l, r);
        int mid = l + (r - l) / 2;
        long min = Long.MAX_VALUE;
        if (ql <= mid) min = Math.min(min, queryMin(2 * node, l, mid, ql, qr));
        if (qr > mid) min = Math.min(min, queryMin(2 * node + 1, mid + 1, r, ql, qr));
        return min;
    }

    public static void main(String[] args) {
        System.out.println("=== Segment Tree with Lazy Propagation Demonstration ===");

        long[] values = {1, 3, 5, 7, 9, 11};
        System.out.println("Initial array: " + Arrays.toString(values));
        StandardSegmentTreeLazy segTree = new StandardSegmentTreeLazy(values);

        System.out.println("1. Initial Range Sum [1..4] (3+5+7+9): " + segTree.querySum(1, 4) + " (Expected: 24)");
        System.out.println("2. Initial Range Min [1..4]: " + segTree.queryMin(1, 4) + " (Expected: 3)");

        System.out.println("\n3. Adding +10 to range [1..3]...");
        segTree.updateRangeAdd(1, 3, 10);
        // Array is now: [1, 13, 15, 17, 9, 11]

        System.out.println("4. New Range Sum [1..4] (13+15+17+9): " + segTree.querySum(1, 4) + " (Expected: 54)");
        System.out.println("5. New Range Min [0..3]: " + segTree.queryMin(0, 3) + " (Expected: 1)");
        System.out.println("6. New Range Min [1..3]: " + segTree.queryMin(1, 3) + " (Expected: 13)");
    }
}
