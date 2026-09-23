/*
 * Learning perspective for MonotonicStack
 *
 * 1. Core idea:
 *    A Monotonic Stack maintains its elements in either strictly increasing or strictly decreasing
 *    order. To preserve monotonicity, before pushing an element, any existing elements that violate
 *    the order are popped.
 *
 * 2. Why it matters:
 *    - Solving "Next Greater Element", "Previous Smaller Element", or "Stock Span" problems
 *      naively takes O(n^2) time by scanning forward/backward for each item.
 *    - A monotonic stack solves them in linear O(n) time.
 *    - Amortized Complexity Analysis: Even though there is a while loop inside a for loop,
 *      every element is pushed onto the stack EXACTLY ONCE and popped AT MOST ONCE.
 *      Total push operations = n, total pop operations <= n. Thus, total operations <= 2n -> O(n).
 *
 * 3. Line-by-Line Mental Model:
 *    - Next Greater Element: Maintain a decreasing stack of indices.
 *      When current number > number at stack top:
 *        -> Current number is the "next greater" for the stack top!
 *        -> Pop and record answer.
 *    - Largest Rectangle in Histogram: Maintain an increasing stack of heights.
 *      When current height < height at stack top:
 *        -> The rectangle with stack top's height CANNOT extend any further to the right!
 *        -> Pop it, determine its width (between new stack top on left and current index on right),
 *           and compute area.
 */

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * Monotonic Stack Pattern Implementation.
 * Demonstrates Next Greater Element and Largest Rectangle in a Histogram.
 */
public class MonotonicStack {

	/**
	 * For each element in the input array, finds the first element to its right
	 * that has a strictly greater value. If no such element exists, returns -1.
	 *
	 * Time Complexity:  Theta(n) - Each element is pushed and popped at most once.
	 * Space Complexity: Theta(n) - Stack and result array.
	 *
	 * @param values input array of numbers
	 * @return array where answer[i] is the next greater element to the right of values[i]
	 */
	public static int[] nextGreaterElements(int[] values) {
		// Guard against null input
		if (values == null) {
			return new int[0];
		}

		// Allocate the answer array to hold results for all indices
		int[] answer = new int[values.length];

		// Initialize all entries to -1.
		// If an element never encounters a greater element to its right, its answer stays -1.
		Arrays.fill(answer, -1);

		// We store INDICES (not values) in the stack.
		// Why indices?
		// 1. We can look up the value via values[index].
		// 2. We need the index to assign answer[poppedIndex] = values[currentIndex].
		// 3. We can calculate distances/spans between indices if needed.
		Deque<Integer> decreasing = new ArrayDeque<>();

		// Scan every element from left to right
		for (int index = 0; index < values.length; index++) {
			// While the stack is NOT empty AND the current element is strictly greater
			// than the element at the top of the stack:
			// Invariant: This violates the decreasing monotonic property!
			while (!decreasing.isEmpty() && values[decreasing.peek()] < values[index]) {
				// The current element (values[index]) is the FIRST element to the right
				// of decreasing.peek() that is strictly greater than it!
				int smallerIndex = decreasing.pop();

				// Record the next greater element for the popped index
				answer[smallerIndex] = values[index];
			}

			// Now that all smaller elements have been popped and satisfied,
			// push the current index onto the stack.
			// The stack remains monotonically decreasing from bottom to top.
			decreasing.push(index);
		}

		// Any indices remaining in the stack have no greater element to their right;
		// they retain their initial value of -1.
		return answer;
	}

	/**
	 * Computes the largest rectangular area possible in a histogram.
	 *
	 * Key algorithmic intuition:
	 * For each bar 'i' with height H, what is the widest rectangle with height H?
	 * It extends to the left until the first bar strictly shorter than H,
	 * and to the right until the first bar strictly shorter than H.
	 * A monotonic increasing stack tracks these boundaries in O(n) total time.
	 *
	 * Time Complexity:  Theta(n)
	 * Space Complexity: Theta(n)
	 *
	 * @param heights array of non-negative bar heights
	 * @return maximum rectangle area
	 */
	public static long largestRectangleArea(int[] heights) {
		// Null or empty check
		if (heights == null || heights.length == 0) {
			return 0L;
		}

		// Stack maintains indices of bars in strictly increasing order of height
		Deque<Integer> increasing = new ArrayDeque<>();
		long best = 0; // Tracks the maximum rectangular area found so far

		// Notice the loop condition: index <= heights.length!
		// When index == heights.length, we treat it as a dummy bar of height 0.
		// This sentinel forces all remaining bars in the stack to be popped and processed!
		for (int index = 0; index <= heights.length; index++) {
			// If index is within bounds, use heights[index]; otherwise, use dummy height 0
			int currentHeight = (index == heights.length) ? 0 : heights[index];

			// If currentHeight is shorter than the bar at stack top, the rectangle of
			// height = heights[increasing.peek()] CANNOT extend past 'index' to the right!
			while (!increasing.isEmpty() && heights[increasing.peek()] > currentHeight) {
				// 1. Pop the height of the rectangle we are calculating
				int height = heights[increasing.pop()];

				// 2. Determine the left boundary:
				// If stack is now empty, it means 'height' was the shortest bar seen so far,
				// so the rectangle extends all the way to the start (leftBoundary = -1).
				// Otherwise, the bar now at the top of the stack is the first bar shorter on the left.
				int leftBoundary = increasing.isEmpty() ? -1 : increasing.peek();

				// 3. Right boundary is 'index' (the first bar shorter on the right).
				// The width is: rightIndex - leftIndex - 1.
				// Example: leftBoundary = 1, rightBoundary = 4 -> bars at indices 2 and 3 -> width = 4 - 1 - 1 = 2.
				long width = index - leftBoundary - 1L;

				// 4. Compute area and update global maximum
				long area = (long) height * width;
				best = Math.max(best, area);
			}

			// Push current index to maintain the increasing monotonic invariant
			increasing.push(index);
		}

		return best;
	}

	/**
	 * Demonstration harness showing Next Greater Element and Histogram Area.
	 */
	public static void main(String[] args) {
		// Test 1: Next Greater Element
		// Input:  [2, 1, 2, 4, 3]
		// Next greater for 2 at index 0 is 4
		// Next greater for 1 at index 1 is 2
		// Next greater for 2 at index 2 is 4
		// Next greater for 4 at index 3 is none (-1)
		// Next greater for 3 at index 4 is none (-1)
		// Expected: [4, 2, 4, -1, -1]
		int[] values = {2, 1, 2, 4, 3};
		System.out.println("Input array: " + Arrays.toString(values));
		System.out.println("Next greater elements: " + Arrays.toString(nextGreaterElements(values)));

		// Test 2: Largest Rectangle in Histogram
		// Heights: [2, 1, 5, 6, 2, 3]
		// The largest rectangle is formed by bars with heights 5 and 6:
		// Height = min(5, 6) = 5, Width = 2 -> Area = 10.
		int[] histogram = {2, 1, 5, 6, 2, 3};
		System.out.println("\nHistogram heights: " + Arrays.toString(histogram));
		System.out.println("Largest rectangle area: " + largestRectangleArea(histogram));
	}
}
