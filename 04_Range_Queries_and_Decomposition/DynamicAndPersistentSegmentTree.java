/*
 * Learning perspective for DynamicAndPersistentSegmentTree
 *
 * 1. Core idea:
 *    Two tree flavors that avoid storing nodes that are never used:
 *      - DynamicSegmentTree: a pointer-based tree where child nodes (Node with sum,
 *        lazy, left, right) are created on demand. Because the range is given as
 *        coordinates [minRange..maxRange] (e.g. [0, 10^9]) instead of an array,
 *        add() and query() recurse over coordinate space and do `new Node()` only
 *        when entering a child that does not exist yet. Range add is supported via
 *        the lazy field and push().
 *      - PersistentSegmentTree (Chairman tree): each insert() copies only the O(log N)
 *        nodes on the root-to-leaf path, leaving the shared left/right untouched, and
 *        records the new root in the `roots` list. Since every prefix has its own
 *        version, queryKthSmallest answers range k-th-smallest queries by subtracting
 *        two roots in queryKthRank.
 *
 * 2. Why it matters:
 *    A normal segment tree needs 4N nodes up front, which is impossible for huge
 *    coordinate ranges. The dynamic tree allocates only nodes that are actually
 *    touched, while the persistent tree preserves history after every insert and
 *    solves classic problems like "k-th smallest in a subarray" in O(log n) per query.
 *
 * 3. Step-by-step walkthrough:
 *    - The main method builds a DynamicSegmentTree over [0, 10^9]. add(100, 200, 5)
 *      starts at root; because the range is not fully covered it returns after pushing
 *      and materializes nodes on the path to [100..200]. The overlapping call
 *      add(150, 250, 10) descends the same path, so query(100, 149) returns
 *      5 * 50 = 250 and query(150, 200) returns (5+10) * 51 = 765, proving overlapping
 *      range adds accumulate on shared sum + lazy fields.
 *    - The PersistentSegmentTree is built from arr = {3, 1, 4, 1, 5, 9, 2, 6, 5}.
 *      The constructor compresses the values into sortedCoords {1, 2, 3, 4, 5, 6, 9},
 *      creates an empty version 0 with buildEmpty, then calls insert() once per
 *      element, storing each root so the `roots` list mirrors every prefix.
 *    - queryKthSmallest(1, 5, 3) takes version 0 and version 5, then queryKthRank
 *      compares the left-subtree counts `rootR.left.count - rootL.left.count`: if that
 *      count >= k it goes left, otherwise right with k -= countLeft. The returned rank
 *      is mapped back through sortedCoords, giving 3 for the range {3, 1, 4, 1, 5}.
 *
 * 4. Time & space complexity:
 *    - Dynamic tree: O(log(MAX_RANGE)) per add/query, allocating O(log(MAX_RANGE))
 *      nodes per update. Persistent tree: O(log N) per insert and per k-th query, with
 *      O(N log N) total nodes across all versions.
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Dynamic Segment Tree and Persistent Segment Tree (Chairman Tree).
 *
 * <h2>1. Dynamic Segment Tree (Pointer / Sparse Allocation)</h2>
 * <ul>
 *   <li><b>Motivation:</b> Handles enormous coordinate ranges (e.g. [0..10^9]) where an array of size 4N is impossible.</li>
 *   <li><b>Mechanism:</b> Allocates child nodes dynamically on-demand only when visited.</li>
 *   <li><b>Complexity:</b> Point update & Range query in O(log(MAX_VAL)), allocating O(log(MAX_VAL)) nodes per update.</li>
 * </ul>
 *
 * <h2>2. Persistent Segment Tree (Fully Persistent)</h2>
 * <ul>
 *   <li><b>Motivation:</b> Preserves previous versions of the tree after every update without copying the whole tree.
 *       Allows historical queries and answers range queries like <b>k-th smallest element in [L, R]</b>.</li>
 *   <li><b>Mechanism (Path Copying):</b> When updating a node, only the O(log N) nodes on the path from root to leaf
 *       are copied and newly created. Unchanged subtrees are shared across versions.</li>
 *   <li><b>Complexity:</b> Point update creates O(log N) new nodes in O(log N) time. Range k-th query in O(log N) time.</li>
 * </ul>
 */
public class DynamicAndPersistentSegmentTree {

    // ==========================================
    // 1. DYNAMIC SEGMENT TREE (Implicit / Sparse)
    // ==========================================
    public static class DynamicSegmentTree {
        public static class Node {
            long sum;
            long lazy;
            Node left, right;
        }

        private final Node root;
        private final long minRange, maxRange;

        public DynamicSegmentTree(long minRange, long maxRange) {
            this.minRange = minRange;
            this.maxRange = maxRange;
            this.root = new Node();
        }

        public void add(long ql, long qr, long val) {
            add(root, minRange, maxRange, ql, qr, val);
        }

        private void add(Node node, long l, long r, long ql, long qr, long val) {
            if (ql <= l && r <= qr) {
                node.sum += val * (r - l + 1);
                node.lazy += val;
                return;
            }
            push(node, l, r);
            long mid = l + (r - l) / 2;
            if (ql <= mid) {
                if (node.left == null) node.left = new Node();
                add(node.left, l, mid, ql, qr, val);
            }
            if (qr > mid) {
                if (node.right == null) node.right = new Node();
                add(node.right, mid + 1, r, ql, qr, val);
            }
            node.sum = (node.left != null ? node.left.sum : 0) + (node.right != null ? node.right.sum : 0);
        }

        public long query(long ql, long qr) {
            return query(root, minRange, maxRange, ql, qr);
        }

