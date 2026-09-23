/*
 * Learning perspective for GeometryPrimitives
 *
 * 1. Core idea:
 *    This class is the toolbox every other geometry algorithm builds on. A Point stores (x, y) and offers the
 *    two fundamental vector products: dot (x1*x2 + y1*y2, a cosine-like measure of alignment) and cross
 *    (x1*y2 - y1*x2, a signed sine-like measure whose sign tells clockwise vs counter-clockwise). Those two
 *    feed every primitive here:
 *      - orientation(a, b, c) uses the sign of the cross product of vectors (b-a) and (c-a): +1 = left turn
 *        (CCW), -1 = right turn (CW), 0 = collinear.
 *      - onSegment checks a collinear point lies within the bounding box of a segment.
 *      - segmentsIntersect combines orientation signs of the two segments (general crossing, plus special
 *        collinear-endpoint cases).
 *      - polygonArea sums cross products of consecutive vertices (Shoelace formula) and divides by 2.
 *
 * 2. Why it matters:
 *    - Correctness of intersection tests, polygon area, and hull building all reduce to getting the sign of a
 *      cross product right - this is the "sort/geometric primitives" foundation of the whole subject area.
 *    - Every operation is O(1), so these primitives are cheap to sprinkle into O(N^2) or O(N log N) algorithms.
 *
 * 3. How the code runs (follow main):
 *    - main defines four points p1=(0,0), p2=(4,4), p3=(0,4), p4=(4,0).
 *    - orientation(p1, p4, p2) computes the cross product sign for (0,0)->(4,0)->(4,4); the turn is left, so it
 *      prints +1.
 *    - segmentsIntersect(p1, p2, p3, p4) tests whether the main diagonal crosses the anti-diagonal: the
 *      orientations of each segment's endpoints against the other segment must alternate signs (o1 != o2 and
 *      o3 != o4), which holds here, printing true.
 *    - polygonArea(square) walks the four vertices with (i + 1) % n wrapping the last edge back to the first,
 *      accumulating x_i * y_{i+1} - x_{i+1} * y_i; the absolute value over 2 gives area 16.0 for the 4x4 square.
 *
 * 4. Time & space complexity:
 *    - All primitives run in O(1) time and O(1) space (no growing data structures).
 */

import java.util.Arrays;

/**
 * 2D Computational Geometry Primitives.
 *
 * <h2>Core Foundations:</h2>
 * <ol>
 *   <li><b>Dot Product:</b> $\vec{u} \cdot \vec{v} = u_x v_x + u_y v_y = |\vec{u}| |\vec{v}| \cos \theta$.</li>
 *   <li><b>Cross Product:</b> $\vec{u} \times \vec{v} = u_x v_y - u_y v_x = |\vec{u}| |\vec{v}| \sin \theta$.
 *       Positive if counter-clockwise (CCW / left turn), negative if clockwise (CW / right turn), zero if collinear.</li>
 *   <li><b>Orientation / CCW Test:</b> Determines turn direction of 3 ordered points $(A, B, C)$.</li>
 *   <li><b>Line Segment Intersection:</b> Checks if segments $AB$ and $CD$ intersect strictly or non-strictly.</li>
 *   <li><b>Point-to-Segment Distance:</b> Orthogonal projection clamped to segment endpoints.</li>
 *   <li><b>Polygon Area (Shoelace Formula / Surveyor's Formula):</b> $\frac{1}{2} |\sum (x_i y_{i+1} - x_{i+1} y_i)|$.</li>
 * </ol>
 */
public class GeometryPrimitives {

    public static class Point {
        public final double x, y;
        public Point(double x, double y) { this.x = x; this.y = y; }

        public Point sub(Point o) { return new Point(this.x - o.x, this.y - o.y); }
        public double dot(Point o) { return this.x * o.x + this.y * o.y; }
        public double cross(Point o) { return this.x * o.y - this.y * o.x; }
        public double distSq(Point o) { return (x - o.x) * (x - o.x) + (y - o.y) * (y - o.y); }
        public double dist(Point o) { return Math.sqrt(distSq(o)); }

        @Override
        public String toString() { return String.format("(%.2f, %.2f)", x, y); }
    }

    /**
     * Orientation of 3 ordered points (A, B, C):
     * Returns: +1 for Counter-Clockwise (Left Turn), -1 for Clockwise (Right Turn), 0 for Collinear.
     */
    public static int orientation(Point a, Point b, Point c) {
        double cross = (b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x);
        if (Math.abs(cross) < 1e-9) return 0;
        return cross > 0 ? 1 : -1;
    }

    /** Checks if point p lies on segment ab (assuming collinearity). */
    public static boolean onSegment(Point a, Point b, Point p) {
        return p.x >= Math.min(a.x, b.x) - 1e-9 && p.x <= Math.max(a.x, b.x) + 1e-9
            && p.y >= Math.min(a.y, b.y) - 1e-9 && p.y <= Math.max(a.y, b.y) + 1e-9;
    }

    /** Checks if line segment AB intersects line segment CD. */
    public static boolean segmentsIntersect(Point a, Point b, Point c, Point d) {
        int o1 = orientation(a, b, c);
        int o2 = orientation(a, b, d);
        int o3 = orientation(c, d, a);
        int o4 = orientation(c, d, b);

        // General case
        if (o1 != o2 && o3 != o4) return true;

        // Special collinear cases
        if (o1 == 0 && onSegment(a, b, c)) return true;
        if (o2 == 0 && onSegment(a, b, d)) return true;
        if (o3 == 0 && onSegment(c, d, a)) return true;
        if (o4 == 0 && onSegment(c, d, b)) return true;

        return false;
    }

    /** Computes area of a simple polygon using the Shoelace formula. */
    public static double polygonArea(Point[] polygon) {
        double area = 0;
        int n = polygon.length;
        for (int i = 0; i < n; i++) {
            Point p1 = polygon[i];
            Point p2 = polygon[(i + 1) % n];
            area += p1.x * p2.y - p2.x * p1.y;
        }
        return Math.abs(area) / 2.0;
    }

    public static void main(String[] args) {
        System.out.println("=== Computational Geometry Primitives Demonstration ===");

        Point p1 = new Point(0, 0);
        Point p2 = new Point(4, 4);
        Point p3 = new Point(0, 4);
        Point p4 = new Point(4, 0);

        System.out.println("1. Orientation of (0,0), (4,0), (4,4): " + orientation(p1, p4, p2) + " (+1 = CCW)");
        System.out.println("2. Segments [(0,0)-(4,4)] and [(0,4)-(4,0)] intersect? " + segmentsIntersect(p1, p2, p3, p4) + " (Expected: true)");

        Point[] square = {
            new Point(0, 0), new Point(4, 0), new Point(4, 4), new Point(0, 4)
        };
        System.out.printf("3. Area of 4x4 Square: %.2f (Expected: 16.00)%n", polygonArea(square));
    }
}
