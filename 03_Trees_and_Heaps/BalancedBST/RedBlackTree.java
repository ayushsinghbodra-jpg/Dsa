/*
 * Learning perspective for RedBlackTree
 *
 * 1. Core idea:
 *    A Red-Black Tree is a self-balancing binary search tree where each node stores an extra bit:
 *    its color (RED or BLACK). By constraining the node colors on any simple path from the root
 *    to a leaf, Red-Black Trees ensure that no path is more than twice as long as any other path,
 *    guaranteeing that the tree is approximately balanced:
 *      Tree Height h <= 2 * log2(n + 1).
 *
 * 2. The 5 Invariable Red-Black Properties (CLRS):
 *    1. Every node is either RED or BLACK.
 *    2. The root is always BLACK.
 *    3. Every leaf (the shared 'nil' sentinel) is BLACK.
 *    4. If a node is RED, then BOTH of its children MUST be BLACK (no two RED nodes in a row!).
 *    5. For each node, all simple paths from the node to descendant leaves contain the same number
 *       of black nodes (known as the Black-Height: bh(x)).
 *
 * 3. Why it matters:
 *    - Red-Black trees are the industry standard balanced search tree.
 *    - Used in Java's java.util.TreeMap, TreeSet, and HashMap (when bucket collision chains exceed 8).
 *    - Used in C++ std::map, std::set, and the Linux kernel Completely Fair Scheduler (CFS).
 *    - Insertions require at most 2 rotations; Deletions require at most 3 rotations!
 *
 * 4. Line-by-Line Mental Model:
 *    - Sentinel 'nil': Instead of using Java 'null', a dedicated black sentinel object represents
 *      all leaves and the parent of the root. This eliminates tedious null checks in fix-up logic.
 *    - insertFixup:
 *        While parent is RED:
 *          - If uncle is RED: Recolor parent and uncle BLACK, grandparent RED. Propagate up!
 *          - If uncle is BLACK and zigzag: Rotate parent to convert triangle into straight line.
 *          - If uncle is BLACK and line: Recolor parent BLACK, grandparent RED, rotate grandparent.
 *    - deleteFixup:
 *        Resolves the "Double-Black" violation when a black node is spliced out.
 */

import java.util.Scanner;

/**
 * A complete sentinel-based Red-Black Tree implementation following CLRS.
 * Guarantees O(log n) search, insertion, and deletion with O(1) rotations.
 */
public class RedBlackTree {
    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private final Node nil; // The unique, shared black sentinel leaf node
    private Node root;      // Root node of the tree

    /**
     * Internal Red-Black Tree Node.
     */
    private static final class Node {
        private int val;        // Stored key
        private Node left;      // Left child pointer
        private Node right;     // Right child pointer
        private Node parent;    // Parent pointer
        private boolean isRed;  // Color flag: true = RED, false = BLACK

        private Node(int val, boolean isRed) {
            this.val = val;
            this.isRed = isRed;
        }
    }

    /**
     * Initializes an empty Red-Black Tree with a shared black sentinel leaf (nil).
     */
    public RedBlackTree() {
        // Instantiate the unique black sentinel node
        nil = new Node(0, BLACK);
        nil.left = nil;
        nil.right = nil;
        nil.parent = nil;

        // An empty tree's root points to nil
        root = nil;
    }

    /**
     * Left Rotation around 'node'.
     *
     * Transformation:
     *        node                        replacement
     *           \                        /         \
     *        replacement      ===>     node      replacement.right
     *        /         \                  \
     *  replacement.left replacement.right replacement.left
     */
    private void leftRotate(Node node) {
        Node replacement = node.right; // Set replacement as right child of node

        // Step 1: Turn replacement's left subtree into node's right subtree
        node.right = replacement.left;
        if (replacement.left != nil) {
            replacement.left.parent = node;
        }

        // Step 2: Link node's parent to replacement
        replacement.parent = node.parent;
        if (node.parent == nil) {
            root = replacement; // node was root, so replacement becomes root
        } else if (node == node.parent.left) {
            node.parent.left = replacement;
        } else {
            node.parent.right = replacement;
        }

        // Step 3: Put node on replacement's left
        replacement.left = node;
        node.parent = replacement;
    }

