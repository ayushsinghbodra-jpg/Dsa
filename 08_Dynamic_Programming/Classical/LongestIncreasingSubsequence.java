/*
 * Learning perspective for LongestIncreasingSubsequence
 *
 * 1. Core idea:
 *    Instead of a dp[] of lengths this code uses "Patience Sorting". The array
 *    tails[len] stores the smallest possible tail value of an increasing
 *    subsequence of length 'len' seen so far, and tailIndices[len] stores the
 *    element index that produced that tail. For each element x the code binary
 *    searches for the first tails position that is >= x:
 *      - if tails[mid] >= x we can tighten a subsequence ending here, so go left;
 *      - otherwise even the longest subsequence of that length is still below x,
 *        so go right.
 *    parent[i] remembers the previous index on the best chain ending at i, which
 *    later lets us reconstruct the actual sequence instead of only the length.
 *
 * 2. Why it matters:
 *    The naive DP lis[i] = 1 + max(lis[j]) over j < i with nums[j] < nums[i] is
 *    O(n^2). The binary-search trick makes each element O(log n), giving O(n log n),
 *    which is what interviews expect for n up to 10^5+. The same tails idea powers
 *    the longest bitonic subsequence and non-decreasing variants shown here.
 *
 * 3. How the code runs:
 *    - tails/tailIndices/parent start empty and len = 0. For nums[i] = x, binary
 *      search returns position low; tails[low] = x, tailIndices[low] = i, and if
 *      low > 0 the chain links parent[i] = tailIndices[low-1]. If low == len the
 *      longest subsequence grew, so len++.
 *    - Reconstruction walks backwards: start at tailIndices[len-1] (the last index
 *      of a longest chain), push nums[curr], then follow parent[curr] until -1.
 *    - longestBitonicSubsequence runs computePrefixLIS on nums and on nums reversed.
 *      lis[i] from the forward pass holds "best LIS ending exactly at i" while the
 *      reversed pass gives the longest decreasing run starting at i, so the maximum
 *      of lis[i] + lds[i] - 1 over all i is the longest mountain shape.
 *
 * 4. Time & space complexity:
 *    - Time: O(n log n) for LIS and O(n log n) for bitonic (two passes).
 *    - Space: O(n) for tails, tailIndices, parent and the answer sequence.
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Longest Increasing Subsequence (LIS) in O(N log N) & Longest Bitonic Subsequence.
 *
 * <h2>1. Patience Sorting / Binary Search LIS</h2>
 * <ul>
 *   <li>Maintains array {@code tails[len]}, where {@code tails[len]} is the smallest tail of all increasing subsequences of length {@code len}.</li>
 *   <li>For each number {@code x}, binary search for the first element &ge; {@code x} in {@code tails}.
 *       Update that position or append if {@code x} is larger than all elements.</li>
 *   <li><b>Full Reconstruction:</b> Store {@code parent[i]} and tails indices table to backtrack the actual subsequence in O(N).</li>
 * </ul>
 *
 * <h2>2. Longest Bitonic Subsequence</h2>
 * <ul>
 *   <li>A subsequence that first strictly increases, then strictly decreases.</li>
 *   <li>{@code max(lis[i] + lds[i] - 1)}.</li>
 * </ul>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time:</b> &Theta;(n log n)</li>
 *   <li><b>Space:</b> &Theta;(n)</li>
 * </ul>
 */
public class LongestIncreasingSubsequence {

    public static class LISResult {
        public final int length;
        public final int[] sequence;

        public LISResult(int length, int[] sequence) {
            this.length = length;
            this.sequence = sequence;
        }
    }

    /** Computes LIS length and reconstructs the actual sequence in O(n log n). */
    public static LISResult computeLIS(int[] nums) {
        if (nums == null || nums.length == 0) return new LISResult(0, new int[0]);
        int n = nums.length;

        int[] tails = new int[n];
        int[] tailIndices = new int[n];
        int[] parent = new int[n];
        Arrays.fill(parent, -1);

        int len = 0;

        for (int i = 0; i < n; i++) {
            int x = nums[i];

            // Binary search for lower_bound of x in tails[0..len-1]
            int low = 0, high = len;
            while (low < high) {
                int mid = low + (high - low) / 2;
                if (tails[mid] >= x) {
                    high = mid;
                } else {
                    low = mid + 1;
                }
            }

            tails[low] = x;
            tailIndices[low] = i;
            if (low > 0) {
                parent[i] = tailIndices[low - 1];
            }

            if (low == len) {
                len++;
            }
        }

        // Reconstruct sequence
        int[] seq = new int[len];
        int curr = tailIndices[len - 1];
        for (int i = len - 1; i >= 0; i--) {
            seq[i] = nums[curr];
            curr = parent[curr];
        }

        return new LISResult(len, seq);
    }

    /** Computes Longest Bitonic Subsequence length in O(n log n). */
    public static int longestBitonicSubsequence(int[] nums) {
        if (nums == null || nums.length == 0) return 0;
        int n = nums.length;
        int[] lis = computePrefixLIS(nums);

        // Reverse array and compute LIS from right
        int[] rev = new int[n];
        for (int i = 0; i < n; i++) rev[i] = nums[n - 1 - i];
        int[] ldsRev = computePrefixLIS(rev);

        int maxBitonic = 0;
        for (int i = 0; i < n; i++) {
            int lds = ldsRev[n - 1 - i];
            maxBitonic = Math.max(maxBitonic, lis[i] + lds - 1);
        }
        return maxBitonic;
    }

    private static int[] computePrefixLIS(int[] nums) {
        int n = nums.length;
        int[] lis = new int[n];
        int[] tails = new int[n];
        int len = 0;

        for (int i = 0; i < n; i++) {
            int x = nums[i];
            int low = 0, high = len;
            while (low < high) {
                int mid = low + (high - low) / 2;
                if (tails[mid] >= x) high = mid;
                else low = mid + 1;
            }
            tails[low] = x;
            if (low == len) len++;
            lis[i] = low + 1;
        }
        return lis;
    }

    public static void main(String[] args) {
        System.out.println("=== Longest Increasing Subsequence (LIS) Demonstration ===");

        int[] nums = {10, 9, 2, 5, 3, 7, 101, 18};
        System.out.println("Array: " + Arrays.toString(nums));

        LISResult res = computeLIS(nums);
        System.out.println("1. LIS Length: " + res.length + " (Expected: 4)");
        System.out.println("   LIS Sequence: " + Arrays.toString(res.sequence));

        int[] bitonicData = {1, 11, 2, 10, 4, 5, 2, 1};
        System.out.println("\nBitonic Array: " + Arrays.toString(bitonicData));
        System.out.println("2. Longest Bitonic Subsequence Length: " + longestBitonicSubsequence(bitonicData) + " (Expected: 6 [1, 2, 10, 4, 2, 1 or 1, 2, 10, 5, 2, 1])");
    }
}
