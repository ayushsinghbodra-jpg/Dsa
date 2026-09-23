/*
 * Learning perspective for KadanesAlgorithm
 *
 * 1. Core idea:
 *    Kadane's Algorithm is a dynamic programming technique operating in O(n) time and O(1) space.
 *    At each position i, it makes a local greedy/optimal decision:
 *      "Is it better to extend the existing subarray ending at (i - 1),
 *       or should we start a brand-new subarray at index i?"
 *      currentMax = max(nums[i], currentMax + nums[i])
 *
 * 2. Why it matters:
 *    - Brute-force checking all subarrays takes O(n^2) or O(n^3) time.
 *    - Kadane reduces this to O(n) linear time with single-pass processing.
 *    - The logic generalizes to:
 *        - Subarray start and end indices tracking
 *        - Minimum Subarray Sum (dual of Kadane)
 *        - Maximum Circular Subarray Sum (wraparound via totalSum - minSubarray)
 *        - Maximum Product Subarray (flipping min/max on negative numbers)
 *        - 2D Matrix Max Submatrix Sum (O(R^2 * C) by collapsing rows into 1D columns)
 *
 * 3. Line-by-Line Mental Model:
 *    - Maintain currentMax (local best ending at current index) and maxSoFar (global best seen anywhere).
 *    - If adding to currentMax makes it worse than nums[i] alone, reset currentMax = nums[i] and tempStart = i.
 *    - When currentMax exceeds maxSoFar, lock in start = tempStart and end = i.
 */

import java.util.Arrays;

/**
 * Kadane's Algorithm and its variations for maximum subarray/submatrix problems.
 */
public class KadanesAlgorithm {

    /** 
     * Result container capturing the maximum sum and the exact subarray bounding indices [startIndex..endIndex].
     */
    public static class SubarrayResult {
        public final long maxSum;      // Maximum sum achieved
        public final int startIndex;   // Starting index of optimal subarray (inclusive)
        public final int endIndex;     // Ending index of optimal subarray (inclusive)

        public SubarrayResult(long maxSum, int startIndex, int endIndex) {
            this.maxSum = maxSum;
            this.startIndex = startIndex;
            this.endIndex = endIndex;
        }

        @Override
        public String toString() {
            return String.format("SubarrayResult[maxSum=%d, range=[%d..%d]]", maxSum, startIndex, endIndex);
        }
    }

    /**
     * 1. Standard Kadane's algorithm returning maximum sum and exact subarray range [start..end].
     *
     * Time Complexity:  Theta(n) - Single linear scan.
     * Space Complexity: Theta(1) - Constant auxiliary space.
     *
     * @param nums non-empty array of integers
     * @return SubarrayResult with sum and boundary indices
     */
    public static SubarrayResult maxSubarraySumWithIndices(int[] nums) {
        // Guard against null or empty input
        if (nums == null || nums.length == 0) {
            throw new IllegalArgumentException("Array must not be empty or null.");
        }

        // Initialize global maximum with the first element
        long maxSoFar = nums[0];
        // Initialize running/local maximum ending at index 0 with the first element
        long currentMax = nums[0];

        // 'start' and 'end' record the confirmed boundaries of the global maximum subarray
        int start = 0;
        int end = 0;
        // 'tempStart' tracks where the currently running subarray began
        int tempStart = 0;

        // Iterate through remaining elements starting at index 1
        for (int i = 1; i < nums.length; i++) {
            // Decision point: Does extending the existing subarray help, or is it better to start fresh?
            // If nums[i] > currentMax + nums[i], then currentMax was negative and dragged us down!
            if (nums[i] > currentMax + nums[i]) {
                // Discard the old subarray and begin a new subarray right here at index i
                currentMax = nums[i];
                tempStart = i; // Mark the potential new start index
            } else {
                // Extending the running subarray gives a better sum
                currentMax += nums[i];
            }

            // Check if our running subarray beats the all-time best seen so far
            if (currentMax > maxSoFar) {
                maxSoFar = currentMax; // Update global maximum
                start = tempStart;     // Commit the start index
                end = i;               // Commit current index as the end index
            }
        }

        // Package and return the results
        return new SubarrayResult(maxSoFar, start, end);
    }

