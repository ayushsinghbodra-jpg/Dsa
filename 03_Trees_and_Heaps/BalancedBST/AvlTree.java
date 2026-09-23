/*
 * Learning perspective for AvlTree
 *
 * 1. Core idea:
 *    An AVL Tree (named after inventors Adelson-Velsky and Landis, 1962) is the first historically
 *    invented Self-Balancing Binary Search Tree.
 *    Balance Factor Invariant:
 *      For EVERY node in the tree:
 *        Balance Factor = height(left_subtree) - height(right_subtree) in {-1, 0, +1}.
 *    If an insertion or deletion causes the balance factor of any node to become +2 or -2,
 *    tree rotations (single or double) are performed in O(1) time to immediately restore balance.
 *
 * 2. Why it matters:
 *    - Guarantees worst-case tree height h < 1.44 * log2(n + 2).
 *    - Search, insertion, and deletion are strictly Theta(log n) even in the worst case!
 *    - More rigidly balanced than Red-Black Trees, making AVL trees faster for lookup-intensive workloads.
 *
 * 3. The 4 Canonical Rotation Cases:
 *    - Left-Left (LL): Tree is heavy on the left-left.
 *        balance > 1 and balance(left) >= 0  ==>  rightRotate(node).
 *    - Right-Right (RR): Tree is heavy on the right-right.
 *        balance < -1 and balance(right) <= 0 ==>  leftRotate(node).
 *    - Left-Right (LR): Left child has a heavy right subtree (zigzag shape).
 *        balance > 1 and balance(left) < 0   ==>  leftRotate(node.left) then rightRotate(node).
 *    - Right-Left (RL): Right child has a heavy left subtree (zigzag shape).
 *        balance < -1 and balance(right) > 0  ==>  rightRotate(node.right) then leftRotate(node).
 */

import java.util.Scanner;

/**
 * Self-Balancing AVL Tree Implementation.
 * Supports O(log n) insertion, deletion, search, and dynamic tree rotations.
 */
public class AvlTree {

    /**
     * AVL Tree Node holding value, child pointers, and cached subtree height.
     */
    public static final class Node {
        public int val;       // Data payload
        public Node left;     // Pointer to left child
        public Node right;    // Pointer to right child
        public int height;    // Subtree height (1 for leaf node)

        public Node(int val) {
            this.val = val;
            this.height = 1; // Leaf node starts with height 1
            this.left = null;
            this.right = null;
        }
    }

