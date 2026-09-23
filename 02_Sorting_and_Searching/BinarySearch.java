/*
 * Learning perspective for BinarySearch
 *
 * 1. Core idea:
 *    Binary Search is the ultimate divide-and-conquer paradigm on monotonic spaces.
 *    Whenever a domain exhibits monotonicity (either sorted values or a boolean predicate
 *    transitioning from False to True: F F F ... T T T), evaluating the midpoint allows
 *    discarding an entire half of the search space in O(1) time.
 *
 * 2. Why it matters:
 *    - Reduces search time from linear O(n) to logarithmic O(log n).
 *      For 1,000,000,000 elements, linear search takes ~10^9 operations (~1 second);
 *      Binary search takes at most ~30 operations (~1 nanosecond!).
 *    - It extends far beyond simple arrays: Binary Search on Answer solves complex
 *      optimization problems ("minimize the maximum", "maximize the minimum").
 *
 * 3. Line-by-Line Mental Model & Patterns:
 *    - Overflow-safe midpoint:
 *        int mid = low + (high - low) / 2;
 *        (Never use (low + high) / 2 because in 32-bit signed integers, low + high can overflow to negative!)
 *    - Exact match: search range [low ... high] is inclusive. Stop when low > high or target found.
 *    - Lower Bound: first index where arr[i] >= target. Range is [0 ... n]. When condition met, high = mid.
 *    - Upper Bound: first index where arr[i] > target.
 *      Total count of occurrences of target in a sorted array is: upperBound(target) - lowerBound(target).
 *    - Rotated Sorted Array: At least one half ([low..mid] or [mid..high]) is strictly sorted.
 *      Check if target falls within the strictly sorted half; if not, search the other half.
 *    - Peak element: Compare mid with mid + 1. If arr[mid] > arr[mid+1], slope is downward, peak is on left;
 *      otherwise slope is upward, peak is on right.
 */

import java.util.Arrays;
import java.util.function.IntPredicate;

/**
 * Comprehensive Binary Search Algorithms and Patterns.
 * Includes Exact Match, Lower/Upper Bounds, Rotated Array Search, Peak Detection,
 * and Binary Search on Answer.
 */
public class BinarySearch {

    /**
     * 1. Standard exact match binary search.
     * Searches for 'target' in an array sorted in non-decreasing order.
     *
     * Time Complexity:  Theta(log n) worst/average, Theta(1) best.
     * Space Complexity: Theta(1) auxiliary memory.
     *
     * @param arr    sorted array
     * @param target value to locate
     * @return index of target, or -1 if not found
     */
    public static int binarySearch(int[] arr, int target) {
        // Base check: null or empty array cannot contain target
        if (arr == null || arr.length == 0) {
            return -1;
        }

        // 'low' is the inclusive start boundary of candidate indices
        int low = 0;
        // 'high' is the inclusive end boundary of candidate indices
        int high = arr.length - 1;

        // Loop invariant: while candidate window [low ... high] contains at least one element
        while (low <= high) {
            // Calculate midpoint safely to avoid 32-bit integer overflow
            int mid = low + (high - low) / 2;

            // Check if element at midpoint matches target
            if (arr[mid] == target) {
                return mid; // Target found!
            }

            // If midpoint value is smaller than target:
            // Since array is sorted, all elements in [low ... mid] are <= arr[mid] < target.
            // None of them can be the target, so eliminate left half!
            if (arr[mid] < target) {
                low = mid + 1; // Narrow search to [mid + 1 ... high]
            } 
            // If midpoint value is greater than target:
            // All elements in [mid ... high] are >= arr[mid] > target.
            // None of them can be the target, so eliminate right half!
            else {
                high = mid - 1; // Narrow search to [low ... mid - 1]
            }
        }

        // Target does not exist in array
        return -1;
    }

    /**
     * 2. Lower Bound: Returns the index of the first element >= target.
     * (Equivalent to C++ std::lower_bound).
     * If all elements in arr are strictly less than target, returns arr.length.
     *
     * Search space: half-open interval [low ... high) where low = 0, high = arr.length.
     *
     * Time Complexity:  Theta(log n)
     * Space Complexity: Theta(1)
     *
     * @param arr    sorted array
     * @param target threshold value
     * @return index of first element >= target, or arr.length
     */
    public static int lowerBound(int[] arr, int target) {
        if (arr == null || arr.length == 0) {
            return 0;
        }

        // Search space is [0 ... arr.length) (half-open interval)
        int low = 0;
        int high = arr.length; // Can return arr.length if all elements are < target

        // Loop invariant: answer lies in [low ... high]
        while (low < high) {
            int mid = low + (high - low) / 2;

            // If arr[mid] >= target, 'mid' is a candidate answer!
            // However, there might be an even EARLIER valid index to the left.
            // We set high = mid (keep mid in consideration, discard everything to right).
            if (arr[mid] >= target) {
                high = mid;
            } 
            // If arr[mid] < target, 'mid' and everything before it are strictly too small.
            // We must discard mid: low = mid + 1.
            else {
                low = mid + 1;
            }
        }

        // When low == high, both have converged on the first index >= target
        return low;
    }

