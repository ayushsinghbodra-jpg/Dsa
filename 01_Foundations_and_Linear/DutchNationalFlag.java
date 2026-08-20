import java.util.Arrays;

/**
 * The Dutch National Flag algorithm partitions an array into three regions:
 * values before low, values from low through middle - 1, unknown values,
 * and values after high. For 0, 1, and 2, the regions are 0s, 1s, and 2s.
 *
 * Each unknown element is processed once: time is Theta(n), the sort is
 * in-place, and auxiliary space is Theta(1). The algorithm is not stable.
 */
public class DutchNationalFlag {

	public static void sort012(int[] values) {
		int low = 0;
		int middle = 0;
		int high = values.length - 1;

		while (middle <= high) {
			if (values[middle] == 0) {
				swap(values, low++, middle++);
			} else if (values[middle] == 1) {
				middle++;
			} else if (values[middle] == 2) {
				swap(values, middle, high--);
			} else {
				throw new IllegalArgumentException("array must contain only 0, 1, and 2");
			}
		}
	}

	// General three-way partition around a pivot.
	// Afterward: values < pivot, values == pivot, values > pivot.
	public static void threeWayPartition(int[] values, int pivot) {
		int low = 0;
		int current = 0;
		int high = values.length - 1;
		while (current <= high) {
			if (values[current] < pivot) {
				swap(values, low++, current++);
			} else if (values[current] == pivot) {
				current++;
			} else {
				swap(values, current, high--);
			}
		}
	}

	private static void swap(int[] values, int first, int second) {
		int temporary = values[first];
		values[first] = values[second];
		values[second] = temporary;
	}

	public static void main(String[] args) {
		int[] values = {2, 0, 2, 1, 1, 0};
		sort012(values);
		System.out.println("Sorted 0/1/2 array: " + Arrays.toString(values));

		int[] categories = {7, 3, 5, 5, 9, 2, 5};
		threeWayPartition(categories, 5);
		System.out.println("Three-way partition around 5: " + Arrays.toString(categories));
	}
}
