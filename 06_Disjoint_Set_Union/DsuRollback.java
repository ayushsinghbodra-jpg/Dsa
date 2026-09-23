/*
 * Learning perspective for DsuRollback
 *
 * 1. Core idea:
 *    This rollback DSU can "un-merge" sets. Path compression is disabled so trees
 *    are never flattened; find(i) just climbs parent[i] (bounded height O(log n) by
 *    union by size). Because no irreversible compression happens, every union can be
 *    undone: parent[]/size[] changes are saved as State objects (u, v, rootU, rootV,
 *    sizeRootU, merged) on the history Deque (a stack). union() always records first,
 *    then modifies the arrays; rollback() pops a State and restores parent[rootV]
 *    and size[rootU] of the larger root in O(1). getCheckpoint() returns history.size()
 *    and rollbackToCheckpoint(int) pops until that size is reached.
 *
 * 2. Why it matters:
 *    No-rollback DSU supports only addition of edges. Dynamic connectivity problems
 *    (edges added AND deleted over time) and divide-and-conquer-on-time strategies
 *    need to undo merges cheaply. This DSU powers offline algorithms where each
 *    recursion step adds edges, recurses, then rolls back to the state before recursing.
 *    It trades the ~O(1) amortized find of path compression for undoable O(log n) finds,
 *    which is the right trade for such problems.
 *
 * 3. Step-by-step run:
 *    1. RollbackDSU(5) sets parent[i] = i, size[i] = 1, empty history.
 *    2. union(0, 1): both are roots; 1 is attached under 0, State(0,1,...merged=true)
 *       is pushed, componentCount -> 4.
 *    3. union(2, 3): same, pushes again, componentCount -> 3.
 *    4. checkpoint = getCheckpoint() == 2.
 *    5. union(1, 2): find(1)=0, find(2)=2, sizes 2 vs 2; 2 joins 0's tree and another
 *       State is pushed -> componentCount 2.
 *    6. rollbackToCheckpoint(2) pops the last State and disconnects root 2 from root 0,
 *       restoring the previous componentCount of 3. Union(0,1) and union(2,3) survive.
 *
 * 4. Time & space:
 *    find/union: O(log n) worst case (no compression, union by size). rollback: O(1)
 *    per undo, O(k) to roll back k states. Space: O(n + number of states pushed).
 */

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Disjoint Set Union with Rollback (Undoable DSU).
 *
 * <h2>Core Concept & Invariant</h2>
 * When implementing offline dynamic connectivity (adding and deleting edges) or divide-and-conquer on time,
 * standard path compression <b>destroys history</b> and cannot be undone efficiently.
 *
 * <p><b>Rollback DSU Strategy:</b></p>
 * <ol>
 *   <li>Disable path compression (use strictly <b>Union by Size / Rank</b>).</li>
 *   <li>Record every modification {@code (childNode, oldParent, oldSize)} onto an operation history stack.</li>
 *   <li>To undo/rollback, pop the history stack and restore modified fields in O(1) time per operation.</li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Tree Height:</b> Strictly bounded by &le; log_2(N).</li>
 *   <li><b>Find Time:</b> O(log N)</li>
 *   <li><b>Union Time:</b> O(log N)</li>
 *   <li><b>Rollback 1 Step:</b> O(1)</li>
 *   <li><b>Space Complexity:</b> &Theta;(N + number of saved states).</li>
 * </ul>
 */
public class DsuRollback {

    public static class RollbackDSU {
        private static class State {
            int u, v;
            int rootU, rootV;
            int sizeRootU;
            boolean merged;

            State(int u, int v, int rootU, int rootV, int sizeRootU, boolean merged) {
                this.u = u; this.v = v;
                this.rootU = rootU; this.rootV = rootV;
                this.sizeRootU = sizeRootU;
                this.merged = merged;
            }
        }

        private final int[] parent;
        private final int[] size;
        private final Deque<State> history;
        private int componentCount;

        public RollbackDSU(int n) {
            this.parent = new int[n];
            this.size = new int[n];
            this.history = new ArrayDeque<>();
            this.componentCount = n;
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        /** Find without path compression: strictly O(log n) tree traversal. */
        public int find(int i) {
            while (parent[i] != i) {
                i = parent[i];
            }
            return i;
        }

        /** Unions u and v and records state to history stack. */
        public boolean union(int u, int v) {
            int rootU = find(u);
            int rootV = find(v);
            if (rootU == rootV) {
                history.push(new State(u, v, rootU, rootV, size[rootU], false));
                return false;
            }

            // Union by size
            if (size[rootU] < size[rootV]) {
                int t = rootU; rootU = rootV; rootV = t;
            }

            // Merge rootV into rootU
            history.push(new State(u, v, rootU, rootV, size[rootU], true));
            parent[rootV] = rootU;
            size[rootU] += size[rootV];
            componentCount--;
            return true;
        }

        /** Returns current history snapshot size (checkpoint). */
        public int getCheckpoint() {
            return history.size();
        }

        /** Rolls back to a previously saved checkpoint. */
        public void rollbackToCheckpoint(int checkpoint) {
            while (history.size() > checkpoint) {
                rollback();
            }
        }

        /** Rolls back the single most recent union operation. */
        public void rollback() {
            if (history.isEmpty()) return;
            State s = history.pop();
            if (s.merged) {
                parent[s.rootV] = s.rootV;
                size[s.rootU] = s.sizeRootU;
                componentCount++;
            }
        }

        public boolean isConnected(int u, int v) {
            return find(u) == find(v);
        }

        public int getComponentCount() {
            return componentCount;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== DSU with Rollback Demonstration ===");

        int n = 5;
        RollbackDSU dsu = new RollbackDSU(n);

        System.out.println("1. Union(0, 1) and Union(2, 3)...");
        dsu.union(0, 1);
        dsu.union(2, 3);
        System.out.println("   Connected(0, 1): " + dsu.isConnected(0, 1) + " (Expected: true)");
        System.out.println("   Connected(0, 2): " + dsu.isConnected(0, 2) + " (Expected: false)");

        // Save checkpoint
        int checkpoint = dsu.getCheckpoint();
        System.out.println("\n2. Saved checkpoint at state size: " + checkpoint);

        System.out.println("   Union(1, 2) (connecting component {0,1} to {2,3})...");
        dsu.union(1, 2);
        System.out.println("   Connected(0, 3): " + dsu.isConnected(0, 3) + " (Expected: true)");
        System.out.println("   Component count: " + dsu.getComponentCount() + " (Expected: 2)");

        System.out.println("\n3. Rolling back to checkpoint...");
        dsu.rollbackToCheckpoint(checkpoint);

        System.out.println("   Connected(0, 3) after rollback: " + dsu.isConnected(0, 3) + " (Expected: false)");
        System.out.println("   Connected(0, 1) preserved: " + dsu.isConnected(0, 1) + " (Expected: true)");
        System.out.println("   Component count restored: " + dsu.getComponentCount() + " (Expected: 3)");
    }
}
