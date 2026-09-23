/*
 * Learning perspective for HalfplaneIntersection
 *
 * 1. Core idea:
 *    A half-plane is "all points to the left of a directed line", and intersecting many half-planes at once
 *    yields a convex polygon (the feasible region of a 2D linear program). Each Line is stored as a point p
 *    plus a direction vector dir, and isOutside(pt) computes the cross product dir x (pt - p): if it is
 *    negative the point is strictly right of the line and gets rejected. The core of intersectHalfplanes is
 *    a sweep: sort the lines by polar angle (line.angle = atan2(dir.y, dir.x)), collapse parallel duplicates
 *    keeping only the innermost line, then feed unique lines into a Deque that acts as a "convex hull of
 *    lines". Intersections of the final adjacent boundary lines become the polygon vertices.
 *
 * 2. Why it matters:
 *    - Naively intersecting half-planes point-by-point is O(N^2) and fiddly. Sorting by angle makes the whole
 *      intersection O(N log N) and the polygon pops out directly.
 *    - Half-plane intersection is the geometric dual of convex hull building and solves 2-variable linear
 *      programs, feasibility regions, and visibility/polygon-pairing contest problems.
 *
 * 3. How the code runs (follow intersectHalfplanes in main):
 *    - main feeds 5 half-planes: the four sides of the box [0,4]x[0,4] plus the diagonal x + y <= 5.
 *    - intersectHalfplanes clones and sorts the lines by angle; equal angles are reordered so the inner
 *      (left) parallel line comes first. Parallel duplicates with the same angle are then dropped in the
 *      "unique" pass.
 *    - A Deque<Line> is built line-by-line:
 *        * Before adding a new line, pop from the back while the intersection of the last two deque lines lies
 *          outside the new half-plane (line.isOutside(pt)); if it is inside, put the popped line back and stop.
 *        * Do the same check from the front. This keeps the deque ordered in angle and star-shaped at all times.
 *        * Add the new line at the back.
 *    - After the sweep, a final pass pops from the back while the intersection of the last two lines lies
 *      outside the first line, closing the polygon.
 *    - If fewer than 3 lines survive, the region is empty or unbounded (emptyList is returned). Otherwise the
 *      polygon is built by intersecting successive boundary lines, wrapping the last with the first (mod sz).
 *      main prints the resulting convex polygon vertices in CCW order.
 *
 * 4. Time & space complexity:
 *    - O(N log N) dominated by the angular sort; the deque passes are linear. Space is O(N).
 */

import java.util.*;

/**
 * Half-Plane Intersection in O(N log N).
 *
 * <h2>Core Concept & Invariant</h2>
 * A half-plane is defined by a directed line $AB$, representing all points to the <b>left</b> of $\vec{AB}$:
 * <pre>
 *   \vec{AB} \times \vec{AP} \ge 0
 * </pre>
 * The intersection of $N$ half-planes forms a convex polygon (feasible region of a 2D linear program).
 *
 * <h3>Algorithm (Dual Polar Angle Sort + Deque):</h3>
 * <ol>
 *   <li>Sort half-planes by polar angle of their direction vector. When angles are equal, keep only the innermost parallel line.</li>
 *   <li>Maintain active half-planes in a double-ended queue (Deque).</li>
 *   <li>For each half-plane $H$: while the intersection of the last two lines in Deque lies outside $H$, pop from back; while the intersection of the first two lines lies outside $H$, pop from front.</li>
 *   <li>Push $H$ into Deque.</li>
 *   <li>Compute pairwise intersections of adjacent boundary lines in the final Deque to obtain polygon vertices.</li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time Complexity:</b> &Theta;(N log N) dominated by angular sorting.</li>
 *   <li><b>Space Complexity:</b> &Theta;(N).</li>
 * </ul>
 */
public class HalfplaneIntersection {

    public static class Point {
        public final double x, y;
        public Point(double x, double y) { this.x = x; this.y = y; }
        @Override
        public String toString() { return String.format("(%.2f, %.2f)", x, y); }
    }

    public static class Line {
        public final Point p;   // Point on line
        public final Point dir; // Direction vector (dx, dy)
        public final double angle;

