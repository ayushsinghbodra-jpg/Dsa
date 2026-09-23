/*
 * Learning perspective for SuffixAutomaton
 *
 * 1. Core idea:
 *    A Suffix Automaton (SAM) is the smallest DFA that accepts every substring of s. Each State has
 *    len (longest string of the class), link (suffix-link to the class of its longest proper suffix),
 *    and next[] transitions keyed by character. extend(ch) adds characters ONLINE, walking p = last up
 *    the link chain adding transition c -> cur. If p reaches -1, cur.link = root (0). Otherwise q is
 *    the state reached: if len[p]+1 == len[q] the suffix link is simply q; else SAM "clones" q into a
 *    new state with the same transitions and link but shorter len, redirects all transitions that
 *    pointed at q, and links both q and cur to the clone. last always becomes cur.
 *
 * 2. Why it matters:
 *    A naive implementation would store all n^2 substrings. SAM stores all of them implicitly in at
 *    most 2n-1 states and 3n-4 transitions, so substring queries are O(|pattern|) and counting distinct
 *    substrings is O(n): sum over states of (len[u] - len[link[u]]). Any substring of s is exactly one
 *    path from the root, and any path from the root spells a substring -- that is the core invariant.
 *
 * 3. How the code runs:
 *    - Constructor: add root state 0 with len 0 and link -1; next[] filled with -1 (no transition).
 *    - extend(ch): create cur with len = last.len + 1 and firstPos = cur.len - 1. While p != -1 and
 *      p has no transition for c, point p.next[c] = cur and climb p = states[p].link. If p == -1,
 *      cur.link = 0. Else let q = states[p].next[c]; if len[p] + 1 == len[q], cur.link = q (q is the
 *      natural class). Otherwise clone q: new state with len[p]+1, same next[] and link as q; then
 *      while p has transition c -> q, point it at the clone and climb the link chain; finally
 *      q.link = clone and cur.link = clone. Set last = cur.
 *    - countDistinctSubstrings: for every non-root state add len - len[link] (each link edge accounts
 *      for the new substrings that state contributes).
 *    - containsSubstring(pattern): walk the transitions from root; any missing transition means the
 *      pattern is not a substring.
 *
 * 4. Time & space complexity:
 *    Construction: O(n) amortized -- the link-climbing loops run in O(n) total because len decreases
 *    along the suffix-link chain. containsSubstring: O(|pattern|). countDistinctSubstrings: O(n).
 *    Space: O(n * alphabetSize) due to next[] arrays per state, with states <= 2n-1.
 */

import java.util.*;

/**
 * Suffix Automaton (SAM / Directed Acyclic Word Graph - DAWG).
 *
 * <h2>Core Concept & Invariant</h2>
 * The Suffix Automaton of string $s$ is the minimal deterministic finite automaton that accepts all suffixes of $s$.
 *
 * <h3>Key Properties:</h3>
 * <ul>
 *   <li>For a string of length $n$, the number of states is at most $2n - 1$ and transitions at most $3n - 4$.</li>
 *   <li><b>Online Construction:</b> Builds character-by-character in <b>O(n) linear time</b>.</li>
 *   <li><b>Suffix Links (Link Tree):</b> Forms a tree of longest common suffix classes (equivalent to the reversed suffix tree).</li>
 * </ul>
 *
 * <h2>Applications:</h2>
 * <ol>
 *   <li><b>Count Distinct Substrings:</b> $\sum (\text{len}[u] - \text{len}[\text{link}[u]])$.</li>
 *   <li><b>Total Length of All Distinct Substrings.</b></li>
 *   <li><b>Find First / Number of Occurrences of Pattern in O(|Pattern|).</b></li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Construction Time:</b> &Theta;(n) linear time.</li>
 *   <li><b>Space Complexity:</b> &Theta;(n &times; &Sigma;).</li>
 * </ul>
 */
public class SuffixAutomaton {

    public static class SAM {
        private static final int ALPHABET = 26;

        public static class State {
            int len = 0;
            int link = -1;
            int[] next = new int[ALPHABET];
            long firstPos = -1;

            State() {
                Arrays.fill(next, -1);
            }
        }

        public final List<State> states = new ArrayList<>();
        private int last = 0;

        public SAM() {
            states.add(new State()); // Root state 0
            states.get(0).len = 0;
            states.get(0).link = -1;
            last = 0;
        }

        /** Extends the automaton with character c in amortized O(1). */
        public void extend(char ch) {
            int c = ch - 'a';
            int cur = states.size();
            states.add(new State());
            states.get(cur).len = states.get(last).len + 1;
            states.get(cur).firstPos = states.get(cur).len - 1;

            int p = last;
            while (p != -1 && states.get(p).next[c] == -1) {
                states.get(p).next[c] = cur;
                p = states.get(p).link;
            }

            if (p == -1) {
                states.get(cur).link = 0;
            } else {
                int q = states.get(p).next[c];
                if (states.get(p).len + 1 == states.get(q).len) {
                    states.get(cur).link = q;
                } else {
                    int clone = states.size();
                    State cloneState = new State();
                    cloneState.len = states.get(p).len + 1;
                    cloneState.link = states.get(q).link;
                    System.arraycopy(states.get(q).next, 0, cloneState.next, 0, ALPHABET);
                    cloneState.firstPos = states.get(q).firstPos;
                    states.add(cloneState);

                    while (p != -1 && states.get(p).next[c] == q) {
                        states.get(p).next[c] = clone;
                        p = states.get(p).link;
                    }

                    states.get(q).link = clone;
                    states.get(cur).link = clone;
                }
            }

            last = cur;
        }

        public static SAM build(String s) {
            SAM sam = new SAM();
            for (char c : s.toCharArray()) {
                sam.extend(c);
            }
            return sam;
        }

        /** Counts total distinct substrings in O(N). */
        public long countDistinctSubstrings() {
            long total = 0;
            for (int i = 1; i < states.size(); i++) {
                total += states.get(i).len - states.get(states.get(i).link).len;
            }
            return total;
        }

        /** Checks if a pattern exists as a substring in O(|pattern|). */
        public boolean containsSubstring(String pattern) {
            int u = 0;
            for (char c : pattern.toCharArray()) {
                int idx = c - 'a';
                if (states.get(u).next[idx] == -1) return false;
                u = states.get(u).next[idx];
            }
            return true;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Suffix Automaton (SAM) Demonstration ===");

        String s = "abracadabra";
        SAM sam = SAM.build(s);

        System.out.println("String: " + s);
        System.out.println("Number of states created: " + sam.states.size());
        System.out.println("1. Distinct substrings count: " + sam.countDistinctSubstrings() + " (Computed in O(N))");

        String[] testPatterns = {"abra", "cada", "cadabra", "xyz", "abracadabra"};
        System.out.println("\n2. Substring queries in O(|pattern|):");
        for (String pat : testPatterns) {
            System.out.printf("   Contains '%s': %b%n", pat, sam.containsSubstring(pat));
        }
    }
}