        private long query(Node node, long l, long r, long ql, long qr) {
            if (node == null || ql > r || qr < l) return 0;
            if (ql <= l && r <= qr) return node.sum;
            push(node, l, r);
            long mid = l + (r - l) / 2;
            long sum = 0;
            if (ql <= mid && node.left != null) sum += query(node.left, l, mid, ql, qr);
            if (qr > mid && node.right != null) sum += query(node.right, mid + 1, r, ql, qr);
            return sum;
        }

        private void push(Node node, long l, long r) {
            if (node.lazy != 0 && l < r) {
                long mid = l + (r - l) / 2;
                if (node.left == null) node.left = new Node();
                if (node.right == null) node.right = new Node();
                node.left.sum += node.lazy * (mid - l + 1);
                node.left.lazy += node.lazy;
                node.right.sum += node.lazy * (r - mid);
                node.right.lazy += node.lazy;
                node.lazy = 0;
            }
        }
    }

    // ==========================================
    // 2. PERSISTENT SEGMENT TREE (Chairman Tree)
    // ==========================================
    public static class PersistentSegmentTree {
        public static class Node {
            public final int count;
            public final Node left, right;

            public Node(int count, Node left, Node right) {
                this.count = count;
                this.left = left;
                this.right = right;
            }
        }

        private final int[] sortedCoords;
        private final List<Node> roots;
        private final int numCoords;

        public PersistentSegmentTree(int[] initialArr) {
            // Coordinate compression
            int[] sorted = initialArr.clone();
            Arrays.sort(sorted);
            int unique = 0;
            for (int i = 0; i < sorted.length; i++) {
                if (i == 0 || sorted[i] != sorted[i - 1]) sorted[unique++] = sorted[i];
            }
            this.sortedCoords = Arrays.copyOf(sorted, unique);
            this.numCoords = unique;

            this.roots = new ArrayList<>();
            // Version 0: Empty tree
            roots.add(buildEmpty(0, numCoords - 1));

            // Build persistent versions sequentially
            for (int x : initialArr) {
                int rank = Arrays.binarySearch(sortedCoords, x);
                Node newRoot = insert(roots.get(roots.size() - 1), 0, numCoords - 1, rank);
                roots.add(newRoot);
            }
        }

        private Node buildEmpty(int l, int r) {
            if (l == r) return new Node(0, null, null);
            int mid = l + (r - l) / 2;
            return new Node(0, buildEmpty(l, mid), buildEmpty(mid + 1, r));
        }

        private Node insert(Node prev, int l, int r, int targetIdx) {
            if (l == r) {
                return new Node(prev.count + 1, null, null);
            }
            int mid = l + (r - l) / 2;
            if (targetIdx <= mid) {
                return new Node(prev.count + 1, insert(prev.left, l, mid, targetIdx), prev.right);
            } else {
                return new Node(prev.count + 1, prev.left, insert(prev.right, mid + 1, r, targetIdx));
            }
        }

        /**
         * Queries the k-th smallest element (1-indexed) in range [L, R] (1-indexed array bounds).
         * Time: O(log N).
         */
        public int queryKthSmallest(int L, int R, int k) {
            Node rootL = roots.get(L - 1);
            Node rootR = roots.get(R);
            int rank = queryKthRank(rootL, rootR, 0, numCoords - 1, k);
            return sortedCoords[rank];
        }

        private int queryKthRank(Node nodeL, Node nodeR, int l, int r, int k) {
            if (l == r) return l;
            int countLeft = nodeR.left.count - nodeL.left.count;
            int mid = l + (r - l) / 2;
            if (countLeft >= k) {
                return queryKthRank(nodeL.left, nodeR.left, l, mid, k);
            } else {
                return queryKthRank(nodeL.right, nodeR.right, mid + 1, r, k - countLeft);
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Dynamic & Persistent Segment Tree Demonstration ===");

        // 1. Dynamic Segment Tree on massive coordinates [0..1,000,000,000]
        System.out.println("\n1. Testing Dynamic Segment Tree on Range [0, 10^9]:");
        DynamicSegmentTree dynTree = new DynamicSegmentTree(0, 1_000_000_000);
        dynTree.add(100, 200, 5);
        dynTree.add(150, 250, 10);
        System.out.println("   Range sum [100..149] (5 * 50): " + dynTree.query(100, 149) + " (Expected: 250)");
        System.out.println("   Range sum [150..200] (15 * 51): " + dynTree.query(150, 200) + " (Expected: 765)");

        // 2. Persistent Segment Tree for Range K-th Smallest Query
        System.out.println("\n2. Testing Persistent Segment Tree (Chairman Tree) for Range K-th queries:");
        int[] arr = {3, 1, 4, 1, 5, 9, 2, 6, 5};
        System.out.println("   Array (1-indexed): " + Arrays.toString(arr));
        PersistentSegmentTree pst = new PersistentSegmentTree(arr);

        System.out.println("   Range [1..5] elements {3, 1, 4, 1, 5}:");
        System.out.println("     1st smallest (min): " + pst.queryKthSmallest(1, 5, 1) + " (Expected: 1)");
        System.out.println("     2nd smallest:       " + pst.queryKthSmallest(1, 5, 2) + " (Expected: 1)");
        System.out.println("     3rd smallest:       " + pst.queryKthSmallest(1, 5, 3) + " (Expected: 3)");
        System.out.println("     5th smallest (max): " + pst.queryKthSmallest(1, 5, 5) + " (Expected: 5)");

        System.out.println("   Range [6..9] elements {9, 2, 6, 5}:");
        System.out.println("     2nd smallest:       " + pst.queryKthSmallest(6, 9, 2) + " (Expected: 5)");
    }
}
