/*
 * Learning perspective for ConvexHullTrick
 *
 * 1. Core idea:
 *    CHT optimises recurrences of the shape
 *      dp[i] = min over j of { dp[j] + m_j * x_i + c_j }
 *    Each candidate j is treated as a straight line y = m_j * x + c_j, so choosing
 *    the best transition at index i means asking "which line is lowest at x = x_i?".
 *    The file shows two engines for that question:
 *      - MonotonicCHT keeps only the lines that can ever be the minimum, in a deque.
 *        addLine discards a middle line l2 whenever l1 and l3 already cover its
 *        useful range (isRedundant compares the two intersection x's), and queryMin
 *        pops the front line while the next line is still better at the current x.
 *      - LiChaoTree keeps one "dominant line" per segment of the x-range. Inserting
 *        a line compares it against the node's line at l, mid and r: the line better
 *        at mid stays at the node and the loser descends into the left or right half.
 *        queryMin returns the minimum of the node's line and the recursive child's
 *        answer.
 *
 * 2. Why it matters:
 *    A naive min over j < i evaluation is O(n^2). CHT brings it to O(n) with
 *    monotonic slopes and x (or O(log X) per op with a Li Chao tree for arbitrary
 *    query order). It powers many "divide the array into farms / choose K lines /
 *    partition with linear cost" DP problems, and this code implements both the
 *    deque hull and the segment-tree version directly.
 *
 * 3. How the code runs:
 *    - MonotonicCHT: insert y=5x+10, y=3x+18, y=1x+30 (decreasing slopes). At query
 *      x=2 the front line y=5x+10 wins and returns 20, at x=5 the pop discovers
 *      y=3x+18 is better so 33 is returned, at x=8 the hull switches to y=1x+30 and
 *      returns 38 --- the active line changes exactly at the intersection x with its
 *      neighbour.
 *    - LiChaoTree: built over [0, 100] with a sentinel line (0, Long.MAX/2) at the
 *      root. Every addLine keeps at each visited node the line that wins at mid,
 *      recursing the loser towards the side containing its winning interval.
 *      queryMin walks from the root down the child that contains x, taking the min
 *      of every line stored along that root-to-leaf path. Query x=5 returns 33 too.
 *
 * 4. Time & space complexity:
 *    - MonotonicCHT: O(n) total insertions (amortised O(1) per line), O(1) per
 *      query with increasing x; O(n) deque storage.
 *    - LiChaoTree: O(log(maxX)) per insertion and per query, O(maxX) worst-case.
 */

import java.util.*;

/**
 * Convex Hull Trick (CHT) & Li Chao Segment Tree.
 *
 * <h2>Core Concept & Invariant</h2>
 * Optimizes DP recurrences of the form:
 * <pre>
 *   dp[i] = min_{j < i} { dp[j] + m_j &times; x_i + c_j }
 * </pre>
 * Geometrically, each candidate {@code j} defines a line $y = m_j \cdot x + c_j$.
 * Finding the optimal $j$ corresponds to finding the lower envelope of a set of lines evaluated at $x = x_i$.
 *
 * <h2>1. Static / Monotonic CHT (Deque)</h2>
 * <ul>
 *   <li>When slopes $m_j$ are monotonically decreasing/increasing: Maintain lower envelope lines using a Deque.</li>
 *   <li><b>Complexity:</b> Amortized O(1) insertion, O(1) query with monotonic $x$. Total time &Theta;(N).</li>
 * </ul>
 *
 * <h2>2. Li Chao Segment Tree (Arbitrary Slopes & Queries)</h2>
 * <ul>
 *   <li>When slopes and query $x$ arrive in arbitrary order: A Li Chao tree stores the dominant line over interval $[L, R]$.</li>
 *   <li><b>Complexity:</b> O(log(MAX_X)) per line insertion and query.</li>
 * </ul>
 */
public class ConvexHullTrick {

    // ==========================================
    // 1. MONOTONIC CONVEX HULL TRICK (Deque)
    // ==========================================
    public static class MonotonicCHT {
        private static class Line {
            final long m, c; // y = m * x + c
            Line(long m, long c) { this.m = m; this.c = c; }
            long eval(long x) { return m * x + c; }
        }

        private final Deque<Line> deque = new ArrayDeque<>();

