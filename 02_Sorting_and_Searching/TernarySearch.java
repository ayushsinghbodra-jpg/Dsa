/*
 * Learning perspective for TernarySearch
 *
 * 1. Core idea:
 *    Ternary Search is a divide-and-conquer algorithm that divides a search space into THREE
 *    equal segments using two midpoints:
 *      m1 = left + (right - left) / 3
 *      m2 = right - (right - left) / 3
 *    By evaluating values at m1 and m2, it eliminates ONE-THIRD of the search interval in each step.
 *
 * 2. Unimodal Optimization vs Binary Search:
 *    - Binary Search requires MONOTONIC functions (purely increasing or purely decreasing).
 *      It CANNOT find the peak of a unimodal (bell-shaped) curve because comparing one point
 *      against a target does not tell you which side of the summit you are on!
 *    - Ternary Search evaluates TWO points (m1 and m2) simultaneously:
 *        - If f(m1) < f(m2): The summit CANNOT be in [left ... m1]. Discard the first third (left = m1).
 *        - If f(m1) >= f(m2): The summit CANNOT be in [m2 ... right]. Discard the last third (right = m2).
 *    - In continuous numerical optimization, running a fixed loop of 100 iterations achieves
 *      (2/3)^100 ~= 2.4 * 10^-18 precision, completely immune to floating-point infinite loop traps!
 *
 * 3. Line-by-Line Mental Model:
 *    - Unimodal peak finding:
 *        m1 and m2 divide [left, right] into 3 equal thirds.
 *        Compare f(m1) with f(m2).
 *        Shift left or right boundary to discard 1/3 of the interval.
 *    - Discrete array peak:
 *        Shrink while (high - low > 2).
 *        Once down to 2 or 3 elements, do a simple linear scan over remaining indices
 *        to cleanly avoid discrete integer division roundoff pitfalls!
 */

import java.util.Arrays;
import java.util.function.DoubleUnaryOperator;

/**
 * Ternary Search: Unimodal Peak/Valley Optimization and Discrete Search.
 */
public class TernarySearch {

    /**
     * 1. Continuous Ternary Search: Finds the x-coordinate that maximizes a unimodal (concave down)
     * continuous function f(x) over the interval [left, right].
     *
     * Mathematical Convergence:
     * Each iteration shrinks the interval by a factor of 2/3.
     * After 100 iterations, the interval size is (right - left) * (2/3)^100 ~= 10^-18 * initial_width.
     *
     * Time Complexity:  O(iterations * cost_of_f) - Typically 60-100 iterations for IEEE 754 double precision.
     * Space Complexity: O(1) auxiliary space.
     *
     * @param f     the unimodal mathematical function to maximize
     * @param left  left bound of domain
     * @param right right bound of domain
     * @param eps   desired precision tolerance
     * @return x-coordinate of the maximum
     */
    public static double findMaximumContinuous(DoubleUnaryOperator f, double left, double right, double eps) {
        // We use a fixed iteration count of 100.
        // Why fixed iterations instead of 'while (right - left > eps)'?
        // With double precision floating-point numbers, subnormal numbers or rounding errors near machine
        // epsilon can cause 'while (right - left > eps)' to loop indefinitely. 100 iterations is mathematically
        // guaranteed to achieve maximal precision safely!
        for (int iter = 0; iter < 100; iter++) {
            // First trisection point (1/3rd from left)
            double m1 = left + (right - left) / 3.0;

            // Second trisection point (2/3rds from left, or 1/3rd from right)
            double m2 = right - (right - left) / 3.0;

            // Evaluate function values at both trisection points
            double f1 = f.applyAsDouble(m1);
            double f2 = f.applyAsDouble(m2);

            // Invariant Analysis:
            // If f(m1) < f(m2), then f is increasing between m1 and m2.
            // The peak CANNOT lie in [left ... m1], because if it did, the function would already
            // be strictly decreasing at m1, which would require f(m1) > f(m2) (contradiction!).
            // Therefore, we discard the first third [left ... m1].
            if (f1 < f2) {
                left = m1; // Move left boundary inward
            } 
            // Symmetrically, if f(m1) >= f(m2), the peak cannot lie in [m2 ... right].
            // Discard the last third [m2 ... right].
            else {
                right = m2; // Move right boundary inward
            }
        }

        // Return the midpoint of the converged tiny interval
        return (left + right) / 2.0;
    }

