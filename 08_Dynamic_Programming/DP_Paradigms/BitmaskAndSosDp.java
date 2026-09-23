import java.util.Arrays;

/*
 * Learning perspective for BitmaskAndSosDp
 *
 * 1. Core idea:
 *    A bitmask is just an integer whose bits encode a subset: bit i = 1 means item i
 *    is in the set, so with n items there are 2^n masks. Two patterns are shown.
 *    - SOS DP (sum over submasks): given an array A[mask] for every subset, it builds
 *      sos[mask] = sum of A[sub] over all sub ⊆ mask. For each bit position it adds
 *      A[mask ^ (1<<bit)] (the mask without that bit) into sos[mask], so every
 *      submask's contribution propagates to all of its supersets with O(n * 2^n) work.
 *    - Assignment DP: dp[mask] = minimum total cost after the tasks in mask have
 *      been assigned. The worker doing the next task is always
 *      Integer.bitCount(mask) because workers are processed in order; assigning an
 *      unset bit 'task' gives the transition
 *      dp[mask | (1<<task)] = min(dp[...], dp[mask] + costMatrix[worker][task]).
 *
 * 2. Why it matters:
 *    Brute-forcing all 2^n subsets with an inner scan per subset is O(n * 2^n) (or
 *    worse, 3^n when enumerating submasks directly). SOS turns the very common
 *    "for every mask sum all its submasks" primitive into exactly O(n * 2^n) with
 *    three short loops, and the bitmask assignment DP solves the classic linear
 *    assignment problem in O(n * 2^n). Both are foundations for TSP, partitioning,
 *    matroid and subset-aggregation problems in competitive programming.
 *
 * 3. How the code runs:
 *    - sumOverSubsets clones A into sos as the base state. For bit = 0..n-1 it
 *      iterates every mask; whenever mask has that bit set it adds sos[mask ^
 *      (1<<bit)]. The bit-by-bit ordering (not mask-by-mask) is what guarantees each
 *      submask is counted exactly once into its superset; in the demo, n = 3 gives
 *      sos[7] = 1+2+4+8+16+32+64+128 = 255, the total sum.
 *    - minCostAssignment seeds dp[0] = 0 with everything else +INF so unreachable
 *      masks are skipped. For each reachable mask, worker = popcount(mask), and
 *      every free task is tried, relaxing dp of the next mask. After all masks,
 *      dp[totalMasks - 1] (all tasks assigned) is the minimum total assignment cost;
 *      the demo prints it for a 3x3 cost matrix.
 *
 * 4. Time & space complexity:
 *    - SOS DP: O(n * 2^n) time, O(2^n) space.
 *    - Assignment DP: O(n * 2^n) transitions, O(2^n) dp storage.
 */
public class BitmaskAndSosDp {

    /**
     * SOS DP: sum over all submasks.
     *
     * Let A[mask] be some value for each subset mask.
     * We want:
     *     sos[mask] = sum of A[submask] for all submask ⊆ mask
     *
     * This is done in O(n * 2^n) time.
     *
     * Intuition:
     * - For each bit position i, if the current mask contains bit i,
     *   then we include the value from the smaller subset without that bit.
     * - This is a classic subset DP trick.
     */
    public static long[] sumOverSubsets(long[] A, int n) {
        int totalMasks = 1 << n;    // total number of masks: 2^n
        long[] sos = A.clone();     // start with the original values as the base state

        for (int bit = 0; bit < n; bit++) {
            // Traverse every subset which has bit 'bit' set.
            // When a mask contains a bit, we can extend the sum from a smaller mask.
            for (int mask = 0; mask < totalMasks; mask++) {
                if ((mask & (1 << bit)) != 0) {
                    // Example: if mask = 1011, then mask ^ (1<<bit) removes the bit.
                    // So we add the value of the smaller subset to the current one.
                    sos[mask] += sos[mask ^ (1 << bit)];
                }
            }
        }
        return sos;
    }

    /**
     * Assignment DP through bitmask.
     *
     * A common pattern in assignment problems:
     * - mask = set of tasks already assigned
     * - worker = number of assigned tasks = popcount(mask)
     * - If a task is still free, assign it to the current worker
     *
     * This yields O(n * 2^n) transitions.
     */
    public static long minCostAssignment(long[][] costMatrix) {
        int n = costMatrix.length;          // number of workers and tasks
        int totalMasks = 1 << n;           // each mask describes assigned tasks
        long[] dp = new long[totalMasks];
        Arrays.fill(dp, Long.MAX_VALUE / 2);
        dp[0] = 0;                        // before assigning anything, cost is zero

        for (int mask = 0; mask < totalMasks; mask++) {
            if (dp[mask] >= Long.MAX_VALUE / 2) {
                continue; // this state is unreachable
            }

            int worker = Integer.bitCount(mask);  // how many tasks already assigned
            if (worker >= n) {
                continue; // we have assigned all workers; no more tasks left
            }

            for (int task = 0; task < n; task++) {
                if ((mask & (1 << task)) == 0) {
                    // task is still unassigned, so assign it to the current worker
                    int nextMask = mask | (1 << task);
                    dp[nextMask] = Math.min(
                        dp[nextMask],
                        dp[mask] + costMatrix[worker][task]
                    );
                }
            }
        }

        return dp[totalMasks - 1];
    }

    public static void main(String[] args) {
        System.out.println("=== Bitmask & SOS DP Demonstration ===");

        // --- Example 1: SOS DP ---
        int n = 3;
        long[] A = {1, 2, 4, 8, 16, 32, 64, 128};
        long[] sos = sumOverSubsets(A, n);

        System.out.println("Input array A: " + Arrays.toString(A));
        System.out.println("SOS DP result: " + Arrays.toString(sos));

        // Mask 7 is binary 111. It represents all first 3 items together.
        // Therefore, the sum over all subset contributions is the total sum.
        long expectedTotal = 1 + 2 + 4 + 8 + 16 + 32 + 64 + 128;
        System.out.println("SOS for mask 7: " + sos[7] + " (expected: " + expectedTotal + ")");

        // --- Example 2: Assignment DP ---
        // We assign each worker to one distinct task.
        // The cost matrix says: cost[worker][task]
        long[][] cost = {
            {1, 2, 3},
            {4, 5, 6},
            {7, 8, 9}
        };

        long minCost = minCostAssignment(cost);
        System.out.println("Minimum assignment cost: " + minCost);
    }
}

