/*
 * Learning perspective for DsuOnTreeSack
 *
 * 1. Core idea:
 *    "DSU on tree" (Sack's algorithm) answers offline subtree queries by reusing
 *    one global frequency table instead of recomputing per-subtree state. It first
 *    runs dfsSize to record subtreeSize[], the heavyChild[] (largest-subtree child),
 *    and a DFS interval [in[u], out[u]] with tourOrder so every subtree is a
 *    contiguous block. Then dfsSack(u, p, keep) (1) recurses on light children with
 *    keep=false so their data is thrown away afterwards, (2) recurses on the heavy
 *    child with keep=true so its contribution stays pooled in the global freq[]
 *    table, (3) re-adds the light-child subtrees plus u via add(), (4) stores
 *    ans[u] = distinctCount, and (5) removes the whole subtree if keep=false.
 *
 * 2. Why it matters:
 *    A naive per-subtree recount is O(n^2) on a chain. DSU on tree makes every
 *    node get inserted into freq[] only when it lies on a "light" edge from its
 *    ancestor, and a node is on at most O(log n) light edges, so total work is
 *    O(n log n). Typical use: count distinct colors, or frequency/dominance
 *    properties, inside every subtree.
 *
 * 3. Step-by-step "how the code runs":
 *    main() builds the sample tree (root 1 with children 2,3; node 2 has children
 *    4,5) and calls solve(1), which zeroes timer and runs dfsSize then dfsSack.
 *    dfsSize fills in[u], out[u], tourOrder, subtreeSize and heavyChild: node 2 is
 *    the heavy child of 1 (size 3 > size 1). dfsSack(1,0,false) recurses on light
 *    child 3 (keep=false: it adds color 1, records ans[3]=1, erases), then on heavy
 *    child 2 (keep=true), which itself recursed light child 5 (kept=false), heavy
 *    child 4 (kept=true), added 4, 5, and 2 to freq, recorded ans[2]=2, and kept
 *    that pool. Back at 1, the light subtree [in[3],out[3]] plus node 1 are added,
 *    giving ans[1]=3 distinct colors {1,2,3}.
 *
 * 4. Time & space complexity:
 *    O(n log n) time because each node is added/removed O(log n) times (once per
 *    light edge above it); pre-processing dfsSize is O(n). Space is O(n + maxColor)
 *    for adj, arrays, freq, and ans.
 */

import java.util.*;

/**
 * DSU on Tree (Sack / Small-to-Large Merging on Trees).
 *
 * <h2>Core Concept & Invariant</h2>
 * DSU on Tree answers offline queries about vertex subtrees (such as distinct colors, frequency distributions,
 * or dominance properties) in <b>O(N log N)</b> total time.
 *
 * <h3>Algorithm Mechanism:</h3>
 * <ol>
 *   <li>Precompute subtree sizes and identify the <b>heavy child</b> (largest subtree) for each node.</li>
 *   <li>Run {@code dfs(u, keep)}:
 *     <ul>
 *       <li>Recurse on all <b>light children</b> with {@code keep = false} (computing their answers and cleaning up state).</li>
 *       <li>Recurse on the <b>heavy child</b> with {@code keep = true} (preserving its state in global frequency table).</li>
 *       <li>Add contributions of all light children and the current node {@code u} to the global state.</li>
 *       <li>Answer all queries for subtree {@code u}.</li>
 *       <li>If {@code keep == false}, remove all elements in {@code u}'s subtree from global state.</li>
 *     </ul>
 *   </li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time Complexity:</b> &Theta;(N log N) (each node is inserted into the state table at most O(log N) times along light edges).</li>
 *   <li><b>Space Complexity:</b> &Theta;(N + Q)</li>
 * </ul>
 */
public class DsuOnTreeSack {

    public static class SackSolver {
        private final int n;
        private final List<List<Integer>> adj;
        private final int[] colors;
        private final int[] subtreeSize;
        private final int[] heavyChild;
        private final int[] in, out, tourOrder;
        private int timer = 0;

