/*
 * Learning perspective for MatrixExponentiation
 *
 * 1. Core idea:
 *    Raising a square matrix to a power modulo MOD is the fast (logarithmic) way to run linear recurrences.
 *    power(A, exp) uses binary exponentiation: result starts as the identity matrix, base as A; each bit of exp
 *    decides whether to fold base into result (exp & 1), and base is squared on every shift. The multiply
 *    routine computes C = A * B mod MOD with an i-k-j loop order so each term A[i][k] * B[k][j] is added once;
 *    skipping zeros (A[i][k] == 0) keeps sparse matrices cheaper. fibonacci(n) encodes the recurrence
 *    F(n) = F(n-1) + F(n-2) as the 2x2 matrix T = [[1,1],[1,0]]; the n-th Fibonacci number is just (T^(n-1))[0][0].
 *
 * 2. Why it matters:
 *    - Direct iterative Fibonacci is O(N); matrix exponentiation computes F(N) for N up to 10^18 in O(D^3 log N).
 *    - The pattern generalises to any linear recurrence (companion matrix) and to graph problems: (A^K)[i][j]
 *      counts walks of length exactly K between vertices i and j.
 *
 * 3. How the code runs (follow main / fibonacci):
 *    - main loops over testN {0,1,2,...,10^9} and calls fibonacci(n) for each.
 *    - fibonacci(0) returns 0 directly. Otherwise T = [[1,1],[1,0]] is raised to (n-1) via power().
 *    - Inside power(T, exp): result = identity 2x2, base = T; e.g. for exp = 10^9 (binary 111011...), each loop
 *      iteration takes one bit: multiply result by base when the bit is set, then square base (base = base * base
 *      mod MOD), and shift exp right. After ~log2(exp) iterations result = T^(n-1) mod MOD.
 *    - fibonacci returns Tn[0][0]; main prints F(n) mod 1e9+7 for each test value, including the huge 10^9 case
 *      in O(log N) time.
 *
 * 4. Time & space complexity:
 *    - O(D^3 log K) per exponentiation (D x D multiplication repeated log K times); space is O(D^2) per matrix.
 */

import java.util.Arrays;

/**
 * Fast Matrix Exponentiation (Linear Recurrences & Graph Path Counting).
 *
 * <h2>Core Concept & Invariant</h2>
 * Binary matrix exponentiation computes $M^K \pmod{\text{MOD}}$ in $\Theta(D^3 \log K)$ time
 * where $D$ is the matrix dimension.
 *
 * <h3>Key Applications:</h3>
 * <ol>
 *   <li><b>$N$-th Fibonacci Number:</b> $\begin{pmatrix} F_{n+1} \\ F_n \end{pmatrix} = \begin{pmatrix} 1 & 1 \\ 1 & 0 \end{pmatrix}^n \begin{pmatrix} 1 \\ 0 \end{pmatrix}$ in $O(\log N)$.</li>
 *   <li><b>General Linear Recurrences:</b> $f(n) = c_1 f(n-1) + c_2 f(n-2) + \dots + c_k f(n-k)$ via $k \times k$ companion matrix.</li>
 *   <li><b>Counting Paths of Length $K$ in Graphs:</b> $(A^K)_{i, j}$ equals the number of walks of length $K$ from $i$ to $j$.</li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time:</b> &Theta;(D^3 \log K)</li>
 *   <li><b>Space:</b> &Theta;(D^2)</li>
 * </ul>
 */
public class MatrixExponentiation {

    public static final long MOD = 1_000_000_007L;

    /** Multiplies two square matrices of dimension D x D modulo MOD. */
    public static long[][] multiply(long[][] A, long[][] B) {
        int n = A.length;
        long[][] C = new long[n][n];
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < n; k++) {
                if (A[i][k] == 0) continue;
                for (int j = 0; j < n; j++) {
                    C[i][j] = (C[i][j] + A[i][k] * B[k][j]) % MOD;
                }
            }
        }
        return C;
    }

    /** Computes A^power mod MOD in O(D^3 log power). */
    public static long[][] power(long[][] A, long exp) {
        int n = A.length;
        long[][] result = new long[n][n];
        for (int i = 0; i < n; i++) result[i][i] = 1; // Identity matrix

        long[][] base = A;
        while (exp > 0) {
            if ((exp & 1) != 0) {
                result = multiply(result, base);
            }
            base = multiply(base, base);
            exp >>= 1;
        }

        return result;
    }

    /** Computes N-th Fibonacci number in O(log N). F(0)=0, F(1)=1, F(2)=1, F(3)=2, ... */
    public static long fibonacci(long n) {
        if (n == 0) return 0;
        long[][] T = {
            {1, 1},
            {1, 0}
        };
        long[][] Tn = power(T, n - 1);
        return Tn[0][0];
    }

    public static void main(String[] args) {
        System.out.println("=== Matrix Exponentiation Demonstration ===");

        long[] testN = {0, 1, 2, 3, 4, 5, 10, 50, 1000000000L};
        for (long n : testN) {
            System.out.printf("Fibonacci(%d) mod 10^9+7 = %d%n", n, fibonacci(n));
        }
    }
}
