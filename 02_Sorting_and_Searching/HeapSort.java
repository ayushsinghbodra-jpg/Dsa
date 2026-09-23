/*
 * Learning perspective for HeapSort
 *
 * 1. Core idea:
 *    HeapSort is an in-place comparison-based sorting algorithm combining the principles
 *    of a Complete Binary Tree with array-backed indexing.
 *    - Phase 1 (Heap Construction): Convert the raw array into a Max-Heap in O(n) time.
 *    - Phase 2 (Extraction & Sifting): Repeatedly swap the root (current maximum) to the end
 *      of the active array, shrink the heap boundary, and sift down the new root in O(log n).
 *
 * 2. Why it matters:
 *    - Guarantees worst-case Theta(n log n) runtime without requiring extra memory (strictly O(1) space).
 *    - Unlike QuickSort, HeapSort has no adversarial inputs that cause O(n^2) degradation.
 *    - In systems programming, Introsort (used in C++ std::sort) begins with QuickSort and automatically
 *      falls back to HeapSort if the recursion depth exceeds 2 * log2(n), preventing Denial-of-Service attacks.
 *
 * 3. Line-by-Line Mental Model:
 *    - Array-Tree Indexing Math:
 *        For node at index i:
 *          left child  = 2 * i + 1
 *          right child = 2 * i + 2
 *          parent      = (i - 1) / 2
 *    - Bottom-Up Heapify starting at (n / 2 - 1):
 *        Elements from index n/2 to n-1 are leaf nodes (they have no children, so they are already valid heaps!).
 *        Working backwards from the last non-leaf parent (n / 2 - 1) down to 0 guarantees that every
 *        subtree is a valid heap before sifting its parent.
 *    - Max element extraction:
 *        swap(arr, 0, i); // Places maximum in its final resting place
 *        siftDownMax(arr, i, 0); // Active heap size is now 'i'
 */

import java.util.Arrays;

/**
 * HeapSort: In-Place Comparison-Based Sorting via Binary Heap.
 * Features ascending sort via Max-Heap and descending sort via Min-Heap.
 */
public class HeapSort {

    /**
     * Sorts an array in ascending order using a Max-Heap in-place.
     *
     * Time Complexity:  Theta(n log n) best, worst, and average.
     * Space Complexity: Theta(1) auxiliary space (in-place).
     *
     * @param arr input array to sort
     */
    public static void maxHeapSort(int[] arr) {
        // Base case: arrays with 0 or 1 element are already sorted
        if (arr == null || arr.length <= 1) {
            return;
        }

        int n = arr.length;

        // Phase 1: Build the Max-Heap bottom-up in O(n) time.
        // Why start at (n / 2 - 1)?
        // In a zero-indexed array representing a complete binary tree of size n:
        //   - Leaf nodes occupy indices [n / 2 ... n - 1].
        //   - The very last non-leaf node (the parent of the last element n - 1) is at index (n - 1 - 1) / 2 = n / 2 - 1.
        // Leaves are already valid heaps by definition, so we only need to sift down internal nodes!
        for (int i = n / 2 - 1; i >= 0; i--) {
            // Sift down node at index 'i' within the full array of size 'n'
            siftDownMax(arr, n, i);
        }

        // Phase 2: Extract maximums one by one.
        // Invariant: arr[0] is always the maximum element remaining in the heap [0 ... i].
        for (int i = n - 1; i > 0; i--) {
            // Move current largest element (arr[0]) to its final sorted spot at the end (arr[i])
            swap(arr, 0, i);

            // The heap size is now reduced to 'i' (excluding the sorted elements at i..n-1).
            // The new root element placed at index 0 violates the heap invariant:
            // Sift it down within the reduced heap boundary of size 'i'.
            siftDownMax(arr, i, 0);
        }
    }

    /**
     * Sorts an array in descending order using a Min-Heap in-place.
     *
     * @param arr input array to sort
     */
    public static void minHeapSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }

        int n = arr.length;

        // Phase 1: Build Min-Heap bottom-up
        for (int i = n / 2 - 1; i >= 0; i--) {
            siftDownMin(arr, n, i);
        }

        // Phase 2: Extract minimums one by one to the end of the array
        for (int i = n - 1; i > 0; i--) {
            swap(arr, 0, i);        // Move smallest to end
            siftDownMin(arr, i, 0); // Restore min-heap for remaining [0 ... i - 1] elements
        }
    }

    /**
     * Sifts down the element at index 'i' in a Max-Heap of size 'n'.
     * Compares node with its left and right children and swaps with the larger child.
     *
     * @param arr the array backing the heap
     * @param n   effective size of the active heap
     * @param i   root index of the subtree to heapify
     */
    private static void siftDownMax(int[] arr, int n, int i) {
        int largest = i;          // Assume root is the largest initially
        int left = 2 * i + 1;     // Left child index in complete binary tree
        int right = 2 * i + 2;    // Right child index in complete binary tree

        // If left child exists (left < n) and is strictly greater than current largest
        if (left < n && arr[left] > arr[largest]) {
            largest = left;
        }

        // If right child exists (right < n) and is strictly greater than current largest
        if (right < n && arr[right] > arr[largest]) {
            largest = right;
        }

        // If the largest element is NOT the root 'i', a violation occurred!
        if (largest != i) {
            // Swap root with the larger child to restore parent >= children invariant
            swap(arr, i, largest);

            // Recursively sift down the affected child subtree
            siftDownMax(arr, n, largest);
        }
    }

    /**
     * Sifts down the element at index 'i' in a Min-Heap of size 'n'.
     *
     * @param arr the array backing the heap
     * @param n   effective size of the active heap
     * @param i   root index of the subtree to heapify
     */
    private static void siftDownMin(int[] arr, int n, int i) {
        int smallest = i;         // Assume root is smallest initially
        int left = 2 * i + 1;     // Left child index
        int right = 2 * i + 2;    // Right child index

        // If left child is strictly smaller than current smallest
        if (left < n && arr[left] < arr[smallest]) {
            smallest = left;
        }

        // If right child is strictly smaller than current smallest
        if (right < n && arr[right] < arr[smallest]) {
            smallest = right;
        }

        // If root is not the smallest, swap and recurse
        if (smallest != i) {
            swap(arr, i, smallest);
            siftDownMin(arr, n, smallest);
        }
    }

    /** Helper to swap elements at indices i and j in an array */
    private static void swap(int[] arr, int i, int j) {
        int tmp = arr[i];
        arr[i] = arr[j];
        arr[j] = tmp;
    }

    /**
     * Demonstration harness.
     */
    public static void main(String[] args) {
        System.out.println("=== HeapSort Demonstration ===");
        int[] data = {12, 11, 13, 5, 6, 7, 1, 15, 3};

        int[] maxData = Arrays.copyOf(data, data.length);
        int[] minData = Arrays.copyOf(data, data.length);

        maxHeapSort(maxData);
        minHeapSort(minData);

        System.out.println("Original array:             " + Arrays.toString(data));
        System.out.println("Max-heap sort (ascending):  " + Arrays.toString(maxData));
        System.out.println("Min-heap sort (descending): " + Arrays.toString(minData));
    }
}
