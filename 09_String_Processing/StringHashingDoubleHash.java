/*
 * Learning perspective for StringHashingDoubleHash
 *
 * 1. Core idea:
 *    A rolling polynomial hash maps any substring s[l..r] to a number so equal substrings can be
 *    compared in O(1) instead of O(length). The constructor builds two prefix-sum arrays, pref1 and
 *    pref2, where pref[i] = hash of s[0..i-1] = sum of (char - 'a' + 1) * base^position, plus two
 *    power arrays pow[i] = base^i. Every hash is taken mod a large prime. getSubstringHash extracts
 *    s[l..r] with the formula (pref[r+1] - pref[l] * pow[r-l+1]) % MOD: it "subtracts" the leading
 *    part scaled by the right power, then combines the two moduli (h1 << 32 | h2) into one 64-bit id.
 *
 * 2. Why it matters:
 *    Comparing or finding substrings normally costs O(length) each, so naive "does substring A
 *    equal substring B" over many queries is O(n * len). With hashes, equality is a single number
 *    comparison in O(1) after an O(n) precompute. Because any single hash can collide, two
 *    independent primes (10^9+7 and 10^9+9) and bases (31, 37) lower the collision chance to about
 *    10^-18, making false "equals" effectively impossible. Used in plagiarism checks, rolling
 *    hash pattern matching, and string comparison problems.
 *
 * 3. How the code runs:
 *    - Constructor: pow1[0] = pow2[0] = 1. For i in 0..n-1, fold the next char into both prefix
 *      hashes (pref[i+1] = pref[i] * base + c) and build both powers (pow[i+1] = pow[i] * base),
 *      all in mod space.
 *    - getSubstringHash(l, r): len = r - l + 1. h1 = pref1[r+1] - pref1[l] * pow1[len]. The
 *      multiplication shifts the prefix "ahead" so subtracting cancels the characters before l; the
 *      + MOD1 % MOD1 keeps the result non-negative. Repeat for h2, then return (h1 << 32) | h2.
 *    - equals(l1, r1, l2, r2): reject early if lengths differ, otherwise compare the two combined
 *      64-bit hashes. In main(), "abra" at [0..3] and [7..10] get the same hash => equal (true);
 *      "acad" vs "abra" differs => false.
 *
 * 4. Time & space complexity:
 *    Precomputation: O(n) time and O(n) space (four arrays of length n+1). Each substring hash
 *    or equality check: O(1). Space can matter in-memory; the double hash trades 2x space for a
 *    much lower collision chance.
 */

import java.util.Arrays;

/**
 * Polynomial Rolling Hash with Double Hashing.
 *
 * <h2>Core Concept & Invariant</h2>
 * Maps a string substring $s[l..r]$ to a pair of integer hashes modulo two large primes:
 * <pre>
 *   hash(s[0..k]) = &sum; s[i] &times; B^{k - i} &pmod; M
 * </pre>
 *
 * <h3>Double Hashing:</h3>
 * <ul>
 *   <li><b>Base 1:</b> 31, <b>Mod 1:</b> 1,000,000,007 ($10^9 + 7$)</li>
 *   <li><b>Base 2:</b> 37, <b>Mod 2:</b> 1,000,000,009 ($10^9 + 9$)</li>
 *   <li>Reduces collision probability to $1 / (M_1 \times M_2) \approx 10^{-18}$ (virtually impossible).</li>
 * </ul>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Precomputation:</b> &Theta;(n) time and space.</li>
 *   <li><b>Substring Hash Query $O(1)$:</b>
 *       <pre>
 *         hash(s[l..r]) = (pref[r + 1] - pref[l] &times; B^{r - l + 1}) &pmod; M
 *       </pre>
 *   </li>
 * </ul>
 */
public class StringHashingDoubleHash {

    private static final long MOD1 = 1_000_000_007L;
    private static final long MOD2 = 1_000_000_009L;
    private static final long BASE1 = 31L;
    private static final long BASE2 = 37L;

    public static class StringHash {
        private final long[] pref1, pref2;
        private final long[] pow1, pow2;

        public StringHash(String s) {
            int n = s.length();
            pref1 = new long[n + 1];
            pref2 = new long[n + 1];
            pow1 = new long[n + 1];
            pow2 = new long[n + 1];

            pow1[0] = 1;
            pow2[0] = 1;

            for (int i = 0; i < n; i++) {
                long c = s.charAt(i) - 'a' + 1;
                pref1[i + 1] = (pref1[i] * BASE1 + c) % MOD1;
                pref2[i + 1] = (pref2[i] * BASE2 + c) % MOD2;
                pow1[i + 1] = (pow1[i] * BASE1) % MOD1;
                pow2[i + 1] = (pow2[i] * BASE2) % MOD2;
            }
        }

        /** Returns combined 64-bit hash of substring s[l..r] (inclusive, 0-indexed) in O(1). */
        public long getSubstringHash(int l, int r) {
            long h1 = (pref1[r + 1] - (pref1[l] * pow1[r - l + 1]) % MOD1 + MOD1) % MOD1;
            long h2 = (pref2[r + 1] - (pref2[l] * pow2[r - l + 1]) % MOD2 + MOD2) % MOD2;
            return (h1 << 32) | h2;
        }

        /** Checks if substring s[l1..r1] equals substring s[l2..r2] in O(1). */
        public boolean equals(int l1, int r1, int l2, int r2) {
            if (r1 - l1 != r2 - l2) return false;
            return getSubstringHash(l1, r1) == getSubstringHash(l2, r2);
        }
    }

    public static void main(String[] args) {
        System.out.println("=== String Double Rolling Hash Demonstration ===");

        String s = "abracadabra";
        StringHash hasher = new StringHash(s);
        System.out.println("String: " + s);

        // Compare "abra" at index [0..3] and "abra" at index [7..10]
        long h1 = hasher.getSubstringHash(0, 3);
        long h2 = hasher.getSubstringHash(7, 10);
        System.out.printf("1. Hash of 'abra' at [0..3]: %d%n", h1);
        System.out.printf("   Hash of 'abra' at [7..10]: %d%n", h2);
        System.out.println("   Are substrings equal? " + hasher.equals(0, 3, 7, 10) + " (Expected: true)");

        // Compare "acad" at [3..6] vs "abra" at [0..3]
        System.out.println("2. Is 'acad' [3..6] == 'abra' [0..3]? " + hasher.equals(3, 6, 0, 3) + " (Expected: false)");
    }
}
