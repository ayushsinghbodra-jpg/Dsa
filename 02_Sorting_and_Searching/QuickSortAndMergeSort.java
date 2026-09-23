/*
 * Learning perspective for QuickSortAndMergeSort
 *
 * 1. Core idea:
 *    Both QuickSort and MergeSort are quintessential Divide-and-Conquer algorithms:
 *    - QuickSort divides by PARTITIONING around a pivot:
 *        Work is done BEFORE recursion (top-down division).
 *        In-place (auxiliary space O(log n) call stack), unstable, average O(n log n).
 *        Worst case O(n^2) avoided via randomized pivot and 3-way Dutch National Flag partitioning.
 *    - MergeSort divides by SPLITTING at the midpoint:
 *        Work is done AFTER recursion during MERGING (bottom-up assembly).
 *        Stable, guaranteed Theta(n log n) worst/average/best, uses O(n) auxiliary memory.
 *
 * 2. Why it matters:
 *    - QuickSort is usually faster in practice due to excellent cache locality and minimal memory overhead.
 *    - MergeSort is required when stability is essential (e.g. sorting objects by secondary key)
 *      or when sorting linked lists / external files.
 *    - Inversion counting (finding how close an array is to being sorted) is solved directly
 *      by augmenting the MergeSort merge step in O(n log n) time.
 *
 * 3. Line-by-Line Mental Model:
 *    - 3-Way QuickSort:
 *        lt tracks end of elements < pivot.
 *        gt tracks start of elements > pivot.
 *        i scans elements. Equal elements stay between lt and gt.
 *        Recursively sort only [low..lt-1] and [gt+1..high]!
 *    - Merge Step:
 *        Copy active slice to auxiliary array.
 *        Two pointers i (left half) and j (right half) compete; smaller element written back to arr[k++].
 *    - Inversion counting:
 *        When aux[j] < aux[i], every remaining element in left half [i ... mid] forms an inversion with aux[j]!
 *        Count jumps by: (mid - i + 1).
 */

import java.util.Arrays;
import java.util.Random;

/**
 * QuickSort and MergeSort: Comprehensive Implementations and Variations.
 * Includes Randomized 3-Way QuickSort, Recursive MergeSort, Iterative Bottom-Up MergeSort,
 * and O(n log n) Inversion Counting.
 */
public class QuickSortAndMergeSort {

    // Pseudo-random generator for randomized pivot selection
    private static final Random RNG = new Random();

    // ==========================================
    // 1. QUICKSORT IMPLEMENTATIONS
    // ==========================================

    /**
     * Public entry point for QuickSort.
     * Sorts array in-place using randomized 3-way partitioning.
     *
     * Time Complexity:  Average: Theta(n log n), Best: Theta(n), Worst: O(n log n) with randomized 3-way.
     * Space Complexity: O(log n) call stack space.
     *
     * @param arr array to sort
     */
    public static void quickSort(int[] arr) {
        // Base case: null or arrays with 0 or 1 element are already sorted
        if (arr == null || arr.length <= 1) {
            return;
        }
        // Launch recursive partitioning on entire range [0 ... arr.length - 1]
        quickSortHelper(arr, 0, arr.length - 1);
    }

    /**
     * Recursive divide-and-conquer helper for QuickSort.
     */
    private static void quickSortHelper(int[] arr, int low, int high) {
        // Continue while the subarray contains at least two elements
        if (low < high) {
            // Partition the subarray into three distinct regions:
            //   - Elements strictly less than pivot:    [low ... pivotBounds[0] - 1]
            //   - Elements equal to pivot:             [pivotBounds[0] ... pivotBounds[1]]
            //   - Elements strictly greater than pivot: [pivotBounds[1] + 1 ... high]
            int[] pivotBounds = partition3Way(arr, low, high);

            // Recursively sort the LEFT partition (elements < pivot)
            quickSortHelper(arr, low, pivotBounds[0] - 1);

            // Recursively sort the RIGHT partition (elements > pivot)
            // Notice: Elements equal to pivot are already in their final sorted positions and SKIPPED!
            quickSortHelper(arr, pivotBounds[1] + 1, high);
        }
    }

