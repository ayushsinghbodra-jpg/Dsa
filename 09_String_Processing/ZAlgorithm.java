/*
 * Learning perspective for ZAlgorithm
 *
 * 1. Core idea:
 *    The Z-array of a string s holds, for every position i, the length Z[i] of the longest prefix of s
 *    that also starts at i (i.e. longest common prefix of s and s[i..] ), with Z[0] = 0 by convention.
 *    computeZArray keeps a "Z-box" [l, r]: the interval ending the furthest to the right that is a
 *    prefix match. At each i the box gives a free starting value for Z[i]:
 *      - if i <= r we know s[i..r] already matches s[0..r-i], so Z[i] is at least min(r-i+1, Z[i-l]),
 *        reusing the copy from the mirrored position i-l instead of re-comparing characters.
 *      - if i > r we start from Z[i] = 0 and compare character-by-character from scratch.
 *    Then while s[Z[i]] == s[i+Z[i]] we keep growing Z[i], and whenever i+Z[i]-1 exceeds r we move the
 *    box to [i, i+Z[i]-1].
 *
 * 2. Why it matters:
 *    Pattern matching naively checks every position of the text against the whole pattern, costing
 *    O(|text| * |pattern|). Z-Algorithm finds ALL occurrences in O(|text| + |pattern|): concatenate
 *    pattern + "$" + text (the sentinel prevents any Z value from leaking past the pattern into the
 *    text), then any Z[i] == |pattern| at text position i is an occurrence start. This is the same
 *    linear-time idea as KMP, but expressed as a single Z-array on one combined string. It is also
 *    used directly for detecting repeated prefix periods.
 *
 * 3. How the code runs:
 *    - computeZArray("aabzaa"): l=r=0. i=1: i>r, seed z[1]=0, then while s[0]=='a' == s[1]=='a' so
 *      z[1]=1; s[1]='a' vs s[2]='b' stops it => z[1]=1, and i+z-1=1 > r=0 so box becomes [1,1].
 *      i=2: i>r, seed 0, 'b' vs 'a' mismatch => z[2]=0. i=3: 'z' vs 'a' mismatch => z[3]=0.
 *      i=4: seed 0, s[0]=='a' == s[4]=='a' (z->1), s[1]=='a' == s[5]=='a' (z->2), next compare would
 *      read past n so stop => z[4]=2, box moves to [4,5]. i=5: i=5 <= r=5, seed z[5] = min(r-i+1, z[i-l])
 *      = min(1, z[1]=1) = 1, no expansion left, z[5]=1. Full array [0,1,0,0,2,1], exactly the line
 *      (Expected ...) printed by main().
 *    - searchOccurrences("baabaaab", "aab"): combined = "aab$baabaaab". computeZArray runs in O(combined).
 *      Then for i from pattern length + 1 (= 4) to end, whenever z[i] == 3 record startIndex = i - 3 - 1
 *      (subtract the length of the pattern plus the sentinel). i=5 and i=9 give z=3 => matches at
 *      indices 1 and 5, exactly the printed expectation.
 *
 * 4. Time & space complexity:
 *    Time: O(n) overall. The while loop only pushes r forward and each successful expansion advances r,
 *    so total expansions across all i are O(n); positions reused through the box are free (copy). Space:
 *    O(n) for the Z array (plus O(|combined|) temporarily in searchOccurrences).
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Z-Algorithm (Linear Time Z-Array Computation).
 *
 * <h2>Core Concept & Invariant</h2>
 * The Z-array for string $s$ is an array of length $n$ where $Z[i]$ is the length of the longest common
 * prefix (LCP) between $s$ and the suffix of $s$ starting at $i$ ($s[i..n-1]$). By definition, $Z[0] = 0$.
 *
 * <h3>Mechanism (Z-Box $[L, R]$):</h3>
 * Maintains the segment $[L, R]$ with the maximum $R$ such that $s[L..R] = s[0..R - L]$.
 * <ul>
 *   <li>If $i > R$: Compute $Z[i]$ na&iuml;vely and update $[L, R]$.</li>
 *   <li>If $i \le R$: Let $k = i - L$. If $Z[k] < R - i + 1$, then $Z[i] = Z[k]$; otherwise extend na&iuml;vely past $R$ and update $[L, R]$.</li>
 * </ul>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time Complexity:</b> &Theta;(n) linear time.</li>
 *   <li><b>Space Complexity:</b> &Theta;(n).</li>
 * </ul>
 */
public class ZAlgorithm {

    /** Computes the Z-array for string s in O(n). */
    public static int[] computeZArray(String s) {
        int n = s.length();
        int[] z = new int[n];
        int l = 0, r = 0;

        for (int i = 1; i < n; i++) {
            if (i <= r) {
                z[i] = Math.min(r - i + 1, z[i - l]);
            }
            while (i + z[i] < n && s.charAt(z[i]) == s.charAt(i + z[i])) {
                z[i]++;
            }
            if (i + z[i] - 1 > r) {
                l = i;
                r = i + z[i] - 1;
            }
        }

        return z;
    }

    /** Finds all starting indices of pattern in text using Z-algorithm in O(|text| + |pattern|). */
    public static List<Integer> searchOccurrences(String text, String pattern) {
        List<Integer> occurrences = new ArrayList<>();
        if (pattern.isEmpty() || text.length() < pattern.length()) return occurrences;

        String combined = pattern + "$" + text;
        int[] z = computeZArray(combined);
        int pLen = pattern.length();

        for (int i = pLen + 1; i < combined.length(); i++) {
            if (z[i] == pLen) {
                occurrences.add(i - pLen - 1);
            }
        }

        return occurrences;
    }

    public static void main(String[] args) {
        System.out.println("=== Z-Algorithm Demonstration ===");

        String s = "aabzaa";
        int[] z = computeZArray(s);
        System.out.println("String: " + s);
        System.out.println("1. Z-Array: " + Arrays.toString(z) + " (Expected: [0, 1, 0, 0, 2, 1])");

        String text = "baabaaab";
        String pattern = "aab";
        List<Integer> matches = searchOccurrences(text, pattern);
        System.out.println("\n2. Searching '" + pattern + "' in '" + text + "':");
        System.out.println("   Matches found at indices: " + matches + " (Expected: [1, 5])");
    }
}
