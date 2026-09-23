/*
 * Learning perspective for QuickSelect
 *
 * 1. Core idea:
 *    QuickSelect (Hoare's Selection Algorithm) finds the k-th smallest (or k-th largest) element
 *    in an unsorted array in average O(n) linear time without sorting the entire array!
 *    It uses the same partition subroutine as QuickSort, but unlike QuickSort which recurses
 *    into BOTH halves, QuickSelect discards one half and recurses/loops into ONLY the single half
 *    containing the target index k.
 *
 * 2. Why it matters (The O(n) Mathematical Proof):
 *    - In QuickSort: T(n) = 2 * T(n/2) + O(n)  ==> By Master Theorem: O(n log n).
 *    - In QuickSelect: T(n) = T(n/2) + O(n).
 *      Summing the work across all iterations:
 *        Total Work = n + n/2 + n/4 + n/8 + ...
 *                   = n * (1 + 1/2 + 1/4 + 1/8 + ...)
 *                   = n * 2 = 2n = O(n) LINEAR TIME!
 *    - Essential for finding medians, order statistics, and solving Top-K problems in linear time.
 *
 * 3. Line-by-Line Mental Model:
 *    - Randomize pivot to protect against worst-case O(n^2) on adversarial inputs.
 *    - Partition array: Pivot lands at its permanent sorted index 'pivotIndex'.
 *    - Compare:
 *        - If pivotIndex == k: Pivot IS the k-th smallest element! Return immediately.
 *        - If pivotIndex < k: The target must be in the right half -> low = pivotIndex + 1.
 *        - If pivotIndex > k: The target must be in the left half -> high = pivotIndex - 1.
 *    - Converting k-th largest (1-indexed): Index in 0-indexed sorted array is (arr.length - k).
 */

import java.util.Arrays;
import java.util.Random;

/**
 * QuickSelect: Selection Algorithm for K-th Smallest / Largest Element.
 * Runs in average Theta(n) time and O(1) auxiliary space (iterative).
 */
public class QuickSelect {

    // Random number generator to ensure uniform pivot selection
    private static final Random RNG = new Random();

    /**
     * Finds the k-th smallest element in an unsorted array (0-indexed: k=0 is minimum).
     * Works on a copy of the input array so the original array remains untouched.
     *
     * Time Complexity:  Average: Theta(n), Worst: O(n^2) (negligible probability with random pivot).
     * Space Complexity: Theta(1) auxiliary space (iterative implementation).
     *
     * @param arr input array
     * @param k   0-based target rank (0 <= k < arr.length)
     * @return value of the k-th smallest element
     */
    public static int findKthSmallest(int[] arr, int k) {
        // Validate array and index boundaries
        if (arr == null || k < 0 || k >= arr.length) {
            throw new IllegalArgumentException("Invalid index k: " + k + " for array of size " + (arr == null ? 0 : arr.length));
        }

        // Clone array to prevent mutating caller's original data
        int[] nums = arr.clone();

        // Boundaries of the current search interval
        int low = 0;
        int high = nums.length - 1;

        // Iterative selection loop: eliminates recursion stack overhead completely!
        while (low <= high) {
            // Partition subarray nums[low ... high] around a random pivot.
            // After partition:
            //   - Elements at index < pivotIndex are <= nums[pivotIndex]
            //   - Elements at index > pivotIndex are >= nums[pivotIndex]
            //   - nums[pivotIndex] is in its FINAL, globally sorted position!
            int pivotIndex = partition(nums, low, high);

            // Case 1: Exact hit! The pivot landed precisely at index k.
            // Since pivotIndex is in its final sorted position, nums[pivotIndex] IS the k-th smallest!
            if (pivotIndex == k) {
                return nums[pivotIndex];
            } 
            // Case 2: Pivot is to the left of k (pivotIndex < k).
            // The k-th smallest element must be in the RIGHT partition [pivotIndex + 1 ... high].
            else if (pivotIndex < k) {
                low = pivotIndex + 1; // Discard left half
            } 
            // Case 3: Pivot is to the right of k (pivotIndex > k).
            // The k-th smallest element must be in the LEFT partition [low ... pivotIndex - 1].
            else {
                high = pivotIndex - 1; // Discard right half
            }
        }

        // Return element at k (reached when search space narrows to a single element)
        return nums[k];
    }

