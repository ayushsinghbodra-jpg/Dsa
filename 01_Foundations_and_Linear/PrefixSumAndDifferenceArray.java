import java.util.Arrays;

/**
 * Prefix sums trade preprocessing time and space for fast static range sums.
 * With prefix[i] equal to the sum of values before i, sum(left, right) is
 * prefix[right + 1] - prefix[left]. Build time is Theta(n), each query is
 * Theta(1), and the prefix array uses Theta(n) extra space.
 *
 * A difference array stores boundary changes. A range addition [left, right]
 * only changes difference[left] and difference[right + 1], so each update is
 * Theta(1). One final prefix pass materializes all values in Theta(n) time.
 */
public class PrefixSumAndDifferenceArray {

	public static long[] buildPrefixSums(int[] values) {
		long[] prefix = new long[values.length + 1];
		for (int index = 0; index < values.length; index++) {
			prefix[index + 1] = prefix[index] + values[index];
		}
		return prefix;
	}

	// Both bounds are inclusive.
	public static long rangeSum(long[] prefix, int left, int right) {
		if (left < 0 || right < left || right + 1 >= prefix.length) {
			throw new IndexOutOfBoundsException("invalid range");
		}
		return prefix[right + 1] - prefix[left];
	}

	public static long[] applyRangeAdditions(int length, int[][] updates) {
		if (length < 0) {
			throw new IllegalArgumentException("length cannot be negative");
		}
		long[] difference = new long[length + 1];
		for (int[] update : updates) {
			if (update.length != 3) {
				throw new IllegalArgumentException("update must be [left, right, amount]");
			}
			int left = update[0];
			int right = update[1];
			if (left < 0 || right < left || right >= length) {
				throw new IndexOutOfBoundsException("invalid update range");
			}
			difference[left] += update[2];
			difference[right + 1] -= update[2];
		}

		long[] result = new long[length];
		long current = 0;
		for (int index = 0; index < length; index++) {
			current += difference[index];
			result[index] = current;
		}
		return result;
	}

	public static void main(String[] args) {
		int[] values = {3, 1, 4, 1, 5};
		long[] prefix = buildPrefixSums(values);
		System.out.println("Sum from index 1 to 3: " + rangeSum(prefix, 1, 3));

		int[][] updates = {{1, 3, 5}, {0, 1, 2}, {3, 4, -1}};
		System.out.println("After range additions: "
				+ Arrays.toString(applyRangeAdditions(values.length, updates)));
	}
}
