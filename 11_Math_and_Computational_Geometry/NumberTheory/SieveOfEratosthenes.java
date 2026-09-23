/*
 * Learning perspective for SieveOfEratosthenes
 *
 * 1. Core idea:
 *    Three ways to find primes more cheaply than trial division. The nested LinearSieve class is an Euler
 *    (linear) sieve: one pass over i = 2..n produces spf[] (Smallest Prime Factor) and primes[] in strictly
 *    O(N) time because every composite i * p is marked exactly once, by its smallest prime factor p (the loop
 *    breaks as soon as p > spf[i]). That spf[] array doubles as a fast factoriser: factorize(x) repeatedly
 *    reads spf[x] and divides x by it, extracting the prime factors of x in O(log x) steps. segmentedSieve(L, R)
 *    computes primes in a huge interval [L, R] using only primes up to sqrt(R) to strike multiples inside the
 *    range, which keeps the memory small (only the range is stored).
 *
 * 2. Why it matters:
 *    - Naive primality by trial division is O(N * sqrt(N)) for all primes up to N; the classic sieve is
 *      O(N log log N) and the linear sieve is exactly O(N), making them the standard precomputation for contest
 *      number theory and for factoring / totient tables in low-level maths code.
 *    - Segmented sieving handles astronomically large ranges, which a normal up-to-R sieve's memory cannot.
 *
 * 3. How the code runs (follow main):
 *    - main builds LinearSieve(100), which fills spf and primes up to 100; it prints the count and the list of
 *      primes (25 primes).
 *    - factorize(84) loops: spf[84]=2 -> 84/2=42, spf[42]=2 -> 21, spf[21]=3 -> 7, spf[7]=7 -> 1, giving the
 *      factor list [2, 2, 3, 7] and printing it as an O(log x) factorisation demo.
 *    - segmentedSieve(1e9, 1e9+50): first it sieves small primes up to sqrt(1e9+50) ~ 31623 with the classic
 *      marking loop (j = i*i; j <= lim; j += i), collecting primes; then for each small prime p it computes the
 *      first multiple start >= L (max(p*p, ceil(L/p)*p)) and marks every multiple within [L, R] as composite in
 *      isPrimeRange; finally it unmarks 1 (if L == 1). main prints the surviving primes in the range.
 *
 * 4. Time & space complexity:
 *    - Linear sieve: O(N) time, O(N) space. Segmented sieve over [L, R]: O((R-L+1) log log R) plus the small-primes
 *      work, with O(sqrt(R) + (R-L+1)) space.
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Prime Sieves and Fast Prime Factorization.
 *
 * <h2>1. Standard Sieve of Eratosthenes</h2>
 * <ul>
 *   <li>Finds all primes up to $N$ in $\Theta(N \log \log N)$ time.</li>
 * </ul>
 *
 * <h2>2. Linear / Euler Sieve & Smallest Prime Factor (SPF)</h2>
 * <ul>
 *   <li>Each composite number is visited <b>exactly once</b> by its smallest prime factor in $\Theta(N)$ strictly linear time.</li>
 *   <li>Enables prime factorization of any query integer $x \le N$ in $O(\log x)$ time!</li>
 * </ul>
 *
 * <h2>3. Segmented Sieve for Range $[L, R]$</h2>
 * <ul>
 *   <li>Finds primes in interval $[L, R]$ (up to $R \le 10^{12}, R - L \le 10^6$) in $O((R - L + 1) \log \log R)$ time.</li>
 * </ul>
 */
public class SieveOfEratosthenes {

    /** 1. Linear (Euler) Sieve computing all primes and SPF (Smallest Prime Factor) in O(N). */
    public static class LinearSieve {
        public final int[] spf;
        public final List<Integer> primes;

        public LinearSieve(int n) {
            this.spf = new int[n + 1];
            this.primes = new ArrayList<>();

            for (int i = 2; i <= n; i++) {
                if (spf[i] == 0) {
                    spf[i] = i;
                    primes.add(i);
                }
                for (int p : primes) {
                    if (p > spf[i] || (long) i * p > n) break;
                    spf[i * p] = p;
                }
            }
        }

        /** Returns prime factorization in O(log x). */
        public List<Integer> factorize(int x) {
            List<Integer> factors = new ArrayList<>();
            while (x > 1) {
                factors.add(spf[x]);
                x /= spf[x];
            }
            return factors;
        }
    }

    /** 2. Segmented Sieve: finds all primes in range [L, R]. */
    public static List<Long> segmentedSieve(long L, long R) {
        long lim = (long) Math.sqrt(R);
        boolean[] isPrimeSmall = new boolean[(int) lim + 1];
        Arrays.fill(isPrimeSmall, true);
        List<Long> smallPrimes = new ArrayList<>();

        for (long i = 2; i <= lim; i++) {
            if (isPrimeSmall[(int) i]) {
                smallPrimes.add(i);
                for (long j = i * i; j <= lim; j += i) {
                    isPrimeSmall[(int) j] = false;
                }
            }
        }

        int range = (int) (R - L + 1);
        boolean[] isPrimeRange = new boolean[range];
        Arrays.fill(isPrimeRange, true);

        for (long p : smallPrimes) {
            long start = Math.max(p * p, ((L + p - 1) / p) * p);
            for (long j = start; j <= R; j += p) {
                isPrimeRange[(int) (j - L)] = false;
            }
        }

        if (L == 1 && range > 0) isPrimeRange[0] = false;

        List<Long> primes = new ArrayList<>();
        for (int i = 0; i < range; i++) {
            if (isPrimeRange[i]) primes.add(L + i);
        }
        return primes;
    }

    public static void main(String[] args) {
        System.out.println("=== Prime Sieves & Fast Factorization Demonstration ===");

        int n = 100;
        LinearSieve sieve = new LinearSieve(n);
        System.out.printf("1. Number of primes <= %d: %d%n", n, sieve.primes.size());
        System.out.println("   Primes: " + sieve.primes);

        int query = 84;
        System.out.printf("\n2. Fast Factorization of %d in O(log N): %s%n", query, sieve.factorize(query));

        long L = 1000000000L, R = 1000000050L;
        List<Long> segPrimes = segmentedSieve(L, R);
        System.out.printf("\n3. Primes in massive range [%d, %d]: %s%n", L, R, segPrimes);
    }
}
