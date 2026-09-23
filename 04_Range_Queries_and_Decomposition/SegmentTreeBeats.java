/*
 * Learning perspective for SegmentTreeBeats
 *
 * 1. Core idea:
 *    Segment Tree Beats (Ji Ruxiao's tree) extends a standard lazy segment tree so a
 *    node remembers the top two distinct values: max1 (largest), max2 (strictly second
 *    largest), maxCount (how often max1 occurs), plus sum. A range chmin
 *    (arr[i] = min(arr[i], v)) becomes cheap via three cases in rangeChmin:
 *      - max1 <= v       : nothing changes            -> "break" condition, return
 *      - max2 < v < max1 : only the maximums change   -> applyChmin (tag), return
 *      - otherwise       : push() and recurse to both children
 *    applyChmin only lowers max1 to limit and subtracts (max1 - v) * maxCount from sum.
 *    A parallel lazyAdd array supports combined range addition; push() flushes both the
 *    pending add tag to the children and the "cap" stored in max1 via applyChmin.
 *
 * 2. Why it matters:
 *    Range-chmin, range-chmax, and range-modulo cannot be done on an ordinary segment
 *    tree because they are not linear operations. Segment Tree Beats handles them in
 *    amortized O(log n) by exploiting the fact that each node's max can only be reduced
 *    a limited number of times, and it is the go-to structure for hard range-modulo,
 *    range-chmin, and historical-value problems.
 *
 * 3. Step-by-step walkthrough:
 *    - The constructor allocates five 4*n arrays and build(1, 0, n-1, arr) fills every
 *      leaf with max1 = arr[i], max2 = Long.MIN_VALUE, maxCount = 1; the demo input is
 *      {5, 2, 8, 8, 3, 10, 8, 1}.
 *    - pull() merges two children into max1/max2/maxCount: when the maxima are equal the
 *      counts add and max2 is the larger of the two second-largests; otherwise the
 *      bigger max1 wins and max2 takes the smaller max1. querySum/queryMax read these.
 *    - rangeChmin(0,7,6) starts at the root where max1 = 10 > 6 and max2 = 8, so the
 *      tag condition (max2 < 6) fails and it pushes and recurses; only subtrees where
 *      max2 < 6 get a direct applyChmin. Elements become [5,2,6,6,3,6,6,1]: sum 35, max 6.
 *    - rangeAdd(2,5,5) then uses the add-lazy path, and the final queryMax = 11 and
 *      querySum = 55 confirm the state stayed consistent after combining both tag kinds.
 *
 * 4. Time & space complexity:
 *    - Amortized O(log n) per range chmin / add / sum / max operation (a full mixed
 *      workload of M operations costs O((N + M) log N)). Space: O(n) across the five
 *      4n-sized arrays.
 */

import java.util.Arrays;

/**
 * Segment Tree Beats (Ji Ruxiao Segment Tree).
 *
 * <h2>Core Concept & Invariant</h2>
 * Segment Tree Beats supports range-modulo / range-chmin / range-chmax operations in amortized O((N + Q) log N) time.
 * For Range Chmin ({@code a[i] = min(a[i], v)}):
 * <ul>
 *   <li>Each node maintains:
 *     <ul>
 *       <li>{@code max1}: Maximum value in subtree.</li>
 *       <li>{@code max2}: Strictly second-largest value in subtree.</li>
 *       <li>{@code maxCount}: Number of occurrences of {@code max1} in subtree.</li>
 *       <li>{@code sum}: Sum of all elements in subtree.</li>
 *     </ul>
 *   </li>
 *   <li><b>Recursion Rules for {@code chmin(node, v)}:</b>
 *     <ol>
 *       <li>If {@code max1 <= v}: Nothing to update, return immediately (Break condition).</li>
 *       <li>If {@code max2 < v < max1}: Only the maximum values change. Update {@code sum += (v - max1) * maxCount},
 *           set {@code max1 = v}, record lazy tag, and return (Tag condition).</li>
 *       <li>If {@code v <= max2}: Push lazy tags down and recurse to both children.</li>
 *     </ol>
 *   </li>
 * </ul>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Amortized Time:</b> O(log n) per range chmin / add / sum query. Total time for M operations: O((N + M) log N).</li>
 *   <li><b>Space Complexity:</b> &Theta;(n).</li>
 * </ul>
 */
public class SegmentTreeBeats {

    private final int n;
    private final long[] max1;
    private final long[] max2;
    private final int[] maxCount;
    private final long[] sum;
    private final long[] lazyAdd;

    public SegmentTreeBeats(long[] arr) {
        this.n = arr.length;
        int size = 4 * n;
        max1 = new long[size];
        max2 = new long[size];
        maxCount = new int[size];
        sum = new long[size];
        lazyAdd = new long[size];
        build(1, 0, n - 1, arr);
    }

    private void build(int node, int l, int r, long[] arr) {
        lazyAdd[node] = 0;
        if (l == r) {
            max1[node] = arr[l];
            max2[node] = Long.MIN_VALUE;
            maxCount[node] = 1;
            sum[node] = arr[l];
            return;
        }
        int mid = l + (r - l) / 2;
        build(2 * node, l, mid, arr);
        build(2 * node + 1, mid + 1, r, arr);
        pull(node);
    }

