/*
 * Learning perspective for BinarySearchTree
 *
 * 1. Core idea:
 *    A Binary Search Tree (BST) is a hierarchical node-based binary tree data structure
 *    possessing the Binary Search Property:
 *      For any given node N:
 *        - Every key in the LEFT subtree of N is strictly less than N.val:   val_left < N.val
 *        - Every key in the RIGHT subtree of N is greater or equal to N.val: val_right >= N.val
 *    This ordering invariant enables logarithmic average search, insertion, and deletion.
 *
 * 2. Why it matters:
 *    - Serves as the conceptual foundation for all self-balancing search trees (AVL, Red-Black, Splay, Treap).
 *    - Inorder traversal on a BST produces keys in strictly non-decreasing sorted order.
 *    - Time Complexity:
 *        - Average Case (balanced tree): O(log n) for search, insert, and delete.
 *        - Worst Case (degenerate/skewed tree resembling a linked list): O(n).
 *
 * 3. Line-by-Line Mental Model:
 *    - Insertion: Compare val with root.val -> go left if smaller, right if greater/equal.
 *    - Deletion (Hibbard Deletion):
 *        - Leaf (0 children): simply return null.
 *        - 1 child: bypass node and return its surviving child.
 *        - 2 children: replace node's value with its Inorder Successor (minimum node in right subtree),
 *          then recursively delete the successor from the right subtree.
 *    - Inorder Successor of node P:
 *        - If P has a right subtree: minimum of right subtree (findMin(P.right)).
 *        - Otherwise: lowest ancestor of P whose left child is also an ancestor of P.
 *    - Validation (isValidBST): Must maintain valid range (minBound, maxBound) across the entire subtree!
 */

import java.util.LinkedList;
import java.util.Queue;
import java.util.Scanner;

/**
 * Demonstrates common operations on a Binary Search Tree (BST).
 * Includes search, insertion, Hibbard deletion, traversals, height,
 * balance check, range validation, and successor/predecessor lookup.
 */
public class BinarySearchTree {

    /**
     * Binary Search Tree Node definition.
     */
    public static final class TreeNode {
        public int val;         // Node value
        public TreeNode left;   // Pointer to left subtree (< val)
        public TreeNode right;  // Pointer to right subtree (>= val)

        public TreeNode(int val) {
            this.val = val;
            this.left = null;
            this.right = null;
        }
    }

    /**
     * Finds the node with the minimum value in the subtree rooted at 'root'.
     *
     * Invariant: Because all smaller elements are placed in the left subtree,
     * the minimum element is located by following left pointers as far as possible!
     *
     * Time Complexity:  O(h) where h is tree height.
     * Space Complexity: O(1) iterative traversal.
     *
     * @param root subtree root
     * @return node containing minimum value, or null if tree is empty
     */
    public TreeNode findMin(TreeNode root) {
        if (root == null) {
            return null; // Empty tree has no minimum
        }

        // Traverse down the leftmost branch until reaching a node with no left child
        while (root.left != null) {
            root = root.left;
        }

        // 'root' is now the leftmost node (the minimum)
        return root;
    }

    /**
     * Finds the node with the maximum value in the subtree rooted at 'root'.
     *
     * Invariant: Symmetrically, follow right pointers as far as possible.
     *
     * Time Complexity:  O(h)
     * Space Complexity: O(1)
     *
     * @param root subtree root
     * @return node containing maximum value, or null if empty
     */
    public TreeNode findMax(TreeNode root) {
        if (root == null) {
            return null;
        }

        // Follow right pointers to the rightmost leaf
        while (root.right != null) {
            root = root.right;
        }

        return root;
    }

    /**
     * Inserts a value into a non-empty BST.
     * Values strictly smaller go to the left; equal or larger values go to the right.
     *
     * Time Complexity:  O(h) where h is tree height (O(log n) balanced, O(n) skewed).
     * Space Complexity: O(h) recursion stack frames.
     *
     * @param root non-null root of the BST
     * @param val  value to insert
     */
    public void insert(TreeNode root, int val) {
        // Decision 1: Should 'val' go into the left subtree?
        if (val < root.val) {
            // If left spot is open, link the new node directly here
            if (root.left == null) {
                root.left = new TreeNode(val);
            } else {
                // Otherwise, recursively descend down the left branch
                insert(root.left, val);
            }
        } 
        // Decision 2: 'val' is greater than or equal to root.val -> goes into right subtree
        else {
            // If right spot is open, link the new node directly here
            if (root.right == null) {
                root.right = new TreeNode(val);
            } else {
                // Otherwise, recursively descend down the right branch
                insert(root.right, val);
            }
        }
    }