    /**
     * 2. Finds minimum subarray sum (the mathematical dual of Kadane).
     * Used as a building block for the circular subarray sum problem.
     *
     * Time Complexity:  Theta(n)
     * Space Complexity: Theta(1)
     *
     * @param nums array of integers
     * @return minimum contiguous subarray sum
     */
    public static long minSubarraySum(int[] nums) {
        if (nums == null || nums.length == 0) {
            return 0L;
        }

        long minSoFar = nums[0];
        long currentMin = nums[0];

        for (int i = 1; i < nums.length; i++) {
            // Dual of Kadane: pick minimum between starting fresh at nums[i] or extending currentMin
            currentMin = Math.min((long) nums[i], currentMin + nums[i]);
            // Track lowest sum seen anywhere
            minSoFar = Math.min(minSoFar, currentMin);
        }

        return minSoFar;
    }

    /**
     * 3. Maximum Circular Subarray Sum.
     * In a circular array, a subarray can wrap around from the end of the array to the beginning.
     *
     * The optimal subarray is either:
     *   Case A: Non-circular (does NOT wrap around) -> Solved by standard max Kadane.
     *   Case B: Circular (wraps around) -> Elements NOT included form a contiguous MINIMUM subarray in the middle!
     *           Therefore: Circular Max = Total Sum - Minimum Subarray Sum.
     *
     * Corner Case: If all numbers are negative, maxKadane is negative and minKadane == totalSum.
     * totalSum - minKadane would yield 0 (an empty subarray), which is disallowed!
     * In that scenario, we must return maxKadane (the least negative single element).
     *
     * Time Complexity:  Theta(n)
     * Space Complexity: Theta(1)
     *
     * @param nums array of integers
     * @return maximum contiguous circular subarray sum
     */
    public static long maxCircularSubarraySum(int[] nums) {
        if (nums == null || nums.length == 0) {
            return 0L;
        }

        long totalSum = 0;
        long maxKadane = nums[0], curMax = 0;
        long minKadane = nums[0], curMin = 0;

        // Compute total sum, max subarray sum, and min subarray sum in a single pass
        for (int x : nums) {
            totalSum += x; // Accumulate sum of all elements

            // Running max Kadane
            curMax = Math.max((long) x, curMax + x);
            maxKadane = Math.max(maxKadane, curMax);

            // Running min Kadane
            curMin = Math.min((long) x, curMin + x);
            minKadane = Math.min(minKadane, curMin);
        }

        // Corner case: All numbers are negative
        // If maxKadane < 0, every element is negative.
        // Returning totalSum - minKadane would mean 0 (empty set). Return maxKadane instead!
        if (maxKadane < 0) {
            return maxKadane;
        }

        // Return best of non-circular (maxKadane) vs circular (totalSum - minKadane)
        return Math.max(maxKadane, totalSum - minKadane);
    }

    /**
     * 4. Maximum Product Subarray.
     * Multiplying by a negative number flips order: large positives become small negatives,
     * and very small negatives become large positives!
     *
     * To handle this, we maintain BOTH:
     *   - curMax: maximum product ending at current index
     *   - curMin: minimum (most negative) product ending at current index
     *
     * When nums[i] is negative, curMax and curMin SWAP roles!
     *
     * Time Complexity:  Theta(n)
     * Space Complexity: Theta(1)
     *
     * @param nums array of numbers
     * @return maximum contiguous product
     */
    public static long maxProductSubarray(int[] nums) {
        if (nums == null || nums.length == 0) {
            return 0L;
        }

        long maxProd = nums[0];
        long curMax = nums[0];
        long curMin = nums[0];

        for (int i = 1; i < nums.length; i++) {
            long x = nums[i];

            // Crucial insight: A negative number reverses the direction of inequalities!
            // When multiplying by negative x:
            //   newMax = max(x, curMin * x)
            //   newMin = min(x, curMax * x)
            // We swap curMax and curMin beforehand to cleanly express this logic.
            if (x < 0) {
                long tmp = curMax;
                curMax = curMin;
                curMin = tmp;
            }

            // Standard DP choices: start new product at x, or extend existing product
            curMax = Math.max(x, curMax * x);
            curMin = Math.min(x, curMin * x);

            // Update overall global maximum product
            maxProd = Math.max(maxProd, curMax);
        }

        return maxProd;
    }

    /**
     * Result container for 2D submatrix maximum sum.
     */
    public static class SubmatrixResult {
        public final long maxSum;
        public final int r1, c1, r2, c2; // Top-left (r1, c1) and Bottom-right (r2, c2)

        public SubmatrixResult(long maxSum, int r1, int c1, int r2, int c2) {
            this.maxSum = maxSum;
            this.r1 = r1; 
            this.c1 = c1;
            this.r2 = r2; 
            this.c2 = c2;
        }