    /**
     * Right Rotation around 'node'.
     *
     * Transformation:
     *          node                       replacement
     *         /                           /         \
     *    replacement          ===>   replacement.left node
     *    /         \                                  /
     * replacement.left replacement.right replacement.right
     */
    private void rightRotate(Node node) {
        Node replacement = node.left; // Set replacement as left child of node

        // Step 1: Turn replacement's right subtree into node's left subtree
        node.left = replacement.right;
        if (replacement.right != nil) {
            replacement.right.parent = node;
        }

        // Step 2: Link node's parent to replacement
        replacement.parent = node.parent;
        if (node.parent == nil) {
            root = replacement;
        } else if (node == node.parent.left) {
            node.parent.left = replacement;
        } else {
            node.parent.right = replacement;
        }

        // Step 3: Put node on replacement's right
        replacement.right = node;
        node.parent = replacement;
    }

    /**
     * Restores Red-Black properties after a newly inserted RED node.
     * Fixes consecutive RED violations (Property 4).
     *
     * @param node the newly inserted red node
     */
    private void insertFixup(Node node) {
        // While the parent is RED, there is a violation: a RED node has a RED parent!
        while (node.parent.isRed) {
            // Case Branch A: Parent is the LEFT child of Grandparent
            if (node.parent == node.parent.parent.left) {
                // Uncle is the right child of Grandparent
                Node uncle = node.parent.parent.right;

                // Case 1: Uncle is RED (Recoloring Case)
                // Both parent and uncle are RED!
                // Fix: Push blackness down from grandparent to parent and uncle.
                if (uncle.isRed) {
                    node.parent.isRed = BLACK;
                    uncle.isRed = BLACK;
                    node.parent.parent.isRed = RED; // Grandparent becomes RED
                    node = node.parent.parent;     // Move up to grandparent to check for higher violations
                } 
                // Case 2 & 3: Uncle is BLACK
                else {
                    // Case 2: Node is a RIGHT child (Triangle / Zigzag Shape)
                    // Fix: Left rotate parent to convert into a straight line (Case 3)
                    if (node == node.parent.right) {
                        node = node.parent;
                        leftRotate(node);
                    }
                    // Case 3: Node is a LEFT child (Line / Straight Shape)
                    // Fix: Recolor parent BLACK, grandparent RED, and Right Rotate grandparent
                    node.parent.isRed = BLACK;
                    node.parent.parent.isRed = RED;
                    rightRotate(node.parent.parent);
                }
            } 
            // Case Branch B: Parent is the RIGHT child of Grandparent (Symmetric mirror of Branch A)
            else {
                Node uncle = node.parent.parent.left;

                // Case 1 Mirror: Uncle is RED
                if (uncle.isRed) {
                    node.parent.isRed = BLACK;
                    uncle.isRed = BLACK;
                    node.parent.parent.isRed = RED;
                    node = node.parent.parent;
                } 
                // Case 2 & 3 Mirror: Uncle is BLACK
                else {
                    // Case 2 Mirror: Triangle shape -> Right rotate parent
                    if (node == node.parent.left) {
                        node = node.parent;
                        rightRotate(node);
                    }
                    // Case 3 Mirror: Line shape -> Left rotate grandparent
                    node.parent.isRed = BLACK;
                    node.parent.parent.isRed = RED;
                    leftRotate(node.parent.parent);
                }
            }
        }

        // Property 2: Root must ALWAYS be BLACK
        root.isRed = BLACK;
    }

    /**
     * Subroutine to transplant subtrees: replaces subtree rooted at oldNode with newNode.
     */
    private void transplant(Node oldNode, Node newNode) {
        if (oldNode.parent == nil) {
            root = newNode; // oldNode was root
        } else if (oldNode == oldNode.parent.left) {
            oldNode.parent.left = newNode;
        } else {
            oldNode.parent.right = newNode;
        }
        newNode.parent = oldNode.parent;
    }

