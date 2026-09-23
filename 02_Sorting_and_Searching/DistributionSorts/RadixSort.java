/*
 * Learning perspective for RadixSort
 *
 * 1. Core idea:
 *    Radix Sort is a non-comparative integer sorting algorithm that sorts data digit-by-digit
 *    (or byte-by-byte). In LSD (Least Significant Digit) Radix Sort, numbers are sorted starting
 *    from the lowest-order digit (units place, exp = 1) up to the highest-order digit.
 *
 * 2. Why it matters (The Stability Requirement):
 *    - Why start at the LEAST significant digit?
 *      Consider 42 and 47.
 *      Pass 1 (units digit): 42 (digit 2) is placed before 47 (digit 7).
 *      Pass 2 (tens digit): both have tens digit = 4.
 *      Because the subroutine (Counting Sort) is STABLE, 42 remains ahead of 47!
 *      Higher-order digits naturally override lower-order digits, while ties are resolved
 *      by the previous lower-digit sorting!
 *    - Time Complexity: Theta(d * (n + b)), where:
 *        d = number of digits in maximum number
 *        b = base (b = 10 for decimal numbers)
 *      When d is constant (e.g., standard 32-bit integers), Radix Sort runs in strictly O(n) linear time!
 *
 * 3. Line-by-Line Mental Model:
 *    - Separate negative and non-negative numbers.
 *    - Negatives: convert to positive absolute values, sort with LSD Radix Sort,
 *      then emit in reverse order with minus sign (larger magnitude = more negative).
 *    - Counting Sort by digit at factor 'exp':
 *        digit = (x / exp) % 10
 *        Histogram count of digits [0..9]
 *        Prefix sums over count array
 *        Backwards scan placing into output array to preserve stability.
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Radix Sort: Least Significant Digit (LSD) Integer Sorting.
 * Supports negative numbers and runs in Theta(d * (n + b)) time.
 */
public class RadixSort {

    /**
     * Sorts an integer array (including negative numbers) using LSD Radix Sort.
     *
     * Time Complexity:  Theta(d * (n + b)), where d is the max digit count and b = 10.
     * Space Complexity: Theta(n + b) auxiliary memory.
     *
     * @param arr input array to sort in-place
     */
    public static void radixSort(int[] arr) {
        // Base case: arrays of length 0 or 1 are already sorted
        if (arr == null || arr.length <= 1) {
            return;
        }

        // Step 1: Partition into negative numbers and non-negative numbers
        // Why? Radix sort by modulo arithmetic assumes non-negative integer values.
        List<Integer> negatives = new ArrayList<>();
        List<Integer> positives = new ArrayList<>();

        for (int x : arr) {
            if (x < 0) {
                // Convert negative number to positive magnitude (e.g., -45 becomes +45)
                negatives.add(-x);
            } else {
                positives.add(x);
            }
        }

        // Convert Lists to primitive int arrays
        int[] negArr = negatives.stream().mapToInt(i -> i).toArray();
        int[] posArr = positives.stream().mapToInt(i -> i).toArray();

        // Step 2: Sort the non-negative magnitudes independently using LSD Radix Sort
        radixSortNonNegative(negArr);
        radixSortNonNegative(posArr);

        // Step 3: Recombine sorted arrays back into original array
        int idx = 0;

        // For negative numbers: a larger positive magnitude represents a SMALLER negative number!
        // Example: magnitudes [15, 45, 90] sorted ascending correspond to [-90, -45, -15].
        // Therefore, we must read negArr in REVERSE order from largest magnitude down to smallest!
        for (int i = negArr.length - 1; i >= 0; i--) {
            arr[idx++] = -negArr[i]; // Reapply negative sign
        }

        // For positive numbers: read normally in ascending order
        for (int x : posArr) {
            arr[idx++] = x;
        }
    }

    /**
     * Core LSD Radix Sort for non-negative integer arrays.
     *
     * @param arr array of non-negative integers
     */
    private static void radixSortNonNegative(int[] arr) {
        if (arr.length <= 1) {
            return;
        }

        // Find the maximum value to determine the maximum number of digits 'd'
        int max = 0;
        for (int x : arr) {
            if (x > max) {
                max = x;
            }
        }

        // Iterate through each digit place:
        // exp = 1      -> 1s place (units)
        // exp = 10     -> 10s place (tens)
        // exp = 100    -> 100s place (hundreds)
        // ... stops when max / exp == 0 (no more digits left)
        for (long exp = 1; max / exp > 0; exp *= 10) {
            countingSortByDigit(arr, exp);
        }
    }

    /**
     * Stable Counting Sort subroutine that sorts based on the digit at place 'exp'.
     *
     * @param arr array of elements
     * @param exp the exponent / place value (1, 10, 100, 1000...)
     */
    private static void countingSortByDigit(int[] arr, long exp) {
        int n = arr.length;
        int[] output = new int[n]; // Buffer to hold stably reordered elements
        int[] count = new int[10];  // Base 10 has exactly 10 digits: 0 through 9

        // Step 1: Count the frequency of each digit at place 'exp'
        for (int x : arr) {
            // Mathematical formula to isolate the digit at place 'exp':
            // Example: x = 802, exp = 10:
            //   (802 / 10) = 80
            //   80 % 10 = 0 (the tens digit is 0)
            int digit = (int) ((x / exp) % 10);
            count[digit]++;
        }

        // Step 2: Compute prefix sums so count[d] stores the starting position of digit d
        for (int i = 1; i < 10; i++) {
            count[i] += count[i - 1];
        }

        // Step 3: Build output array scanning BACKWARDS from n - 1 to 0.
        // Scanning backwards ensures STABILITY: if two numbers have the same digit at place 'exp',
        // their relative ordering established by previous passes is preserved!
        for (int i = n - 1; i >= 0; i--) {
            int digit = (int) ((arr[i] / exp) % 10);
            output[count[digit] - 1] = arr[i]; // Place element in output slot
            count[digit]--;                   // Decrement available slot
        }

        // Step 4: Copy sorted output buffer back into arr
        System.arraycopy(output, 0, arr, 0, n);
    }

    /**
     * Demonstration harness.
     */
    public static void main(String[] args) {
        System.out.println("=== Radix Sort Demonstration ===");

        int[] numbers = {170, -45, 75, -90, 802, 24, 2, 66, -15, 0};
        System.out.println("Original array: " + Arrays.toString(numbers));

        radixSort(numbers);

        // Expected sorted: [-90, -45, -15, 0, 2, 24, 66, 75, 170, 802]
        System.out.println("Sorted array:   " + Arrays.toString(numbers));
    }
}