    /**
     * Finds the k-th largest element in an unsorted array (1-indexed: k=1 is maximum).
     * (LeetCode 215 - Kth Largest Element in an Array).
     *
     * Index Mapping:
     *   In an array of length N:
     *   - 1st largest element sits at index (N - 1)
     *   - 2nd largest element sits at index (N - 2)
     *   - k-th largest element sits at index (N - k)
     *
     * @param arr input array
     * @param k   1-based rank (1 <= k <= arr.length)
     * @return value of the k-th largest element
     */
    public static int findKthLargest(int[] arr, int k) {
        if (arr == null || k <= 0 || k > arr.length) {
            throw new IllegalArgumentException("Invalid rank k: " + k + " for array of size " + (arr == null ? 0 : arr.length));
        }

        // Convert 1-indexed k-th largest to 0-indexed k-th smallest
        return findKthSmallest(arr, arr.length - k);
    }

    /**
     * Lomuto partition scheme with randomized pivot selection.
     *
     * @param arr  the array to partition
     * @param low  start index
     * @param high end index
     * @return final sorted index of the pivot
     */
    private static int partition(int[] arr, int low, int high) {
        // Step 1: Pick a random pivot index in [low ... high]
        int randomPivot = low + RNG.nextInt(high - low + 1);

        // Step 2: Swap chosen pivot with the last element (arr[high]) to use standard Lomuto logic
        swap(arr, randomPivot, high);

        int pivotVal = arr[high]; // The pivot value to compare against

        // 'i' marks the boundary for elements <= pivotVal.
        // Invariant: all elements in arr[low ... i - 1] are <= pivotVal.
        int i = low;

        // Step 3: Scan from low to high - 1
        for (int j = low; j < high; j++) {
            // If current element is less than or equal to pivot
            if (arr[j] <= pivotVal) {
                // Swap it into the smaller-than-pivot zone at index 'i'
                swap(arr, i, j);
                i++; // Expand the zone boundary
            }
        }

        // Step 4: Place the pivot element into its final sorted position at index 'i'
        swap(arr, i, high);

        // Return the final resting index of the pivot
        return i;
    }

    /** Helper to swap elements at indices i and j */
    private static void swap(int[] arr, int i, int j) {
        int tmp = arr[i];
        arr[i] = arr[j];
        arr[j] = tmp;
    }

    /**
     * Demonstration harness.
     */
    public static void main(String[] args) {
        System.out.println("=== QuickSelect Demonstration ===");
        int[] numbers = {7, 10, 4, 3, 20, 15, 8, 12, 1};
        System.out.println("Original array: " + Arrays.toString(numbers));

        // Sorted reference: [1, 3, 4, 7, 8, 10, 12, 15, 20]
        int[] sorted = numbers.clone();
        Arrays.sort(sorted);
        System.out.println("Sorted reference: " + Arrays.toString(sorted));

        // Verify all 0-indexed k-th smallest elements
        for (int k = 0; k < numbers.length; k++) {
            int kthVal = findKthSmallest(numbers, k);
            System.out.printf("%d-th smallest (0-indexed): %d (Expected: %d)%n", k, kthVal, sorted[k]);
        }

        // Find 3rd largest (1-indexed): 3rd largest in [1, 3, 4, 7, 8, 10, 12, 15, 20] is 12!
        System.out.println("\n3rd largest (1-indexed): " + findKthLargest(numbers, 3) + " (Expected: 12)");
    }
}