    /**
     * Searches for a target value in the BST.
     *
     * Time Complexity:  O(h)
     * Space Complexity: O(h) recursion stack space.
     *
     * @param root root of the subtree to search
     * @param val  target value
     * @return true if target exists in tree, false otherwise
     */
    public boolean search(TreeNode root, int val) {
        // Base case 1: Reached null without finding target
        if (root == null) {
            return false;
        }

        // Base case 2: Match found!
        if (root.val == val) {
            return true;
        }

        // If target is smaller than current node's value, search left subtree
        if (val < root.val) {
            return search(root.left, val);
        } 
        // If target is larger than current node's value, search right subtree
        else {
            return search(root.right, val);
        }
    }

    /**
     * Deletes a value from the BST while strictly preserving the BST ordering property.
     * (Hibbard Deletion Algorithm, 1962).
     *
     * @param root root of the subtree being modified
     * @param val  value to delete
     * @return updated root pointer of this subtree (allows parent pointer rewiring)
     */
    public TreeNode delete(TreeNode root, int val) {
        // Base case: Value not found in tree
        if (root == null) {
            return null;
        }

        // Step 1: Locate the target node to delete
        if (val < root.val) {
            // Value is smaller: delete from left subtree and reattach result
            root.left = delete(root.left, val);
        } else if (val > root.val) {
            // Value is larger: delete from right subtree and reattach result
            root.right = delete(root.right, val);
        } 
        // Step 2: Found the node to delete (root.val == val)!
        else {
            // Case A: Node has NO children (Leaf Node)
            if (root.left == null && root.right == null) {
                return null; // Return null so parent pointer becomes null
            }

            // Case B: Node has ONLY ONE child
            if (root.left == null) {
                return root.right; // Splice out node and promote its right child
            } else if (root.right == null) {
                return root.left;  // Splice out node and promote its left child
            }

            // Case C: Node has TWO children!
            // Strategy: Replace current node's value with its Inorder Successor
            // (the smallest value in its right subtree), then delete that successor node.
            // Why Inorder Successor? Because it is guaranteed to be:
            //   1. Greater than everything in root's left subtree
            //   2. Less than or equal to everything remaining in root's right subtree
            TreeNode minNode = findMin(root.right);

            // Copy successor value into current root
            root.val = minNode.val;

            // Delete the duplicate successor node from the right subtree
            root.right = delete(root.right, minNode.val);
        }

        return root;
    }

    /** Inorder traversal (Left, Root, Right): prints sorted order */
    public void inorderTraversal(TreeNode root) {
        if (root == null) return;
        inorderTraversal(root.left);
        System.out.print(root.val + " ");
        inorderTraversal(root.right);
    }

    /** Preorder traversal (Root, Left, Right) */
    public void preorderTraversal(TreeNode root) {
        if (root == null) return;
        System.out.print(root.val + " ");
        preorderTraversal(root.left);
        preorderTraversal(root.right);
    }

    /** Postorder traversal (Left, Right, Root) */
    public void postorderTraversal(TreeNode root) {
        if (root == null) return;
        postorderTraversal(root.left);
        postorderTraversal(root.right);
        System.out.print(root.val + " ");
    }