    /**
     * Restores Red-Black properties after deleting a BLACK node.
     * Deleting a black node removes 1 from the black-height of paths through it,
     * introducing a hypothetical "Double-Black" node.
     *
     * @param node the node bearing the extra blackness
     */
    private void deleteFixup(Node node) {
        // Continue while node is NOT the root and is BLACK (Double-Black)
        while (node != root && !node.isRed) {
            // Case Branch A: Node is a LEFT child
            if (node == node.parent.left) {
                Node sibling = node.parent.right; // Sibling on the right

                // Case 1: Sibling is RED
                // Fix: Recolor sibling BLACK, parent RED, and left rotate parent.
                // This converts Case 1 into Case 2, 3, or 4!
                if (sibling.isRed) {
                    sibling.isRed = BLACK;
                    node.parent.isRed = RED;
                    leftRotate(node.parent);
                    sibling = node.parent.right; // New sibling is now black
                }

                // Case 2: Sibling is BLACK and BOTH sibling's children are BLACK
                // Fix: Sibling becomes RED. The extra blackness moves up to parent!
                if (!sibling.left.isRed && !sibling.right.isRed) {
                    sibling.isRed = RED;
                    node = node.parent; // Parent absorbs the extra blackness
                } 
                else {
                    // Case 3: Sibling is BLACK, near child is RED, far child is BLACK (Zigzag)
                    // Fix: Recolor near child BLACK, sibling RED, right rotate sibling.
                    // Converts into Case 4!
                    if (!sibling.right.isRed) {
                        sibling.left.isRed = BLACK;
                        sibling.isRed = RED;
                        rightRotate(sibling);
                        sibling = node.parent.right; // New sibling has RED right child
                    }

                    // Case 4: Sibling is BLACK and far child (right child) is RED (Line)
                    // Fix: Sibling gets parent's color, parent becomes BLACK, far child becomes BLACK,
                    // and left rotate parent. Terminal case!
                    sibling.isRed = node.parent.isRed;
                    node.parent.isRed = BLACK;
                    sibling.right.isRed = BLACK;
                    leftRotate(node.parent);
                    node = root; // Terminate loop
                }
            } 
            // Case Branch B: Node is a RIGHT child (Symmetric mirror of Branch A)
            else {
                Node sibling = node.parent.left;

                // Case 1 Mirror: Sibling is RED
                if (sibling.isRed) {
                    sibling.isRed = BLACK;
                    node.parent.isRed = RED;
                    rightRotate(node.parent);
                    sibling = node.parent.left;
                }

                // Case 2 Mirror: Both sibling's children are BLACK
                if (!sibling.right.isRed && !sibling.left.isRed) {
                    sibling.isRed = RED;
                    node = node.parent;
                } else {
                    // Case 3 Mirror: Near child is RED
                    if (!sibling.left.isRed) {
                        sibling.right.isRed = BLACK;
                        sibling.isRed = RED;
                        leftRotate(sibling);
                        sibling = node.parent.left;
                    }

                    // Case 4 Mirror: Far child is RED
                    sibling.isRed = node.parent.isRed;
                    node.parent.isRed = BLACK;
                    sibling.left.isRed = BLACK;
                    rightRotate(node.parent);
                    node = root;
                }
            }
        }

        // Color node BLACK (absorbs the extra blackness)
        node.isRed = BLACK;
    }

    /**
     * Inserts a key into the Red-Black Tree.
     * New nodes are ALWAYS inserted as RED initially to preserve Property 5 (Black-Height).
     *
     * Time Complexity:  Theta(log n)
     * Space Complexity: O(1) auxiliary space (iterative insertion).
     *
     * @param val key to insert
     */
    public void insert(int val) {
        // Step 1: Allocate new node colored RED
        Node inserted = new Node(val, RED);
        inserted.left = nil;
        inserted.right = nil;
        inserted.parent = nil;

        // Step 2: Standard BST search to find insertion position
        Node parent = nil;
        Node current = root;
        while (current != nil) {
            parent = current;
            current = inserted.val < current.val ? current.left : current.right;
        }

        // Step 3: Link parent to the new node
        inserted.parent = parent;
        if (parent == nil) {
            root = inserted; // Tree was empty; inserted node is root
        } else if (inserted.val < parent.val) {
            parent.left = inserted;
        } else {
            parent.right = inserted;
        }

        // Step 4: Fix any color violations introduced by the new RED node
        insertFixup(inserted);
    }

