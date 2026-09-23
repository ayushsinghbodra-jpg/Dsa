/*
 * Learning perspective for DutchNationalFlag
 *
 * 1. Core idea:
 *    The Dutch National Flag (3-way partitioning) problem, invented by Edsger Dijkstra,
 *    partitions an array into three contiguous bands using 3 pointers in a single pass.
 *    Invariants partition the array into 4 dynamic zones:
 *      - Zone 1: [0 ... low - 1] contains exclusively 0s (Red)
 *      - Zone 2: [low ... middle - 1] contains exclusively 1s (White)
 *      - Zone 3: [middle ... high] is the UNPROCESSED / UNKNOWN zone
 *      - Zone 4: [high + 1 ... n - 1] contains exclusively 2s (Blue)
 *
 * 2. Why it matters:
 *    - Standard 2-way QuickSort degrades to O(n^2) when duplicate elements abound.
 *    - 3-way partitioning (Bentley-McIlroy / Dutch National Flag) groups equal elements together,
 *      allowing QuickSort to achieve O(n) linear performance on inputs with many duplicate keys.
 *    - Runs strictly in O(n) time and O(1) auxiliary space (in-place).
 *
 * 3. Line-by-Line Mental Model:
 *    - Start: 'low' and 'middle' at 0, 'high' at array length - 1. All elements are unknown.
 *    - Inspect element at 'middle':
 *        - If 0: Belongs in zone 1 -> Swap values[low] and values[middle]. Both 'low' and 'middle' advance.
 *        - If 1: Belongs in zone 2 -> Already in correct spot! Just increment 'middle'.
 *        - If 2: Belongs in zone 4 -> Swap values[middle] and values[high]. Decrement 'high'.
 *                CRITICAL: Do NOT advance 'middle' here, because the element swapped in from 'high'
 *                has not yet been examined!
 */

import java.util.Arrays;

/**
 * Dutch National Flag Algorithm.
 * Partitions an array of 0s, 1s, and 2s (or around an arbitrary pivot) in O(n) time and O(1) space.
 */
public class DutchNationalFlag {

	/**
	 * Sorts an array containing only 0, 1, and 2 in linear time and in-place.
	 * 
	 * @param values the input array to sort in-place
	 */
	public static void sort012(int[] values) {
		// Boundary check: an array with 0 or 1 elements is already sorted
		if (values == null || values.length <= 1) {
			return; // Nothing to sort
		}

		// 'low' tracks the boundary where the next 0 should be placed.
		// Invariant: all elements at index < low are 0.
		int low = 0;

		// 'middle' is the active scanner pointer inspecting the current unknown element.
		// Invariant: all elements from index low to middle - 1 are 1.
		int middle = 0;

		// 'high' tracks the boundary where the next 2 should be placed.
		// Invariant: all elements at index > high are 2.
		int high = values.length - 1;

		// While there are still unexamined elements in the unknown zone [middle ... high]:
		// We use <= (not <) because the element at 'high' has not yet been processed.
		while (middle <= high) {
			// Case 1: The current element is 0.
			if (values[middle] == 0) {
				// We swap values[low] and values[middle] to move the 0 into the '0s' region.
				// Since 'low' was pointing to either a 0 (if low == middle) or a 1 (if low < middle),
				// the value swapped into 'middle' is guaranteed to be a 1 (already verified).
				// Therefore, we can safely advance BOTH low and middle.
				swap(values, low, middle);
				low++;      // Expand the 0s region to the right
				middle++;   // Move scanner forward because new values[middle] is known to be 1
			} 
			// Case 2: The current element is 1.
			else if (values[middle] == 1) {
				// The element is already in the middle/1s region [low ... middle - 1].
				// No swapping needed; simply advance the scanner.
				middle++;
			} 
			// Case 3: The current element is 2.
			else if (values[middle] == 2) {
				// We swap values[middle] with values[high] to move the 2 into the '2s' region.
				swap(values, middle, high);
				// Shrink the boundary of the unknown region from the right.
				high--;
				// NOTE: We do NOT increment 'middle'!
				// The value just swapped from index 'high' into 'middle' was previously UNKNOWN.
				// It could be 0, 1, or 2, so the next iteration must inspect values[middle] again.
			} 
			// Invalid input validation
			else {
				throw new IllegalArgumentException("array must contain only 0, 1, and 2, but found: " + values[middle]);
			}
		}
	}

	/**
	 * General three-way partition of an arbitrary integer array around a chosen pivot.
	 * After execution:
	 *   - Elements < pivot appear first
	 *   - Elements == pivot appear in the middle
	 *   - Elements > pivot appear at the end
	 *
	 * @param values the array to partition
	 * @param pivot  the reference value
	 */
	public static void threeWayPartition(int[] values, int pivot) {
		// Guard against null or empty input
		if (values == null || values.length <= 1) {
			return;
		}

		// 'low' marks the boundary for elements strictly less than the pivot.
		int low = 0;
		// 'current' scans elements from left to right.
		int current = 0;
		// 'high' marks the boundary for elements strictly greater than the pivot.
		int high = values.length - 1;

		// Continue while the unknown range [current ... high] has elements
		while (current <= high) {
			// Sub-pivot: element belongs in the left partition
			if (values[current] < pivot) {
				// Swap to put the smaller element before 'low'
				swap(values, low, current);
				low++;      // Next '< pivot' element goes at new low
				current++;  // We know values[current] is now == pivot, so move forward
			} 
			// Equal to pivot: element belongs in the middle partition
			else if (values[current] == pivot) {
				// Leave it in place and continue scanning
				current++;
			} 
			// Greater than pivot: element belongs in the right partition
			else {
				// Swap to place the larger element at the back
				swap(values, current, high);
				high--;     // Next '> pivot' element goes before current high
				// Do not advance 'current' as the swapped element from 'high' must be evaluated
			}
		}
	}

	/**
	 * Helper method to swap two elements in an array in O(1) time.
	 * 
	 * @param values the target array
	 * @param first  index of the first element
	 * @param second index of the second element
	 */
	private static void swap(int[] values, int first, int second) {
		int temporary = values[first]; // Store first element in temporary register
		values[first] = values[second]; // Overwrite first with second element
		values[second] = temporary;     // Assign stored temporary value to second
	}

	/**
	 * Demonstration harness showing the algorithm in action.
	 */
	public static void main(String[] args) {
		// Test 1: Dutch National Flag for 0, 1, 2
		int[] values = {2, 0, 2, 1, 1, 0};
		System.out.println("Original array: " + Arrays.toString(values));
		sort012(values);
		// Output should be sorted: [0, 0, 1, 1, 2, 2]
		System.out.println("Sorted 0/1/2 array: " + Arrays.toString(values));

		// Test 2: General 3-way partition around pivot = 5
		int[] categories = {7, 3, 5, 5, 9, 2, 5};
		System.out.println("\nOriginal array for pivot partition: " + Arrays.toString(categories));
		threeWayPartition(categories, 5);
		// Output: elements < 5 first, then 5s, then elements > 5
		System.out.println("Three-way partition around 5: " + Arrays.toString(categories));
	}
}
