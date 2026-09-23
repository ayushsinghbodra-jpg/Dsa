/*
 * Learning perspective for SuffixArrayAndLcp
 *
 * 1. Core idea:
 *    The suffix array sa[] is the list of starting indices of every suffix of s, sorted
 *    lexicographically. buildSuffixArray uses "prefix doubling": it repeatedly sorts suffixes by
 *    their first 2k characters, using the already-known ranks of the first k and second k halves as
 *    a 2-tuple comparator (missing second half = -1, i.e. smaller). tempRank reassigns compact
 *    ranks each round and the loop stops early once all ranks are unique (rank[sa[n-1]] == n-1).
 *    The companion lcp[] (via Kasai's buildLCP) stores, for each adjacent pair of sorted suffixes,
 *    the length of their common prefix.
 *
 * 2. Why it matters:
 *    With sa + lcp, dozens of string problems become easy: count distinct substrings
 *    (n(n+1)/2 - sum(lcp)), longest repeated substring (max lcp), substring search (binary search
 *    on sa), and longest common substring of two strings (combine with lcp). Sort-based suffix array
 *    gives O(n log^2 n); Kasai's LCP is the extra trick that drops LCP to linear O(n).
 *
 * 3. How the code runs:
 *    - buildSuffixArray: seed rank[i] = s.charAt(i) and sa[i] = i. For k doubling (1, 2, 4, ...),
 *      sort with (rank[a], rank[a+k]) vs (rank[b], rank[b+k]). Then rebuild ranks: tempRank[sa[0]]=0;
 *      suffix is "same" as previous only if both rank halves match, else rank increases by 1.
 *      Early-exit when the largest rank equals n-1 (all suffixes distinct).
 *    - buildLCP / Kasai: rank[sa[i]] = i gives each suffix its position. h starts at 0; for i in 0..n-1
 *      (suffix i in text order), let j = suffix just before it in sorted order (sa[rank[i]-1]) and
 *      compare chars at i+h vs j+h while equal. Store lcp[rank[i]-1] = h, then h-- before next i --
 *      the "if suffix i has lcp h, next suffix (i+1) has lcp at least h-1" invariant saves re-comparisons.
 *    - countDistinctSubstrings: total = n(n+1)/2 (all substrings) minus sum(lcp), because each lcp[i]
 *      counts the prefixes shared with the previous suffix, which were already counted.
 *
 * 4. Time & space complexity:
 *    Suffix sort: O(n log^2 n) (log n rounds, each an O(n log n) sort). Kasai LCP: O(n) linear.
 *    countDistinctSubstrings: O(n). Space: O(n) for sa, rank, tempRank, and lcp arrays.
 */

import java.util.Arrays;

/**
 * Suffix Array and Kasai's LCP (Longest Common Prefix) Algorithm.
 *
 * <h2>1. Suffix Array (SA) Construction</h2>
 * <ul>
 *   <li>The Suffix Array of string $s$ of length $n$ is a permutation of $\{0, 1, \dots, n-1\}$
 *       representing the starting indices of all suffixes sorted in lexicographical order.</li>
 *   <li><b>Prefix Doubling Algorithm:</b> Sorts suffixes by $2^k$-length prefixes in &Theta;(n \log^2 n) or &Theta;(n \log n).</li>
 * </ul>
 *
 * <h2>2. Kasai's LCP Algorithm</h2>
 * <ul>
 *   <li>Computes the LCP array in <b>O(n) linear time</b>: {@code lcp[i] = LCP(s[sa[i]..], s[sa[i+1]..])}.</li>
 *   <li><b>Invariant:</b> If suffix $i$ has LCP $h$, then suffix $i + 1$ has LCP at least $h - 1$.</li>
 * </ul>
 *
 * <h2>3. Applications:</h2>
 * <ul>
 *   <li><b>Number of Distinct Substrings:</b> $\frac{n(n + 1)}{2} - \sum \text{lcp}[i]$.</li>
 *   <li><b>Longest Repeated Substring:</b> Maximum value in the LCP array.</li>
 * </ul>
 */
public class SuffixArrayAndLcp {

    public static class SuffixArray {
        public final int[] sa;
        public final int[] lcp;
        public final String s;

        public SuffixArray(String s) {
            this.s = s;
            this.sa = buildSuffixArray(s);
            this.lcp = buildLCP(s, sa);
        }

        private static int[] buildSuffixArray(String s) {
            int n = s.length();
            Integer[] sa = new Integer[n];
            int[] rank = new int[n];
            int[] tempRank = new int[n];

            for (int i = 0; i < n; i++) {
                sa[i] = i;
                rank[i] = s.charAt(i);
            }

            for (int k = 1; k < n; k <<= 1) {
                final int shift = k;
                final int[] curRank = rank;

                Arrays.sort(sa, (a, b) -> {
                    if (curRank[a] != curRank[b]) return Integer.compare(curRank[a], curRank[b]);
                    int rankA = (a + shift < n) ? curRank[a + shift] : -1;
                    int rankB = (b + shift < n) ? curRank[b + shift] : -1;
                    return Integer.compare(rankA, rankB);
                });

                tempRank[sa[0]] = 0;
                for (int i = 1; i < n; i++) {
                    int prev = sa[i - 1], curr = sa[i];
                    boolean same = (curRank[curr] == curRank[prev])
                            && ((curr + shift < n && prev + shift < n && curRank[curr + shift] == curRank[prev + shift])
                            || (curr + shift >= n && prev + shift >= n));
                    tempRank[curr] = tempRank[prev] + (same ? 0 : 1);
                }
                System.arraycopy(tempRank, 0, rank, 0, n);
                if (rank[sa[n - 1]] == n - 1) break;
            }

            int[] result = new int[n];
            for (int i = 0; i < n; i++) result[i] = sa[i];
            return result;
        }

        /** Kasai's algorithm to compute LCP in O(n). */
        private static int[] buildLCP(String s, int[] sa) {
            int n = s.length();
            int[] rank = new int[n];
            for (int i = 0; i < n; i++) rank[sa[i]] = i;

            int[] lcp = new int[n - 1];
            int h = 0;

            for (int i = 0; i < n; i++) {
                if (rank[i] > 0) {
                    int j = sa[rank[i] - 1];
                    while (i + h < n && j + h < n && s.charAt(i + h) == s.charAt(j + h)) {
                        h++;
                    }
                    lcp[rank[i] - 1] = h;
                    if (h > 0) h--;
                }
            }

            return lcp;
        }

        /** Computes total count of distinct substrings in O(N). */
        public long countDistinctSubstrings() {
            long n = s.length();
            long total = n * (n + 1) / 2;
            for (int val : lcp) total -= val;
            return total;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Suffix Array & Kasai's LCP Demonstration ===");

        String str = "banana";
        SuffixArray sa = new SuffixArray(str);

        System.out.println("String: " + str);
        System.out.println("Suffix Array (SA): " + Arrays.toString(sa.sa));
        System.out.println("LCP Array:         " + Arrays.toString(sa.lcp));

        System.out.println("\nSorted Suffixes:");
        for (int i = 0; i < str.length(); i++) {
            System.out.printf("  sa[%d] = %d : %s%n", i, sa.sa[i], str.substring(sa.sa[i]));
        }

        System.out.println("\nTotal distinct substrings: " + sa.countDistinctSubstrings() + " (Expected: 15 for 'banana')");
    }
}
