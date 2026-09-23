/*
 * Learning perspective for TreapAndImplicitTreap
 *
 * 1. Core idea:
 *    A Treap (Tree + Heap) is a randomized binary search tree invented by Aragon and Seidel (1989).
 *    Each node contains two values:
 *      - A search KEY: satisfies the Binary Search Tree property (left.key < key < right.key).
 *      - A randomly generated PRIORITY: satisfies the Max-Heap property (parent.priority >= child.priority).
 *
 * 2. Why it matters (The Randomization Magic):
 *    - A Treap with random priorities has the EXACT same distribution of tree shapes as a standard
 *      BST created by inserting keys in a uniformly random permutation!
 *    - Expected height is mathematically guaranteed to be O(log n), making worst-case degenerate
 *      linear trees practically impossible without requiring complex balance rules.
 *
 * 3. Standard Treap vs Implicit Treap:
 *    - Standard Treap: Explicit keys, ordered by key comparison. Rotations restore heap property.
 *    - Implicit Treap (The "Cartesian Tree over an Array"):
 *        - Has NO explicit keys stored in nodes!
 *        - Key is the 0-based position/index in a sequence, derived dynamically from subtree sizes:
 *          index = size(node.left).
 *        - Powered by two universal primitives:
 *            split(root, k): Splits the treap into two: T1 (first k elements) and T2 (rest).
 *            merge(T1, T2): Merges two treaps where all elements of T1 precede T2.
 *        - Enables O(log n) array insertion at ANY index, range deletion, range cuts, and range reversals (Ropes)!
 */

import java.util.Random;
import java.util.Scanner;

/**
 * Standard Randomized Treap and Implicit Treap (Dynamic Array / Rope).
 */
public class TreapAndImplicitTreap {

    /**
     * Standard Treap Node: Stores explicit search key and random heap priority.
     */
    private static final class TreapNode {
        int key;         // BST key
        int priority;    // Max-heap priority (randomly assigned)
        TreapNode left;  // Left child pointer
        TreapNode right; // Right child pointer

        TreapNode(int key, int priority) {
            this.key = key;
            this.priority = priority;
            this.left = null;
            this.right = null;
        }
    }

    /**
     * Implicit Treap Node: Stores sequence value, heap priority, and cached subtree size.
     */
    private static final class ImplicitNode {
        int value;          // Sequence element value
        int priority;       // Max-heap priority (random)
        ImplicitNode left;  // Left child in sequence
        ImplicitNode right; // Right child in sequence
        int size;           // Number of nodes in this subtree (including self)

        ImplicitNode(int value, int priority) {
            this.value = value;
            this.priority = priority;
            this.size = 1;  // Leaf node has subtree size 1
            this.left = null;
            this.right = null;
        }
    }

    private final Random random = new Random();
    private TreapNode standardRoot;
    private ImplicitNode implicitRoot;

    // ==========================================
    // 1. STANDARD TREAP OPERATIONS
    // ==========================================

    /** Generates a random 32-bit positive integer priority */
    private int nextPriority() {
        return random.nextInt(1_000_000_000);
    }

    /** Standard BST left rotation around 'node' */
    private TreapNode rotateLeft(TreapNode node) {
        TreapNode newRoot = node.right;
        node.right = newRoot.left;
        newRoot.left = node;
        return newRoot;
    }

    /** Standard BST right rotation around 'node' */
    private TreapNode rotateRight(TreapNode node) {
        TreapNode newRoot = node.left;
        node.left = newRoot.right;
        newRoot.right = node;
        return newRoot;
    }

    public void standardInsert(int key) {
        standardRoot = standardInsert(standardRoot, key);
    }

    /**
     * Inserts 'key' with random priority into standard Treap.
     * Uses BST placement, followed by heap rotations to restore parent.priority >= child.priority.
     */
    private TreapNode standardInsert(TreapNode node, int key) {
        // Base case: Reached insertion point -> create new TreapNode with random priority
        if (node == null) {
            return new TreapNode(key, nextPriority());
        }

        // Standard BST placement
        if (key < node.key) {
            node.left = standardInsert(node.left, key);
            // Heap Violation Check: If the left child has higher priority than parent,
            // right-rotate to bring the child up while preserving BST ordering!
            if (node.left.priority > node.priority) {
                node = rotateRight(node);
            }
        } else if (key > node.key) {
            node.right = standardInsert(node.right, key);
            // Heap Violation Check: If the right child has higher priority than parent,
            // left-rotate to bring child up!
            if (node.right.priority > node.priority) {
                node = rotateLeft(node);
            }
        }

        return node;
    }

