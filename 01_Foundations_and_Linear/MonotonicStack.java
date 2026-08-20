import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * A monotonic stack keeps its values increasing or decreasing after every
 * operation. Each element is pushed and popped at most once, so scans using
 * it are usually Theta(n), not Theta(n^2).
 *
 * Use it for next greater/smaller element, stock span, daily temperatures,
 * and largest-rectangle-in-a-histogram problems.
 */
public class MonotonicStack {

	// For each position, return the first value to its right that is greater.
	// Time: Theta(n), extra space: Theta(n).
	public static int[] nextGreaterElements(int[] values) {
		int[] answer = new int[values.length];
		Arrays.fill(answer, -1);
		Deque<Integer> decreasing = new ArrayDeque<>();

		for (int index = 0; index < values.length; index++) {
			while (!decreasing.isEmpty()
					&& values[decreasing.peek()] < values[index]) {
				answer[decreasing.pop()] = values[index];
			}
			decreasing.push(index);
		}
		return answer;
	}

	// Return the largest rectangle area in a histogram.
	// Time: Theta(n), extra space: Theta(n).
	public static long largestRectangleArea(int[] heights) {
		Deque<Integer> increasing = new ArrayDeque<>();
		long best = 0;

		for (int index = 0; index <= heights.length; index++) {
			int currentHeight = index == heights.length ? 0 : heights[index];
			while (!increasing.isEmpty() && heights[increasing.peek()] > currentHeight) {
				int height = heights[increasing.pop()];
				int leftBoundary = increasing.isEmpty() ? -1 : increasing.peek();
				long width = index - leftBoundary - 1L;
				best = Math.max(best, height * width);
			}
			increasing.push(index);
		}
		return best;
	}

	public static void main(String[] args) {
		int[] values = {2, 1, 2, 4, 3};
		int[] histogram = {2, 1, 5, 6, 2, 3};
		System.out.println("Next greater: " + Arrays.toString(nextGreaterElements(values)));
		System.out.println("Largest rectangle: " + largestRectangleArea(histogram));
	}
}
