/*
 * Learning perspective for DsuPartiallyPersistent
 *
 * 1. Core idea:
 *    A partially persistent DSU answers "what did the connectivity look like at some
 *    past time t?" while still only modifying the newest state. Every union increments
 *    currentTime and records the timestamp, so the past is never erased:
 *    - parent[v] and time[v] form a versioned edge: v became a child of parent[v]
 *      at time time[v] (roots keep time = Integer.MAX_VALUE, i.e. "never attached").
 *    - No path compression is used, because flattening links would destroy old
 *      histories; instead find(u, t) walks up while time[u] <= t.
 *    - Each root keeps a sizeHistory list of (time, size) entries; getSize(u, t)
 *      binary-searches that list for the largest time <= t.
 *
 * 2. Why it matters:
 *    Many problems need the whole connectivity timeline, e.g. "after which edge does
 *    u and v first become connected" or Kruskal-style queries over a growing graph.
 *    Full persistence copies everything (too slow), but connectivity queries commute,
 *    so an append-only timeline suffices. You pay O(log n) per query instead of the
 *    near-constant classical DSU, and space grows with the number of unions.
 *
 * 3. Step-by-step run:
 *    1. PartiallyPersistentDSU(5): parent[i] = i, time[i] = MAX_VALUE,
 *       every node's sizeHistory starts as [(0, 1)].
 *    2. union(0, 1) -> currentTime = 1; roots 0,1 are free so 1 attaches under 0,
 *       time[1] = 1, and root 0's history becomes [(0,1), (1,2)].
 *    3. union(2, 3) -> time 2; SAME for 3 under 2.
 *    4. union(1, 2) -> time 3; finds roots: find(1,3)=0, find(2,3)=2; sizes 2 vs 2,
 *       so 2 attaches under 0, time[2] = 3, sizeHistory[0] gains (3, 4).
 *    5. isConnected(0, 2, 2) walks: time[0]=MAX > 2 stop at 0; time[2]=3 > 2 stop
 *       at 2 -> roots differ -> false. At t=3, time[2]=3 <= 3 so 2 climbs to 0,
 *       roots match -> true. getSize(0, 1) binary-searches [(0,1),(1,2),(3,4)] for
 *       largest time <= 1 -> size 2.
 *
 * 4. Time & space:
 *    union, find(u,t), isConnected, getSize(u,t): O(log n) (tree height is O(log n)
 *    from union by size; one binary search over a root's history). Space: O(n +
 *    total number of successful unions).
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Partially Persistent Disjoint Set Union.
 *
 * <h2>Core Concept & Invariant</h2>
 * A Partially Persistent DSU allows modifications only to the latest version (append-only timeline),
 * but can query historical connectivity states at any past time {@code t &ge; 0}.
 *
 * <h3>Mechanism:</h3>
 * <ol>
 *   <li>Each node records {@code parent[u]} and the time {@code time[u]} when it became a child of that parent.</li>
 *   <li>Each root maintains a history list {@code sizeHistory[u]} storing pairs {@code (time, size)}.</li>
 *   <li>No path compression is used (to preserve exact historical parent pointers). Tree height is strictly O(log N).</li>
 *   <li>To find the root of {@code u} at time {@code t}: walk up parent links as long as {@code time[u] <= t}.</li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Union(u, v):</b> O(log N)</li>
 *   <li><b>Historical Find / Connected(u, v, t):</b> O(log N)</li>
 *   <li><b>Space:</b> &Theta;(N + total_unions)</li>
 * </ul>
 */
public class DsuPartiallyPersistent {

    public static class PartiallyPersistentDSU {
        private static class SizeEntry {
            int time, size;
            SizeEntry(int time, int size) { this.time = time; this.size = size; }
        }

        private final int[] parent;
        private final int[] time; // Time when parent[u] was set
        private final List<List<SizeEntry>> sizeHistory;
        private int currentTime = 0;

        public PartiallyPersistentDSU(int n) {
            this.parent = new int[n];
            this.time = new int[n];
            this.sizeHistory = new ArrayList<>(n);
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                time[i] = Integer.MAX_VALUE; // Not attached to parent initially
                List<SizeEntry> list = new ArrayList<>();
                list.add(new SizeEntry(0, 1));
                sizeHistory.add(list);
            }
        }

        /** Finds the root of node u at historical timestamp t in O(log n). */
        public int find(int u, int t) {
            while (time[u] <= t) {
                u = parent[u];
            }
            return u;
        }

        /** Merges sets of u and v at next incremented timestamp. Returns the timestamp of this union. */
        public int union(int u, int v) {
            currentTime++;
            int rootU = find(u, currentTime);
            int rootV = find(v, currentTime);

            if (rootU == rootV) return currentTime;

            int sizeU = getSize(rootU, currentTime);
            int sizeV = getSize(rootV, currentTime);

            if (sizeU < sizeV) {
                int t = rootU; rootU = rootV; rootV = t;
            }

            // Merge rootV under rootU
            parent[rootV] = rootU;
            time[rootV] = currentTime;
            sizeHistory.get(rootU).add(new SizeEntry(currentTime, sizeU + sizeV));

            return currentTime;
        }

        public boolean isConnected(int u, int v, int t) {
            return find(u, t) == find(v, t);
        }

        public int getSize(int u, int t) {
            int root = find(u, t);
            List<SizeEntry> list = sizeHistory.get(root);
            // Binary search for entry with largest time <= t
            int low = 0, high = list.size() - 1;
            int ans = 1;
            while (low <= high) {
                int mid = low + (high - low) / 2;
                if (list.get(mid).time <= t) {
                    ans = list.get(mid).size;
                    low = mid + 1;
                } else {
                    high = mid - 1;
                }
            }
            return ans;
        }

        public int getCurrentTime() {
            return currentTime;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Partially Persistent DSU Demonstration ===");

        int n = 5;
        PartiallyPersistentDSU dsu = new PartiallyPersistentDSU(n);

        int t1 = dsu.union(0, 1); // time 1: {0,1}
        int t2 = dsu.union(2, 3); // time 2: {2,3}
        int t3 = dsu.union(1, 2); // time 3: {0,1,2,3}

        System.out.printf("Timestamps: t1=%d, t2=%d, t3=%d%n", t1, t2, t3);

        System.out.println("1. Connected(0, 2) at time 0: " + dsu.isConnected(0, 2, 0) + " (Expected: false)");
        System.out.println("2. Connected(0, 2) at time 2: " + dsu.isConnected(0, 2, 2) + " (Expected: false)");
        System.out.println("3. Connected(0, 2) at time 3: " + dsu.isConnected(0, 2, 3) + " (Expected: true)");
        System.out.println("4. Component size of node 0 at time 1: " + dsu.getSize(0, 1) + " (Expected: 2)");
        System.out.println("5. Component size of node 0 at time 3: " + dsu.getSize(0, 3) + " (Expected: 4)");
    }
}
