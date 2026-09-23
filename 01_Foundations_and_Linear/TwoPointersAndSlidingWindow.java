/*
 * Learning perspective for TwoPointersAndSlidingWindow
 *
 * 1. Core idea:
 *    - Two Pointers (Opposite Direction): On sorted data, moving the left pointer rightward
 *      strictly increases values, while moving the right pointer leftward strictly decreases values.
 *      This allows searching an entire O(n^2) search space in linear O(n) time.
 *    - Sliding Window (Same Direction): A dynamic or fixed range [left ... right] moves forward.
 *      The 'right' pointer expands the window to add new possibilities, and the 'left' pointer
 *      contracts the window whenever a constraint is violated.
 *
 * 2. Why it matters:
 *    - Replaces brute-force nested loops (O(n^2) or O(n^3)) with clean, linear O(n) passes.
 *    - Fundamental for interview problems involving substrings, subarrays, and pair matching.
 *
 * 3. Line-by-Line Mental Model:
 *    - Two-Sum Sorted:
 *        left = 0, right = n - 1
 *        sum < target -> need bigger sum -> left++
 *        sum > target -> need smaller sum -> right--
 *        sum == target -> match found!
 *    - Sliding Window (e.g. at most k distinct chars):
 *        Expand: add text[right] to map.
 *        Contract: while (distinct > k), decrement map for text[left], if 0 remove, left++.
 *        Record: window length is (right - left + 1).
 */

import java.util.HashMap;
import java.util.Map;

/**
 * Two Pointers and Sliding Window Patterns.
 */
public class TwoPointersAndSlidingWindow {

	/**
	 * Finds two indices in a 0-indexed sorted array such that their values sum to 'target'.
	 * Assumes sorted array in ascending order.
	 *
	 * Time Complexity:  Theta(n) - In each step, either 'left' advances or 'right' retreats.
	 * Space Complexity: Theta(1) - Constant auxiliary memory.
	 *
	 * @param sortedValues array sorted in ascending order
	 * @param target       target sum
	 * @return array of [leftIndex, rightIndex], or [-1, -1] if no pair exists
	 */
	public static int[] twoSumSorted(int[] sortedValues, int target) {
		// Guard against null or array with fewer than 2 elements
		if (sortedValues == null || sortedValues.length < 2) {
			return new int[] {-1, -1};
		}

		// 'left' starts at the smallest element (index 0)
		int left = 0;
		// 'right' starts at the largest element (last index)
		int right = sortedValues.length - 1;

		// Continue while pointers haven't crossed.
		// Note: We use < (strict inequality) because the problem requires two DISTINCT elements.
		while (left < right) {
			// Compute sum using 'long' to guard against 32-bit signed integer overflow
			long sum = (long) sortedValues[left] + sortedValues[right];

			// Case 1: Exact match found!
			if (sum == target) {
				return new int[] {left, right};
			}

			// Case 2: The current sum is smaller than target.
			// Because the array is sorted, any element paired with sortedValues[left]
			// would produce a sum <= current sum < target.
			// Therefore, sortedValues[left] cannot be part of the solution.
			// We MUST advance 'left' to increase the sum!
			if (sum < target) {
				left++;
			} 
			// Case 3: The current sum is larger than target.
			// By symmetry, sortedValues[right] is too large to pair with any remaining candidate.
			// We MUST decrement 'right' to decrease the sum!
			else {
				right--;
			}
		}

		// If pointers cross without finding a match, no valid pair exists
		return new int[] {-1, -1};
	}

