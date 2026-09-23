/*
 * Learning perspective for DigitDp
 *
 * 1. Core idea:
 *    Digit DP counts numbers satisfying a property by writing the upper bound as a
 *    digit string and placing digits from most significant to least. The memo table
 *    is
 *      memo[idx][curSum][tightFlag]
 *    where idx = digit position being filled (0..len-1), curSum = digit sum
 *    accumulated in the prefix so far, and tightFlag = 1 if every digit placed so
 *    far matched the bound (so the next digit is capped at the bound's digit) else
 *    0 (free to use 0..9). The recursion dfs(idx, curSum, isTight, s, targetSum,
 *    memo) tries every allowed digit, moves to curSum + digit, keeps tight only if
 *    isTight && digit == limit, and memoises so each (idx, curSum, tight) triple is
 *    computed once.
 *
 * 2. Why it matters:
 *    Checking every integer in [L, R] by brute force is prohibitive for ranges up to
 *    10^18. Because the number of digits is tiny (<= 19) and the flag is only 2
 *    states, the whole search is len * (targetSum+1) * 2 states with at most 10
 *    transitions each --- sub-millisecond even for 64-bit ranges. The same skeleton
 *    adapts to "digits sum to S", "no two adjacent equal digits", "palindromic", or
 *    any property foldable into a few extra DP dimensions.
 *
 * 3. How the code runs:
 *    - countNumbersWithDigitSum(L, R, targetSum) answers countUpTo(R) -
 *      countUpTo(L-1), turning an inclusive range into two prefix counts.
 *      countUpTo converts N to its string s and seeds a Long[][][] memo of size
 *      [len][targetSum+1][2].
 *    - dfs base cases: if curSum > targetSum return 0 (pruned branch); if idx ==
 *      len return 1 exactly when curSum == targetSum. Otherwise limit = (isTight ?
 *      digit of s.charAt(idx) : 9), the loop sums dfs(idx+1, curSum+digit,
 *      isTight && digit == limit, ...) and caches the total.
 *    - The first call dfs(0, 0, true, ...) starts tight so the largest prefix is the
 *      bound itself; after the first digit strictly below the bound's digit, tight
 *      turns false and all remaining digits are unrestricted but still memoised.
 *
 * 4. Time & space complexity:
 *    - Time: O(D * S * 2 * 10) where D <= 19 digits and S = targetSum; effectively
 *      O(D * S) distinct states.
 *    - Space: O(D * S * 2) for the memo cube.
 */

import java.util.Arrays;

/**
 * Digit Dynamic Programming (Digit DP Template).
 *
 * <h2>Core Concept & Invariant</h2>
 * Digit DP counts the number of integers in range {@code [L, R]} that satisfy a given property
 * (e.g. digit sum = S, no consecutive identical digits, palindrome digits, etc.).
 *
 * <p>Solves {@code solve(L, R) = count(R) - count(L - 1)}.</p>
 *
 * <h2>Memoization State:</h2>
 * <pre>
 *   dp(index, isTight, isLeadingZero, propertyState)
 * </pre>
 * <ul>
 *   <li>{@code index}: current digit position being placed (from MSD to LSD).</li>
 *   <li>{@code isTight}: boolean indicating whether the prefix placed so far matches the upper bound prefix.
 *       If true, current digit can only go up to {@code digits[index]}; otherwise up to 9.</li>
 *   <li>{@code isLeadingZero}: boolean indicating if we haven't placed any non-zero digit yet.</li>
 * </ul>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time:</b> &Theta;(D &times; 10 &times; StateSize) where D &approx; 18 for 64-bit integers. Extremely fast (~milliseconds).</li>
 *   <li><b>Space:</b> &Theta;(D &times; StateSize).</li>
 * </ul>
 */
public class DigitDp {

    /**
     * Example Problem: Counts integers in [L, R] whose sum of digits is equal to targetSum.
     */
    public static long countNumbersWithDigitSum(long L, long R, int targetSum) {
        return countUpTo(R, targetSum) - countUpTo(L - 1, targetSum);
    }

    private static long countUpTo(long N, int targetSum) {
        if (N < 0) return 0;
        String s = Long.toString(N);
        int len = s.length();

        // memo[index][sumSoFar][isTight ? 1 : 0]
        Long[][][] memo = new Long[len][targetSum + 1][2];
        return dfs(0, 0, true, s, targetSum, memo);
    }

    private static long dfs(int idx, int curSum, boolean isTight, String s, int targetSum, Long[][][] memo) {
        if (curSum > targetSum) return 0;
        if (idx == s.length()) {
            return (curSum == targetSum) ? 1 : 0;
        }

        int tightFlag = isTight ? 1 : 0;
        if (memo[idx][curSum][tightFlag] != null) {
            return memo[idx][curSum][tightFlag];
        }

        int limit = isTight ? (s.charAt(idx) - '0') : 9;
        long total = 0;

        for (int digit = 0; digit <= limit; digit++) {
            boolean nextTight = isTight && (digit == limit);
            total += dfs(idx + 1, curSum + digit, nextTight, s, targetSum, memo);
        }

        return memo[idx][curSum][tightFlag] = total;
    }

    public static void main(String[] args) {
        System.out.println("=== Digit DP Demonstration ===");

        long L = 1, R = 100;
        int targetSum = 5;

        long count = countNumbersWithDigitSum(L, R, targetSum);
        System.out.printf("Count of numbers in [%d, %d] with digit sum = %d: %d%n", L, R, targetSum, count);
        // Valid numbers in [1..100]: 5, 14, 23, 32, 41, 50 (Total: 6)
        System.out.println("Expected count: 6 (5, 14, 23, 32, 41, 50)");
    }
}