    /** Level-order traversal using BFS queue */
    public void levelOrderTraversal(TreeNode root) {
        if (root == null) return;
        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);
        while (!queue.isEmpty()) {
            TreeNode current = queue.poll();
            System.out.print(current.val + " ");
            if (current.left != null) queue.offer(current.left);
            if (current.right != null) queue.offer(current.right);
        }
    }

    /**
     * Calculates the height of the tree (number of edges on longest root-to-leaf path).
     * An empty tree has height -1; a single root node has height 0.
     *
     * @param root subtree root
     * @return height integer
     */
    public int findHeight(TreeNode root) {
        // Base case: Empty tree definition
        if (root == null) {
            return -1;
        }

        // Postorder computation: Height = 1 + max(height(left), height(right))
        int leftHeight = findHeight(root.left);
        int rightHeight = findHeight(root.right);

        return Math.max(leftHeight, rightHeight) + 1;
    }

    /**
     * Checks if a tree is height-balanced (AVL property: |height(left) - height(right)| <= 1 at every node).
     *
     * @param root root of tree
     * @return true if balanced, false otherwise
     */
    public boolean isBalanced(TreeNode root) {
        if (root == null) {
            return true;
        }

        int leftHeight = findHeight(root.left);
        int rightHeight = findHeight(root.right);

        // Check if balance condition is violated at current node
        if (Math.abs(leftHeight - rightHeight) > 1) {
            return false;
        }

        // Recursively check left and right subtrees
        return isBalanced(root.left) && isBalanced(root.right);
    }

    /**
     * Validates whether a binary tree satisfies the BST property across all nodes.
     *
     * Common Trap: Simply checking 'node.left.val < node.val' is NOT sufficient!
     * Every node in the left subtree must be smaller than the root, not just the immediate child.
     * Solution: Pass down allowed range bounds (minAllowed, maxAllowed).
     *
     * Time Complexity:  Theta(n)
     * Space Complexity: O(h)
     */
    public boolean isValidBST(TreeNode root) {
        return isValidBSTHelper(root, Long.MIN_VALUE, Long.MAX_VALUE);
    }

    private boolean isValidBSTHelper(TreeNode node, long minAllowed, long maxAllowed) {
        // Empty subtree is valid
        if (node == null) {
            return true;
        }

        // Current node's value must fall strictly within the allowed range
        if (node.val < minAllowed || node.val >= maxAllowed) {
            return false;
        }

        // Left child must be < node.val (new upper bound is node.val)
        // Right child must be >= node.val (new lower bound is node.val)
        return isValidBSTHelper(node.left, minAllowed, node.val)
            && isValidBSTHelper(node.right, node.val, maxAllowed);
    }

    /**
     * Finds the Inorder Successor of node 'p' (the node with the smallest value strictly greater than p.val).
     *
     * @param root tree root
     * @param p    target node
     * @return Inorder successor node, or null if p is the maximum
     */
    public TreeNode findInorderSuccessor(TreeNode root, TreeNode p) {
        // Case 1: If 'p' has a right subtree, the successor is simply the MINIMUM of that right subtree!
        if (p.right != null) {
            return findMin(p.right);
        }

        // Case 2: 'p' does NOT have a right subtree.
        // The successor is the lowest ancestor of 'p' whose left child is also an ancestor of 'p'.
        TreeNode successor = null;
        while (root != null) {
            if (p.val < root.val) {
                // If p is to the left of current ancestor, current ancestor is a potential successor!
                successor = root;
                root = root.left; // Search left for a tighter candidate
            } else if (p.val > root.val) {
                // If p is to the right, current ancestor is smaller than p; cannot be successor
                root = root.right;
            } else {
                break; // Found node p
            }
        }

        return successor;
    }

    /**
     * Finds the Inorder Predecessor of node 'p' (the node with the greatest value strictly less than p.val).
     * Dual of findInorderSuccessor.
     */
    public TreeNode findInorderPredecessor(TreeNode root, TreeNode p) {
        if (p.left != null) {
            return findMax(p.left);
        }

        TreeNode predecessor = null;
        while (root != null) {
            if (p.val > root.val) {
                predecessor = root; // Candidate predecessor
                root = root.right;
            } else if (p.val < root.val) {
                root = root.left;
            } else {
                break;
            }
        }

        return predecessor;
    }

    /**
     * Demonstration harness.
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        BinarySearchTree tree = new BinarySearchTree();

        // Fallback demo if no stdin input is provided
        if (!scanner.hasNextInt()) {
            System.out.println("=== Binary Search Tree Self-Contained Demonstration ===");
            int[] values = {50, 30, 20, 40, 70, 60, 80};
            TreeNode root = new TreeNode(values[0]);
            System.out.println("Inserting values: " + java.util.Arrays.toString(values));
            for (int i = 1; i < values.length; i++) {
                tree.insert(root, values[i]);
            }

            // Inorder traversal yields sorted sequence
            System.out.print("Inorder (sorted): ");
            tree.inorderTraversal(root);

            System.out.println("\nMinimum:          " + valueOf(tree.findMin(root)));
            System.out.println("Maximum:          " + valueOf(tree.findMax(root)));
            System.out.println("Height:           " + tree.findHeight(root));
            System.out.println("Balanced:         " + tree.isBalanced(root));
            System.out.println("Valid BST:        " + tree.isValidBST(root));
            System.out.println("Search 40:        " + tree.search(root, 40));

            // Test deletion of node with 2 children (node 30 has children 20 and 40)
            System.out.println("\nDeleting 30 (node with 2 children)...");
            root = tree.delete(root, 30);
            System.out.print("Inorder after deletion: ");
            tree.inorderTraversal(root);
            System.out.println();
            return;
        }

        // Interactive mode
        try {
            System.out.print("Enter number of nodes: ");
            int count = readNonNegativeInt(scanner);
            TreeNode root = null;

            if (count > 0) {
                root = new TreeNode(readInt(scanner));
                for (int index = 1; index < count; index++) {
                    tree.insert(root, readInt(scanner));
                }
            }

            System.out.print("Inorder: ");
            tree.inorderTraversal(root);
            System.out.println();
        } catch (IllegalArgumentException exception) {
            System.out.println("Invalid input: " + exception.getMessage());
        }
    }

    private static int readInt(Scanner scanner) {
        if (!scanner.hasNextInt()) {
            throw new IllegalArgumentException("expected an integer");
        }
        return scanner.nextInt();
    }

    private static int readNonNegativeInt(Scanner scanner) {
        int value = readInt(scanner);
        if (value < 0) {
            throw new IllegalArgumentException("node count cannot be negative");
        }
        return value;
    }

    private static String valueOf(TreeNode node) {
        return node == null ? "none" : Integer.toString(node.val);
    }
}