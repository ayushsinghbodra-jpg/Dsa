/*
 * Learning perspective for LineSweepIntersections
 *
 * 1. Core idea:
 *    Solves the closest-pair-of-points problem by sweeping a vertical line left to right. Points are sorted
 *    by x; the active set is a TreeSet ordered by y and contains only points whose x is within d of the
 *    current point (the vertical strip). For the current point p we query all active points with y in
 *    [p.y - d, p.y + d] using a range "subSet" - the classic fact that at most ~6 other points can sit in
 *    the d x 2d bounding box keeps each query O(1) amortized. Every time a closer pair is found, d shrinks,
 *    which also shrinks the strip and prunes old points from the front (leftPtr).
 *
 * 2. Why it matters:
 *    - The brute-force O(N^2) pairwise check hits a wall at ~10^4 points. This sweep needs O(N log N).
 *    - Line sweep is a core computational-geometry pattern (used for segment intersections, union of areas,
 *      and visibility windows), and closest pair appears in clustering and graphics/collision detection.
 *
 * 3. How the code runs (follow findClosestPair in main):
 *    - main passes 6 points; findClosestPair clones and sorts them by x (then y) using Point.compareTo.
 *    - d starts at +infinity; leftPtr tracks the first point still within the active strip.
 *    - The loop advances the sweep line one point at a time:
 *        * While the x-distance between the current point and points[leftPtr] exceeds d, those old points are
 *          removed from the TreeSet (they can no longer beat d) and leftPtr advances.
 *        * A range query grabs every active point with y between p.y - d and p.y + d via
 *          activeSet.subSet(lowerBound, true, upperBound, true) (bounds inclusive, using the y-order comparator
 *          that breaks ties by x).
 *        * For each candidate, the Euclidean distance is computed; if it is < d, the new best pair (bestP1,
 *          bestP2) is locked in and d shrinks - which only tightens the strip for future steps.
 *        * The current point is added to the active set and the sweep continues.
 *    - The loop returns the final d and the two points; main prints the pair and the distance (~1.4142 for
 *      (2,3) and (3,4)).
 *
 * 4. Time & space complexity:
 *    - O(N log N) time (sorting plus N TreeSet operations); space is O(N) for the set of active points.
 */

import java.util.*;

/**
 * Line Sweep Algorithm (Closest Pair of 2D Points & Segment Intersections).
 *
 * <h2>Core Concept & Invariant</h2>
 * A vertical sweep line moves across the plane from left to right (sorted by $x$-coordinate).
 *
 * <h3>Closest Pair of Points in O(N log N):</h3>
 * <ol>
 *   <li>Sort points by $x$-coordinate. Maintain minimum distance $d = \min \text{dist}$.</li>
 *   <li>Maintain active points in a geometric vertical strip $[x - d, x]$ using a balanced BST ({@code TreeSet}) ordered by $y$-coordinate.</li>
 *   <li>For each point $(x, y)$, query $y \in [y - d, y + d]$ in the TreeSet. At most 6 candidates can fit in this $d \times 2d$ bounding box!</li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time Complexity:</b> &Theta;(N log N).</li>
 *   <li><b>Space Complexity:</b> &Theta;(N).</li>
 * </ul>
 */
public class LineSweepIntersections {

    public static class Point implements Comparable<Point> {
        public final double x, y;
        public Point(double x, double y) { this.x = x; this.y = y; }

        public int compareTo(Point o) {
            if (Math.abs(this.x - o.x) > 1e-9) return Double.compare(this.x, o.x);
            return Double.compare(this.y, o.y);
        }

        public double distSq(Point o) {
            return (x - o.x) * (x - o.x) + (y - o.y) * (y - o.y);
        }

        @Override
        public String toString() { return String.format("(%.2f, %.2f)", x, y); }
    }

    public static class ClosestPairResult {
        public final double distance;
        public final Point p1, p2;

        public ClosestPairResult(double distance, Point p1, Point p2) {
            this.distance = distance;
            this.p1 = p1;
            this.p2 = p2;
        }
    }

    /** Finds the closest pair of points in O(N log N) using Line Sweep. */
    public static ClosestPairResult findClosestPair(Point[] pts) {
        int n = pts.length;
        Point[] points = pts.clone();
        Arrays.sort(points); // Sort by x

        // TreeSet ordered by y-coordinate
        TreeSet<Point> activeSet = new TreeSet<>((a, b) -> {
            if (Math.abs(a.y - b.y) > 1e-9) return Double.compare(a.y, b.y);
            return Double.compare(a.x, b.x);
        });

        double d = Double.MAX_VALUE;
        Point bestP1 = null, bestP2 = null;
        int leftPtr = 0;

        for (int i = 0; i < n; i++) {
            Point p = points[i];

            // Remove points from active set whose x distance > d
            while (leftPtr < i && p.x - points[leftPtr].x > d) {
                activeSet.remove(points[leftPtr]);
                leftPtr++;
            }

            // Search bounding box [y - d, y + d]
            Point lowerBound = new Point(p.x - d, p.y - d);
            Point upperBound = new Point(p.x + d, p.y + d);

            for (Point candidate : activeSet.subSet(lowerBound, true, upperBound, true)) {
                double curDist = Math.sqrt(p.distSq(candidate));
                if (curDist < d) {
                    d = curDist;
                    bestP1 = p;
                    bestP2 = candidate;
                }
            }

            activeSet.add(p);
        }

        return new ClosestPairResult(d, bestP1, bestP2);
    }

    public static void main(String[] args) {
        System.out.println("=== Line Sweep: 2D Closest Pair of Points Demonstration ===");

        Point[] points = {
            new Point(2, 3), new Point(12, 30), new Point(40, 50),
            new Point(5, 1), new Point(12, 10), new Point(3, 4)
        };

        ClosestPairResult res = findClosestPair(points);
        System.out.println("Points: " + Arrays.toString(points));
        System.out.printf("Closest Pair: %s and %s with Distance = %.4f%n", res.p1, res.p2, res.distance);
        // (2,3) and (3,4) have distance sqrt((3-2)^2 + (4-3)^2) = sqrt(2) ≈ 1.4142
    }
}