        public Line(Point p, Point q) {
            this.p = p;
            this.dir = new Point(q.x - p.x, q.y - p.y);
            this.angle = Math.atan2(dir.y, dir.x);
        }

        // Checks if point pt lies to the right (strictly outside) this half-plane
        public boolean isOutside(Point pt) {
            double cross = dir.x * (pt.y - p.y) - dir.y * (pt.x - p.x);
            return cross < -1e-9;
        }
    }

    /** Finds the intersection point of two non-parallel lines. */
    public static Point intersect(Line l1, Line l2) {
        double cp = l1.dir.x * l2.dir.y - l1.dir.y * l2.dir.x;
        if (Math.abs(cp) < 1e-9) return null; // Parallel

        double dx = l2.p.x - l1.p.x;
        double dy = l2.p.y - l1.p.y;
        double t = (dx * l2.dir.y - dy * l2.dir.x) / cp;
        return new Point(l1.p.x + t * l1.dir.x, l1.p.y + t * l1.dir.y);
    }

    /** Computes the convex polygon formed by the intersection of given halfplanes. */
    public static List<Point> intersectHalfplanes(List<Line> rawLines) {
        List<Line> lines = new ArrayList<>(rawLines);
        lines.sort((a, b) -> {
            if (Math.abs(a.angle - b.angle) > 1e-9) return Double.compare(a.angle, b.angle);
            return a.isOutside(b.p) ? 1 : -1; // If parallel, keep the left-most
        });

        // Filter unique angles
        List<Line> unique = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            if (i == 0 || Math.abs(lines.get(i).angle - lines.get(i - 1).angle) > 1e-9) {
                unique.add(lines.get(i));
            }
        }

        Deque<Line> dq = new ArrayDeque<>();
        for (Line line : unique) {
            while (dq.size() >= 2) {
                Line l2 = dq.pollLast();
                Line l1 = dq.peekLast();
                Point pt = intersect(l1, l2);
                if (pt != null && !line.isOutside(pt)) {
                    dq.addLast(l2);
                    break;
                }
            }
            while (dq.size() >= 2) {
                Line l1 = dq.pollFirst();
                Line l2 = dq.peekFirst();
                Point pt = intersect(l1, l2);
                if (pt != null && !line.isOutside(pt)) {
                    dq.addFirst(l1);
                    break;
                }
            }
            dq.addLast(line);
        }

        while (dq.size() >= 3) {
            Line l2 = dq.pollLast();
            Line l1 = dq.peekLast();
            Point pt = intersect(l1, l2);
            if (pt != null && !dq.peekFirst().isOutside(pt)) {
                dq.addLast(l2);
                break;
            }
        }

        if (dq.size() < 3) return Collections.emptyList(); // Degenerate / unbound

        List<Line> finalLines = new ArrayList<>(dq);
        List<Point> poly = new ArrayList<>();
        int sz = finalLines.size();
        for (int i = 0; i < sz; i++) {
            Point pt = intersect(finalLines.get(i), finalLines.get((i + 1) % sz));
            if (pt == null) return Collections.emptyList();
            poly.add(pt);
        }

        return poly;
    }

    public static void main(String[] args) {
        System.out.println("=== Halfplane Intersection Demonstration ===");

        // Box: [0, 4] x [0, 4]
        // Left of directed segment (0,0)->(4,0), (4,0)->(4,4), (4,4)->(0,4), (0,4)->(0,0)
        List<Line> halfplanes = new ArrayList<>();
        halfplanes.add(new Line(new Point(0, 0), new Point(4, 0))); // y >= 0
        halfplanes.add(new Line(new Point(4, 0), new Point(4, 4))); // x <= 4
        halfplanes.add(new Line(new Point(4, 4), new Point(0, 4))); // y <= 4
        halfplanes.add(new Line(new Point(0, 4), new Point(0, 0))); // x >= 0

        // Extra halfplane: x + y <= 5 (directed segment from (5,0) to (0,5))
        halfplanes.add(new Line(new Point(5, 0), new Point(0, 5)));

        List<Point> convexPoly = intersectHalfplanes(halfplanes);
        System.out.println("Intersection Polygon Vertices (CCW): " + convexPoly);
    }
}
