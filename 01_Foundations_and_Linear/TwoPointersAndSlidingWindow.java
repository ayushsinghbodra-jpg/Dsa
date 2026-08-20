import java.util.HashMap;
import java.util.Map;

/**
 * Two pointers maintain a relationship between two positions in a sequence.
 * On sorted data, moving the left pointer right increases a sum and moving
 * the right pointer left decreases it. This finds a pair in Theta(n) time.
 *
 * A sliding window is the same idea applied to a contiguous interval. Expand
 * the right side, then move the left side while a constraint is violated.
 * Each pointer moves forward at most n times, so the total time is Theta(n).
 */
public class TwoPointersAndSlidingWindow {

	// Return indices of a pair in a sorted array, or {-1, -1} if absent.
	// Time: Theta(n), extra space: Theta(1).
	public static int[] twoSumSorted(int[] sortedValues, int target) {
		int left = 0;
		int right = sortedValues.length - 1;
		while (left < right) {
			long sum = (long) sortedValues[left] + sortedValues[right];
			if (sum == target) {
				return new int[] {left, right};
			}
			if (sum < target) {
				left++;
			} else {
				right--;
			}
		}
		return new int[] {-1, -1};
	}
    

	// Longest substring containing at most k distinct characters.
	// Time: Theta(n), extra space: O(k) distinct character entries.
	public static int longestSubstringAtMostKDistinct(String text, int k) {
		if (k < 0) {
			throw new IllegalArgumentException("k cannot be negative");
		}
		Map<Character, Integer> frequency = new HashMap<>();
		int left = 0;
		int best = 0;

		for (int right = 0; right < text.length(); right++) {
			char current = text.charAt(right);
			frequency.put(current, frequency.getOrDefault(current, 0) + 1);
			while (frequency.size() > k) {
				char removed = text.charAt(left++);
				int count = frequency.get(removed) - 1;
				if (count == 0) {
					frequency.remove(removed);
				} else {
					frequency.put(removed, count);
				}
			}
			best = Math.max(best, right - left + 1);
		}
		return best;
	}

	// Maximum sum of any window of exactly k elements.
	// Time: Theta(n), extra space: Theta(1).
	public static long maximumFixedWindowSum(int[] values, int k) {
		if (k <= 0 || k > values.length) {
			throw new IllegalArgumentException("window size must be in [1, n]");
		}
		long windowSum = 0;
		for (int index = 0; index < k; index++) {
			windowSum += values[index];
		}
		long best = windowSum;
		for (int right = k; right < values.length; right++) {
			windowSum += values[right] - values[right - k];
			best = Math.max(best, windowSum);
		}
		return best;
	}

	public static void main(String[] args) {
		int[] sortedValues = {1, 2, 4, 7, 11, 15};
		int[] pair = twoSumSorted(sortedValues, 15);
		System.out.println("Pair for target 15: [" + pair[0] + ", " + pair[1] + "]");
		System.out.println("Longest substring with 2 distinct characters: "
				+ longestSubstringAtMostKDistinct("eceba", 2));
		System.out.println("Maximum sum of a window of 3: "
				+ maximumFixedWindowSum(new int[] {2, 1, 5, 1, 3, 2}, 3));
	}
}
