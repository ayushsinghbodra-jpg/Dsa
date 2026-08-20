import java.util.Arrays;

/**
 * Asymptotic analysis describes how an algorithm's resource usage grows as
 * the input size n grows. It focuses on the growth rate, so constants and
 * lower-order terms are ignored.
 *
 * Big-O, O(f(n)), is an asymptotic upper bound. An algorithm taking
 * 3n + 10 operations is O(n), because it eventually takes no more than a
 * constant multiple of n operations.
 *
 * Big-Theta, Theta(f(n)), is a tight asymptotic bound. The same algorithm is
 * Theta(n) because it is both O(n) and Omega(n).
 *
 * Big-Omega, Omega(f(n)), is an asymptotic lower bound. An algorithm that
 * always scans all n elements is Omega(n), even if it also happens to be
 * O(n^2) (although Theta(n) is the more precise description).
 *
 * Common growth rates, from usually fastest to slowest as n increases:
 *
 *   O(1)       constant       direct array access
 *   O(log n)   logarithmic     binary search
 *   O(n)       linear          one pass through an array
 *   O(n log n) linearithmic    merge sort
 *   O(n^2)     quadratic       comparing every pair
 *   O(2^n)     exponential     enumerating all subsets
 *   O(n!)      factorial        enumerating all permutations
 *
 * Time complexity counts operations. Space complexity counts extra memory
 * used by the algorithm, excluding the input unless stated otherwise.
 * Recursive call stacks count as auxiliary space.
 */
public class AsymptoticAnalysis {

	// Time: Theta(1), extra space: Theta(1).
	public static int firstElement(int[] values) {
		return values[0];
	}

	// Time: Theta(log n), extra space: Theta(1).
	// Each iteration discards half of the remaining search interval.
	public static int binarySearch(int[] sortedValues, int target) {
		int low = 0;
		int high = sortedValues.length - 1;

		while (low <= high) {
			int middle = low + (high - low) / 2;
			if (sortedValues[middle] == target) {
				return middle;
			}
			if (sortedValues[middle] < target) {
				low = middle + 1;
			} else {
				high = middle - 1;
			}
		}
		return -1;
	}

	// Time: Theta(n), extra space: Theta(1).
	public static int countOccurrences(int[] values, int target) {
		int count = 0;
		for (int value : values) {
			if (value == target) {
				count++;
			}
		}
		return count;
	}

	// Time: Theta(n log n), extra space: Theta(n) for the copied array.
	public static int[] sortCopy(int[] values) {
		int[] copy = Arrays.copyOf(values, values.length);
		Arrays.sort(copy);
		return copy;
	}

	// Time: Theta(n^2), extra space: Theta(1).
	public static long pairCount(int[] values) {
		long pairs = 0;
		for (int first = 0; first < values.length; first++) {
			for (int second = first + 1; second < values.length; second++) {
				pairs++;
			}
		}
		return pairs;
	}

	// Time: Theta(n), extra space: Theta(n) for the returned prefix array.
	public static long[] prefixSums(int[] values) {
		long[] prefix = new long[values.length + 1];
		for (int index = 0; index < values.length; index++) {
			prefix[index + 1] = prefix[index] + values[index];
		}
		return prefix;
	}

	// Time: Theta(n), extra space: Theta(n) from the recursive call stack.
	public static int recursiveSum(int[] values, int index) {
		if (index == values.length) {
			return 0;
		}
		return values[index] + recursiveSum(values, index + 1);
	}

	/**
	 * A small demonstration. Printed operation counts are not benchmarks;
	 * they only make the different patterns visible.
	 */
	public static void main(String[] args) {
		int[] values = {1, 2, 2, 4, 7, 9};

		System.out.println("O(1) first element: " + firstElement(values));
		System.out.println("O(log n) search index: " + binarySearch(values, 7));
		System.out.println("O(n) occurrences: " + countOccurrences(values, 2));
		System.out.println("O(n log n) sorted copy: " + Arrays.toString(sortCopy(values)));
		System.out.println("O(n^2) pairs: " + pairCount(values));
		System.out.println("Prefix sums: " + Arrays.toString(prefixSums(values)));
		System.out.println("Recursive sum: " + recursiveSum(values, 0));
	}
}