    /** Searches for a key in standard Treap in O(log n) expected time */
    public boolean standardSearch(int key) {
        TreapNode current = standardRoot;
        while (current != null) {
            if (key == current.key) {
                return true;
            }
            current = key < current.key ? current.left : current.right;
        }
        return false;
    }

    public boolean standardDelete(int key) {
        TreapNode[] result = standardDelete(standardRoot, key);
        standardRoot = result[0];
        return result[1] != null;
    }

    /**
     * Deletes a key from standard Treap.
     * When the target node is found, repeatedly rotates it down with its higher-priority child
     * until it becomes a leaf, then cleanly removes it!
     */
    private TreapNode[] standardDelete(TreapNode node, int key) {
        if (node == null) {
            return new TreapNode[] {null, null};
        }

        if (key < node.key) {
            TreapNode[] result = standardDelete(node.left, key);
            node.left = result[0];
            return new TreapNode[] {node, result[1]};
        }
        if (key > node.key) {
            TreapNode[] result = standardDelete(node.right, key);
            node.right = result[0];
            return new TreapNode[] {node, result[1]};
        }

        // Node found!
        // Case 1: Leaf node or single child
        if (node.left == null) {
            return new TreapNode[] {node.right, node};
        }
        if (node.right == null) {
            return new TreapNode[] {node.left, node};
        }

        // Case 2: Two children -> rotate down toward the child with HIGHER priority
        if (node.left.priority > node.right.priority) {
            node = rotateRight(node);
            TreapNode[] result = standardDelete(node.right, key);
            node.right = result[0];
            return new TreapNode[] {node, result[1]};
        } else {
            node = rotateLeft(node);
            TreapNode[] result = standardDelete(node.left, key);
            node.left = result[0];
            return new TreapNode[] {node, result[1]};
        }
    }

    public void standardInorder() {
        standardInorder(standardRoot);
        System.out.println();
    }

    private void standardInorder(TreapNode node) {
        if (node == null) return;
        standardInorder(node.left);
        System.out.print(node.key + " ");
        standardInorder(node.right);
    }

    // ==========================================
    // 2. IMPLICIT TREAP OPERATIONS (ROPE / DYNAMIC ARRAY)
    // ==========================================

    /** Helper: Returns subtree size (0 if null) */
    private int size(ImplicitNode node) {
        return node == null ? 0 : node.size;
    }

    /** Updates cached subtree size after children modification */
    private void fix(ImplicitNode node) {
        if (node != null) {
            node.size = 1 + size(node.left) + size(node.right);
        }
    }

    /**
     * Merges two disjoint implicit treaps 'left' and 'right'.
     * Invariant: ALL elements in 'left' strictly precede ALL elements in 'right' in the sequence.
     *
     * @param left  first sequence
     * @param right second sequence
     * @return root of merged sequence
     */
    private ImplicitNode merge(ImplicitNode left, ImplicitNode right) {
        // Base cases
        if (left == null) return right;
        if (right == null) return left;

        // Heap priority determines which node stays on top:
        if (left.priority > right.priority) {
            // 'left' becomes parent; recursively merge left.right with 'right'
            left.right = merge(left.right, right);
            fix(left); // Recalculate subtree size
            return left;
        } else {
            // 'right' becomes parent; recursively merge 'left' with right.left
            right.left = merge(left, right.left);
            fix(right);
            return right;
        }
    }

    /**
     * Splits an implicit treap into two parts:
     *   - parts[0]: contains the first 'k' elements (indices 0 ... k - 1)
     *   - parts[1]: contains the remaining elements (indices k ... end)
     *
     * @param node root of the subtree to split
     * @param k    number of elements to place in the left partition
     * @return 2-element array [leftPartition, rightPartition]
     */
    private ImplicitNode[] split(ImplicitNode node, int k) {
        if (node == null) {
            return new ImplicitNode[] {null, null};
        }

        // Implicit index of current node is: size(node.left)
        // If left subtree has at least k elements, split occurs entirely inside the left subtree!
        if (size(node.left) >= k) {
            ImplicitNode[] parts = split(node.left, k);
            node.left = parts[1]; // Leftover from left subtree becomes new left child
            fix(node);            // Recalculate size
            return new ImplicitNode[] {parts[0], node};
        } 
        // Otherwise, split occurs inside the right subtree
        else {
            // Decrement k by the number of elements on the left plus the current node itself
            ImplicitNode[] parts = split(node.right, k - size(node.left) - 1);
            node.right = parts[0];
            fix(node);
            return new ImplicitNode[] {node, parts[1]};
        }
    }