    /**
     * 2. Discrete Ternary Search: Finds the index of the peak element in a strictly unimodal integer array.
     * An array is unimodal if elements strictly increase to a peak, then strictly decrease.
     *
     * Time Complexity:  O(log3 n) = O(log n)
     * Space Complexity: O(1)
     *
     * @param arr strictly unimodal array of integers
     * @return index of the peak element
     */
    public static int findPeakDiscrete(int[] arr) {
        if (arr == null || arr.length == 0) {
            return -1;
        }

        int low = 0;
        int high = arr.length - 1;

        // Loop while the candidate interval contains MORE than 3 elements (high - low > 2).
        // Why stop at size 3?
        // Integer division with / 3 can produce m1 == m2 or m1 == low when (high - low) <= 2.
        // Stopping when the interval is tiny and finishing with a simple linear scan guarantees correctness!
        while (high - low > 2) {
            int m1 = low + (high - low) / 3;
            int m2 = high - (high - low) / 3;

            // If arr[m1] < arr[m2], peak must be at m1 or to its right
            if (arr[m1] < arr[m2]) {
                low = m1; // Discard elements strictly before m1
            } else {
                high = m2; // Discard elements strictly after m2
            }
        }

        // Base case: Find the maximum element among the 2 or 3 remaining candidates [low ... high]
        int peakIdx = low;
        for (int i = low + 1; i <= high; i++) {
            if (arr[i] > arr[peakIdx]) {
                peakIdx = i;
            }
        }

        return peakIdx;
    }

    /**
     * 3. Discrete Ternary Search for target in a sorted array.
     * Divides array into 3 parts: [left..m1-1], [m1+1..m2-1], and [m2+1..right].
     * Note: In practice, Binary Search is preferred over Ternary Search for sorted arrays
     * because binary search does 1 comparison per iteration (halving space), whereas ternary
     * search does 2 comparisons per iteration (reducing to 2/3), so binary search makes fewer
     * total comparisons (log2(n) vs 2 * log3(n) ~= 1.26 * log2(n)).
     *
     * @param arr    sorted array
     * @param target value to find
     * @return index of target, or -1 if absent
     */
    public static int searchSorted(int[] arr, int target) {
        if (arr == null) {
            return -1;
        }

        int left = 0;
        int right = arr.length - 1;

        while (left <= right) {
            int m1 = left + (right - left) / 3;
            int m2 = right - (right - left) / 3;

            // Direct check at both midpoints
            if (arr[m1] == target) return m1;
            if (arr[m2] == target) return m2;

            // Case 1: Target lies in the first third [left ... m1 - 1]
            if (target < arr[m1]) {
                right = m1 - 1;
            } 
            // Case 2: Target lies in the third third [m2 + 1 ... right]
            else if (target > arr[m2]) {
                left = m2 + 1;
            } 
            // Case 3: Target lies in the middle third [m1 + 1 ... m2 - 1]
            else {
                left = m1 + 1;
                right = m2 - 1;
            }
        }

        return -1;
    }

    /**
     * Demonstration harness.
     */
    public static void main(String[] args) {
        System.out.println("=== Ternary Search Comprehensive Demo ===");

        // 1. Continuous Optimization:
        // Function f(x) = -(x - 3.5)^2 + 10 (A parabola opening downwards with peak at x = 3.5 and max value = 10)
        DoubleUnaryOperator f = x -> -(x - 3.5) * (x - 3.5) + 10;
        double maxX = findMaximumContinuous(f, 0.0, 10.0, 1e-9);
        System.out.printf("1. Continuous Peak of f(x) = -(x-3.5)^2 + 10: x = %.6f, f(x) = %.6f%n", 
                maxX, f.applyAsDouble(maxX));

        // 2. Discrete Peak in unimodal array
        // Array rises to 25 then falls
        int[] unimodal = {1, 3, 7, 12, 18, 25, 20, 15, 8, 2};
        int peak = findPeakDiscrete(unimodal);
        System.out.println("2. Unimodal Array: " + Arrays.toString(unimodal));
        System.out.printf("   Peak index: %d, value: %d (Expected: 25 at index 5)%n", peak, unimodal[peak]);

        // 3. Search in sorted array
        int[] sorted = {2, 5, 8, 12, 16, 23, 38, 56, 72, 91};
        System.out.println("3. Sorted Array: " + Arrays.toString(sorted));
        System.out.println("   Search 23: index = " + searchSorted(sorted, 23));
        System.out.println("   Search 40: index = " + searchSorted(sorted, 40));
    }
}
