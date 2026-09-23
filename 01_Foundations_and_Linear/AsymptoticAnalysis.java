/*
 * Learning perspective for AsymptoticAnalysis
 *
 * 1. Core idea:
 *    Asymptotic analysis evaluates how the runtime and memory consumption of an algorithm
 *    scale as the input size n approaches infinity. It ignores hardware-dependent constants
 *    and lower-order terms to reveal the fundamental mathematical growth rate.
 *
 * 2. Big-O, Big-Theta, Big-Omega:
 *    - O(g(n))     (Upper Bound): Execution time is at most c * g(n) for large n (worst-case ceiling).
 *    - Omega(g(n)) (Lower Bound): Execution time is at least c * g(n) for large n (best-case floor).
 *    - Theta(g(n)) (Tight Bound): Execution is bounded both above and below by g(n) (precise characterization).
 *
 * 3. Growth Hierarchy (Fastest to Slowest):
 *    O(1) < O(log n) < O(sqrt(n)) < O(n) < O(n log n) < O(n^2) < O(2^n) < O(n!)
 *
 * 4. Line-by-Line Mental Model:
 *    Analyze loops and recursive calls:
 *    - Direct index access / arithmetic: O(1)
 *    - Loop halving search space (e.g. low + (high - low) / 2): O(log n)
 *    - Single pass through array: O(n)
 *    - Divide and Conquer sorting (Merge/TimSort): O(n log n)
 *    - Nested dependent loops (sum_{i=0}^n (n - i)): O(n^2)
 *    - Recursion: each stack frame takes O(1) memory, depth d means O(d) call stack space.
 */

import java.util.Arrays;

/**
 * Asymptotic Analysis Demonstration.
 * Demonstrates canonical code patterns for O(1), O(log n), O(n), O(n log n), O(n^2), and recursion.
 */
public class AsymptoticAnalysis {

	/**
	 * 1. Constant Time: O(1) / Theta(1).
	 * Extra Space: Theta(1).
	 *
	 * Why O(1)?
	 * Array indexing uses pointer arithmetic: address = base_address + (0 * element_size).
	 * This calculation takes a fixed number of CPU cycles, completely independent of array size n!
	 *
	 * @param values input array
	 * @return the first element
	 */
	public static int firstElement(int[] values) {
		// Null or empty check to prevent runtime exceptions
		if (values == null || values.length == 0) {
			throw new IllegalArgumentException("array must contain at least one element");
		}
		// Direct memory access at offset 0: exactly 1 CPU operation
		return values[0];
	}

	/**
	 * 2. Logarithmic Time: O(log n) / Theta(log n).
	 * Extra Space: Theta(1).
	 *
	 * Why O(log n)?
	 * In each iteration of the while loop, the remaining search interval [low ... high]
	 * is halved: n -> n/2 -> n/4 -> ... -> 1.
	 * The maximum number of iterations k satisfies 2^k = n, which implies k = log2(n).
	 *
	 * @param sortedValues array sorted in non-decreasing order
	 * @param target       element to find
	 * @return index of target, or -1 if target is not present
	 */
	public static int binarySearch(int[] sortedValues, int target) {
		// Guard against null array
		if (sortedValues == null) {
			return -1;
		}

		// 'low' points to the start of the current candidate window
		int low = 0;
		// 'high' points to the end of the current candidate window
		int high = sortedValues.length - 1;

		// Continue while the candidate window contains at least one element
		while (low <= high) {
			// Calculate midpoint.
			// Why low + (high - low) / 2 instead of (low + high) / 2?
			// Prevents 32-bit signed integer overflow when low + high exceeds Integer.MAX_VALUE!
			int middle = low + (high - low) / 2;

			// Case 1: Target found at midpoint!
			if (sortedValues[middle] == target) {
				return middle; // Return target index
			}

			// Case 2: Target is strictly greater than midpoint element.
			// Since array is sorted, target CANNOT be in [low ... middle].
			// Discard left half and search the right half [middle + 1 ... high].
			if (sortedValues[middle] < target) {
				low = middle + 1;
			} 
			// Case 3: Target is strictly less than midpoint element.
			// Discard right half and search the left half [low ... middle - 1].
			else {
				high = middle - 1;
			}
		}

		// Target does not exist in the array
		return -1;
	}

