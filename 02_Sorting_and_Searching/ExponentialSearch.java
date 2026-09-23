/*
 * Learning perspective for ExponentialSearch
 *
 * 1. Core idea:
 *    Exponential Search (also known as Galloping Search or Doubling Search) is a two-phase search
 *    algorithm for sorted sequences:
 *    - Phase 1 (Galloping / Exponential Bounding): Start at index 1 and repeatedly double the index
 *      (1, 2, 4, 8, 16, 32...) until finding an element strictly greater than target (or reaching the array boundary).
 *    - Phase 2 (Narrowed Binary Search): Perform standard binary search on the bounded sub-range
 *      [bound / 2 ... min(bound, n - 1)].
 *
 * 2. Why it matters (O(log i) vs O(log n)):
 *    - If target resides at an early position i in a massive array of size n (e.g., i = 16 in n = 1,000,000,000):
 *        Standard Binary Search requires log2(10^9) ~= 30 steps.
 *        Exponential Search takes log2(16) = 4 doubling steps + log2(16) = 4 binary search steps = 8 steps!
 *    - Ideal for UNBOUNDED / INFINITE arrays (streams, database indexes, or disk files) where the total size
 *      is unknown in advance and checking high = n - 1 would trigger an out-of-bounds error.
 *
 * 3. Line-by-Line Mental Model:
 *    - Check index 0 first (since 0 * 2 = 0, doubling cannot start from 0).
 *    - While (bound < n && arr[bound] <= target), bound *= 2.
 *    - Search window is locked into [bound / 2 ... min(bound, n - 1)].
 *    - Standard binary search resolves the exact index in O(log i).
 */

import java.util.Arrays;

/**
 * Exponential Search (Galloping Search) Implementation.
 * Operates in O(log i) time where i is the target index.
 */
public class ExponentialSearch {

    /**
     * Performs exponential search for 'target' in a sorted array.
     *
     * Time Complexity:  O(log i) where i is the actual index of the target in the array.
     * Space Complexity: O(1) auxiliary space.
     *
     * @param arr    array sorted in non-decreasing order
     * @param target value to locate
     * @return 0-based index of target, or -1 if not found
     */
    public static int exponentialSearch(int[] arr, int target) {
        // Base case: null or empty array cannot contain target
        if (arr == null || arr.length == 0) {
            return -1;
        }

        // Special check for index 0:
        // Why? Doubling starts from 1 (1, 2, 4, 8...). If we started at 0, 0 * 2 = 0 would loop forever!
        if (arr[0] == target) {
            return 0;
        }

        int n = arr.length;
        // Start galloping at index 1
        int bound = 1;

        // Phase 1: Exponential Doubling / Galloping
        // Keep doubling 'bound' while:
        //   1. 'bound' is within array bounds (< n)
        //   2. The value at 'arr[bound]' is still <= target
        while (bound < n && arr[bound] <= target) {
            // Early exit optimization: if the galloping step lands directly on the target!
            if (arr[bound] == target) {
                return bound;
            }
            // Double the bound index: 1 -> 2 -> 4 -> 8 -> 16 -> 32 -> ...
            bound *= 2;
        }

        // Phase 2: Binary Search in the identified bracket.
        // Invariant: The target MUST lie between (bound / 2) and bound (clamped to n - 1).
        // Why bound / 2? Because on the previous iteration, arr[bound / 2] was <= target!
        int low = bound / 2;
        int high = Math.min(bound, n - 1); // Clamp to prevent IndexOutOfBoundsException

        // Perform standard binary search on the restricted interval [low ... high]
        while (low <= high) {
            int mid = low + (high - low) / 2; // Overflow-safe midpoint

            if (arr[mid] == target) {
                return mid; // Target found
            }
            if (arr[mid] < target) {
                low = mid + 1; // Search right half
            } else {
                high = mid - 1; // Search left half
            }
        }

        // Element is not present in the array
        return -1;
    }

    /**
     * Demonstration harness.
     */
    public static void main(String[] args) {
        System.out.println("=== Exponential Search Demonstration ===");
        int[] data = {2, 3, 4, 10, 40, 55, 70, 85, 100, 120, 150, 180, 200, 250, 300};
        System.out.println("Sorted Array: " + Arrays.toString(data));

        // Test searching for various targets:
        // - At start (2)
        // - In early middle (10)
        // - In later middle (85)
        // - At the very end (300)
        // - Missing value (42)
        int[] targets = {2, 10, 85, 300, 42};
        for (int t : targets) {
            int idx = exponentialSearch(data, t);
            System.out.printf("Search for %3d: %s%n", t, (idx != -1 ? "Found at index " + idx : "Not found (-1)"));
        }
    }
}
