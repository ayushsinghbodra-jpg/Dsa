/*
 * Learning perspective for LongestCommonSubsequence
 *
 * 1. Core idea:
 *    The DP table is dp[i][j] = length of the longest common subsequence of the
 *    prefixes s1[0..i-1] and s2[0..j-1] (1-indexed rows/columns in the code).
 *    When the two characters match we extend the best subsequence one step:
 *      dp[i][j] = dp[i-1][j-1] + 1
 *    otherwise the best solution simply skips one character from either string:
 *      dp[i][j] = max(dp[i-1][j], dp[i][j-1])
 *    The same 2-D table, but minimising instead of maximising, gives the edit
 *    distance method later in the file.
 *
 * 2. Why it matters:
 *    Enumerating every subsequence of s1 is O(2^m). The DP instead realises that
 *    each length-prefix pair has one best answer, so LCS, edit distance and shortest
 *    common supersequence all collapse to O(m*n). These are the canonical string
 *    comparison problems behind diff tools, DNA/sequence alignment and OCR
 *    corrections.
 *
 * 3. How the code runs:
 *    - computeLCS fills the table row by row: i and j run from 1 to m and 1 to n.
 *      Row/column 0 are left at their default 0, meaning "one prefix is empty, so
 *      LCS length is 0". dp[m][n] is read as the final length.
 *    - The matching/diagonal moves are then undone from cell (m, n) back to (0, 0):
 *      on a match we append that char and move diagonally up-left, otherwise we
 *      move into the larger of the top/left cell. The StringBuilder is reversed
 *      at the end because we walked backwards through the sequence.
 *    - editDistance seeds dp[i][0] = i and dp[0][j] = j (cost of deleting/inserting
 *      everything), then for each (i, j) takes the minimum of replace, delete and
 *      insert, adding 1 only when no substitution is needed. dp[m][n] is the answer.
 *
 * 4. Time & space complexity:
 *    - Time: O(m * n) --- one constant-work pass over the whole table.
 *    - Space: O(m * n) for the full grid; editDistance can be trimmed to O(min(m,n))
 *      with a rolling array since each row only reads the previous row.
 */

import java.util.Arrays;

/**
 * Longest Common Subsequence (LCS), Edit Distance, and Shortest Common Supersequence.
 *
 * <h2>1. Longest Common Subsequence (LCS)</h2>
 * <ul>
 *   <li>If {@code s1[i-1] == s2[j-1]}: {@code dp[i][j] = dp[i-1][j-1] + 1}.</li>
 *   <li>Else: {@code dp[i][j] = max(dp[i-1][j], dp[i][j-1])}.</li>
 *   <li><b>Reconstruction:</b> Backtrack from {@code dp[m][n]} to extract the actual LCS string.</li>
 * </ul>
 *
 * <h2>2. Edit Distance (Levenshtein Distance)</h2>
 * <ul>
 *   <li>Minimum insertions, deletions, and replacements to convert {@code s1} into {@code s2}.</li>
 *   <li>{@code dp[i][j] = min(dp[i-1][j] + 1, dp[i][j-1] + 1, dp[i-1][j-1] + (s1[i-1] == s2[j-1] ? 0 : 1))}.</li>
 * </ul>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time:</b> &Theta;(m &times; n)</li>
 *   <li><b>Space:</b> &Theta;(m &times; n) or O(min(m, n)) with 1D rolling array.</li>
 * </ul>
 */
public class LongestCommonSubsequence {

    public static class LCSResult {
        public final int length;
        public final String lcsString;

        public LCSResult(int length, String lcsString) {
            this.length = length;
            this.lcsString = lcsString;
        }
    }

    /** 1. Computes LCS length and reconstructs the LCS string. */
    public static LCSResult computeLCS(String s1, String s2) {
        int m = s1.length(), n = s2.length();
        int[][] dp = new int[m + 1][n + 1];

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1] + 1;
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }

        // Backtrack to reconstruct LCS string
        StringBuilder sb = new StringBuilder();
        int i = m, j = n;
        while (i > 0 && j > 0) {
            if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                sb.append(s1.charAt(i - 1));
                i--; j--;
            } else if (dp[i - 1][j] >= dp[i][j - 1]) {
                i--;
            } else {
                j--;
            }
        }

        return new LCSResult(dp[m][n], sb.reverse().toString());
    }

    /** 2. Levenshtein Edit Distance. */
    public static int editDistance(String s1, String s2) {
        int m = s1.length(), n = s2.length();
        int[][] dp = new int[m + 1][n + 1];

        for (int i = 0; i <= m; i++) dp[i][0] = i;
        for (int j = 0; j <= n; j++) dp[0][j] = j;

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    dp[i][j] = 1 + Math.min(dp[i - 1][j - 1], // replace
                                   Math.min(dp[i - 1][j],     // delete
                                            dp[i][j - 1]));   // insert
                }
            }
        }

        return dp[m][n];
    }

    public static void main(String[] args) {
        System.out.println("=== LCS and Edit Distance Demonstration ===");

        String s1 = "ABCBDAB";
        String s2 = "BDCAB";

        LCSResult lcs = computeLCS(s1, s2);
        System.out.printf("s1: %s, s2: %s%n", s1, s2);
        System.out.println("1. LCS Length: " + lcs.length);
        System.out.println("   LCS String: " + lcs.lcsString);

        String w1 = "horse", w2 = "ros";
        System.out.printf("\n2. Edit Distance between '%s' and '%s': %d (Expected: 3)%n", w1, w2, editDistance(w1, w2));
    }
}
