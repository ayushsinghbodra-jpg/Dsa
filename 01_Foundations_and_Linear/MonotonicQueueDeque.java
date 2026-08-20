import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * A deque supports insertion and removal at both ends in Theta(1).
 *
 * A monotonic deque stores indices whose values are decreasing. Before adding
 * a new index, smaller values at the back can be removed because the new value
 * will outlive them. Before reading the front, expired indices are removed.
 * Every index enters and leaves once, giving Theta(n) time and Theta(k) space.
 */
public class MonotonicQueueDeque {

	// Sliding-window maximum for every contiguous window of size k.
	// Time: Theta(n), extra space: Theta(k).
	public static int[] slidingWindowMaximum(int[] values, int k) {
		validateWindow(values, k);
		int[] answer = new int[values.length - k + 1];
		Deque<Integer> decreasing = new ArrayDeque<>();

		for (int index = 0; index < values.length; index++) {
			while (!decreasing.isEmpty() && decreasing.peekFirst() <= index - k) {
				decreasing.removeFirst();
			}
			while (!decreasing.isEmpty()
					&& values[decreasing.peekLast()] <= values[index]) {
				decreasing.removeLast();
			}
			decreasing.addLast(index);
			if (index >= k - 1) {
				answer[index - k + 1] = values[decreasing.peekFirst()];
			}
		}
		return answer;
	}

	// Sliding-window minimum uses the opposite monotonic order.
	// Time: Theta(n), extra space: Theta(k).
	public static int[] slidingWindowMinimum(int[] values, int k) {
		validateWindow(values, k);
		int[] answer = new int[values.length - k + 1];
		Deque<Integer> increasing = new ArrayDeque<>();

		for (int index = 0; index < values.length; index++) {
			while (!increasing.isEmpty() && increasing.peekFirst() <= index - k) {
				increasing.removeFirst();
			}
			while (!increasing.isEmpty()
					&& values[increasing.peekLast()] >= values[index]) {
				increasing.removeLast();
			}
			increasing.addLast(index);
			if (index >= k - 1) {
				answer[index - k + 1] = values[increasing.peekFirst()];
			}
		}
		return answer;
	}

	private static void validateWindow(int[] values, int k) {
		if (k <= 0 || k > values.length) {
			throw new IllegalArgumentException("window size must be in [1, n]");
		}
	}

	public static void main(String[] args) {
		int[] values = {1, 3, -1, -3, 5, 3, 6, 7};
		System.out.println("Window maximums: " + Arrays.toString(slidingWindowMaximum(values, 3)));
		System.out.println("Window minimums: " + Arrays.toString(slidingWindowMinimum(values, 3)));
	}
}
