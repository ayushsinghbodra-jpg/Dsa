/*
 * Learning perspective for CountingSort
 *
 * 1. Core idea:
 *    Counting Sort is a non‑comparison integer sorting algorithm that counts the frequency
 *    of each distinct key and then uses prefix sums to place each element directly into its
 *    final position. Because it never compares two keys, it bypasses the Ω(n log n) lower
 *    bound of comparison sorts and runs in Θ(n + k) time where k = max‑min+1.
 *
 * 2. Why it matters:
 *    - Extremely fast when the key range k is O(n).
 *    - Provides a stable sort – duplicate keys retain their original relative order.
 *    - Serves as the digit‑sorting sub‑routine for Radix Sort.
 *
 * 3. Line‑by‑Line Mental Model:
 *    - Phase 0: Scan once to find the minimum and maximum values. This lets us shift
 *      negative numbers into a non‑negative index space (key = value‑min).
 *    - Phase 1 (Histogram): Increment count[key] for each element – this tallies frequencies.
 *    - Phase 2 (Prefix sums): Transform count[] so that count[v] holds the number of
 *      elements ≤ v. The last occurrence of value v will be placed at index count[v]‑1.
 *    - Phase 3 (Stable placement): Iterate backwards over the original array. For each
 *      element, locate its target slot using count[key]‑1, write it, then decrement the count.
 *      Backwards iteration guarantees stability because later occurrences occupy higher
 *      slots.
 */

import java.util.Arrays;

/**
 * Counting Sort: Stable Non‑Comparison Integer Sorting.
 * Supports negative numbers and runs in Θ(n + k) time.
 */
public class CountingSort {

    /**
     * Sorts an integer array (including negative values) stably using Counting Sort.
     *
     * Time Complexity: Θ(n + k), where n = arr.length and k = max‑min+1.
     * Space Complexity: Θ(n + k) auxiliary memory for count and output arrays.
     *
     * @param arr input array to sort in‑place
     */
    public static void countingSort(int[] arr) {
        // Guard clause – trivial arrays are already sorted.
        if (arr == null || arr.length <= 1) {
            return;
        }

        // ---------- Phase 0: Determine the dynamic range ----------
        int min = arr[0];
        int max = arr[0];
        for (int x : arr) {
            if (x < min) min = x;          // Track lowest (could be negative)
            if (x > max) max = x;          // Track highest
        }
        int range = max - min + 1;          // Number of distinct keys needed

        // ---------- Phase 1: Histogram ----------
        int[] count = new int[range];        // Frequency of each normalized key
        for (int x : arr) {
            count[x - min]++;               // Normalise to non‑negative index
        }

        // ---------- Phase 2: Prefix sums (cumulative counts) ----------
        for (int i = 1; i < range; i++) {
            count[i] += count[i - 1];
        }

        // ---------- Phase 3: Stable placement into output buffer ----------
        int[] output = new int[arr.length];
        for (int i = arr.length - 1; i >= 0; i--) {
            int key = arr[i] - min;
            int pos = count[key] - 1;        // Destination index (0‑based)
            output[pos] = arr[i];
            count[key]--;                    // Decrement for any remaining duplicates
        }

        // Copy sorted data back to the original array.
        System.arraycopy(output, 0, arr, 0, arr.length);
    }

    /** Demonstration harness. */
    public static void main(String[] args) {
        System.out.println("=== Counting Sort Demonstration ===");
        int[] data = {4, -2, 2, 8, 3, 3, 1, -2, 0, 7};
        System.out.println("Original array: " + Arrays.toString(data));
        countingSort(data);
        System.out.println("Sorted array:   " + Arrays.toString(data));
    }
}
