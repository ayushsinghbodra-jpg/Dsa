/*
 * Learning perspective for PrefixSumAndDifferenceArray
 *
 * 1. Core idea:
 *    - Prefix Sums: Convert expensive range sum queries from O(n) to O(1) by precomputing
 *      cumulative totals in O(n) time.
 *    - Difference Array: Convert expensive range update queries (e.g., add +k to range [L, R])
 *      from O(n) to O(1) by marking only the start boundary (+k at L) and end cancellation
 *      (-k at R + 1), then taking a single prefix sum sweep at the end to recover all values.
 *
 * 2. Why it matters:
 *    - Prefix sums are the foundation for 2D submatrix sums, subarray sum equals K (with HashMaps),
 *      and range average queries.
 *    - Difference arrays allow applying Q range updates to an array of size N in O(N + Q) time
 *      instead of naive O(N * Q).
 *
 * 3. Line-by-Line Mental Model:
 *    - For Prefix Sums:
 *        prefix[0] = 0 (sum of empty prefix)
 *        prefix[i + 1] = prefix[i] + values[i]
 *        sum(L, R) = prefix[R + 1] - prefix[L]
 *    - For Difference Array:
 *        diff[L] += val       (turns on the increase starting from index L)
 *        diff[R + 1] -= val   (turns off the increase immediately after index R)
 *        prefix sum of diff[] gives the actual values!
 */

import java.util.Arrays;

/**
 * Prefix Sum and Difference Array Patterns.
 * Provides O(1) static range sum queries and O(1) range updates.
 */
public class PrefixSumAndDifferenceArray {

	/**
	 * Builds a prefix sum array from the input values.
	 * Using size (N + 1) creates a convenient 1-based indexing structure where
	 * prefix[0] is 0, representing the sum of 0 elements.
	 *
	 * Time Complexity:  Theta(n) - Single pass over input array.
	 * Space Complexity: Theta(n) - Extra array of size n + 1.
	 *
	 * @param values input array of numbers
	 * @return prefix array of size values.length + 1
	 */
	public static long[] buildPrefixSums(int[] values) {
		// Null safety check: return empty prefix array if input is null
		if (values == null) {
			return new long[0];
		}

		// Allocate size + 1 to hold the base case: prefix[0] = 0 (sum of zero elements).
		// We use 'long' to prevent 32-bit integer overflow when summing many large integers.
		long[] prefix = new long[values.length + 1];

		// Java automatically initializes primitive numeric arrays to 0, so prefix[0] is 0L.
		// Iterate through every element of the input array.
		for (int index = 0; index < values.length; index++) {
			// The sum of the first (index + 1) elements is:
			// (sum of first 'index' elements) + (the current element at 'index').
			prefix[index + 1] = prefix[index] + values[index];
		}

		// Return the precomputed cumulative sum array
		return prefix;
	}

	/**
	 * Computes the sum of elements from index 'left' to index 'right' inclusive in O(1) time.
	 *
	 * Formula derivation:
	 *   prefix[right + 1] = values[0] + values[1] + ... + values[left - 1] + values[left] + ... + values[right]
	 *   prefix[left]      = values[0] + values[1] + ... + values[left - 1]
	 *   Difference        = values[left] + ... + values[right]
	 *
	 * @param prefix the precomputed prefix sum array of size N + 1
	 * @param left   start index (inclusive, 0-based)
	 * @param right  end index (inclusive, 0-based)
	 * @return sum of elements in range [left, right]
	 */
	public static long rangeSum(long[] prefix, int left, int right) {
		// Validate that the prefix array exists and has at least one element (base prefix[0])
		if (prefix == null || prefix.length == 0) {
			throw new IllegalArgumentException("prefix array must not be null or empty");
		}
		// Validate index bounds:
		// 1. left cannot be negative.
		// 2. right cannot be smaller than left.
		// 3. right + 1 must be within bounds of the prefix array (so right < prefix.length - 1).
		if (left < 0 || right < left || right + 1 >= prefix.length) {
			throw new IndexOutOfBoundsException("invalid range: [" + left + ", " + right + "]");
		}

		// O(1) lookup: Subtract the prefix sum before 'left' from the prefix sum up to 'right'
		return prefix[right + 1] - prefix[left];
	}