        // Checks if line l2 is rendered redundant by l1 and l3
        private boolean isRedundant(Line l1, Line l2, Line l3) {
            // Intersection(l1, l2) >= Intersection(l2, l3)
            return (double)(l2.c - l1.c) / (l1.m - l2.m) >= (double)(l3.c - l2.c) / (l2.m - l3.m);
        }

        /** Inserts line y = m*x + c with strictly decreasing slopes m. */
        public void addLine(long m, long c) {
            Line l3 = new Line(m, c);
            while (deque.size() >= 2) {
                Line l2 = deque.pollLast();
                Line l1 = deque.peekLast();
                if (!isRedundant(l1, l2, l3)) {
                    deque.addLast(l2);
                    break;
                }
            }
            deque.addLast(l3);
        }

        /** Queries minimum y value for a given x (assuming x is queried in increasing order). */
        public long queryMin(long x) {
            while (deque.size() >= 2) {
                Line l1 = deque.pollFirst();
                Line l2 = deque.peekFirst();
                if (l1.eval(x) >= l2.eval(x)) {
                    // l2 is strictly better, discard l1
                } else {
                    deque.addFirst(l1);
                    break;
                }
            }
            return deque.peekFirst().eval(x);
        }
    }

    // ==========================================
    // 2. LI CHAO SEGMENT TREE (Arbitrary Slopes & X)
    // ==========================================
    public static class LiChaoTree {
        private static class Line {
            final long m, c;
            Line(long m, long c) { this.m = m; this.c = c; }
            long eval(long x) { return m * x + c; }
        }

        private static class Node {
            Line line;
            Node left, right;
            Node(Line line) { this.line = line; }
        }

        private final Node root;
        private final long minX, maxX;

        public LiChaoTree(long minX, long maxX) {
            this.minX = minX;
            this.maxX = maxX;
            this.root = new Node(new Line(0, Long.MAX_VALUE / 2));
        }

        public void addLine(long m, long c) {
            addLine(root, minX, maxX, new Line(m, c));
        }

        private void addLine(Node node, long l, long r, Line newLine) {
            long mid = l + (r - l) / 2;
            boolean leftBetter = newLine.eval(l) < node.line.eval(l);
            boolean midBetter = newLine.eval(mid) < node.line.eval(mid);

            if (midBetter) {
                Line tmp = node.line;
                node.line = newLine;
                newLine = tmp;
            }

            if (l == r) return;

            if (leftBetter != midBetter) {
                if (node.left == null) node.left = new Node(new Line(0, Long.MAX_VALUE / 2));
                addLine(node.left, l, mid, newLine);
            } else {
                if (node.right == null) node.right = new Node(new Line(0, Long.MAX_VALUE / 2));
                addLine(node.right, mid + 1, r, newLine);
            }
        }

        public long queryMin(long x) {
            return queryMin(root, minX, maxX, x);
        }

        private long queryMin(Node node, long l, long r, long x) {
            if (node == null) return Long.MAX_VALUE / 2;
            long ans = node.line.eval(x);
            if (l == r) return ans;
            long mid = l + (r - l) / 2;
            if (x <= mid) {
                ans = Math.min(ans, queryMin(node.left, l, mid, x));
            } else {
                ans = Math.min(ans, queryMin(node.right, mid + 1, r, x));
            }
            return ans;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Convex Hull Trick & Li Chao Tree Demonstration ===");

        // 1. Monotonic CHT: Lines with decreasing slopes: y = 5x + 10, y = 3x + 18, y = 1x + 30
        MonotonicCHT cht = new MonotonicCHT();
        cht.addLine(5, 10);
        cht.addLine(3, 18);
        cht.addLine(1, 30);

        System.out.println("1. Monotonic CHT Query x = 2: " + cht.queryMin(2) + " (Expected: 20 [5*2+10])");
        System.out.println("   Monotonic CHT Query x = 5: " + cht.queryMin(5) + " (Expected: 33 [3*5+18])");
        System.out.println("   Monotonic CHT Query x = 8: " + cht.queryMin(8) + " (Expected: 38 [1*8+30])");

        // 2. Li Chao Tree
        LiChaoTree liChao = new LiChaoTree(0, 100);
        liChao.addLine(5, 10);
        liChao.addLine(3, 18);
        liChao.addLine(1, 30);
        System.out.println("\n2. Li Chao Tree Query x = 5: " + liChao.queryMin(5) + " (Expected: 33)");
    }
}
