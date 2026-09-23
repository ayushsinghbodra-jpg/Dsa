/*
 * Learning perspective for SplayTree
 *
 * 1. Core idea:
 *    A Splay Tree (invented by Daniel Sleator and Robert Tarjan, 1985) is a self-adjusting Binary Search Tree.
 *    Unlike AVL or Red-Black Trees, a Splay Tree stores NO height, balance factors, or color bits!
 *    Instead, whenever any node x is accessed (via search, insert, or delete), it is moved all the way
 *    to the ROOT through a sequence of specific tree rotations called "SPLAYING".
 *
 * 2. Why it matters (Amortized Analysis & Cache Locality):
 *    - Amortized O(log n) time: Any sequence of m operations takes at most O(m log n) time.
 *    - Temporal Locality: In real-world workloads (e.g. network routers, caching, compilers),
 *      recently accessed elements are accessed again frequently. Splaying places recently used
 *      nodes directly at the root, making repeated accesses take blazing O(1) time!
 *
 * 3. The 3 Splay Rotation Operations:
 *    Let x = node being splayed, p = x.parent, g = p.parent (grandparent).
 *    - Case 1: Zig (p is the root, g is null)
 *        Single rotation around p.
 *    - Case 2: Zig-Zig (Both x and p are left children, or both right children - Line shape)
 *        THE CRITICAL TARJAN INSIGHT: Rotate GRANDPARENT g first, then rotate parent p!
 *        Rotating the grandparent first cuts the depth of the entire branch in half,
 *        which is the mathematical secret to achieving amortized O(log n)!
 *    - Case 3: Zig-Zag (x is right child and p is left child, or vice versa - Triangle shape)
 *        Rotate parent p, then rotate grandparent g (identical to AVL double rotation).
 */

import java.util.Scanner;

/**
 * Self-Adjusting Splay Tree Implementation.
 * Achieves amortized O(log n) performance without storing balance metadata.
 */
public class SplayTree {

    /**
     * Splay Tree Node holding key and bidirectional pointer references (left, right, parent).
     */
    private static final class Node {
        int key;        // Data payload
        Node left;      // Left child (< key)
        Node right;     // Right child (> key)
        Node parent;    // Pointer to parent node (essential for bottom-up splaying)

        Node(int key) {
            this.key = key;
            this.left = null;
            this.right = null;
            this.parent = null;
        }
    }

    private Node root; // Root of the splay tree

    /**
     * Rotates subtree left around node 'x'.
     */
    private void rotateLeft(Node x) {
        Node y = x.right; // y becomes the new local root
        if (y == null) return;

        // Step 1: y's left child becomes x's right child
        x.right = y.left;
        if (y.left != null) {
            y.left.parent = x;
        }

        // Step 2: Rewire parent pointers between y and x's parent
        y.parent = x.parent;
        if (x.parent == null) {
            root = y; // x was tree root
        } else if (x == x.parent.left) {
            x.parent.left = y;
        } else {
            x.parent.right = y;
        }

        // Step 3: Link x as y's left child
        y.left = x;
        x.parent = y;
    }

    /**
     * Rotates subtree right around node 'x'.
     */
    private void rotateRight(Node x) {
        Node y = x.left; // y becomes the new local root
        if (y == null) return;

        // Step 1: y's right child becomes x's left child
        x.left = y.right;
        if (y.right != null) {
            y.right.parent = x;
        }

        // Step 2: Rewire parent pointers between y and x's parent
        y.parent = x.parent;
        if (x.parent == null) {
            root = y;
        } else if (x == x.parent.left) {
            x.parent.left = y;
        } else {
            x.parent.right = y;
        }

        // Step 3: Link x as y's right child
        y.right = x;
        x.parent = y;
    }

    /**
     * Splaying: Moves node 'x' to the root of the tree using Zig, Zig-Zig, and Zig-Zag rotations.
     *
     * @param x node to bring to root
     */
    private void splay(Node x) {
        if (x == null) return;

        // Continue until node x becomes the root of the tree (x.parent == null)
        while (x.parent != null) {
            Node p = x.parent;   // Parent
            Node g = p.parent;   // Grandparent (null if p is root)

            // Case 1: Zig Step (Parent p is root, no grandparent)
            if (g == null) {
                if (x == p.left) {
                    rotateRight(p); // x is left child -> right rotate p
                } else {
                    rotateLeft(p);  // x is right child -> left rotate p
                }
            } 
            // Case 2A: Zig-Zig Step (Left-Left Line)
            // Both x and p are left children: x == p.left && p == g.left
            else if (x == p.left && p == g.left) {
                // SLEATOR-TARJAN RULE: Rotate grandparent g FIRST, then rotate parent p!
                rotateRight(g);
                rotateRight(p);
            } 
            // Case 2B: Zag-Zag Step (Right-Right Line)
            // Both x and p are right children: x == p.right && p == g.right
            else if (x == p.right && p == g.right) {
                // Rotate grandparent g FIRST, then rotate parent p!
                rotateLeft(g);
                rotateLeft(p);
            } 
            // Case 3A: Zig-Zag Step (Left-Right Triangle)
            // x is right child of p, and p is left child of g
            else if (x == p.right && p == g.left) {
                rotateLeft(p);   // Rotate parent first
                rotateRight(g);  // Rotate grandparent second
            } 
            // Case 3B: Zag-Zig Step (Right-Left Triangle)
            // x is left child of p, and p is right child of g
            else {
                rotateRight(p);  // Rotate parent first
                rotateLeft(g);   // Rotate grandparent second
            }
        }

        // x is now the confirmed root
        root = x;
    }

