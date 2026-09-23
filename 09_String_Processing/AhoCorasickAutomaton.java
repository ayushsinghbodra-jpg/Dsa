/*
 * Learning perspective for AhoCorasickAutomaton
 *
 * 1. Core idea:
 *    Aho-Corasick finds ALL occurrences of many patterns in one text in a single pass.
 *    It first builds a Trie (Node.next[]) of every pattern, where a node is a prefix that
 *    several patterns may share. Then build() adds two extra pointers per node:
 *      - fail: jump to the longest proper suffix of the current prefix that is still a trie prefix
 *        (this is what lets the automaton "recover" when a match attempt dies).
 *      - dictLink: jump straight to the nearest ancestor on the failure chain that is an end
 *        of some pattern, so we never re-walk the failure chain.
 *    searchInText() then walks the text character by character through next[], reporting every
 *    outputPatterns list reachable via dictLink. Single text scan, no backtracking.
 *
 * 2. Why it matters:
 *    Naive multi-pattern search re-scans the text once per pattern => O(n * m) for n text chars
 *    and m total pattern length. Aho-Corasick does everything in O(n + m) after a one-time build,
 *    making it the standard engine for dictionaries, bad-word/keyword filters, and virus scanners.
 *
 * 3. How the code runs:
 *    - insert(): walk/create trie nodes for each character; at the final node add the pattern id
 *      to outputPatterns. Node 0 is the root created in the constructor.
 *    - build(): level-1 children get fail = 0 (root). BFS: take node u, read uFail = u.fail, set
 *      u.dictLink = uFail (or uFail.dictLink if that node is not a pattern end). For each child c,
 *      set child.fail = nodes[uFail].next[c]; for a missing edge, store the shortcut
 *      nodes[u].next[c] = nodes[uFail].next[c], which collapses whole suffix chains into O(1) moves.
 *    - searchInText(): start u = 0. For each char, u = nodes[u].next[c] (the shortcut makes every
 *      transition valid). Then loop v = u, v = nodes[v].dictLink, and emit every patternId found in
 *      nodes[v].outputPatterns with endIndex i.
 *
 * 4. Time & space complexity:
 *    Build: O(sum of pattern lengths) with BFS. Search: O(text length + number of matches).
 *    Space: O(total pattern length * 26) for the next[] tables plus nodes.
 */

import java.util.*;

/**
 * Aho-Corasick Multi-Pattern String Matching Automaton.
 *
 * <h2>Core Concept & Invariant</h2>
 * Aho-Corasick constructs a deterministic finite automaton (DFA) on a Trie of multiple keyword patterns.
 * <ul>
 *   <li><b>Suffix / Failure Links:</b> Pointer from node $u$ to node $v$ representing the longest proper suffix of $u$ present in the trie.</li>
 *   <li><b>Dictionary / Output Links:</b> Pointer to the nearest ancestor node on the failure path that is an end of a keyword.</li>
 * </ul>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Automaton Construction:</b> &Theta;(&sum; |patterns|) using BFS.</li>
 *   <li><b>Text Matching Time:</b> &Theta;(|Text| + number of matches) linear time!</li>
 *   <li><b>Space Complexity:</b> &Theta;(&sum; |patterns| &times; &Sigma;).</li>
 * </ul>
 */
public class AhoCorasickAutomaton {

    public static class Match {
        public final int patternIndex;
        public final int endIndex;

        public Match(int patternIndex, int endIndex) {
            this.patternIndex = patternIndex;
            this.endIndex = endIndex;
        }

        @Override
        public String toString() {
            return String.format("[Pattern #%d ending at index %d]", patternIndex, endIndex);
        }
    }

    public static class Automaton {
        private static final int ALPHABET = 26;

        private static class Node {
            int[] next = new int[ALPHABET];
            int fail = 0;
            int dictLink = 0;
            List<Integer> outputPatterns = new ArrayList<>();
        }

        private final List<Node> nodes = new ArrayList<>();
        private final List<String> patterns = new ArrayList<>();

        public Automaton() {
            nodes.add(new Node()); // Root at index 0
        }

        public int insert(String pattern) {
            int patternId = patterns.size();
            patterns.add(pattern);

            int u = 0;
            for (char c : pattern.toCharArray()) {
                int idx = c - 'a';
                if (nodes.get(u).next[idx] == 0) {
                    nodes.get(u).next[idx] = nodes.size();
                    nodes.add(new Node());
                }
                u = nodes.get(u).next[idx];
            }
            nodes.get(u).outputPatterns.add(patternId);
            return patternId;
        }

        public void build() {
            Queue<Integer> queue = new ArrayDeque<>();

            // Initialize level 1 failure links to root
            for (int c = 0; c < ALPHABET; c++) {
                int child = nodes.get(0).next[c];
                if (child != 0) {
                    nodes.get(child).fail = 0;
                    queue.offer(child);
                }
            }

            // BFS to compute failure and dictionary links
            while (!queue.isEmpty()) {
                int u = queue.poll();
                int uFail = nodes.get(u).fail;

                // Dict link points to nearest output match in failure chain
                if (!nodes.get(uFail).outputPatterns.isEmpty()) {
                    nodes.get(u).dictLink = uFail;
                } else {
                    nodes.get(u).dictLink = nodes.get(uFail).dictLink;
                }

                for (int c = 0; c < ALPHABET; c++) {
                    int child = nodes.get(u).next[c];
                    if (child != 0) {
                        nodes.get(child).fail = nodes.get(uFail).next[c];
                        queue.offer(child);
                    } else {
                        // Trie graph shortcut for O(1) state transition
                        nodes.get(u).next[c] = nodes.get(uFail).next[c];
                    }
                }
            }
        }

        public List<Match> searchInText(String text) {
            List<Match> matches = new ArrayList<>();
            int u = 0;

            for (int i = 0; i < text.length(); i++) {
                int c = text.charAt(i) - 'a';
                u = nodes.get(u).next[c];

                // Follow output matches and dictionary links
                for (int v = u; v != 0; v = nodes.get(v).dictLink) {
                    for (int patternId : nodes.get(v).outputPatterns) {
                        matches.add(new Match(patternId, i));
                    }
                }
            }

            return matches;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Aho-Corasick Multi-Pattern Matching Demonstration ===");

        Automaton ac = new Automaton();
        ac.insert("he");
        ac.insert("she");
        ac.insert("his");
        ac.insert("hers");
        ac.build();

        String text = "ushers";
        System.out.println("Patterns: ['he', 'she', 'his', 'hers']");
        System.out.println("Text: '" + text + "'");

        List<Match> matches = ac.searchInText(text);
        System.out.println("Matches found:");
        for (Match m : matches) {
            System.out.printf("  %s -> Substring: '%s'%n", m, ac.patterns.get(m.patternIndex));
        }
        // Expected matches in "ushers":
        // "she" ending at 3
        // "he" ending at 3
        // "hers" ending at 5
        // "he" ending at 4? Wait: "he" is at [2..3] (ending at 3)
    }
}