    private void pull(int node) {
        int left = 2 * node, right = 2 * node + 1;
        sum[node] = sum[left] + sum[right];

        if (max1[left] == max1[right]) {
            max1[node] = max1[left];
            max2[node] = Math.max(max2[left], max2[right]);
            maxCount[node] = maxCount[left] + maxCount[right];
        } else if (max1[left] > max1[right]) {
            max1[node] = max1[left];
            max2[node] = Math.max(max2[left], max1[right]);
            maxCount[node] = maxCount[left];
        } else {
            max1[node] = max1[right];
            max2[node] = Math.max(max1[left], max2[right]);
            maxCount[node] = maxCount[right];
        }
    }

    private void applyAdd(int node, int l, int r, long delta) {
        sum[node] += delta * (r - l + 1);
        max1[node] += delta;
        if (max2[node] != Long.MIN_VALUE) {
            max2[node] += delta;
        }
        lazyAdd[node] += delta;
    }

    private void applyChmin(int node, long limit) {
        if (max1[node] <= limit) return;
        sum[node] -= (max1[node] - limit) * maxCount[node];
        max1[node] = limit;
    }

    private void push(int node, int l, int r) {
        int mid = l + (r - l) / 2;
        int left = 2 * node, right = 2 * node + 1;

        if (lazyAdd[node] != 0) {
            applyAdd(left, l, mid, lazyAdd[node]);
            applyAdd(right, mid + 1, r, lazyAdd[node]);
            lazyAdd[node] = 0;
        }

        applyChmin(left, max1[node]);
        applyChmin(right, max1[node]);
    }

    /** Range Chmin: arr[i] = min(arr[i], v) for i in [ql..qr]. */
    public void rangeChmin(int ql, int qr, long v) {
        rangeChmin(1, 0, n - 1, ql, qr, v);
    }

    private void rangeChmin(int node, int l, int r, int ql, int qr, long v) {
        if (ql <= l && r <= qr && max1[node] <= v) {
            return; // Break condition
        }
        if (ql <= l && r <= qr && max2[node] < v) {
            applyChmin(node, v); // Tag condition
            return;
        }
        push(node, l, r);
        int mid = l + (r - l) / 2;
        if (ql <= mid) rangeChmin(2 * node, l, mid, ql, qr, v);
        if (qr > mid) rangeChmin(2 * node + 1, mid + 1, r, ql, qr, v);
        pull(node);
    }

    /** Range Add: arr[i] += delta for i in [ql..qr]. */
    public void rangeAdd(int ql, int qr, long delta) {
        rangeAdd(1, 0, n - 1, ql, qr, delta);
    }

    private void rangeAdd(int node, int l, int r, int ql, int qr, long delta) {
        if (ql <= l && r <= qr) {
            applyAdd(node, l, r, delta);
            return;
        }
        push(node, l, r);
        int mid = l + (r - l) / 2;
        if (ql <= mid) rangeAdd(2 * node, l, mid, ql, qr, delta);
        if (qr > mid) rangeAdd(2 * node + 1, mid + 1, r, ql, qr, delta);
        pull(node);
    }

    /** Range Sum query: &sum; arr[ql..qr]. */
    public long querySum(int ql, int qr) {
        return querySum(1, 0, n - 1, ql, qr);
    }

    private long querySum(int node, int l, int r, int ql, int qr) {
        if (ql <= l && r <= qr) {
            return sum[node];
        }
        push(node, l, r);
        int mid = l + (r - l) / 2;
        long total = 0;
        if (ql <= mid) total += querySum(2 * node, l, mid, ql, qr);
        if (qr > mid) total += querySum(2 * node + 1, mid + 1, r, ql, qr);
        return total;
    }

    /** Range Max query: max(arr[ql..qr]). */
    public long queryMax(int ql, int qr) {
        return queryMax(1, 0, n - 1, ql, qr);
    }

    private long queryMax(int node, int l, int r, int ql, int qr) {
        if (ql <= l && r <= qr) {
            return max1[node];
        }
        push(node, l, r);
        int mid = l + (r - l) / 2;
        long max = Long.MIN_VALUE;
        if (ql <= mid) max = Math.max(max, queryMax(2 * node, l, mid, ql, qr));
        if (qr > mid) max = Math.max(max, queryMax(2 * node + 1, mid + 1, r, ql, qr));
        return max;
    }

    public static void main(String[] args) {
        System.out.println("=== Segment Tree Beats (Ji Ruxiao) Demonstration ===");

        long[] initial = {5, 2, 8, 8, 3, 10, 8, 1};
        System.out.println("Initial array: " + Arrays.toString(initial));
        SegmentTreeBeats beats = new SegmentTreeBeats(initial);

        System.out.println("1. Initial Range Sum [0..7]: " + beats.querySum(0, 7) + " (Expected: 45)");
        System.out.println("2. Initial Range Max [0..7]: " + beats.queryMax(0, 7) + " (Expected: 10)");

        System.out.println("\n3. Applying Range Chmin on [0..7] with value 6 (caps elements > 6 to 6)...");
        beats.rangeChmin(0, 7, 6);
        // Elements became: [5, 2, 6, 6, 3, 6, 6, 1]
        System.out.println("4. New Range Sum [0..7]: " + beats.querySum(0, 7) + " (Expected: 35)");
        System.out.println("5. New Range Max [0..7]: " + beats.queryMax(0, 7) + " (Expected: 6)");

        System.out.println("\n6. Adding +5 to range [2..5]...");
        beats.rangeAdd(2, 5, 5);
        // Elements became: [5, 2, 11, 11, 8, 11, 6, 1]
        System.out.println("7. New Range Max [0..7]: " + beats.queryMax(0, 7) + " (Expected: 11)");
        System.out.println("8. New Range Sum [0..7]: " + beats.querySum(0, 7) + " (Expected: 55)");
    }
}