    /**
     * Inserts 'value' at arbitrary index 'index' in O(log n) time.
     * (Equivalent to ArrayList.add(index, value), but runs in O(log n) instead of O(n) array shifting!).
     */
    public void implicitInsertAt(int index, int value) {
        // Step 1: Split sequence at 'index' into [0 ... index - 1] and [index ... end]
        ImplicitNode[] parts = split(implicitRoot, index);

        // Step 2: Create new single-element node
        ImplicitNode node = new ImplicitNode(value, nextPriority());

        // Step 3: Merge: (left + new_node) + right
        implicitRoot = merge(merge(parts[0], node), parts[1]);
    }

    /**
     * Deletes element at arbitrary index 'index' in O(log n) time.
     */
    public boolean implicitDeleteAt(int index) {
        if (index < 0 || index >= size(implicitRoot)) {
            return false;
        }

        // Step 1: Split at index: left has [0 ... index - 1], right has [index ... end]
        ImplicitNode[] leftRight = split(implicitRoot, index);

        // Step 2: From the right part, isolate the single element at index 0 (which is the target element!)
        ImplicitNode[] rightParts = split(leftRight[1], 1);

        // Step 3: Merge back the left part and the remaining right part (skipping rightParts[0])
        implicitRoot = merge(leftRight[0], rightParts[1]);

        return true;
    }

    public void implicitInorder() {
        implicitInorder(implicitRoot);
        System.out.println();
    }

    private void implicitInorder(ImplicitNode node) {
        if (node == null) return;
        implicitInorder(node.left);
        System.out.print(node.value + " ");
        implicitInorder(node.right);
    }

    /**
     * Demonstration harness.
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        TreapAndImplicitTreap demo = new TreapAndImplicitTreap();

        // Self-contained demo
        if (!scanner.hasNextInt()) {
            System.out.println("=== Treap & Implicit Treap Self-Contained Demonstration ===");

            // 1. Standard Treap Demo
            int[] keys = {50, 30, 20, 40, 70, 60, 80};
            System.out.println("Inserting standard treap keys: " + java.util.Arrays.toString(keys));
            for (int k : keys) demo.standardInsert(k);

            System.out.print("Standard treap inorder: ");
            demo.standardInorder();

            System.out.println("Search 40: " + demo.standardSearch(40));
            System.out.println("Deleting 40: " + demo.standardDelete(40));
            System.out.print("Standard treap inorder after deletion: ");
            demo.standardInorder();

            // 2. Implicit Treap Demo (Dynamic Array / Rope in O(log n))
            System.out.println("\nTesting Implicit Treap (Dynamic Array in O(log n)):");
            int[] seq = {100, 200, 300, 400};
            for (int i = 0; i < seq.length; i++) {
                demo.implicitInsertAt(i, seq[i]);
            }
            System.out.print("Implicit treap sequence: ");
            demo.implicitInorder();

            // Delete element at index 1 (value 200)
            System.out.println("Deleting element at index 1: " + demo.implicitDeleteAt(1));
            System.out.print("Implicit treap sequence after deletion: ");
            demo.implicitInorder();
            return;
        }

        // Interactive mode
        try {
            System.out.print("Enter number of standard treap keys: ");
            int count = readNonNegativeInt(scanner);
            for (int i = 0; i < count; i++) {
                demo.standardInsert(readInt(scanner));
            }
            System.out.print("Standard treap inorder: ");
            demo.standardInorder();
        } catch (IllegalArgumentException ex) {
            System.out.println("Invalid input: " + ex.getMessage());
        }
    }

    private static int readInt(Scanner scanner) {
        if (!scanner.hasNextInt()) throw new IllegalArgumentException("expected an integer");
        return scanner.nextInt();
    }

    private static int readNonNegativeInt(Scanner scanner) {
        int value = readInt(scanner);
        if (value < 0) throw new IllegalArgumentException("count cannot be negative");
        return value;
    }
}
