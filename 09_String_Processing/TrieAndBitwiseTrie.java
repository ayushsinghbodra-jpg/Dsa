/*
 * Learning perspective for TrieAndBitwiseTrie
 *
 * 1. Core idea:
 *    A standard Prefix Trie stores a set of strings as a shared tree of prefixes: each TrieNode has
 *    children[26] (null if that letter is absent from this node's prefix) and isEndOfWord. insert()
 *    walks/creates one node per character; every lookup (search / startsWith) follows the same
 *    character-indexed path, so no character is ever compared more than once. A Bitwise (Binary) Trie
 *    applies the same shape to 32-bit integers, storing each number as bits from bit 31 down to bit 0
 *    in nodes with just child[2] (bit 0 / bit 1). This is a plain binary prefix tree: each level splits
 *    numbers by one bit, so every path corresponds to a specific leading bit-prefix.
 *
 * 2. Why it matters:
 *    Lists and hash sets can store data but cannot answer "what is the maximum XOR of x with anything
 *    I have seen" without scanning everything (O(n) per query). The BitwiseTrie turns that into a
 *    greedy bit-by-bit walk in O(32). For maximum XOR pair in an array, inserting every number then
 *    querying each one yields O(32 * n), which is the standard linear-ish solution to the "Maximum XOR
 *    of Two Numbers in an Array" problem. The prefix Trie, meanwhile, is the backbone of autocomplete,
 *    spell-checking, and prefix-sensitive dictionary problems.
 *
 * 3. How the code runs:
 *    - Trie.insert("apple"): start at root; for 'a' the root child[0] (a) is null so create it and move
 *      down; repeat for 'p','p','l','e', each step creating the missing child. After the loop set
 *      isEndOfWord = true on the final node. insert("app") later reuses the same 'a','p','p' path and
 *      only marks that deeper node as an end.
 *    - Trie.startsWith("app"): walk root->child['a']->child['p']->child['p']; if any child is null,
 *      no string has that prefix => false; reaching the end proves the prefix exists, regardless of
 *      isEndOfWord. search("apple") additionally demands the LAST node's isEndOfWord flag (exact word,
 *      not just a prefix).
 *    - BitwiseTrie.insert(num): for i = 31..0, bit = (num >> i) & 1, create child[bit] if missing,
 *      step down and continue. findMaxXor(num): walk the same 32 bits; at each level PREFER the
 *      oppositeBit (1 - bit) because it flips this bit in the XOR result, setting maxXor |= (1 << i)
 *      (that bit contributes a 1 to the XOR). If the opposite branch is absent, fall back to the
 *      same-bit child and skip the OR. After 32 steps maxXor holds the greedily-constructed maximum.
 *    - findMaximumXORPair(nums): insert all numbers, then for each x run findMaxXor(x) and keep the
 *      running max. Each query plays the current x against every inserted number at once through the
 *      trie structure.
 *
 * 4. Time & space complexity:
 *    Standard Trie: insert / search / startsWith are O(|word|) time each; space O(total chars across
 *    all distinct prefixes, up to O(total length) nodes of 26 children). BitwiseTrie: insert and
 *    findMaxXor are O(32) = O(1) per call; findMaximumXORPair is O(32 * n) time and O(n) space (at
 *    most 32n nodes, but one node per distinct bit-prefix).
 */

import java.util.Arrays;

/**
 * Standard Prefix Trie and Bitwise (Binary) Trie for Max XOR Queries.
 *
 * <h2>1. Standard Prefix Trie</h2>
 * <ul>
 *   <li>Stores strings with shared prefix paths.</li>
 *   <li>Supports word insertion, exact search, and {@code startsWith(prefix)} queries in O(length).</li>
 * </ul>
 *
 * <h2>2. Bitwise (Binary) Trie (Max XOR Subarray / Pair)</h2>
 * <ul>
 *   <li>Stores integers decomposed into 31 or 63 binary bits from MSB to LSB.</li>
 *   <li><b>Maximum XOR Pair:</b> For each bit of $x$, greedily branch to the <b>opposite bit</b> ($1 - \text{bit}$) if present to maximize XOR value.</li>
 *   <li><b>Complexity:</b> O(31) &approx; &Theta;(1) per query and insertion.</li>
 * </ul>
 */