    /**
     * 3. Upper Bound: Returns the index of the first element strictly > target.
     * (Equivalent to C++ std::upper_bound).
     * If all elements in arr are <= target, returns arr.length.
     *
     * Useful trick:
     * Number of times 'target' appears in sorted arr = upperBound(arr, target) - lowerBound(arr, target).
     *
     * Time Complexity:  Theta(log n)
     * Space Complexity: Theta(1)
     *
     * @param arr    sorted array
     * @param target threshold value
     * @return index of first element > target, or arr.length
     */
    public static int upperBound(int[] arr, int target) {
        if (arr == null || arr.length == 0) {
            return 0;
        }

        int low = 0;
        int high = arr.length;

        while (low < high) {
            int mid = low + (high - low) / 2;

            // If arr[mid] > target, mid is a candidate for first strictly greater element!
            // Search left to see if an earlier element is also > target.
            if (arr[mid] > target) {
                high = mid;
            } 
            // If arr[mid] <= target, mid is not strictly greater; discard mid and left half.
            else {
                low = mid + 1;
            }
        }

        return low;
    }

    /**
     * 4. Search in Rotated Sorted Array (with distinct elements).
     * An originally sorted array was rotated at some unknown pivot index.
     * Key invariant: In ANY rotated sorted array, splitting at 'mid' guarantees that
     * AT LEAST ONE HALF is strictly and normally sorted!
     *
     * Time Complexity:  Theta(log n)
     * Space Complexity: Theta(1)
     *
     * @param arr    rotated sorted array of distinct elements
     * @param target target value
     * @return index of target, or -1 if absent
     */
    public static int searchRotated(int[] arr, int target) {
        if (arr == null || arr.length == 0) {
            return -1;
        }

        int low = 0;
        int high = arr.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            // Check if midpoint holds the target
            if (arr[mid] == target) {
                return mid;
            }

            // Test if the LEFT half [low ... mid] is normally sorted
            if (arr[low] <= arr[mid]) {
                // If left half is sorted, check if target falls inside this sorted range [arr[low] ... arr[mid])
                if (target >= arr[low] && target < arr[mid]) {
                    high = mid - 1; // Target is in left half; search there
                } else {
                    low = mid + 1;  // Target is NOT in left half; search right half
                }
            } 
            // Otherwise, the RIGHT half [mid ... high] must be normally sorted!
            else {
                // Check if target falls inside the sorted right range (arr[mid] ... arr[high]]
                if (target > arr[mid] && target <= arr[high]) {
                    low = mid + 1;  // Target is in right half; search there
                } else {
                    high = mid - 1; // Target is NOT in right half; search left half
                }
            }
        }

