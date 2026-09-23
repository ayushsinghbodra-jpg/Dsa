/*
 * Learning perspective for ExtendedEuclideanAndCrt
 *
 * 1. Core idea:
 *    Three number-theory workhorses in one class. extGcd(a, b) runs the Euclidean recursion and, on the way
 *    back up, converts coefficients of (b, a mod b) into (x, y) with a*x + b*y = gcd(a, b) (Bezout's identity):
 *    at each level x = next.y, y = next.x - (a / b) * next.y. modInverse(a, m) calls extGcd and, when
 *    gcd == 1, returns the inverse as (x mod m + m) mod m. chineseRemainderTheorem(r, m) merges pairwise-coprime
 *    congruences x = r[i] mod m[i] using the product formula: for each i, weight pp = M / m[i], and the term
 *    r[i] * pp * (pp^{-1} mod m[i]) is added to the running result so x collapses to r[i] exactly mod m[i].
 *
 * 2. Why it matters:
 *    - Modular inverses are needed for division under a modulus (modular combinatorics, hashing, and in
 *      algorithms like the FFT/CRT below). CRT turns one hard problem into several small coprime ones, used in
 *      big-integer arithmetic, error-correcting codes, and dividing-and-conquering convolutions mod large primes.
 *    - Without extGcd, computing a modular inverse would require trial search; this runs in O(log(min(a, b))).
 *
 * 3. How the code runs (follow main):
 *    - main calls extGcd(35, 15): recursion goes 35,15 -> 15,5 -> 5,0 (base case returns gcd 5, x=1, y=0), then
 *      unrolls to build x = 0, y = 1 - (15/5)*0 ... finally (x, y) = (1, -2) with 35*1 + 15*(-2) = 5 = gcd, which
 *      main prints and verifies by arithmetic.
 *    - modInverse(3, 1e9+7): gcd is 1, so the inverse is extGcd's x mapped into [0, m); the demo then prints
 *      3 * inv mod m = 1 to confirm.
 *    - chineseRemainderTheorem with remainders {2,3,2} and moduli {3,5,7}: prod = 105; for each i it computes
 *      pp = prod / m[i] (35, 21, 15), finds inv of each pp modulo m[i], accumulates r[i]*pp*inv into result, and
 *      finally returns (result + prod) % prod = 23, matching x = 2 mod 3, 3 mod 5, 2 mod 7.
 *
 * 4. Time & space complexity:
 *    - extGcd / modInverse run in O(log(min(a, b))); CRT is O(N) inversions = O(N log M) time. Space is O(1)
 *      besides the output and the input arrays.
 */

import java.util.Arrays;

/**
 * Extended Euclidean Algorithm, Modular Multiplicative Inverse, and Chinese Remainder Theorem (CRT).
 *
 * <h2>1. Extended Euclidean Algorithm (B&eacute;zout's Identity)</h2>
 * <ul>
 *   <li>Finds integers $x, y$ satisfying $a \cdot x + b \cdot y = \gcd(a, b)$ in $\Theta(\log(\min(a, b)))$ time.</li>
 * </ul>
 *
 * <h2>2. Modular Multiplicative Inverse</h2>
 * <ul>
 *   <li>$a^{-1} \pmod m$ exists &iff; $\gcd(a, m) = 1$. Computed via Extended GCD as $(x \pmod m + m) \pmod m$.</li>
 * </ul>
 *
 * <h2>3. Chinese Remainder Theorem (CRT)</h2>
 * <ul>
 *   <li>Solves system of congruences $x \equiv r_i \pmod{m_i}$ where moduli $m_i$ are pairwise coprime.</li>
 * </ul>
 */
public class ExtendedEuclideanAndCrt {

    public static class ExtGCDResult {
        public final long gcd, x, y;
        public ExtGCDResult(long gcd, long x, long y) { this.gcd = gcd; this.x = x; this.y = y; }
    }

    /** 1. Extended Euclidean Algorithm: ax + by = gcd(a, b). */
    public static ExtGCDResult extGcd(long a, long b) {
        if (b == 0) {
            return new ExtGCDResult(a, 1, 0);
        }
        ExtGCDResult next = extGcd(b, a % b);
        long x = next.y;
        long y = next.x - (a / b) * next.y;
        return new ExtGCDResult(next.gcd, x, y);
    }

    /** 2. Modular Multiplicative Inverse: a^-1 mod m. Returns -1 if inverse does not exist. */
    public static long modInverse(long a, long m) {
        ExtGCDResult res = extGcd(a, m);
        if (res.gcd != 1) return -1; // No inverse if gcd(a, m) != 1
        return (res.x % m + m) % m;
    }

    /** 3. Chinese Remainder Theorem (CRT) for pairwise coprime moduli. */
    public static long chineseRemainderTheorem(long[] r, long[] m) {
        int n = r.length;
        long prod = 1;
        for (long mod : m) prod *= mod;

        long result = 0;
        for (int i = 0; i < n; i++) {
            long pp = prod / m[i];
            long inv = modInverse(pp, m[i]);
            result = (result + (r[i] * pp % prod) * inv) % prod;
        }

        return (result + prod) % prod;
    }

    public static void main(String[] args) {
        System.out.println("=== Extended Euclidean & CRT Demonstration ===");

        long a = 35, b = 15;
        ExtGCDResult ext = extGcd(a, b);
        System.out.printf("1. ExtGCD(%d, %d): gcd = %d, x = %d, y = %d -> %d*(%d) + %d*(%d) = %d%n",
                a, b, ext.gcd, ext.x, ext.y, a, ext.x, b, ext.y, a * ext.x + b * ext.y);

        long mod = 1_000_000_007L;
        long inv = modInverse(3, mod);
        System.out.printf("2. 3^-1 mod %d = %d -> (3 * %d) mod %d = %d%n",
                mod, inv, inv, mod, (3 * inv) % mod);

        // System of congruences:
        // x = 2 mod 3
        // x = 3 mod 5
        // x = 2 mod 7
        long[] remainders = {2, 3, 2};
        long[] moduli = {3, 5, 7};
        long crtSolution = chineseRemainderTheorem(remainders, moduli);
        System.out.printf("3. CRT Solution to x = 2 (mod 3), x = 3 (mod 5), x = 2 (mod 7): x = %d (Expected: 23)%n", crtSolution);
    }
}
