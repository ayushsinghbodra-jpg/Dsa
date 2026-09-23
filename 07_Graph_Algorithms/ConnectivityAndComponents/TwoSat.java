/*
 * Learning perspective for TwoSat
 *
 * 1. Core idea:
 *    2-SAT decides whether a boolean formula of "OR of two literals" clauses is satisfiable,
 *    and it does so by turning logic into graph theory. Each clause (u or v) becomes two
 *    implication edges in the TwoSatSolver.adj graph:
 *       ~u -> v   and   ~v -> u   ("if one literal is false, the other must be true").
 *    The formula is satisfiable iff no variable x and its negation ~x end up in the SAME
 *    strongly connected component (sccId) of this implication graph.
 *
 * 2. Why it matters:
 *    - Many constraint problems (scheduling, exam timetabling, seating, true/false assignments)
 *      reduce naturally to 2-CNF; general SAT is NP-complete, but 2-SAT is solvable in O(V + E)
 *      via one Tarjan SCC pass -- a rare polynomial special case and a contest favourite.
 *
 * 3. Step-by-step walk-through:
 *    1) main() creates a TwoSatSolver for n = 3 variables. The solver maps variable x to two
 *       nodes: varTrue(x) = 2x and varFalse(x) = 2x + 1, so adj has 2n nodes (varTrue ^= 1 gives
 *       the negation of the same variable).
 *    2) Each addClause(u, valU, v, valV) resolves booleans to nodes, flips either with ^= 1 to
 *       obtain its negation, and pushes negU -> nodeV and negV -> nodeU into the adjacency lists.
 *    3) solve() runs the Tarjan DFS over all 2n nodes: each node gets tin[u] = low[u] =
 *       ++timer, is pushed onto the stack (inStack[u] = true), and neighbours either recurse
 *       (child, pull low up) or relax low[u] = min(low[u], tin[v]) when still on the stack. When
 *       low[u] == tin[u], everything popped down to u is one SCC and receives sccId.
 *    4) Assignment: if sccId[varTrue(i)] == sccId[varFalse(i)] the instance is unsatisfiable
 *       (return null). Otherwise x = true iff sccId[varTrue(i)] < sccId[varFalse(i)] -- choosing
 *       the literal whose SCC appears later in the topological order of the condensation DAG.
 *
 * 4. Time & space complexity:
 *    - O(V + E) time (a single Tarjan DFS pass), O(V + E) space for the implication graph plus
 *      tin[]/low[]/sccId[]/inStack[] and the stack. Here V = 2n and E = two edges per clause.
 */

import java.util.*;

/**
 * 2-SAT (2-Satisfiability Solver using SCC Implication Graph).
 *
 * <h2>Core Concept & Invariant</h2>
 * A 2-SAT problem consists of a boolean formula in 2-CNF: $(x_1 \lor y_1) \land (x_2 \lor y_2) \dots$.
 *
 * <p>Each 2-variable disjunction $(u \lor v)$ is equivalent to two logical implications:</p>
 * <pre>
 *   &not;u &rArr; v
 *   &not;v &rArr; u
 * </pre>
 *
 * <h2>Satisfiability Condition:</h2>
 * <p>The 2-SAT instance is satisfiable &iff; no variable $x$ and its negation $\neg x$ belong to the same Strongly Connected Component (SCC).</p>
 *
 * <p><b>Truth Assignment:</b> Assign $x = \text{true}$ if $\text{sccId}[x] < \text{sccId}[\neg x]$ (in reverse topological order of condensation graph).</p>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time Complexity:</b> &Theta;(V + E) linear time in number of variables and clauses.</li>
 *   <li><b>Space Complexity:</b> &Theta;(V + E).</li>
 * </ul>
 */
public class TwoSat {

    public static class TwoSatSolver {
        private final int n; // Number of boolean variables (0-indexed: 0 to n-1)
        private final List<List<Integer>> adj;

        public TwoSatSolver(int n) {
            this.n = n;
            this.adj = new ArrayList<>(2 * n);
            for (int i = 0; i < 2 * n; i++) adj.add(new ArrayList<>());
        }

        // Variable x mapped to 2*x (True) and 2*x + 1 (False / Negation)
        private int varTrue(int x) { return 2 * x; }
        private int varFalse(int x) { return 2 * x + 1; }

        /**
         * Adds a clause $(u == valU \lor v == valV)$.
         * @param u variable index
         * @param valU true if u, false if ~u
         * @param v variable index
         * @param valV true if v, false if ~v
         */
        public void addClause(int u, boolean valU, int v, boolean valV) {
            int nodeU = valU ? varTrue(u) : varFalse(u);
            int nodeV = valV ? varTrue(v) : varFalse(v);
            int negU = nodeU ^ 1;
            int negV = nodeV ^ 1;

            // ~u => v, ~v => u
            adj.get(negU).add(nodeV);
            adj.get(negV).add(nodeU);
        }

        /** Solves 2-SAT and returns boolean assignment for all n variables, or null if unsatisfiable. */
        public boolean[] solve() {
            int totalNodes = 2 * n;
            int[] tin = new int[totalNodes];
            int[] low = new int[totalNodes];
            int[] sccId = new int[totalNodes];
            boolean[] inStack = new boolean[totalNodes];
            Deque<Integer> stack = new ArrayDeque<>();
            Arrays.fill(tin, -1);

            int[] timer = {0};
            int[] sccCount = {0};

            for (int i = 0; i < totalNodes; i++) {
                if (tin[i] == -1) {
                    tarjan(i, tin, low, inStack, stack, sccId, timer, sccCount);
                }
            }

            boolean[] assignment = new boolean[n];
            for (int i = 0; i < n; i++) {
                if (sccId[varTrue(i)] == sccId[varFalse(i)]) {
                    return null; // Unsatisfiable!
                }
                assignment[i] = sccId[varTrue(i)] < sccId[varFalse(i)];
            }
            return assignment;
        }

        private void tarjan(int u, int[] tin, int[] low, boolean[] inStack, Deque<Integer> stack,
                            int[] sccId, int[] timer, int[] sccCount) {
            tin[u] = low[u] = ++timer[0];
            stack.push(u);
            inStack[u] = true;

            for (int v : adj.get(u)) {
                if (tin[v] == -1) {
                    tarjan(v, tin, low, inStack, stack, sccId, timer, sccCount);
                    low[u] = Math.min(low[u], low[v]);
                } else if (inStack[v]) {
                    low[u] = Math.min(low[u], tin[v]);
                }
            }

            if (low[u] == tin[u]) {
                sccCount[0]++;
                while (true) {
                    int node = stack.pop();
                    inStack[node] = false;
                    sccId[node] = sccCount[0];
                    if (node == u) break;
                }
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("=== 2-SAT Solver Demonstration ===");

        // Problem: 3 variables (x0, x1, x2)
        // Clauses: (x0 v x1) and (~x0 v x2) and (~x1 v ~x2)
        TwoSatSolver solver = new TwoSatSolver(3);
        solver.addClause(0, true, 1, true);    // (x0 or x1)
        solver.addClause(0, false, 2, true);   // (~x0 or x2)
        solver.addClause(1, false, 2, false);  // (~x1 or ~x2)

        boolean[] solution = solver.solve();
        if (solution != null) {
            System.out.println("1. 2-SAT Satisfiable! Valid Variable Assignment:");
            for (int i = 0; i < solution.length; i++) {
                System.out.printf("   x%d = %b%n", i, solution[i]);
            }
        } else {
            System.out.println("1. 2-SAT Unsatisfiable!");
        }
    }
}
