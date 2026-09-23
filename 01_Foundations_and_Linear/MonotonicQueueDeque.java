/*
 * Learning perspective for MonotonicQueueDeque
 *
 * 1. Core idea:
 *    A Monotonic Deque (Double-Ended Queue) maintains indices of elements in a sliding window
 *    such that the elements referenced are strictly monotonic (strictly decreasing for maximums,
 *    strictly increasing for minimums).
 *
 * 2. Why it matters:
 *    - Finding the maximum/minimum in each sliding window of size K naively takes O(N * K) time.
 *    - Using a Max-Heap takes O(N * log K) time with delayed deletion.
 *    - A Monotonic Deque solves it in optimal Theta(N) time and Theta(K) auxiliary space.
 *
 * 3. Line-by-Line Mental Model:
 *    For Sliding Window Maximum:
 *    - Expire old elements: If the index at the FRONT is outside the window (<= index - k), removeFirst().
 *    - Maintain monotonic property: If the current incoming element is GREATER than elements at the BACK,
 *      those smaller elements can NEVER be the window maximum again (the incoming element is both larger
 *      and younger!). Remove them with removeLast().
 *    - Insert new element: addLast(index).
 *    - Query maximum: The front of the deque (peekFirst()) ALWAYS holds the current window maximum in O(1)!
 */

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * Monotonic Deque Implementation for Sliding Window Maximum and Minimum.
 */
public class MonotonicQueueDeque {

	/**
	 * Computes the maximum element in every contiguous sliding window of size k.
	 *
	 * Time Complexity:  Theta(n) - Each index enters and leaves the deque at most once.
	 * Space Complexity: Theta(k) - At most k indices stored in the deque at any moment.
	 *
	 * @param values input array of integers
	 * @param k      window size (1 <= k <= values.length)
	 * @return array of maximums for each window
	 */
	public static int[] slidingWindowMaximum(int[] values, int k) {
		// Validate parameters to prevent illegal arguments or division-by-zero styles
		validateWindow(values, k);

		// Number of valid windows in an array of size n with window size k:
		// First window ends at index (k - 1), last window ends at index (values.length - 1).
		// Total count = (values.length - 1) - (k - 1) + 1 = values.length - k + 1.
		int[] answer = new int[values.length - k + 1];

		// We store INDICES in the deque, maintaining values in strictly decreasing order:
		// deque.peekFirst() will always point to the maximum value in the active window.
		Deque<Integer> decreasing = new ArrayDeque<>();

		// Slide the window across the entire array from index 0 to values.length - 1
		for (int index = 0; index < values.length; index++) {

			// Step 1: Evict indices from the front that have fallen out of the current sliding window.
			// Current window spans [index - k + 1 ... index].
			// Any index <= index - k is too old and expired!
			while (!decreasing.isEmpty() && decreasing.peekFirst() <= index - k) {
				decreasing.removeFirst(); // Pop expired index from front in O(1)
			}

			// Step 2: Remove elements from the back that are smaller than or equal to values[index].
			// "Why keep an older, smaller element when a newer, larger element has arrived?"
			// The incoming values[index] will outlive them and is greater than them, so those
			// smaller elements have zero chance of ever being the maximum.
			while (!decreasing.isEmpty() && values[decreasing.peekLast()] <= values[index]) {
				decreasing.removeLast(); // Pop obsolete candidate from back in O(1)
			}

			// Step 3: Insert the current element's index at the back.
			// Monotonic decreasing invariant is preserved!
			decreasing.addLast(index);

			// Step 4: Once we have processed at least 'k' elements (i.e., index >= k - 1),
			// the first valid window [0 ... k - 1] is complete.
			// From this point onward, every step produces a window result.
			if (index >= k - 1) {
				// The maximum of the current window is guaranteed to be at the front of the deque!
				// Map window position: window index = index - k + 1.
				answer[index - k + 1] = values[decreasing.peekFirst()];
			}
		}

		return answer;
	}

	/**
	 * Computes the minimum element in every contiguous sliding window of size k.
	 * Dual of slidingWindowMaximum: maintains indices in strictly INCREASING order.
	 *
	 * Time Complexity:  Theta(n)
	 * Space Complexity: Theta(k)
	 *
	 * @param values input array of integers
	 * @param k      window size
	 * @return array of minimums for each window
	 */
	public static int[] slidingWindowMinimum(int[] values, int k) {
		// Validate parameters
		validateWindow(values, k);

		int[] answer = new int[values.length - k + 1];

		// Increasing deque: deque.peekFirst() always points to the minimum in the current window.
		Deque<Integer> increasing = new ArrayDeque<>();

		for (int index = 0; index < values.length; index++) {

			// Step 1: Evict expired indices from the front
			while (!increasing.isEmpty() && increasing.peekFirst() <= index - k) {
				increasing.removeFirst();
			}

			// Step 2: Remove elements from the back that are GREATER than or equal to values[index].
			// The incoming values[index] is both smaller and younger, making them completely obsolete!
			while (!increasing.isEmpty() && values[increasing.peekLast()] >= values[index]) {
				increasing.removeLast();
			}

			// Step 3: Add current index to the back
			increasing.addLast(index);

			// Step 4: Once the window is fully formed, record the minimum from the front
			if (index >= k - 1) {
				answer[index - k + 1] = values[increasing.peekFirst()];
			}
		}

		return answer;
	}

	/**
	 * Helper validation to ensure array is non-empty and window size k is within [1, n].
	 */
	private static void validateWindow(int[] values, int k) {
		if (values == null || values.length == 0) {
			throw new IllegalArgumentException("values array cannot be null or empty");
		}
		if (k <= 0 || k > values.length) {
			throw new IllegalArgumentException("window size k must be in range [1, " + values.length + "], got: " + k);
		}
	}

	/**
	 * Demonstration harness showing Sliding Window Max and Min.
	 */
	public static void main(String[] args) {
		int[] values = {1, 3, -1, -3, 5, 3, 6, 7};
		int k = 3;
		System.out.println("Input array: " + Arrays.toString(values));
		System.out.println("Window size k: " + k);

		// Sliding window maximums:
		// [1, 3, -1] -> max is 3
		// [3, -1, -3] -> max is 3
		// [-1, -3, 5] -> max is 5
		// [-3, 5, 3] -> max is 5
		// [5, 3, 6] -> max is 6
		// [3, 6, 7] -> max is 7
		// Expected: [3, 3, 5, 5, 6, 7]
		System.out.println("Window maximums: " + Arrays.toString(slidingWindowMaximum(values, k)));

		// Sliding window minimums:
		// [1, 3, -1] -> min is -1
		// [3, -1, -3] -> min is -3
		// [-1, -3, 5] -> min is -3
		// [-3, 5, 3] -> min is -3
		// [5, 3, 6] -> min is 3
		// [3, 6, 7] -> min is 3
		// Expected: [-1, -3, -3, -3, 3, 3]
		System.out.println("Window minimums: " + Arrays.toString(slidingWindowMinimum(values, k)));
	}
}