        @Override
        public String toString() {
            return String.format("SubmatrixResult[maxSum=%d, rows=[%d..%d], cols=[%d..%d]]", 
                    maxSum, r1, r2, c1, c2);
        }
    }

    /**
     * 5. 2D Kadane's Algorithm: Finds maximum sum rectangular submatrix in a 2D grid.
     *
     * Algorithmic Strategy:
     *   Fix the top row 'top', and expand the bottom row 'bottom' downwards.
     *   Maintain a 1D array 'colSum' where colSum[c] is the sum of matrix[r][c] for top <= r <= bottom.
     *   Running 1D Kadane on 'colSum' finds the optimal left and right columns in O(cols) time!
     *
     * Time Complexity:  O(rows^2 * cols) - Drastically better than naive O(rows^2 * cols^2) or O(R^3 * C^3).
     * Space Complexity: O(cols) - 1D column sum accumulator array.
     *
     * @param matrix 2D grid of integers
     * @return SubmatrixResult containing maximum sum and coordinates
     */
    public static SubmatrixResult maxSubmatrixSum(int[][] matrix) {
        if (matrix == null || matrix.length == 0 || matrix[0].length == 0) {
            throw new IllegalArgumentException("matrix cannot be null or empty");
        }

        int rows = matrix.length;
        int cols = matrix[0].length;
        long globalMax = Long.MIN_VALUE; // Track best submatrix sum

        // Coordinates for the optimal rectangle
        int bestR1 = 0, bestC1 = 0, bestR2 = 0, bestC2 = 0;

        // Outer loop: Fix the top row boundary
        for (int top = 0; top < rows; top++) {
            // Allocate 1D column accumulator array for rows between [top ... bottom]
            int[] colSum = new int[cols];

            // Inner loop: Expand the bottom row boundary downwards
            for (int bottom = top; bottom < rows; bottom++) {
                // Add the current row's values to the column sums
                for (int c = 0; c < cols; c++) {
                    colSum[c] += matrix[bottom][c];
                }

                // Run 1D Kadane's algorithm on the 1D colSum array in O(cols) time
                SubarrayResult res = maxSubarraySumWithIndices(colSum);

                // If this rectangular slice yields a new global maximum, record coordinates
                if (res.maxSum > globalMax) {
                    globalMax = res.maxSum;
                    bestR1 = top;
                    bestR2 = bottom;
                    bestC1 = res.startIndex;
                    bestC2 = res.endIndex;
                }
            }
        }

        return new SubmatrixResult(globalMax, bestR1, bestC1, bestR2, bestC2);
    }

    /**
     * Demonstration harness.
     */
    public static void main(String[] args) {
        System.out.println("=== Kadane's Algorithm & Variations Study Demo ===");

        // 1. 1D Kadane with indices
        int[] arr1 = {-2, 1, -3, 4, -1, 2, 1, -5, 4};
        SubarrayResult res1 = maxSubarraySumWithIndices(arr1);
        System.out.println("Array: " + Arrays.toString(arr1));
        System.out.println("1. Max Subarray Result: " + res1);
        System.out.println("   Extracted Subarray: " + Arrays.toString(Arrays.copyOfRange(arr1, res1.startIndex, res1.endIndex + 1)));

        // 2. Circular Subarray Sum
        // Array [5, -3, 5] -> circular sum wraps around: 5 + 5 = 10
        int[] circularArr = {5, -3, 5};
        System.out.println("\nCircular Array: " + Arrays.toString(circularArr));
        System.out.println("2. Max Circular Subarray Sum: " + maxCircularSubarraySum(circularArr));

        // 3. Maximum Product Subarray
        // Array [2, 3, -2, 4, -1] -> 2 * 3 * (-2) * 4 * (-1) = 48
        int[] prodArr = {2, 3, -2, 4, -1};
        System.out.println("\nProduct Array: " + Arrays.toString(prodArr));
        System.out.println("3. Max Product Subarray: " + maxProductSubarray(prodArr));

        // 4. 2D Kadane Submatrix
        int[][] matrix = {
            { 1,  2, -1, -4, -20},
            {-8, -3,  4,  2,   1},
            { 3,  8, 10,  1,   3},
            {-4, -1,  1,  7,  -6}
        };
        System.out.println("\n4. 2D Matrix Max Sum Submatrix:");
        SubmatrixResult subRes = maxSubmatrixSum(matrix);
        System.out.println("   " + subRes);
    }
}