	/**
	 * 3. Linear Time: O(n) / Theta(n).
	 * Extra Space: Theta(1).
	 *
	 * Why O(n)?
	 * The loop runs exactly n times, inspecting every element in the array once.
	 *
	 * @param values input array
	 * @param target value to count
	 * @return number of times target appears in values
	 */
	public static int countOccurrences(int[] values, int target) {
		// Null safety
		if (values == null) {
			return 0;
		}

		// Counter initialized to 0
		int count = 0;

		// Enhanced for-loop visits each of the n elements sequentially
		for (int value : values) {
			// Compare current value with target
			if (value == target) {
				count++; // Increment occurrence count
			}
		}

		return count;
	}

	/**
	 * 4. Linearithmic Time: O(n log n) / Theta(n log n).
	 * Extra Space: Theta(n) for the copy.
	 *
	 * Why O(n log n)?
	 * Dual-Pivot Quicksort / TimSort performs O(log n) recursive levels,
	 * where each level merges or partitions across O(n) total elements.
	 *
	 * @param values input array
	 * @return a sorted copy of the array
	 */
	public static int[] sortCopy(int[] values) {
		if (values == null) {
			return new int[0];
		}

		// Arrays.copyOf takes Theta(n) time and Theta(n) auxiliary space
		int[] copy = Arrays.copyOf(values, values.length);

		// Dual-pivot quicksort takes average Theta(n log n) time
		Arrays.sort(copy);

		return copy;
	}

	/**
	 * 5. Quadratic Time: O(n^2) / Theta(n^2).
	 * Extra Space: Theta(1).
	 *
	 * Why O(n^2)?
	 * Outer loop runs n times.
	 * Inner loop runs (n - 1) + (n - 2) + ... + 1 = n*(n - 1)/2 times.
	 * Dropping lower-order terms and constants yields Theta(n^2).
	 *
	 * @param values input array
	 * @return count of all unique pairs (first, second) where first < second
	 */
	public static long pairCount(int[] values) {
		if (values == null) {
			return 0L;
		}

		long pairs = 0;

		// Outer loop iterates through each element as the first item of the pair
		for (int first = 0; first < values.length; first++) {
			// Inner loop iterates through all subsequent elements
			for (int second = first + 1; second < values.length; second++) {
				pairs++; // Record pair combination
			}
		}

		return pairs;
	}

	/**
	 * 6. Linear Time with Extra Memory: O(n) time, O(n) auxiliary space.
	 *
	 * Computes cumulative prefix sums in one pass.
	 *
	 * @param values input array
	 * @return prefix sum array of size values.length + 1
	 */
	public static long[] prefixSums(int[] values) {
		if (values == null) {
			return new long[0];
		}

		// Allocate n + 1 elements: O(n) heap memory allocated
		long[] prefix = new long[values.length + 1];

		// Single linear loop: runs n times -> Theta(n) time
		for (int index = 0; index < values.length; index++) {
			prefix[index + 1] = prefix[index] + values[index];
		}

		return prefix;
	}

	/**
	 * 7. Recursive Linear Time: O(n) time, O(n) auxiliary stack space.
	 *
	 * Why O(n) space even with no array allocations?
	 * Every recursive call adds a stack frame to the Call Stack (PC, local variables, return address).
	 * Because the recursion depth reaches n, the call stack consumes Theta(n) memory!
	 *
	 * @param values input array
	 * @param index  current position being evaluated
	 * @return total sum from index to end of array
	 */
	public static int recursiveSum(int[] values, int index) {
		// Null safety
		if (values == null) {
			return 0;
		}

		// Base case: if index has reached the array length, no elements remain
		if (index == values.length) {
			return 0; // Return base sum
		}

		// Recursive step: Current element + sum of remaining elements
		// Suspends current frame and makes a new call with index + 1
		return values[index] + recursiveSum(values, index + 1);
	}

	/**
	 * Demonstration harness showing the growth rate outputs.
	 */
	public static void main(String[] args) {
		int[] values = {1, 2, 2, 4, 7, 9};
		System.out.println("Input array: " + Arrays.toString(values));

		// O(1)
		System.out.println("O(1) First element: " + firstElement(values));

		// O(log n)
		System.out.println("O(log n) Binary search index of 7: " + binarySearch(values, 7));

		// O(n)
		System.out.println("O(n) Count occurrences of 2: " + countOccurrences(values, 2));

		// O(n log n)
		System.out.println("O(n log n) Sorted copy: " + Arrays.toString(sortCopy(values)));

		// O(n^2)
		System.out.println("O(n^2) Pair count: " + pairCount(values));

		// O(n) space prefix sums
		System.out.println("Prefix sums: " + Arrays.toString(prefixSums(values)));

		// O(n) recursive stack depth
		System.out.println("Recursive sum: " + recursiveSum(values, 0));
	}
}
