/*
 * Learning perspective for ManachersAlgorithm
 *
 * 1. Core idea:
 *    Manacher's finds the longest palindrome in O(n) by turning every palindrome into an
 *    odd-length one. First it rewrites "babad" into "^#b#a#b#a#d$" so each character sits on an
 *    odd index; the array p[i] stores the palindrome RADIUS at center i (how far characters match
 *    on both sides). The key trick is symmetry: maintain the rightmost seen palindrome [c, r]. For
 *    i < r, the mirror iMirror = 2*c - i often lets us copy p[iMirror] without doing any char
 *    comparisons, because both sides of the mirror inside [c, r] reflect each other.
 *
 * 2. Why it matters:
 *    A naive check would try every center and expand until mismatch, giving O(n^2); checking
 *    even-length palindromes separately doubles the work. Manacher handles odd and even in one
 *    transformed string and reuses prior work via the mirroring rule, dropping to linear time.
 *    It is the standard interview answer for "longest palindromic substring".
 *
 * 3. How the code runs:
 *    - Step 1: build the transformed string t = "^" + (#c) pairs + "#$". If the original string has
 *      length N, t has length 2N + 3 (for "babad", N=5, t is 13 chars), and the sentinels '^' and '$'
 *      stop the expansion loop from running past the ends.
 *    - Step 2: the code now sets n = t.length(), p = new int[n], c = 0, r = 0, and loops i from 1 to
 *      n-2 (skipping the sentinels).
 *    - If i is inside r: p[i] = min(r - i, p[iMirror]). This "seed" is the whole speedup: p can be
 *      no larger than the distance to r, and no larger than its mirror's proven radius.
 *    - While t[i+1+p[i]] == t[i-1-p[i]], grow p[i] (the only place we actually compare characters).
 *    - If i + p[i] > r, move the window: c = i, r = i + p[i]. Track the best p[i] -> maxLen/center.
 *    - Step 3: map back to the original string: start = (centerIndex - 1 - maxLen) / 2, and return
 *      s.substring(start, start + maxLen).
 *
 * 4. Time & space complexity:
 *    O(n) time: each expansion either advances r or is bounded by the mirrored value, so r only
 *    moves right across the whole string => total expansions are linear. O(n) space for the p array
 *    plus the transformed string of length 2n + 3.
 */

import java.util.Arrays;

/**
 * Manacher's Algorithm: Longest Palindromic Substring in O(N).
 *
 * <h2>Core Concept & Invariant</h2>
 * Finds the longest palindromic substring and all palindromic radii in <b>O(N) linear time and space</b>.
 *
 * <h3>Mechanism:</h3>
 * <ol>
 *   <li><b>Preprocessing:</b> Insert delimiters {@code #} between characters and around the string (e.g. {@code "aba"} &rarr; {@code "^#a#b#a#$"}).
 *       This unifies odd-length and even-length palindromes.</li>
 *   <li><b>Symmetry Exploitation:</b> Maintain the rightmost reaching palindrome with center $C$ and right boundary $R$.
 *       For index $i < R$, its reflection is $i' = 2C - i$.
 *       <pre>
 *         P[i] = (R > i) ? min(R - i, P[2C - i]) : 0;
 *       </pre>
 *   </li>
 *   <li>Expand beyond $R$ only when necessary, updating $C$ and $R$.</li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time Complexity:</b> &Theta;(n) linear time.</li>
 *   <li><b>Space Complexity:</b> &Theta;(n).</li>
 * </ul>
 */
public class ManachersAlgorithm {

    public static class PalindromeResult {
        public final int maxLen;
        public final int startIndex;
        public final String longestPalindrome;

        public PalindromeResult(int maxLen, int startIndex, String longestPalindrome) {
            this.maxLen = maxLen;
            this.startIndex = startIndex;
            this.longestPalindrome = longestPalindrome;
        }
    }

    public static PalindromeResult findLongestPalindrome(String s) {
        if (s == null || s.isEmpty()) return new PalindromeResult(0, 0, "");

        // Step 1: Transform string
        StringBuilder sb = new StringBuilder("^");
        for (char c : s.toCharArray()) {
            sb.append('#').append(c);
        }
        sb.append("#$");
        String t = sb.toString();

        int n = t.length();
        int[] p = new int[n];
        int c = 0, r = 0;
        int maxLen = 0, centerIndex = 0;

        for (int i = 1; i < n - 1; i++) {
            int iMirror = 2 * c - i;

            if (r > i) {
                p[i] = Math.min(r - i, p[iMirror]);
            } else {
                p[i] = 0;
            }

            // Expand around center i
            while (t.charAt(i + 1 + p[i]) == t.charAt(i - 1 - p[i])) {
                p[i]++;
            }

            // Update center and right boundary
            if (i + p[i] > r) {
                c = i;
                r = i + p[i];
            }

            if (p[i] > maxLen) {
                maxLen = p[i];
                centerIndex = i;
            }
        }

        int start = (centerIndex - 1 - maxLen) / 2;
        return new PalindromeResult(maxLen, start, s.substring(start, start + maxLen));
    }

    public static void main(String[] args) {
        System.out.println("=== Manacher's Algorithm Demonstration ===");

        String[] testStrings = {"babad", "cbbd", "racecar", "forgeeksskeegfor"};
        for (String s : testStrings) {
            PalindromeResult res = findLongestPalindrome(s);
            System.out.printf("String: '%s' -> Longest Palindrome: '%s' (Length: %d, Start: %d)%n",
                    s, res.longestPalindrome, res.maxLen, res.startIndex);
        }
    }
}