    /** Searches for a key in O(log n) time */
    public boolean search(int val) {
        Node current = root;
        while (current != nil && current.val != val) {
            current = val < current.val ? current.left : current.right;
        }
        return current != nil;
    }

    /** Returns minimum node in subtree */
    private Node minimum(Node node) {
        while (node.left != nil) {
            node = node.left;
        }
        return node;
    }

    /**
     * Removes a key from the Red-Black Tree.
     *
     * Time Complexity:  Theta(log n)
     * Space Complexity: O(1)
     *
     * @param val key to remove
     * @return true if key was found and removed, false otherwise
     */
    public boolean remove(int val) {
        // Step 1: Locate node to delete
        Node deleted = root;
        while (deleted != nil && deleted.val != val) {
            deleted = val < deleted.val ? deleted.left : deleted.right;
        }

        // If key not found, return false
        if (deleted == nil) {
            return false;
        }

        Node replacement;
        Node moved = deleted;
        boolean originalColor = moved.isRed; // Track original color of the physically removed node

        // Step 2: Perform structural deletion
        // Case A: No left child
        if (deleted.left == nil) {
            replacement = deleted.right;
            transplant(deleted, deleted.right);
        } 
        // Case B: No right child
        else if (deleted.right == nil) {
            replacement = deleted.left;
            transplant(deleted, deleted.left);
        } 
        // Case C: Two children -> find successor
        else {
            moved = minimum(deleted.right);
            originalColor = moved.isRed;
            replacement = moved.right;

            if (moved.parent == deleted) {
                replacement.parent = moved;
            } else {
                transplant(moved, moved.right);
                moved.right = deleted.right;
                moved.right.parent = moved;
            }

            transplant(deleted, moved);
            moved.left = deleted.left;
            moved.left.parent = moved;
            moved.isRed = deleted.isRed;
        }

        // Step 3: If the physically removed node was BLACK, Black-Height was disturbed!
        // Launch delete fix-up starting from the replacement node.
        if (originalColor == BLACK) {
            deleteFixup(replacement);
        }

        return true;
    }

    /** Inorder traversal printing value and color tag: [R] or [B] */
    public void inorder() {
        inorder(root);
        System.out.println();
    }

    private void inorder(Node node) {
        if (node != nil) {
            inorder(node.left);
            System.out.print(node.val + "[" + color(node) + "] ");
            inorder(node.right);
        }
    }

    private String color(Node node) {
        return node.isRed ? "R" : "B";
    }

    /**
     * Demonstration harness.
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        RedBlackTree tree = new RedBlackTree();

        // Non-interactive demonstration
        if (!scanner.hasNextInt()) {
            System.out.println("=== Red-Black Tree Self-Contained Demonstration ===");
            int[] keys = {10, 20, 30, 15, 25, 5, 1};
            System.out.println("Inserting keys: " + java.util.Arrays.toString(keys));
            for (int k : keys) {
                tree.insert(k);
            }

            System.out.print("In-order traversal with colors: ");
            tree.inorder();

            System.out.println("Search 15: " + tree.search(15));
            System.out.println("Search 99: " + tree.search(99));

            System.out.println("Deleting 20: " + tree.remove(20));
            System.out.print("In-order traversal after deleting 20: ");
            tree.inorder();
            return;
        }

        // Interactive mode
        try {
            System.out.print("Enter number of keys: ");
            int count = readNonNegativeInt(scanner);
            System.out.println("Enter " + count + " keys:");
            for (int index = 0; index < count; index++) {
                tree.insert(readInt(scanner));
            }
            System.out.println("In-order traversal:");
            tree.inorder();
        } catch (IllegalArgumentException exception) {
            System.out.println("Invalid input: " + exception.getMessage());
        }
    }

    private static int readInt(Scanner scanner) {
        if (!scanner.hasNextInt()) throw new IllegalArgumentException("expected an integer");
        return scanner.nextInt();
    }

    private static int readNonNegativeInt(Scanner scanner) {
        int value = readInt(scanner);
        if (value < 0) throw new IllegalArgumentException("key count cannot be negative");
        return value;
    }
}
