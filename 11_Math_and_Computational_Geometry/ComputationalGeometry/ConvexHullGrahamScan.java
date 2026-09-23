/*
 * Learning perspective for ConvexHullGrahamScan
 *
 * 1. Core idea:
 *    Computes the convex hull (smallest convex polygon enclosing all points) using Andrew's Monotone Chain,
 *    which is the Graham-scan idea realised with simple sorting. Points are sorted lexicographically by (x, y).
 *    The key predicate is crossProduct(a, b, c) = (b-a) x (c-a): a positive value means the turn at b is
 *    counter-clockwise (go left), zero means collinear, negative means clockwise. A hull is built as two
 *    "chains": the lower hull walks points left to right keeping only left turns, and the upper hull walks
 *    right to left the same way. Whenever the last three points make a right (or straight) turn, the middle
 *    one is popped - it is inside the hull.
 *
 * 2. Why it matters:
 *    - Hulls are the most reused tool in computational geometry; O(N log N) is optimal for arbitrary points.
 *    - They drive farthest pair, width/rotating-calipers problems, polygon containment, and collision/
 *      bounding-volume computations in graphics and games. The monotone-chain variant also avoids the
 *      trig-library angle sorting of the original Graham scan.
 *
 * 3. How the code runs (follow computeConvexHull in main):
 *    - main supplies 7 points in and around the unit-ish square; computeConvexHull clones and sorts them by x.
 *    - Lower hull: for each point p in sorted order, while the stack has at least 2 points and the last two
 *      plus p do not form a left turn (crossProduct <= 0), pop the last point; then push p. This keeps the
 *      lower boundary (y-low) strictly convex.
 *    - Upper hull: the same pop-while-not-left-turn rule runs over the points in reverse order, producing the
 *      upper boundary.
 *    - The last element of lower and the last element of upper are the same two extreme points duplicated, so
 *      both are removed and the two chains are concatenated: lower.addAll(upper) returns the hull in CCW order
 *      starting at the leftmost point.
 *    - main prints the hull; with the sample input the result is the square (0,0), (3,0), (3,3), (0,3).
 *
 * 4. Time & space complexity:
 *    - O(N log N) from sorting; the two stack passes are O(N). Space is O(N) for the stacks/output.
 */

import java.util.*;

/**
 * Convex Hull: Andrew's Monotone Chain & Graham Scan Algorithm in O(N log N).
 *
 * <h2>Core Concept & Invariant</h2>
 * The 2D Convex Hull is the smallest convex polygon containing all given points.
 *
 * <h3>Andrew's Monotone Chain Algorithm:</h3>
 * <ol>
 *   <li>Sort points lexicographically by $x$-coordinate (and $y$-coordinate on ties).</li>
 *   <li><b>Lower Hull:</b> Iterate through points, popping from stack while the last 3 points do not make a counter-clockwise (CCW / strictly left) turn.</li>
 *   <li><b>Upper Hull:</b> Iterate through points in reverse order, popping while not making a left turn.</li>
 *   <li>Combine lower and upper hulls (excluding duplicate endpoints).</li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time:</b> &Theta;(N log N) dominated by sorting. Stack construction is $\Theta(N)$.</li>
 *   <li><b>Space:</b> &Theta;(N).</li>
 * </ul>
 */
public class ConvexHullGrahamScan {

    public static class Point implements Comparable<Point> {
        public final double x, y;
        public Point(double x, double y) { this.x = x; this.y = y; }

        public int compareTo(Point o) {
            if (Math.abs(this.x - o.x) > 1e-9) {
                return Double.compare(this.x, o.x);
            }
            return Double.compare(this.y, o.y);
        }

        @Override
        public String toString() { return String.format("(%.1f, %.1f)", x, y); }
    }

    private static double crossProduct(Point a, Point b, Point c) {
        return (b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x);
    }

    /** Computes 2D Convex Hull vertices in counter-clockwise order using Andrew's Monotone Chain. */
    public static List<Point> computeConvexHull(Point[] pts) {
        int n = pts.length;
        if (n <= 2) return Arrays.asList(pts);

        Point[] points = pts.clone();
        Arrays.sort(points);

        List<Point> lower = new ArrayList<>();
        for (Point p : points) {
            while (lower.size() >= 2 && crossProduct(lower.get(lower.size() - 2), lower.get(lower.size() - 1), p) <= 0) {
                lower.remove(lower.size() - 1);
            }
            lower.add(p);
        }

        List<Point> upper = new ArrayList<>();
        for (int i = n - 1; i >= 0; i--) {
            Point p = points[i];
            while (upper.size() >= 2 && crossProduct(upper.get(upper.size() - 2), upper.get(upper.size() - 1), p) <= 0) {
                upper.remove(upper.size() - 1);
            }
            upper.add(p);
        }

        lower.remove(lower.size() - 1);
        upper.remove(upper.size() - 1);

        lower.addAll(upper);
        return lower;
    }

    public static void main(String[] args) {
        System.out.println("=== 2D Convex Hull (Monotone Chain) Demonstration ===");

        Point[] points = {
            new Point(0, 3), new Point(2, 2), new Point(1, 1),
            new Point(2, 1), new Point(3, 0), new Point(0, 0),
            new Point(3, 3)
        };

        List<Point> hull = computeConvexHull(points);
        System.out.println("Input points: " + Arrays.toString(points));
        System.out.println("Convex Hull Vertices (CCW): " + hull);
        // Expected hull vertices: (0,0), (3,0), (3,3), (0,3)
    }
}