        // Query fields
        private final int[] freq;
        private int distinctCount = 0;
        private final int[] ans;

        public SackSolver(int n, int[] colors) {
            this.n = n;
            this.colors = colors;
            this.adj = new ArrayList<>(n + 1);
            for (int i = 0; i <= n; i++) adj.add(new ArrayList<>());
            this.subtreeSize = new int[n + 1];
            this.heavyChild = new int[n + 1];
            this.in = new int[n + 1];
            this.out = new int[n + 1];
            this.tourOrder = new int[n + 1];

            int maxColor = 0;
            for (int c : colors) if (c > maxColor) maxColor = c;
            this.freq = new int[maxColor + 1];
            this.ans = new int[n + 1];
        }

        public void addEdge(int u, int v) {
            adj.get(u).add(v);
            adj.get(v).add(u);
        }

        public void solve(int root) {
            timer = 0;
            dfsSize(root, 0);
            dfsSack(root, 0, false);
        }

        private void dfsSize(int u, int p) {
            subtreeSize[u] = 1;
            heavyChild[u] = 0;
            in[u] = ++timer;
            tourOrder[timer] = u;

            int maxChildSize = 0;
            for (int v : adj.get(u)) {
                if (v != p) {
                    dfsSize(v, u);
                    subtreeSize[u] += subtreeSize[v];
                    if (subtreeSize[v] > maxChildSize) {
                        maxChildSize = subtreeSize[v];
                        heavyChild[u] = v;
                    }
                }
            }
            out[u] = timer;
        }

        private void dfsSack(int u, int p, boolean keep) {
            // 1. Recurse on light children and discard their data
            for (int v : adj.get(u)) {
                if (v != p && v != heavyChild[u]) {
                    dfsSack(v, u, false);
                }
            }

            // 2. Recurse on heavy child and keep its data
            if (heavyChild[u] != 0) {
                dfsSack(heavyChild[u], u, true);
            }

            // 3. Add light children and current node to global state
            for (int v : adj.get(u)) {
                if (v != p && v != heavyChild[u]) {
                    for (int t = in[v]; t <= out[v]; t++) {
                        add(tourOrder[t]);
                    }
                }
            }
            add(u);

            // 4. Record answer for subtree of u
            ans[u] = distinctCount;

            // 5. Clean up if not keeping state for parent
            if (!keep) {
                for (int t = in[u]; t <= out[u]; t++) {
                    remove(tourOrder[t]);
                }
            }
        }

        private void add(int node) {
            int c = colors[node];
            if (++freq[c] == 1) {
                distinctCount++;
            }
        }

        private void remove(int node) {
            int c = colors[node];
            if (--freq[c] == 0) {
                distinctCount--;
            }
        }

        public int[] getSubtreeDistinctCounts() {
            return ans;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== DSU on Tree (Sack) Demonstration ===");

        // Tree structure:
        //       1 (color: 1)
        //     /   \
        //    2(2)  3(1)
        //   / \
        //  4(2) 5(3)
        int n = 5;
        int[] colors = {0, 1, 2, 1, 2, 3};
        SackSolver sack = new SackSolver(n, colors);
        sack.addEdge(1, 2);
        sack.addEdge(1, 3);
        sack.addEdge(2, 4);
        sack.addEdge(2, 5);
        sack.solve(1);

        int[] distinct = sack.getSubtreeDistinctCounts();
        System.out.println("Subtree Distinct Color Counts:");
        for (int i = 1; i <= n; i++) {
            System.out.printf("  Node %d Subtree Distinct Colors: %d%n", i, distinct[i]);
        }
        // Subtree 1 has colors {1, 2, 1, 2, 3} -> 3 distinct
        // Subtree 2 has colors {2, 2, 3} -> 2 distinct
        // Subtree 3 has color {1} -> 1 distinct
        // Subtree 4 has color {2} -> 1 distinct
        // Subtree 5 has color {3} -> 1 distinct
    }
}
