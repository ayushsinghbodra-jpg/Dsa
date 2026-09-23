/*
 * Learning perspective for BucketSort
 *
 * 1. Core idea:
 *    Bucket Sort is a distribution-based "Scatter-Gather" sorting algorithm.
 *    - Scatter (Distribution): Partition the input range into a series of ordered "buckets"
 *      (sub-ranges). Each element is mapped to its corresponding bucket using a mathematical hash/scaling function.
 *    - Sort (Local Conquering): Sort each individual bucket (which contains only a small fraction of elements).
 *    - Gather (Concatenation): Concatenate all buckets sequentially in ascending order.
 *
 * 2. Why it matters:
 *    - When the input data is uniformly distributed across a range, Bucket Sort runs in average O(n) linear time!
 *    - Frequently used in graphics, spatial indexing, histogram binning, and external sorting.
 *
 * 3. Line‑By‑Line Mental Model:
 *    - Unit interval [0, 1):
 *        bucketIndex = (int) (x * n);
 *        Example: n = 10, x = 0.34 -> index = 3.
 *    - General integer range [min ... max]:
 *        bucketCount = (max - min) / bucketSize + 1.
 *        bucketIndex = (x - min) / bucketSize.
 *    - Concatenation: Loop through each bucket from 0 to bucketCount - 1, writing elements back into array.
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Bucket Sort: Scatter‑Gather Distribution Sort.
 * Includes implementations for floating‑point numbers in [0, 1) and arbitrary integer ranges.
 */
public class BucketSort {

    /**
     * Sorts an array of floating‑point numbers uniformly distributed in the half‑open interval [0, 1).
     *
     * Time Complexity:  Average: Θ(n) when elements are uniformly distributed.
     *                   Worst:   O(n log n) or O(n²) if all elements cluster into one bucket.
     * Space Complexity: Θ(n) to store bucket lists.
     *
     * @param arr array of doubles in [0, 1) to sort in‑place
     */
    public static void bucketSortUnitInterval(double[] arr) {
        // Guard clause: null or trivially sized arrays need no work.
        if (arr == null || arr.length <= 1) {
            return;
        }

        int n = arr.length;

        // Step 1: Create 'n' initially empty buckets.
        // Each bucket will hold elements falling into range [i / n, (i + 1) / n)
        List<List<Double>> buckets = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            buckets.add(new ArrayList<>());
        }

        // Step 2 (Scatter): Distribute each element 'x' into its corresponding bucket.
        for (double x : arr) {
            // Mapping formula: scale double in [0, 1) to integer index in [0, n - 1]
            int bucketIdx = (int) (x * n);
            // Safety clamp: if x == 1.0 (boundary condition), prevent IndexOutOfBoundsException
            if (bucketIdx >= n) {
                bucketIdx = n - 1;
            }
            // Append element to the chosen bucket
            buckets.get(bucketIdx).add(x);
        }

        // Step 3 (Sort): Sort each individual bucket independently.
        // Under uniform distribution, each bucket contains an expected O(1) elements,
        // so sorting all buckets takes Θ(n) total time!
        for (List<Double> bucket : buckets) {
            Collections.sort(bucket);
        }

        // Step 4 (Gather): Concatenate all buckets back into the original array.
        int idx = 0; // Pointer tracking write position in original array
        for (List<Double> bucket : buckets) {
            for (double x : bucket) {
                arr[idx++] = x; // Overwrite with sorted element
            }
        }
    }

    /**
     * Sorts an arbitrary integer array across any [min ... max] span using bucket sort.
     *
     * @param arr        array of integers to sort in‑place
     * @param bucketSize range of values handled by each individual bucket (e.g. 5 or 10)
     */
    public static void bucketSortIntegers(int[] arr, int bucketSize) {
        // Guard clause: nothing to do for null/empty/singleton arrays.
        if (arr == null || arr.length <= 1) {
            return;
        }

        if (bucketSize <= 0) {
            throw new IllegalArgumentException("bucketSize must be strictly positive: " + bucketSize);
        }

        // Step 0: Find minimum and maximum elements in the array – needed to compute bucket boundaries.
        int min = arr[0];
        int max = arr[0];
        for (int x : arr) {
            if (x < min) min = x;
            if (x > max) max = x;
        }

        // Step 1: Compute total number of buckets required to cover the range [min ... max]
        // Adding 1 accounts for integer division truncation.
        int bucketCount = (max - min) / bucketSize + 1;

        // Instantiate bucket containers.
        List<List<Integer>> buckets = new ArrayList<>(bucketCount);
        for (int i = 0; i < bucketCount; i++) {
            buckets.add(new ArrayList<>());
        }

        // Step 2 (Scatter): Place each integer into its designated bucket.
        for (int x : arr) {
            // Normalize by subtracting 'min', then divide by bucketSize
            int bIdx = (x - min) / bucketSize;
            buckets.get(bIdx).add(x);
        }

        // Step 3 (Sort & Gather): Sort each bucket and stream elements back into the array.
        int idx = 0;
        for (List<Integer> bucket : buckets) {
            // Sort elements inside current bucket
            Collections.sort(bucket);
            // Sequentially write elements back to original array
            for (int x : bucket) {
                arr[idx++] = x;
            }
        }
    }

    /**
     * Demonstration harness.
     */
    public static void main(String[] args) {
        System.out.println("=== Bucket Sort Demonstration ===");

        // Test 1: Unit interval double numbers
        double[] doubles = {0.897, 0.565, 0.656, 0.1234, 0.665, 0.3434};
        System.out.println("Original double array: " + Arrays.toString(doubles));
        bucketSortUnitInterval(doubles);
        System.out.println("Sorted double array:   " + Arrays.toString(doubles));

        // Test 2: Arbitrary integer array with bucketSize = 5
        // Range: min = 3, max = 49
        int[] ints = {29, 25, 3, 49, 9, 37, 21, 43};
        System.out.println("\nOriginal int array: " + Arrays.toString(ints));
        bucketSortIntegers(ints, 5);
        System.out.println("Sorted int array:   " + Arrays.toString(ints));
    }
}