    /** Returns minimum node in subtree by following left pointers */
    public Node findMin(Node node) {
        if (node == null) return null;
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    /** Returns maximum node in subtree by following right pointers */
    public Node findMax(Node node) {
        if (node == null) return null;
        while (node.right != null) {
            node = node.right;
        }
        return node;
    }

    /** Helper: Returns height of a node (0 if node is null) */
    public int getHeight(Node node) {
        return node == null ? 0 : node.height;
    }

    /**
     * Returns the balance factor: height(left) - height(right).
     *   > 1  : Left-heavy (requires right rotation)
     *   < -1 : Right-heavy (requires left rotation)
     *   -1, 0, 1 : Balanced
     */
    public int getBalance(Node node) {
        return node == null ? 0 : getHeight(node.left) - getHeight(node.right);
    }

    /**
     * Performs a Single Left Rotation around 'node'.
     *
     * Transformation:
     *        node                     newRoot
     *           \                     /     \
     *         newRoot      ===>     node    temp.right
     *         /     \                 \
     *       temp  temp.right         temp
     *
     * @param node the pivot node
     * @return the new root of this subtree (newRoot)
     */
    public Node leftRotate(Node node) {
        Node newRoot = node.right; // The right child becomes the new root
        Node temp = newRoot.left;  // Subtree between node and newRoot

        // Step 1: Perform pointer rotation
        newRoot.left = node;       // 'node' becomes the left child of newRoot
        node.right = temp;         // 'temp' becomes the right child of 'node'

        // Step 2: Recalculate heights (MUST update 'node' first since it is now below newRoot!)
        node.height = 1 + Math.max(getHeight(node.left), getHeight(node.right));
        newRoot.height = 1 + Math.max(getHeight(newRoot.left), getHeight(newRoot.right));

        // Return new local root
        return newRoot;
    }

    /**
     * Performs a Single Right Rotation around 'node'.
     *
     * Transformation:
     *          node                  newRoot
     *         /                      /     \
     *      newRoot        ===>     temp.left  node
     *      /     \                           /
     *   temp.left temp                     temp
     *
     * @param node the pivot node
     * @return the new root of this subtree (newRoot)
     */
    public Node rightRotate(Node node) {
        Node newRoot = node.left;  // The left child becomes the new root
        Node temp = newRoot.right; // Subtree between newRoot and node

        // Step 1: Perform pointer rotation
        newRoot.right = node;      // 'node' becomes the right child of newRoot
        node.left = temp;          // 'temp' becomes the left child of 'node'

        // Step 2: Recalculate heights (update 'node' first, then newRoot)
        node.height = 1 + Math.max(getHeight(node.left), getHeight(node.right));
        newRoot.height = 1 + Math.max(getHeight(newRoot.left), getHeight(newRoot.right));

        return newRoot;
    }

    /**
     * Inserts a value and restores AVL balance along the path back to the root.
     * Duplicate values are ignored.
     *
     * Time Complexity:  O(log n)
     * Space Complexity: O(log n) recursion call stack.
     *
     * @param node root of the active subtree
     * @param val  value to insert
     * @return updated subtree root
     */
    public Node insert(Node node, int val) {
        // Base case: Found insertion location -> create new leaf node
        if (node == null) {
            return new Node(val);
        }

        // Standard BST insertion
        if (val < node.val) {
            node.left = insert(node.left, val);
        } else if (val > node.val) {
            node.right = insert(node.right, val);
        } else {
            return node; // Duplicate key: ignore and return unchanged node
        }

        // Step 1: Update height of this ancestor node
        node.height = 1 + Math.max(getHeight(node.left), getHeight(node.right));

        // Step 2: Check balance factor to determine if this node became unbalanced
        int balance = getBalance(node);

        // Case 1: Left-Left (LL) Case -> Single Right Rotation
        // Node is left-heavy (balance > 1) and the inserted key went into the left child's left subtree
        if (balance > 1 && val < node.left.val) {
            return rightRotate(node);
        }

        // Case 2: Right-Right (RR) Case -> Single Left Rotation
        // Node is right-heavy (balance < -1) and inserted key went into right child's right subtree
        if (balance < -1 && val > node.right.val) {
            return leftRotate(node);
        }

        // Case 3: Left-Right (LR) Case -> Double Rotation (Left rotate child, then Right rotate node)
        // Node is left-heavy, but inserted key went into left child's right subtree (zigzag)
        if (balance > 1 && val > node.left.val) {
            node.left = leftRotate(node.left); // Straighten the zigzag into a line
            return rightRotate(node);          // Balance the line
        }

        // Case 4: Right-Left (RL) Case -> Double Rotation (Right rotate child, then Left rotate node)
        // Node is right-heavy, but inserted key went into right child's left subtree (zigzag)
        if (balance < -1 && val < node.right.val) {
            node.right = rightRotate(node.right); // Straighten the zigzag
            return leftRotate(node);              // Balance the line
        }

        // Node is balanced; return unchanged
        return node;
    }

    /**
     * Deletes a value from the AVL tree and rebalances the tree on the return path.
     *
     * Time Complexity:  O(log n)
     * Space Complexity: O(log n)
     *
     * @param node root of the subtree
     * @param val  value to delete
     * @return updated subtree root
     */
    public Node delete(Node node, int val) {
        if (node == null) {
            return null; // Value not present
        }

        // Step 1: Standard BST deletion search
        if (val < node.val) {
            node.left = delete(node.left, val);
        } else if (val > node.val) {
            node.right = delete(node.right, val);
        } else {
            // Target node located!
            // Case A: 0 or 1 child
            if (node.left == null) {
                return node.right;
            } else if (node.right == null) {
                return node.left;
            }

            // Case B: 2 children -> replace with inorder successor (min of right subtree)
            Node minNode = findMin(node.right);
            node.val = minNode.val;
            node.right = delete(node.right, minNode.val);
        }

        // Step 2: Update height
        node.height = 1 + Math.max(getHeight(node.left), getHeight(node.right));

        // Step 3: Rebalance if balance factor was violated by deletion
        int balance = getBalance(node);

        // Case 1: Left-Left deletion case
        if (balance > 1 && getBalance(node.left) >= 0) {
            return rightRotate(node);
        }

        // Case 2: Left-Right deletion case
        if (balance > 1 && getBalance(node.left) < 0) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }

        // Case 3: Right-Right deletion case
        if (balance < -1 && getBalance(node.right) <= 0) {
            return leftRotate(node);
        }

        // Case 4: Right-Left deletion case
        if (balance < -1 && getBalance(node.right) > 0) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }

        return node;
    }

    /** Inorder traversal (Left, Root, Right): prints sorted order */
    public void inorderTraversal(Node node) {
        if (node == null) return;
        inorderTraversal(node.left);
        System.out.print(node.val + " ");
        inorderTraversal(node.right);
    }

    /** Searches for a value in O(log n) time */
    public Node search(Node node, int val) {
        if (node == null || node.val == val) {
            return node;
        }
        return val < node.val ? search(node.left, val) : search(node.right, val);
    }

    /**
     * Demonstration harness.
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        AvlTree tree = new AvlTree();

        // Self-contained demo if no stdin input is provided
        if (!scanner.hasNextInt()) {
            System.out.println("=== AVL Tree Self-Contained Demonstration ===");
            // Inserting sequence [30, 20, 10, 25, 40, 50]
            // Standard BST without rebalancing would create a skewed tree.
            // AVL rotations maintain tight logarithmic height!
            int[] values = {30, 20, 10, 25, 40, 50};
            Node root = null;
            System.out.println("Inserting values: " + java.util.Arrays.toString(values));
            for (int v : values) {
                root = tree.insert(root, v);
            }

            System.out.print("Inorder (sorted): ");
            tree.inorderTraversal(root);
            System.out.println("\nHeight:           " + tree.getHeight(root));
            System.out.println("Search 25:        " + (tree.search(root, 25) != null));

            System.out.println("Deleting 20...");
            root = tree.delete(root, 20);
            System.out.print("Inorder after deletion: ");
            tree.inorderTraversal(root);
            System.out.println();
            return;
        }

        try {
            System.out.print("Enter number of values: ");
            int count = readNonNegativeInt(scanner);
            Node root = null;
            System.out.println("Enter " + count + " values:");
            for (int index = 0; index < count; index++) {
                root = tree.insert(root, readInt(scanner));
            }

            System.out.print("Inorder: ");
            tree.inorderTraversal(root);
            System.out.println();
            System.out.println("Height: " + tree.getHeight(root));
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
        if (value < 0) throw new IllegalArgumentException("count cannot be negative");
        return value;
    }
}