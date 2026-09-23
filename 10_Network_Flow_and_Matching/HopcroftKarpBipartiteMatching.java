/*
 * Learning perspective for HopcroftKarpBipartiteMatching
 *
 * 1. Core idea:
 *    The problem is maximum cardinality matching on a bipartite graph (U on the left, V on the right).
 *    The HopcroftKarp class stores adj[u] (neighbors in V), pairU[u] (left vertex matched to u), and
 *    pairV[v] (right vertex matched to v); a 0 entry means "free". Matching is grown by finding
 *    augmenting paths that start and end on free vertices and alternate unmatched/matched edges.
 *    Two phases alternate inside maxMatching():
 *      - bfs() measures the shortest augmenting-path length: free U vertices get dist 0, movement goes
 *        u -> v over any edge, then v -> matched u via pairV[v]. dist[0] tracks the distance to the dummy
 *        free target, i.e. the length of the shortest augmenting path.
 *      - dfs(u) walks only edges that advance dist by exactly 1; when it reaches a free v (dfs(pairV[v])
 *        returns true), it flips the matching by setting pairV[v] = u and pairU[u] = v.
 *
 * 2. Why it matters:
 *    - A naive augmenting-path search is O(V * E); Hopcroft-Karp finds O(sqrt(V)) vertex-disjoint
 *      shortest augmenting paths per BFS phase, giving O(E * sqrt(V)) overall - the fastest known bound
 *      for general bipartite maximum matching.
 *    - Maximum matching is the engine behind assignment, job scheduling, and (via Konig's theorem)
 *      minimum vertex cover on bipartite graphs, so it appears constantly in interviews and contests.
 *
 * 3. How the code runs (follow maxMatching() in main):
 *    - main creates a 4x4 applicant/job graph and wires 7 allowed edges, then calls maxMatching().
 *    - bfs() seeds the queue with every free applicant (pairU[u] == 0, dist 0) and expands in levels:
 *      from applicant u, each job v is visited and its matched owner pairV[v] is queued with
 *      dist + 1. dist[0] stays MAX until a free job is reachable - its value is the shortest path length.
 *    - If bfs() returns false (dist[0] == MAX), no augmenting path exists and the loop stops.
 *    - Otherwise dfs(u) is tried for each free u. It recurses u -> v -> pairV[v]... requiring
 *      dist[pairV[v]] == dist[u] + 1, and on success rewires pairV[v] = u, pairU[u] = v, returning true.
 *      Every successful dfs increments the matching count by exactly one (a new free applicant and job
 *      become matched). Failed dfs calls mark dist[u] = MAX so they are not retried this phase.
 *    - The outer loop repeats until a BFS phase finds no augmenting path; maxMatching() returns the count,
 *      and getPairU() lets main print each applicant -> job match (expected total 4).
 *
 * 4. Time & space complexity:
 *    - O(E * sqrt(V)) time; O(V + E) space for adj, pairU, pairV, and dist (all arrays length ~V).
 */

import java.util.*;

/**
 * Hopcroft-Karp Algorithm for Maximum Cardinality Bipartite Matching.
 *
 * <h2>Core Concept & Invariant</h2>
 * Finds the maximum number of disjoint edges in a bipartite graph $G = (U \cup V, E)$.
 *
 * <h3>Mechanism:</h3>
 * <ol>
 *   <li><b>BFS Phase:</b> Finds the length of the shortest augmenting paths and builds alternating level layers.</li>
 *   <li><b>DFS Phase:</b> Finds a maximal set of vertex-disjoint augmenting paths of that shortest length simultaneously.</li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time Complexity:</b> &Theta;(E &radic;V) - significantly faster than standard augmenting path O(V &times; E).</li>
 *   <li><b>Space Complexity:</b> &Theta;(V + E).</li>
 * </ul>
 */
public class HopcroftKarpBipartiteMatching {

    public static class HopcroftKarp {
        private final int nU, nV;
        private final List<List<Integer>> adj;
        private final int[] pairU, pairV, dist;

        public HopcroftKarp(int nU, int nV) {
            this.nU = nU;
            this.nV = nV;
            this.adj = new ArrayList<>(nU + 1);
            for (int i = 0; i <= nU; i++) adj.add(new ArrayList<>());
            this.pairU = new int[nU + 1];
            this.pairV = new int[nV + 1];
            this.dist = new int[nU + 1];
        }

        /** Adds undirected edge between u in U (1-indexed) and v in V (1-indexed). */
        public void addEdge(int u, int v) {
            adj.get(u).add(v);
        }

        private boolean bfs() {
            Queue<Integer> queue = new ArrayDeque<>();
            for (int u = 1; u <= nU; u++) {
                if (pairU[u] == 0) {
                    dist[u] = 0;
                    queue.offer(u);
                } else {
                    dist[u] = Integer.MAX_VALUE;
                }
            }
            dist[0] = Integer.MAX_VALUE;

            while (!queue.isEmpty()) {
                int u = queue.poll();
                if (dist[u] < dist[0]) {
                    for (int v : adj.get(u)) {
                        if (dist[pairV[v]] == Integer.MAX_VALUE) {
                            dist[pairV[v]] = dist[u] + 1;
                            queue.offer(pairV[v]);
                        }
                    }
                }
            }

            return dist[0] != Integer.MAX_VALUE;
        }

        private boolean dfs(int u) {
            if (u != 0) {
                for (int v : adj.get(u)) {
                    if (dist[pairV[v]] == dist[u] + 1) {
                        if (dfs(pairV[v])) {
                            pairV[v] = u;
                            pairU[u] = v;
                            return true;
                        }
                    }
                }
                dist[u] = Integer.MAX_VALUE;
                return false;
            }
            return true;
        }

        /** Computes maximum bipartite matching size. */
        public int maxMatching() {
            int matching = 0;
            while (bfs()) {
                for (int u = 1; u <= nU; u++) {
                    if (pairU[u] == 0 && dfs(u)) {
                        matching++;
                    }
                }
            }
            return matching;
        }

        public int[] getPairU() {
            return pairU;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Hopcroft-Karp Maximum Bipartite Matching Demonstration ===");

        // 4 applicants (U: 1..4), 4 jobs (V: 1..4)
        // Applicant 1 can do Job 1, 2
        // Applicant 2 can do Job 1
        // Applicant 3 can do Job 2, 3
        // Applicant 4 can do Job 3, 4
        HopcroftKarp hk = new HopcroftKarp(4, 4);
        hk.addEdge(1, 1); hk.addEdge(1, 2);
        hk.addEdge(2, 1);
        hk.addEdge(3, 2); hk.addEdge(3, 3);
        hk.addEdge(4, 3); hk.addEdge(4, 4);

        int maxMatch = hk.maxMatching();
        System.out.println("1. Maximum Matching Size: " + maxMatch + " (Expected: 4)");

        int[] pairs = hk.getPairU();
        System.out.println("2. Matchings (Applicant -> Job):");
        for (int u = 1; u <= 4; u++) {
            System.out.printf("   Applicant %d -> Job %d%n", u, pairs[u]);
        }
    }
}