    /**
     * 3-Way Dutch National Flag partitioning with Randomized Pivot.
     * Groups duplicate keys together, completely avoiding O(n^2) degradation on arrays
     * with many identical values.
     *
     * @param arr  the array being partitioned
     * @param low  lower index bound
     * @param high upper index bound
     * @return 2-element array [lt, gt] bounding the equal-pivot range
     */
    private static int[] partition3Way(int[] arr, int low, int high) {
        // Randomization: Pick a random index uniformly from [low ... high]
        int pivotIdx = low + RNG.nextInt(high - low + 1);
        int pivot = arr[pivotIdx];

        // Move chosen pivot to 'low' position
        swap(arr, low, pivotIdx);

        // 'lt' (less than): boundary for elements < pivot. Invariant: arr[low ... lt - 1] < pivot.
        int lt = low;

        // 'gt' (greater than): boundary for elements > pivot. Invariant: arr[gt + 1 ... high] > pivot.
        int gt = high;

        // 'i' is the active scanner. Invariant: arr[lt ... i - 1] == pivot.
        int i = low + 1;

        // Scan unknown region while scanner hasn't crossed 'gt'
        while (i <= gt) {
            // Case 1: Current element is smaller than pivot
            if (arr[i] < pivot) {
                // Swap into the '< pivot' region at 'lt'
                swap(arr, lt, i);
                lt++; // Expand '< pivot' region rightward
                i++;  // We know the element swapped into 'i' was == pivot, so advance scanner
            } 
            // Case 2: Current element is greater than pivot
            else if (arr[i] > pivot) {
                // Swap into the '> pivot' region at 'gt'
                swap(arr, i, gt);
                gt--; // Shrink '> pivot' region leftward
                // NOTE: Do NOT advance 'i'! The element swapped from 'gt' into 'i' is unexamined!
            } 
            // Case 3: Current element is equal to pivot
            else {
                // Already in correct middle region; simply advance scanner
                i++;
            }
        }

        // Return boundaries [lt, gt] containing all elements equal to pivot
        return new int[]{lt, gt};
    }

    // ==========================================
    // 2. MERGESORT IMPLEMENTATIONS
    // ==========================================