	/**
	 * Finds the length of the longest substring containing at most 'k' distinct characters.
	 * Uses a dynamic-size sliding window.
	 *
	 * Time Complexity:  Theta(n) - Both 'left' and 'right' pointers advance at most n times.
	 * Space Complexity: O(min(n, alphabet_size)) - HashMap tracks character frequencies.
	 *
	 * @param text the input string
	 * @param k    maximum allowed number of distinct characters
	 * @return maximum length of a valid substring
	 */
	public static int longestSubstringAtMostKDistinct(String text, int k) {
		// Edge case: negative k is invalid
		if (k < 0) {
			throw new IllegalArgumentException("k cannot be negative: " + k);
		}
		// Edge case: null, empty string, or k == 0 (no distinct characters allowed)
		if (text == null || text.isEmpty() || k == 0) {
			return 0;
		}

		// Frequency map tracks counts of each character in the current active window [left ... right]
		Map<Character, Integer> frequency = new HashMap<>();

		// 'left' pointer: start boundary of the sliding window
		int left = 0;
		// 'best' stores the maximum window length encountered so far
		int best = 0;

		// 'right' pointer: end boundary of the sliding window, expanding one step each iteration
		for (int right = 0; right < text.length(); right++) {
			// Step 1: Read incoming character at 'right' and increment its frequency count
			char current = text.charAt(right);
			frequency.put(current, frequency.getOrDefault(current, 0) + 1);

			// Step 2: If the number of distinct characters exceeds k, the window is INVALID.
			// Shrink the window from the left until the constraint is satisfied again.
			while (frequency.size() > k) {
				char removed = text.charAt(left);
				left++; // Advance left pointer to shrink window

				// Decrement count for the character sliding out of the window
				int count = frequency.get(removed) - 1;
				if (count == 0) {
					// If its count hits 0, it is no longer present in the window: remove key!
					// This reduces frequency.size() by 1.
					frequency.remove(removed);
				} else {
					frequency.put(removed, count);
				}
			}

			// Step 3: Now the window [left ... right] is guaranteed to have <= k distinct characters.
			// Window length is: right - left + 1. Update our best answer!
			best = Math.max(best, right - left + 1);
		}

		return best;
	}

	/**
	 * Computes the maximum sum of any contiguous subarray of fixed length 'k'.
	 * Uses a fixed-size sliding window.
	 *
	 * Time Complexity:  Theta(n) - Single pass through the array.
	 * Space Complexity: Theta(1) - Constant auxiliary space.
	 *
	 * @param values input array of numbers
	 * @param k      the fixed window size
	 * @return maximum sum of any k contiguous elements
	 */
	public static long maximumFixedWindowSum(int[] values, int k) {
		// Validate that window size k is valid
		if (values == null || k <= 0 || k > values.length) {
			throw new IllegalArgumentException("invalid window size: " + k);
		}

		// Step 1: Compute the sum of the very first window [0 ... k - 1]
		long windowSum = 0;
		for (int index = 0; index < k; index++) {
			windowSum += values[index];
		}

		// Initialize best sum with the first window's sum
		long best = windowSum;

		// Step 2: Slide the window one element at a time from index k to values.length - 1
		for (int right = k; right < values.length; right++) {
			// Incoming element on right: values[right]
			// Outgoing element on left:  values[right - k]
			// Updating windowSum takes O(1) time without re-summing all k elements!
			windowSum += values[right] - values[right - k];

			// Update the running maximum
			best = Math.max(best, windowSum);
		}

		return best;
	}

	/**
	 * Demonstration harness showing Two-Sum Sorted and Sliding Windows.
	 */
	public static void main(String[] args) {
		// Test 1: Two Sum Sorted
		// Looking for target 15 in sorted array: [1, 2, 4, 7, 11, 15]
		// Pair is 4 (index 2) + 11 (index 4) = 15
		int[] sortedValues = {1, 2, 4, 7, 11, 15};
		int[] pair = twoSumSorted(sortedValues, 15);
		System.out.println("Sorted array: " + java.util.Arrays.toString(sortedValues));
		System.out.println("Pair indices for target 15: [" + pair[0] + ", " + pair[1] + "] "
				+ "(values: " + sortedValues[pair[0]] + " + " + sortedValues[pair[1]] + ")");

		// Test 2: Longest Substring with at most k distinct characters
		// In "eceba" with k = 2: "ece" has 2 distinct chars ('e', 'c') and length 3.
		String s = "eceba";
		System.out.println("\nLongest substring of \"" + s + "\" with at most 2 distinct chars: "
				+ longestSubstringAtMostKDistinct(s, 2));

		// Test 3: Maximum Fixed Window Sum
		// Array: [2, 1, 5, 1, 3, 2], k = 3
		// Windows of size 3:
		// [2, 1, 5] = 8
		// [1, 5, 1] = 7
		// [5, 1, 3] = 9 (Max!)
		// [1, 3, 2] = 6
		int[] nums = {2, 1, 5, 1, 3, 2};
		System.out.println("\nMaximum sum of window size 3 in " + java.util.Arrays.toString(nums) + ": "
				+ maximumFixedWindowSum(nums, 3));
	}
}