	/**
	 * Applies multiple range addition updates to an array of given length using a Difference Array.
	 * Each update is of the format: [leftIndex, rightIndex, amountToAdd].
	 *
	 * Time Complexity:  O(updates.length + length) - Much faster than naive O(updates.length * length).
	 * Space Complexity: O(length) - Difference array and result array.
	 *
	 * @param length  size of the target array
	 * @param updates 2D array where each row is [left, right, amount]
	 * @return array with all range additions applied
	 */
	public static long[] applyRangeAdditions(int length, int[][] updates) {
		// Length must be non-negative
		if (length < 0) {
			throw new IllegalArgumentException("length cannot be negative");
		}
		// Empty array case
		if (length == 0) {
			return new long[0];
		}

		// Allocate difference array of size (length + 1).
		// The extra slot at index 'length' allows us to safely subtract from (right + 1)
		// when an update touches the last valid index (right == length - 1).
		long[] difference = new long[length + 1];

		// Process each update instruction in O(1) time
		if (updates != null) {
			for (int[] update : updates) {
				// Each update must contain exactly 3 fields: [left, right, value]
				if (update.length != 3) {
					throw new IllegalArgumentException("update must be [left, right, amount]");
				}

				int left = update[0];    // Start of update range (inclusive)
				int right = update[1];   // End of update range (inclusive)
				int amount = update[2];  // Value to add to all elements in range [left, right]

				// Boundary checking for the update indices
				if (left < 0 || right < left || right >= length) {
					throw new IndexOutOfBoundsException("invalid update range: [" + left + ", " + right + "]");
				}

				// Key insight 1: Add 'amount' at index 'left'.
				// During prefix-sum reconstruction, this +amount ripples across ALL indices >= left.
				difference[left] += amount;

				// Key insight 2: Subtract 'amount' at index 'right + 1'.
				// This cancels out the +amount so that indices > right are not affected!
				difference[right + 1] -= amount;
			}
		}

		// Reconstruct the actual values by taking the cumulative prefix sum of the difference array.
		long[] result = new long[length];
		long current = 0; // Running total of active additions

		// Iterate through the array to materialize the final values
		for (int index = 0; index < length; index++) {
			// Add any delta that starts or ends at 'index'
			current += difference[index];
			// Store the materialized value for this index
			result[index] = current;
		}

		// Return the finalized array
		return result;
	}

	/**
	 * Demonstration harness showing prefix sum queries and difference array updates.
	 */
	public static void main(String[] args) {
		// Input array: [3, 1, 4, 1, 5]
		int[] values = {3, 1, 4, 1, 5};
		System.out.println("Original values: " + Arrays.toString(values));

		// 1. Build prefix sum array
		// Expected: [0, 3, 4, 8, 9, 14]
		long[] prefix = buildPrefixSums(values);
		System.out.println("Built prefix array: " + Arrays.toString(prefix));

		// Query sum in range [1, 3] -> elements are values[1]=1, values[2]=4, values[3]=1 -> Sum = 6
		// Calculated as: prefix[3 + 1] - prefix[1] = prefix[4] - prefix[1] = 9 - 3 = 6
		System.out.println("Sum from index 1 to 3: " + rangeSum(prefix, 1, 3));

		// Query entire array sum [0, 4] -> prefix[5] - prefix[0] = 14 - 0 = 14
		System.out.println("Sum from index 0 to 4: " + rangeSum(prefix, 0, 4));

		// 2. Difference Array demonstration
		// Start with an array of 5 zeros: [0, 0, 0, 0, 0]
		// Updates:
		//   - [1, 3, 5]  -> add 5 to range [1..3]  -> [0, 5, 5, 5, 0]
		//   - [0, 1, 2]  -> add 2 to range [0..1]  -> [2, 7, 5, 5, 0]
		//   - [3, 4, -1] -> add -1 to range [3..4] -> [2, 7, 5, 4, -1]
		int[][] updates = {{1, 3, 5}, {0, 1, 2}, {3, 4, -1}};
		long[] finalResult = applyRangeAdditions(values.length, updates);
		System.out.println("\nAfter applying range additions: " + Arrays.toString(finalResult));
	}
}
