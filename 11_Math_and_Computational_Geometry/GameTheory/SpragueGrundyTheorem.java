/*
 * Learning perspective for SpragueGrundyTheorem
 *
 * 1. Core idea:
 *    This class lets us analyse impartial games (two players, same moves for both, last player to move wins).
 *    The Sprague-Grundy theorem says every game position s is equivalent to a single Nim pile of size
 *    G(s) = mex { G(s') : s -> s' }, where mex is the Minimum EXcluded value (smallest non-negative integer
 *    not among reachable values) - implemented directly in mex(). The killer application is that a sum of
 *    independent games is decided by XOR: combine each subgame's Grundy value with XOR (isWinningNim does this
 *    for Nim piles directly), and a position is winning for the first player iff the XOR is non-zero.
 *
 * 2. Why it matters:
 *    - Without the theorem, combinatorial games are solved by search; with it, a whole game decomposes into
 *      O(subgames * states) computation of Grundy numbers.
 *    - Nim, subtraction games, and countless contest games become simple XOR checks - and the pattern is reusable:
 *      compute Grundy per state, XOR results, and immediately answer "who wins".
 *
 * 3. How the code runs (follow main):
 *    - Part 1: main picks piles {3, 4, 5} and XORs them (3^4^5 = 2 != 0), then isWinningNim returns true -
 *      the classic N-position (first player wins).
 *    - Part 2: computeGrundySubtractionGame(10, {1,2,3}) builds grundy[0..10]:
 *        * grundy[0] = 0 (terminal losing position; no moves available).
 *        * For each i (1..10) it collects, in a HashSet, the Grundy value of every reachable pile i - move;
 *          then grundy[i] = mex(transitions), i.e. the smallest value not reachable.
 *        * Because allowed moves are {1,2,3}, the values repeat mod 4: 0,1,2,3 repeating, which the printed
 *          array shows: [0, 1, 2, 3, 0, 1, 2, 3, 0, 1, 2].
 *    - main prints both demo outputs back to back.
 *
 * 4. Time & space complexity:
 *    - Computing Grundy values is O(states * moves) with O(states) space (plus the HashSet per state at O(moves)
 *      time); checking winning positions via XOR is O(piles) time and O(1) space.
 */

import java.util.*;

/**
 * Sprague-Grundy Theorem and Impartial Combinatorial Games (Nim Games).
 *
 * <h2>1. Bouton's Theorem for Nim</h2>
 * In a game of Nim with pile sizes $p_1, p_2, \dots, p_k$:
 * <ul>
 *   <li>The <b>Nim-Sum</b> is the bitwise XOR sum: $S = p_1 \oplus p_2 \oplus \dots \oplus p_k$.</li>
 *   <li><b>Winning Position (N-position):</b> $S \neq 0$ (first player can force a win).</li>
 *   <li><b>Losing Position (P-position):</b> $S = 0$ (second player can force a win).</li>
 * </ul>
 *
 * <h2>2. Sprague-Grundy Theorem</h2>
 * Any impartial game played under normal play convention is equivalent to a single Nim pile of size $G(s)$ (its <b>Grundy value / nim-value</b>):
 * <pre>
 *   G(s) = \text{mex}\{ G(s') : s \to s' \}
 * </pre>
 * where $\text{mex}(S)$ is the Minimum Excluded Value (the smallest non-negative integer not in set $S$).
 * For independent subgames $G = G_1 + G_2 + \dots + G_k$, the total Grundy value is $G(s) = G_1(s_1) \oplus G_2(s_2) \dots \oplus G_k(s_k)$.
 */
public class SpragueGrundyTheorem {

    /** Computes MEX (Minimum Excluded Value) of a set of non-negative integers. */
    public static int mex(Set<Integer> set) {
        int m = 0;
        while (set.contains(m)) {
            m++;
        }
        return m;
    }

    /**
     * Example: Subtraction Game where players can remove 1, 2, or 3 coins from a pile.
     * Computes Grundy values up to N.
     */
    public static int[] computeGrundySubtractionGame(int maxN, int[] allowedMoves) {
        int[] grundy = new int[maxN + 1];
        grundy[0] = 0; // Terminal losing position

        for (int i = 1; i <= maxN; i++) {
            Set<Integer> transitions = new HashSet<>();
            for (int move : allowedMoves) {
                if (i - move >= 0) {
                    transitions.add(grundy[i - move]);
                }
            }
            grundy[i] = mex(transitions);
        }
        return grundy;
    }

    /** Evaluates whether a multi-pile Nim game is a winning position for the first player. */
    public static boolean isWinningNim(int[] piles) {
        int nimSum = 0;
        for (int p : piles) nimSum ^= p;
        return nimSum != 0;
    }

    public static void main(String[] args) {
        System.out.println("=== Sprague-Grundy Theorem & Nim Demonstration ===");

        // 1. Classic Nim Game with piles [3, 4, 5]
        int[] piles = {3, 4, 5};
        int nimSum = 0;
        for (int p : piles) nimSum ^= p;
        System.out.println("1. Nim Piles: " + Arrays.toString(piles));
        System.out.printf("   Nim-Sum (3 XOR 4 XOR 5) = %d -> First player win? %b (Expected: true)%n",
                nimSum, isWinningNim(piles));

        // 2. Subtraction Game (moves: 1, 2, 3) -> Grundy values repeat modulo 4: 0, 1, 2, 3, 0, 1, 2, 3...
        int[] moves = {1, 2, 3};
        int[] grundy = computeGrundySubtractionGame(10, moves);
        System.out.println("\n2. Subtraction Game (moves {1,2,3}) Grundy Values [0..10]:");
        System.out.println("   " + Arrays.toString(grundy));
    }
}
