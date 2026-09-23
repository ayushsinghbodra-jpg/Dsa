/*
 * Learning perspective for MoWithUpdates
 *
 * 1. Core idea:
 *    Standard Mo handles a fixed array; Mo with updates adds a third "time" dimension.
 *    Every Query stores (l, r, time) where time = how many updates already happened,
 *    and every Update stores (index, oldVal, newVal). Queries are sorted by
 *    (blockL = l/blockSize, blockR = r/blockSize, time), and a third pointer curT
 *    advances/rewinds through update history. When re-applying or reverting an update,
 *    the code checks whether u.index lies inside [curL, curR]; if so it rebalances
 *    freq[] (remove the old value, add the new one) and then mutates the shadow copy
 *    dynamicArr[].
 *
 * 2. Why it matters:
 *    Classic Mo cannot handle modifications. With block size N^(2/3) this 3D version
 *    reaches O(N^(5/3)) total time and is the standard offline solution for dynamic
 *    range-distinct-style problems, where online segment trees would need far more
 *    machinery.
 *
 * 3. Step-by-step walkthrough:
 *    - main() lists four operations on arr = {1, 2, 3, 4, 1, 2}: query [0,3], update
 *      arr[2]=1, query [0,3], query [2,5]. solveMoWithUpdates walks the ops, turning
 *      query ops into Query objects stamped with updates.size(), and update ops into
 *      Update objects whose oldVal is read from currentArr before currentArr is advanced,
 *      so the recorded old value is correct for later rewinds.
 *    - Queries are sorted by (blockL, blockR, time). The time loops move curT toward
 *      q.time: going forward applies updates.get(curT), going backward restores oldVal.
 *      Only when the update index is inside the current window do freq[] and distinct
 *      change.
 *    - The L/R loops then adjust the window exactly as in MoStandard, and ans[q.id] =
 *      distinct. Query 2 sees the array after arr[2] changed, so [0..3] = {1, 2, 1, 4}
 *      yields 3 distinct values.
 *
 * 4. Time & space complexity:
 *    - O(N^(5/3)) total with block size N^(2/3); each pointer step stays O(1).
 *    - Space: O(N + Q + U) for freq[], queries, and updates.
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 3D Mo's Algorithm (Mo with Updates).
 *
 * <h2>Core Concept & Invariant</h2>
 * Extends Mo's algorithm to support point updates alongside range queries offline.
 * Queries are represented in 3 dimensions: {@code (L, R, Time)}, where {@code Time} is the number of updates
 * that occurred before this query.
 *
 * <h3>Query Sorting Order:</h3>
 * <ol>
 *   <li>Primary sort: {@code L / blockSize}</li>
 *   <li>Secondary sort: {@code R / blockSize}</li>
 *   <li>Tertiary sort: {@code Time}</li>
 * </ol>
 *
 * <h2>Optimal Block Size & Complexity:</h2>
 * <ul>
 *   <li><b>Block size:</b> B = N^(2/3)</li>
 *   <li><b>Time Complexity:</b> O(N^(5/3))</li>
 *   <li><b>Space Complexity:</b> &Theta;(N + Q)</li>
 * </ul>
 */
public class MoWithUpdates {

    public static class Query implements Comparable<Query> {
        public final int id, l, r, time;
        public final int blockL, blockR;

        public Query(int id, int l, int r, int time, int blockSize) {
            this.id = id;
            this.l = l;
            this.r = r;
            this.time = time;
            this.blockL = l / blockSize;
            this.blockR = r / blockSize;
        }

        @Override
        public int compareTo(Query o) {
            if (this.blockL != o.blockL) return Integer.compare(this.blockL, o.blockL);
            if (this.blockR != o.blockR) return Integer.compare(this.blockR, o.blockR);
            return Integer.compare(this.time, o.time);
        }
    }

    public static class Update {
        public final int index;
        public final int oldVal;
        public final int newVal;

        public Update(int index, int oldVal, int newVal) {
            this.index = index;
            this.oldVal = oldVal;
            this.newVal = newVal;
        }
    }

    public static int[] solveMoWithUpdates(int[] initialArr, List<int[]> operations) {
        int n = initialArr.length;
        int blockSize = Math.max(1, (int) Math.pow(n, 2.0 / 3.0));

        int[] currentArr = initialArr.clone();
        List<Query> queries = new ArrayList<>();
        List<Update> updates = new ArrayList<>();

        int queryCount = 0;
        for (int[] op : operations) {
            if (op[0] == 1) { // Query [l, r]
                queries.add(new Query(queryCount++, op[1], op[2], updates.size(), blockSize));
            } else { // Update index pos to val
                int pos = op[1];
                int val = op[2];
                updates.add(new Update(pos, currentArr[pos], val));
                currentArr[pos] = val;
            }
        }

        queries.sort(null);

        // Find max element for frequency array
        int maxVal = 100000;
        int[] freq = new int[maxVal + 1];
        int distinct = 0;
        int[] ans = new int[queryCount];

        int curL = 0, curR = -1, curT = 0;
        int[] dynamicArr = initialArr.clone();

        for (Query q : queries) {
            // Adjust time dimension
            while (curT < q.time) {
                Update u = updates.get(curT);
                if (curL <= u.index && u.index <= curR) {
                    if (--freq[dynamicArr[u.index]] == 0) distinct--;
                    if (++freq[u.newVal] == 1) distinct++;
                }
                dynamicArr[u.index] = u.newVal;
                curT++;
            }
            while (curT > q.time) {
                curT--;
                Update u = updates.get(curT);
                if (curL <= u.index && u.index <= curR) {
                    if (--freq[dynamicArr[u.index]] == 0) distinct--;
                    if (++freq[u.oldVal] == 1) distinct++;
                }
                dynamicArr[u.index] = u.oldVal;
            }

            // Adjust L and R
            while (curL > q.l) {
                curL--;
                if (++freq[dynamicArr[curL]] == 1) distinct++;
            }
            while (curR < q.r) {
                curR++;
                if (++freq[dynamicArr[curR]] == 1) distinct++;
            }
            while (curL < q.l) {
                if (--freq[dynamicArr[curL]] == 0) distinct--;
                curL++;
            }
            while (curR > q.r) {
                if (--freq[dynamicArr[curR]] == 0) distinct--;
                curR--;
            }

            ans[q.id] = distinct;
        }

        return ans;
    }

    public static void main(String[] args) {
        System.out.println("=== 3D Mo's Algorithm (With Updates) Demonstration ===");

        int[] arr = {1, 2, 3, 4, 1, 2};
        System.out.println("Initial array: " + Arrays.toString(arr));

        List<int[]> ops = new ArrayList<>();
        ops.add(new int[]{1, 0, 3}); // Query [0..3]: {1, 2, 3, 4} -> 4 distinct
        ops.add(new int[]{2, 2, 1}); // Update arr[2] = 1 (array: {1, 2, 1, 4, 1, 2})
        ops.add(new int[]{1, 0, 3}); // Query [0..3]: {1, 2, 1, 4} -> 3 distinct
        ops.add(new int[]{1, 2, 5}); // Query [2..5]: {1, 4, 1, 2} -> 3 distinct

        int[] results = solveMoWithUpdates(arr, ops);
        System.out.println("Query Results: " + Arrays.toString(results));
    }
}
