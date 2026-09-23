/*
 * Learning perspective for SqrtDecomposition
 *
 * 1. Core idea:
 *    The array is split into blocks of size blockSize = ceil(sqrt(n)). For every block
 *    we keep blockSum[b] (sum of the raw entries) and blockLazy[b] (pending additions
 *    not yet written into individual elements). A range operation splits into three
 *    pieces: the partial left block and the partial right block are touched
 *    element-by-element, while full blocks in between are handled in O(1) each by only
 *    adjusting blockSum and blockLazy. queryRangeSum adds arr[i] + blockLazy[b] for
 *    partial elements and blockSum[b] + blockLazy[b] * getBlockLength(b) for whole
 *    blocks.
 *
 * 2. Why it matters:
 *    Range updates and range-sum queries drop from O(n) naive to O(sqrt(n)) per op with
 *    O(n) build time - a simple-to-code middle ground between naive loops and segment
 *    trees. It fits problems with range additions plus sum queries at moderate
 *    constraints, and the same block idea is the foundation of Mo's algorithm.
 *
 * 3. Step-by-step walkthrough:
 *    - The constructor clones {1, 3, 5, 7, 9, 11, 13, 15, 17}: blockSize =
 *      ceil(sqrt(9)) = 3, so blocks are [1,3,5], [7,9,11], [13,15,17], and blockSum is
 *      filled by walking every index i and adding arr[i] into blockSum[i / blockSize].
 *    - rangeUpdate(2, 7, 10): startBlock = 0, endBlock = 2 differ. The left partial
 *      loop touches only index 2 (leftEnd = (0+1)*3 - 1 = 2), the middle loop adds 10 to
 *      blockLazy[1] (whole block [7,9,11]), and the right partial loop sweeps 6..7,
 *      updating arr[] and blockSum[2]. Elements of fully-lazy blocks stay unchanged in
 *      the arr[] array.
 *    - queryRangeSum(1, 5): partial block 0 scans indices 1..2 as arr[i] + blockLazy[0],
 *      full block 1 contributes blockSum[1] + blockLazy[1]*3, partial block 2 scans
 *      index 5 as arr[5] + blockLazy[2], totalling 75; [0..8] then yields 141.
 *
 * 4. Time & space complexity:
 *    - Build: O(n). Range update / range sum: O(sqrt(n)) each (at most two partial
 *      blocks of O(sqrt(n)) elements plus O(sqrt(n)) whole blocks).
 *    - Space: O(n) for arr and O(sqrt(n)) for blockSum/blockLazy.
 */

import java.util.Arrays;

/**
 * Square Root Decomposition (Sqrt Decomposition).
 *
 * <h2>Core Concept & Invariant</h2>
 * Sqrt Decomposition partitions an array of length {@code n} into blocks of size {@code B = ceil(sqrt(n))}.
 * Each block stores pre-aggregated information (e.g., sum, min, max, lazy update tags).
 *
 * <h2>Operations:</h2>
 * <ul>
 *   <li><b>Range Query [L, R]:</b>
 *     <ol>
 *       <li>Partial left block: scan elements individually (at most B elements).</li>
 *       <li>Full intermediate blocks: accumulate block summaries in O(1) per block (at most n/B blocks).</li>
 *       <li>Partial right block: scan elements individually (at most B elements).</li>
 *     </ol>
 *   </li>
 *   <li><b>Range Update [L, R] (+delta):</b>
 *     <ol>
 *       <li>Partial left block: update elements directly, recompute block sum.</li>
 *       <li>Full intermediate blocks: add delta to block lazy tag {@code lazy[b]} in O(1).</li>
 *       <li>Partial right block: update elements directly, recompute block sum.</li>
 *     </ol>
 *   </li>
 * </ul>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time per Query / Update:</b> O(&radic;n)</li>
 *   <li><b>Build Time:</b> &Theta;(n)</li>
 *   <li><b>Space Complexity:</b> &Theta;(n + &radic;n)</li>
 * </ul>
 */
public class SqrtDecomposition {

    private final long[] arr;
    private final long[] blockSum;
    private final long[] blockLazy;
    private final int blockSize;
    private final int n;

    public SqrtDecomposition(long[] input) {
        this.n = input.length;
        this.arr = input.clone();
        this.blockSize = (int) Math.ceil(Math.sqrt(n));
        int numBlocks = (n + blockSize - 1) / blockSize;

        this.blockSum = new long[numBlocks];
        this.blockLazy = new long[numBlocks];

        for (int i = 0; i < n; i++) {
            blockSum[i / blockSize] += arr[i];
        }
    }

    /** Adds delta to range [L, R] (inclusive, 0-indexed) in O(sqrt(n)) time. */
    public void rangeUpdate(int L, int R, long delta) {
        int startBlock = L / blockSize;
        int endBlock = R / blockSize;

        if (startBlock == endBlock) {
            for (int i = L; i <= R; i++) {
                arr[i] += delta;
                blockSum[startBlock] += delta;
            }
        } else {
            // Left partial block
            int leftEnd = (startBlock + 1) * blockSize - 1;
            for (int i = L; i <= leftEnd; i++) {
                arr[i] += delta;
                blockSum[startBlock] += delta;
            }

            // Intermediate full blocks
            for (int b = startBlock + 1; b < endBlock; b++) {
                blockLazy[b] += delta;
            }

            // Right partial block
            int rightStart = endBlock * blockSize;
            for (int i = rightStart; i <= R; i++) {
                arr[i] += delta;
                blockSum[endBlock] += delta;
            }
        }
    }

    /** Queries range sum in [L, R] (inclusive, 0-indexed) in O(sqrt(n)) time. */
    public long queryRangeSum(int L, int R) {
        long sum = 0;
        int startBlock = L / blockSize;
        int endBlock = R / blockSize;

        if (startBlock == endBlock) {
            for (int i = L; i <= R; i++) {
                sum += arr[i] + blockLazy[startBlock];
            }
        } else {
            // Left partial block
            int leftEnd = (startBlock + 1) * blockSize - 1;
            for (int i = L; i <= leftEnd; i++) {
                sum += arr[i] + blockLazy[startBlock];
            }

            // Intermediate full blocks
            for (int b = startBlock + 1; b < endBlock; b++) {
                sum += blockSum[b] + blockLazy[b] * getBlockLength(b);
            }

            // Right partial block
            int rightStart = endBlock * blockSize;
            for (int i = rightStart; i <= R; i++) {
                sum += arr[i] + blockLazy[endBlock];
            }
        }
        return sum;
    }

    private int getBlockLength(int b) {
        int start = b * blockSize;
        int end = Math.min(n, (b + 1) * blockSize);
        return Math.max(0, end - start);
    }

    public static void main(String[] args) {
        System.out.println("=== Sqrt Decomposition with Lazy Range Updates Demonstration ===");

        long[] values = {1, 3, 5, 7, 9, 11, 13, 15, 17};
        System.out.println("Original array: " + Arrays.toString(values));
        SqrtDecomposition sqrtDec = new SqrtDecomposition(values);

        System.out.println("1. Initial Range Sum [1..5] (3+5+7+9+11): " + sqrtDec.queryRangeSum(1, 5) + " (Expected: 35)");

        System.out.println("2. Adding +10 to range [2..7]...");
        sqrtDec.rangeUpdate(2, 7, 10);

        System.out.println("3. Range Sum [1..5] after update: " + sqrtDec.queryRangeSum(1, 5) + " (Expected: 75)");
        System.out.println("4. Range Sum [0..8] total: " + sqrtDec.queryRangeSum(0, 8) + " (Expected: 141)");
    }
}