        return -1; // Target not found
    }

    /**
     * 5. Find Peak Element in an unsorted array.
     * An element is a peak if it is strictly greater than its neighbors: arr[i] > arr[i-1] and arr[i] > arr[i+1].
     * (Assuming arr[-1] = arr[n] = -infinity).
     *
     * Remarkable fact: Even though the array is UNSORTED, we can find a local peak in O(log n) time!
     * Intuition: Think of values as elevation on a mountain.
     * If arr[mid] > arr[mid + 1], elevation is dropping to the right, meaning a peak MUST exist
     * at 'mid' or somewhere to the left!
     * If arr[mid] <= arr[mid + 1], elevation is rising to the right, so a peak MUST exist to the right!
     *
     * Time Complexity:  Theta(log n)
     * Space Complexity: Theta(1)
     *
     * @param arr input array
     * @return index of any local peak element
     */
    public static int findPeakElement(int[] arr) {
        if (arr == null || arr.length == 0) {
            return -1;
        }

        int low = 0;
        int high = arr.length - 1;

        // Loop stops when low == high (converged on a peak)
        while (low < high) {
            int mid = low + (high - low) / 2;

            // Compare midpoint with its immediate right neighbor
            if (arr[mid] > arr[mid + 1]) {
                // Downward slope: arr[mid] is higher than arr[mid + 1].
                // The peak is either at 'mid' itself or to its left!
                high = mid; // Keep mid in consideration
            } else {
                // Upward slope: arr[mid] <= arr[mid + 1].
                // Walking right climbs toward a peak. Discard mid and search right!
                low = mid + 1;
            }
        }

        // low and high meet at a guaranteed peak
        return low;
    }

    /**
     * 6. Binary Search on Answer / Monotonic Predicate.
     * Solves optimization problems where we search for the smallest integer x in [low, high]
     * such that predicate.test(x) == true.
     *
     * Invariant: The predicate evaluation MUST be monotonic:
     *   x:         10   11   12   13   14   15   16 ...
     *   Predicate: F    F    F    T    T    T    T  ...
     * We want to find the first transition point (index 13).
     *
     * Time Complexity:  O(log(high - low) * cost_of_predicate)
     * Space Complexity: O(1)
     *
     * @param low       minimum possible answer boundary
     * @param high      maximum possible answer boundary
     * @param predicate monotonic boolean function
     * @return minimum integer satisfying predicate, or -1 if none in range
     */
    public static int binarySearchFirstTrue(int low, int high, IntPredicate predicate) {
        int ans = -1; // Stores best valid answer seen so far

        while (low <= high) {
            int mid = low + (high - low) / 2;

            // If predicate is satisfied at 'mid':
            if (predicate.test(mid)) {
                ans = mid;      // Record mid as a valid answer candidate
                high = mid - 1; // Can we find an even SMALLER valid answer? Search left!
            } else {
                // Predicate is FALSE at mid: 'mid' is too small; we must increase the value.
                low = mid + 1;
            }
        }

        return ans;
    }

    /**
     * Demonstration harness.
     */
    public static void main(String[] args) {
        System.out.println("=== Binary Search Comprehensive Study Demo ===");

        // 1. Exact match test
        int[] sorted = {2, 4, 6, 8, 10, 10, 10, 14, 18, 22};
        System.out.println("Sorted Array: " + Arrays.toString(sorted));
        System.out.println("1. Exact Match 8: index = " + binarySearch(sorted, 8));
        System.out.println("   Exact Match 15 (not present): index = " + binarySearch(sorted, 15));

        // 2 & 3. Lower and Upper bounds
        // In [2, 4, 6, 8, 10, 10, 10, 14, 18, 22]:
        // Lower bound for 10: first index where val >= 10 -> index 4 (value 10)
        // Upper bound for 10: first index where val > 10  -> index 7 (value 14)
        int lb = lowerBound(sorted, 10);
        int ub = upperBound(sorted, 10);
        System.out.println("2. Lower Bound 10: index = " + lb);
        System.out.println("3. Upper Bound 10: index = " + ub);
        System.out.println("   Count of 10s (ub - lb): " + (ub - lb));

        // 4. Rotated sorted array search
        int[] rotated = {15, 18, 22, 2, 4, 6, 8, 10};
        System.out.println("\n4. Rotated Array: " + Arrays.toString(rotated));
        System.out.println("   Search 4 in rotated: index = " + searchRotated(rotated, 4));
        System.out.println("   Search 18 in rotated: index = " + searchRotated(rotated, 18));

        // 5. Peak finding
        int[] mountain = {1, 3, 8, 12, 4, 2};
        int peakIdx = findPeakElement(mountain);
        System.out.println("\n5. Peak in " + Arrays.toString(mountain) + ": index = " + peakIdx + " (val=" + mountain[peakIdx] + ")");

        // 6. Binary Search on Answer: Capacity to Ship Packages Within D Days (LeetCode 1011)
        int[] weights = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        int maxWeight = Arrays.stream(weights).max().getAsInt(); // Minimum capacity must hold heaviest single package
        int sumWeight = Arrays.stream(weights).sum();           // Maximum capacity ships everything in 1 day
        int days = 5;

        // Predicate: "Can we ship all packages within 'days' using truck capacity 'cap'?"
        int minCap = binarySearchFirstTrue(maxWeight, sumWeight, cap -> {
            int d = 1;       // Day counter starts at day 1
            int current = 0; // Accumulated weight on current day's truck
            for (int w : weights) {
                // If adding this package exceeds truck capacity, ship it on the next day!
                if (current + w > cap) {
                    d++;         // Advance to next day
                    current = 0; // Reset truck weight
                }
                current += w;
            }
            return d <= days; // Valid if completed within allowed days
        });
        System.out.println("\n6. Minimum Ship Capacity for 5 days: " + minCap);
    }
}