public class TrieAndBitwiseTrie {

    // ==========================================
    // 1. STANDARD PREFIX TRIE
    // ==========================================
    public static class Trie {
        private static class TrieNode {
            TrieNode[] children = new TrieNode[26];
            boolean isEndOfWord = false;
        }

        private final TrieNode root = new TrieNode();

        public void insert(String word) {
            TrieNode curr = root;
            for (char c : word.toCharArray()) {
                int idx = c - 'a';
                if (curr.children[idx] == null) {
                    curr.children[idx] = new TrieNode();
                }
                curr = curr.children[idx];
            }
            curr.isEndOfWord = true;
        }

        public boolean search(String word) {
            TrieNode curr = root;
            for (char c : word.toCharArray()) {
                int idx = c - 'a';
                if (curr.children[idx] == null) return false;
                curr = curr.children[idx];
            }
            return curr.isEndOfWord;
        }

        public boolean startsWith(String prefix) {
            TrieNode curr = root;
            for (char c : prefix.toCharArray()) {
                int idx = c - 'a';
                if (curr.children[idx] == null) return false;
                curr = curr.children[idx];
            }
            return true;
        }
    }

    // ==========================================
    // 2. BITWISE (XOR) TRIE
    // ==========================================
    public static class BitwiseTrie {
        private static class Node {
            Node[] child = new Node[2];
        }

        private final Node root = new Node();

        public void insert(int num) {
            Node curr = root;
            for (int i = 31; i >= 0; i--) {
                int bit = (num >> i) & 1;
                if (curr.child[bit] == null) {
                    curr.child[bit] = new Node();
                }
                curr = curr.child[bit];
            }
        }

        /** Finds maximum XOR value obtainable between num and any number in the trie. */
        public int findMaxXor(int num) {
            Node curr = root;
            int maxXor = 0;

            for (int i = 31; i >= 0; i--) {
                int bit = (num >> i) & 1;
                int oppositeBit = 1 - bit;

                // Greedily take opposite bit if available
                if (curr.child[oppositeBit] != null) {
                    maxXor |= (1 << i);
                    curr = curr.child[oppositeBit];
                } else {
                    curr = curr.child[bit];
                }
            }

            return maxXor;
        }

        /** Finds the maximum XOR pair in an array in O(32 * N). */
        public static int findMaximumXORPair(int[] nums) {
            BitwiseTrie trie = new BitwiseTrie();
            for (int x : nums) trie.insert(x);

            int maxVal = 0;
            for (int x : nums) {
                maxVal = Math.max(maxVal, trie.findMaxXor(x));
            }
            return maxVal;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Standard Trie & Bitwise XOR Trie Demonstration ===");

        // 1. Standard Trie
        Trie trie = new Trie();
        trie.insert("apple");
        trie.insert("app");
        trie.insert("application");

        System.out.println("1. Trie search 'apple': " + trie.search("apple") + " (Expected: true)");
        System.out.println("   Trie search 'appl': " + trie.search("appl") + " (Expected: false)");
        System.out.println("   Trie startsWith 'app': " + trie.startsWith("app") + " (Expected: true)");

        // 2. Bitwise XOR Trie
        int[] nums = {3, 10, 5, 25, 2, 8};
        int maxXor = BitwiseTrie.findMaximumXORPair(nums);
        System.out.println("\n2. Array: " + Arrays.toString(nums));
        System.out.println("   Maximum XOR Pair: " + maxXor + " (Expected: 28 [5 XOR 25 = 28])");
    }
}