    /**
     * Top-down recursive MergeSort.
     * Guaranteed Theta(n log n) runtime across all inputs; stable.
     *
     * Time Complexity:  Theta(n log n) best, worst, and average.
     * Space Complexity: Theta(n) auxiliary buffer space.
     *
     * @param arr array to sort
     */
    public static void mergeSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        // Allocate a single reusable auxiliary buffer once to avoid O(n) allocations at every recursive frame
        int[] aux = new int[arr.length];
        mergeSortRecursive(arr, aux, 0, arr.length - 1);
    }

    /**
     * Recursive helper for top-down MergeSort.
     */
    private static void mergeSortRecursive(int[] arr, int[] aux, int low, int high) {
        // Base case: 0 or 1 element is trivially sorted
        if (low >= high) {
            return;
        }

        // Divide: Split range in half
        int mid = low + (high - low) / 2;

        // Conquer: Recursively sort left half [low ... mid]
        mergeSortRecursive(arr, aux, low, mid);

        // Conquer: Recursively sort right half [mid + 1 ... high]
        mergeSortRecursive(arr, aux, mid + 1, high);

        // Combine: Merge the two sorted halves into a single sorted range
        merge(arr, aux, low, mid, high);
    }

    /**
     * Bottom-up iterative MergeSort (Non-recursive).
     * Merges adjacent subarrays of size width = 1, 2, 4, 8, 16...
     * Completely eliminates recursive call stack overhead!
     *
     * @param arr array to sort
     */
    public static void iterativeMergeSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }

        int n = arr.length;
        int[] aux = new int[n]; // Reusable merge buffer

        // 'width' is the size of the subarrays being merged (1, 2, 4, 8, ...)
        for (int width = 1; width < n; width *= 2) {
            // Step through array merging pairs of chunks of size 'width'
            for (int i = 0; i < n; i += 2 * width) {
                int low = i;                                     // Start of left chunk
                int mid = Math.min(i + width - 1, n - 1);        // End of left chunk
                int high = Math.min(i + 2 * width - 1, n - 1);   // End of right chunk

                // Merge only if right chunk actually has elements (mid < high)
                if (mid < high) {
                    merge(arr, aux, low, mid, high);
                }
            }
        }
    }

    /**
     * Merges two sorted contiguous subarrays [low ... mid] and [mid + 1 ... high].
     */
    private static void merge(int[] arr, int[] aux, int low, int mid, int high) {
        // Copy the active segment from 'arr' into the auxiliary buffer 'aux'
        System.arraycopy(arr, low, aux, low, high - low + 1);

        int i = low;      // Pointer to first element of left sorted half in aux
        int j = mid + 1;  // Pointer to first element of right sorted half in aux
        int k = low;      // Write pointer back into arr

        // Two-pointer merge loop
        while (i <= mid && j <= high) {
            // Using <= guarantees STABILITY: if values are equal, left half item is chosen first!
            if (aux[i] <= aux[j]) {
                arr[k++] = aux[i++];
            } else {
                arr[k++] = aux[j++];
            }
        }

        // Copy any remaining elements from the left half
        while (i <= mid) {
            arr[k++] = aux[i++];
        }

        // Copy any remaining elements from the right half
        while (j <= high) {
            arr[k++] = aux[j++];
        }
    }

    /**
     * 3. Counts the number of inversions in an array in O(n log n) time.
     * An inversion is defined as a pair of indices (i, j) such that:
     *   i < j AND arr[i] > arr[j].
     *
     * How MergeSort counts inversions:
     * When aux[j] < aux[i], because the left half [i ... mid] is sorted,
     * EVERY element from i to mid is strictly greater than aux[j]!
     * Thus, aux[j] forms exactly (mid - i + 1) inversions in a single step!
     *
     * @param arr input array (not modified; uses clone)
     * @return total count of inversions
     */
    public static long countInversions(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return 0L;
        }

        // Work on a copy so the caller's array is not modified
        int[] copy = arr.clone();
        int[] aux = new int[copy.length];
        return countInversionsHelper(copy, aux, 0, copy.length - 1);
    }

    /**
     * Recursive helper counting inversions while sorting.
     */
    private static long countInversionsHelper(int[] arr, int[] aux, int low, int high) {
        if (low >= high) {
            return 0L;
        }

        int mid = low + (high - low) / 2;

        // Total inversions = (inversions in left) + (inversions in right) + (split inversions across mid)
        long inv = countInversionsHelper(arr, aux, low, mid)
                 + countInversionsHelper(arr, aux, mid + 1, high);

        // Merge step while accumulating split inversions
        System.arraycopy(arr, low, aux, low, high - low + 1);
        int i = low, j = mid + 1, k = low;

        while (i <= mid && j <= high) {
            if (aux[i] <= aux[j]) {
                arr[k++] = aux[i++];
            } else {
                arr[k++] = aux[j++];
                // KEY INVERSION FORMULA:
                // Since left half [i ... mid] is sorted, if aux[i] > aux[j],
                // then aux[i+1], aux[i+2], ..., aux[mid] are ALL also > aux[j]!
                // Add all (mid - i + 1) inversions in O(1) time!
                inv += (mid - i + 1);
            }
        }

        while (i <= mid) arr[k++] = aux[i++];
        while (j <= high) arr[k++] = aux[j++];

        return inv;
    }

    /** Helper to swap two array elements */
    private static void swap(int[] arr, int i, int j) {
        int tmp = arr[i];
        arr[i] = arr[j];
        arr[j] = tmp;
    }

    /**
     * Demonstration harness.
     */
    public static void main(String[] args) {
        System.out.println("=== QuickSort & MergeSort Demonstration ===");

        int[] data1 = {24, 9, 29, 14, 19, 27, 9, 14, 1, 24};
        System.out.println("Original array: " + Arrays.toString(data1));

        // 1. 3-Way QuickSort
        int[] qSorted = data1.clone();
        quickSort(qSorted);
        System.out.println("1. 3-Way QuickSorted: " + Arrays.toString(qSorted));

        // 2. Recursive MergeSort
        int[] mSorted = data1.clone();
        mergeSort(mSorted);
        System.out.println("2. Recursive MergeSorted: " + Arrays.toString(mSorted));

        // 3. Iterative MergeSort
        int[] iterSorted = data1.clone();
        iterativeMergeSort(iterSorted);
        System.out.println("3. Iterative MergeSorted: " + Arrays.toString(iterSorted));

        // 4. Inversion Counting
        // In array [8, 4, 2, 1]:
        // Inversions: (8,4), (8,2), (8,1), (4,2), (4,1), (2,1) -> Total = 6 inversions (reverse sorted).
        int[] invArray = {8, 4, 2, 1};
        System.out.println("\n4. Inversions in " + Arrays.toString(invArray) + ": " + countInversions(invArray) + " (Expected: 6)");
    }
}
