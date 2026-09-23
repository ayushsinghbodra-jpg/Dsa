/*
 * Learning perspective for KmpPrefixFunction
 *
 * 1. Core idea:
 *    The prefix function pi[i] = length of the longest proper prefix of s[0..i] that is also a
 *    suffix of s[0..i]. computePrefixFunction builds this table in a smart sliding way: start j =
 *    pi[i-1]; while chars mismatch, shrink j = pi[j-1]; if they match, j++ and store pi[i] = j.
 *    The pi table is the memory of KMP: it tells us exactly how many matched characters are safe
 *    to keep after a mismatch, so searchOccurrences never recompares characters it has seen.
 *
 * 2. Why it matters:
 *    A naive substring search slides the pattern over the text and rechecks from scratch,
 *    taking O(n * m). KMP puts the pattern's self-overlap into pi once (O(m)) and then scans the
 *    text once (O(n)), each mismatch falling back to pi[j-1] instead of j = 0, giving O(n + m).
 *    findSmallestPeriod uses the theorem: a string has period k = n - pi[n-1] whenever n % k == 0,
 *    which answers repetition/period questions in one pi computation.
 *
 * 3. How the code runs:
 *    - computePrefixFunction("ABABCABAB"): pi[0]=0. i=1: j=pi[0]=0, 'A' vs s[0] 'A'? Wait, s[1]='B'
 *      != 'A', so j stays 0 => pi[1]=0. As i advances, pi gains longer matches; a mismatch uses the
 *      while (s[i] != s[j]) j = pi[j-1] fallback which reuses earlier partial matches instead of
 *      restarting at 0.
 *    - searchOccurrences: j = how many pattern chars matched so far. Per text char, while current
 *      char mismatches pattern[j], fall back j = pi[j-1]. On match, j++. When j == pattern.length(),
 *      record start i - m + 1, then continue with j = pi[j-1] to catch overlapping occurrences.
 *    - findSmallestPeriod: compute pi, then k = n - pi[n-1]; if n % k == 0 the string is made of
 *      n/k copies of s[0..k], else it has no smaller period (returns n).
 *
 * 4. Time & space complexity:
 *    pi computation: O(n) time, O(n) space (the table). Search: O(|text| + |pattern|) time,
 *    O(|pattern|) extra space. Amortized O(1) per iteration because j only walks backward through
 *    pi entries it advanced past earlier.
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Knuth-Morris-Pratt (KMP) Algorithm & Prefix Function (&pi;).
 *
 * <h2>Core Concept & Invariant</h2>
 * The prefix function $\pi[i]$ is the length of the longest proper prefix of $s[0..i]$ that is also a suffix of $s[0..i]$.
 *
 * <h3>Applications:</h3>
 * <ol>
 *   <li><b>Substring Search:</b> Find all occurrences of pattern $P$ in text $T$ in linear $\Theta(|T| + |P|)$ time without backtracking text pointer.</li>
 *   <li><b>String Period / Repetition:</b> A string $s$ of length $n$ has period $k = n - \pi[n-1]$ if $n \pmod k == 0$.</li>
 *   <li><b>Prefix Automaton:</b> Next state transitions in $\Theta(1)$ for string matching automata.</li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Prefix Function:</b> &Theta;(n) time, &Theta;(n) space.</li>
 *   <li><b>Pattern Matching:</b> &Theta;(|T| + |P|) time.</li>
 * </ul>
 */
public class KmpPrefixFunction {

    /** Computes the prefix function (pi table) for string s in O(n). */
    public static int[] computePrefixFunction(String s) {
        int n = s.length();
        int[] pi = new int[n];
        for (int i = 1; i < n; i++) {
            int j = pi[i - 1];
            while (j > 0 && s.charAt(i) != s.charAt(j)) {
                j = pi[j - 1];
            }
            if (s.charAt(i) == s.charAt(j)) {
                j++;
            }
            pi[i] = j;
        }
        return pi;
    }

    /** Finds all starting indices of pattern in text in O(|text| + |pattern|) time. */
    public static List<Integer> searchOccurrences(String text, String pattern) {
        List<Integer> occurrences = new ArrayList<>();
        if (pattern.isEmpty() || text.length() < pattern.length()) return occurrences;

        int[] pi = computePrefixFunction(pattern);
        int j = 0; // Number of characters matched

        for (int i = 0; i < text.length(); i++) {
            while (j > 0 && text.charAt(i) != pattern.charAt(j)) {
                j = pi[j - 1];
            }
            if (text.charAt(i) == pattern.charAt(j)) {
                j++;
            }
            if (j == pattern.length()) {
                occurrences.add(i - pattern.length() + 1);
                j = pi[j - 1]; // Reset for next occurrence
            }
        }

        return occurrences;
    }

    /** Finds the length of the smallest repeating period of string s. */
    public static int findSmallestPeriod(String s) {
        int n = s.length();
        int[] pi = computePrefixFunction(s);
        int k = n - pi[n - 1];
        return (n % k == 0) ? k : n;
    }

    public static void main(String[] args) {
        System.out.println("=== KMP & Prefix Function Demonstration ===");

        String pattern = "ABABCABAB";
        int[] pi = computePrefixFunction(pattern);
        System.out.println("Pattern: " + pattern);
        System.out.println("1. Prefix function pi: " + Arrays.toString(pi));

        String text = "ABABDABACDABABCABABABABCABAB";
        List<Integer> matches = searchOccurrences(text, pattern);
        System.out.println("\n2. Searching in text: " + text);
        System.out.println("   Occurrences found at indices: " + matches);

        String repeated = "abcabcabc";
        System.out.printf("\n3. Smallest repeating period of '%s': %d ('%s')%n",
                repeated, findSmallestPeriod(repeated), repeated.substring(0, findSmallestPeriod(repeated)));
    }
}