    /**
     * Inserts a key into the Splay Tree and splays the new node to the root.
     *
     * @param key integer key to insert
     */
    public void insert(int key) {
        Node parent = null;
        Node current = root;

        // Step 1: Standard BST search for insertion location
        while (current != null) {
            parent = current;
            if (key < current.key) {
                current = current.left;
            } else if (key > current.key) {
                current = current.right;
            } else {
                // Key already exists in tree: splay the existing node to root and return
                splay(current);
                return;
            }
        }

        // Step 2: Create new node and link to parent
        Node node = new Node(key);
        node.parent = parent;

        if (parent == null) {
            root = node;
        } else if (key < parent.key) {
            parent.left = node;
        } else {
            parent.right = node;
        }

        // Step 3: Splay the newly inserted node to the root
        splay(node);
    }

    /**
     * Searches for a key. If found, splays the found node to the root.
     * If absent, splays the LAST accessed node (the closest predecessor or successor) to the root!
     *
     * @param key key to find
     * @return true if key exists, false otherwise
     */
    public boolean search(int key) {
        Node current = root;
        Node last = null; // Tracks last non-null node visited before falling off tree

        while (current != null) {
            last = current;
            if (key == current.key) {
                // Key found! Splay it to the root
                splay(current);
                return true;
            }
            if (key < current.key) {
                current = current.left;
            } else {
                current = current.right;
            }
        }

        // Key not found: Splay the closest node seen to the root
        // This keeps the tree self-balanced even on failed searches!
        if (last != null) {
            splay(last);
        }

        return false;
    }

    /** Returns maximum node in subtree */
    private Node maximum(Node node) {
        while (node.right != null) {
            node = node.right;
        }
        return node;
    }

    /**
     * Joins two disjoint splay trees T1 (all keys < T2) and T2 into a single splay tree.
     *
     * Strategy:
     *   1. Splay the MAXIMUM node of T1 to the root of T1.
     *   2. Since it is the maximum, its right child is GUARANTEED to be null!
     *   3. Attach T2 directly as the right child of T1's root!
     */
    private Node join(Node left, Node right) {
        if (left == null) return right;
        if (right == null) return left;

        // Find maximum node in left tree and splay it to left tree's root
        Node maxLeft = maximum(left);
        splay(maxLeft);

        // Attach right tree as right child of maxLeft
        maxLeft.right = right;
        right.parent = maxLeft;
        maxLeft.parent = null;

        return maxLeft;
    }

    /**
     * Deletes a key from the Splay Tree.
     *
     * Strategy:
     *   1. Search and splay target to the root.
     *   2. Disconnect target's left and right subtrees.
     *   3. Join left and right subtrees.
     *
     * @param key key to delete
     * @return true if key was deleted, false if absent
     */
    public boolean delete(int key) {
        Node target = root;

        // Locate node
        while (target != null && target.key != key) {
            if (key < target.key) {
                target = target.left;
            } else {
                target = target.right;
            }
        }

        if (target == null) {
            return false; // Key does not exist
        }

        // Step 1: Splay target to the root
        splay(target);

        // Step 2: Disconnect children from target
        Node left = root.left;
        Node right = root.right;

        if (left != null) left.parent = null;
        if (right != null) right.parent = null;

        root.left = null;
        root.right = null;
        root.parent = null;

        // Step 3: Join the two separated subtrees to form the new tree
        root = join(left, right);

        return true;
    }

    /** Inorder traversal (sorted order) */
    public void inorder() {
        inorder(root);
        System.out.println();
    }

    private void inorder(Node node) {
        if (node == null) return;
        inorder(node.left);
        System.out.print(node.key + " ");
        inorder(node.right);
    }

    /**
     * Demonstration harness.
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        SplayTree tree = new SplayTree();

        // Non-interactive demonstration
        if (!scanner.hasNextInt()) {
            System.out.println("=== Splay Tree Self-Contained Demonstration ===");
            int[] keys = {10, 50, 40, 30, 20};
            System.out.println("Inserting keys: " + java.util.Arrays.toString(keys));
            for (int k : keys) {
                tree.insert(k);
            }

            System.out.print("In-order traversal: ");
            tree.inorder();

            // Searching 30 splays 30 to root:
            System.out.println("Search 30 (splays 30 to root): " + tree.search(30));
            System.out.println("New root after search:        " + tree.root.key + " (Expected: 30)");

            // Deleting 40
            System.out.println("Deleting 40:                  " + tree.delete(40));
            System.out.print("In-order after deletion:      ");
            tree.inorder();
            return;
        }

        // Interactive mode
        try {
            System.out.print("Enter number of keys: ");
            int count = readNonNegativeInt(scanner);
            System.out.println("Enter " + count + " keys:");
            for (int i = 0; i < count; i++) {
                tree.insert(readInt(scanner));
            }
            System.out.println("In-order traversal:");
            tree.inorder();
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
        if (value < 0) throw new IllegalArgumentException("key count cannot be negative");
        return value;
    }
}
