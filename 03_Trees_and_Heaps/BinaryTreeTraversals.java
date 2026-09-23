/*
 * Learning perspective for BinaryTreeTraversals
 *
 * 1. Core idea:
 *    Tree traversal is the process of visiting every node in a tree data structure exactly once.
 *    Because trees are non-linear, there are two primary traversal families:
 *    - Depth-First Search (DFS): Explores as deep as possible along each branch before backtracking.
 *        - Preorder  (Root -> Left -> Right): Process parent before children (used for tree copying & serialization).
 *        - Inorder   (Left -> Root -> Right): On a Binary Search Tree, yields elements in STRICTLY SORTED ascending order!
 *        - Postorder (Left -> Right -> Root): Process children before parent (used for bottom-up tasks: deletion, subtree height/size).
 *    - Breadth-First Search (BFS / Level-Order):
 *        - Visits nodes horizon-by-horizon (level by level) from top to bottom, left to right using a FIFO queue.
 *
 * 2. Why it matters:
 *    - Tree traversals are the bedrock of tree algorithms (Lowest Common Ancestor, Tree DP, Expression Evaluation).
 *    - Time Complexity: Exactly Theta(n) — every node is visited once.
 *    - Space Complexity:
 *        - DFS: O(h) auxiliary call-stack frames (where h is tree height; h = log2(n) balanced, h = n skewed).
 *        - BFS: O(w) auxiliary queue memory (where w is maximum width; up to n / 2 nodes at the bottom level of a complete tree).
 *
 * 3. Line-by-Line Mental Model:
 *    - Base case in recursive DFS:
 *        if (root == null) return;
 *    - Level-order BFS:
 *        Enqueue root -> while (!queue.isEmpty()): dequeue current node, visit, enqueue left child, enqueue right child.
 */

import java.util.LinkedList;
import java.util.Queue;
import java.util.Scanner;

/**
 * Demonstrates the four standard traversals of a binary tree:
 * Inorder, Preorder, Postorder, and Level-Order (BFS).
 */
public class BinaryTreeTraversals {

    /**
     * A node containing an integer data payload and reference pointers to its left and right child nodes.
     */
    public static final class TreeNode {
        public final int val;    // Node data
        public TreeNode left;    // Reference to left child (null if absent)
        public TreeNode right;   // Reference to right child (null if absent)

        public TreeNode(int val) {
            this.val = val;
            this.left = null;
            this.right = null;
        }
    }

    /**
     * Inorder Traversal (DFS): Left subtree -> Root -> Right subtree.
     *
     * Key Property: For a Binary Search Tree (BST), inorder traversal visits nodes
     * in non-decreasing sorted order!
     *
     * Time Complexity:  Theta(n) - Visits every node once.
     * Space Complexity: O(h) - Auxiliary recursion stack frames (h = tree height).
     *
     * @param root root node of the subtree being traversed
     */
    public void inorderTraversal(TreeNode root) {
        // Base case: An empty node/branch requires no action
        if (root == null) {
            return;
        }

        // 1. Traverse left subtree completely
        inorderTraversal(root.left);

        // 2. Visit (process/print) current root node
        System.out.print(root.val + " ");

        // 3. Traverse right subtree completely
        inorderTraversal(root.right);
    }

    /**
     * Preorder Traversal (DFS): Root -> Left subtree -> Right subtree.
     *
     * Key Property: The root is always visited BEFORE any of its descendants.
     * Used for creating a clone of a tree or serializing a tree structure.
     *
     * Time Complexity:  Theta(n)
     * Space Complexity: O(h)
     *
     * @param root root node of the subtree being traversed
     */
    public void preorderTraversal(TreeNode root) {
        // Base case: Stop when reaching null reference
        if (root == null) {
            return;
        }

        // 1. Visit (process/print) current root node first
        System.out.print(root.val + " ");

        // 2. Traverse left subtree
        preorderTraversal(root.left);

        // 3. Traverse right subtree
        preorderTraversal(root.right);
    }

    /**
     * Postorder Traversal (DFS): Left subtree -> Right subtree -> Root.
     *
     * Key Property: Children are processed BEFORE their parent node.
     * Essential for bottom-up evaluations: computing node heights, subtree sizes,
     * evaluating postfix math expressions, and safely deleting/freeing tree nodes.
     *
     * Time Complexity:  Theta(n)
     * Space Complexity: O(h)
     *
     * @param root root node of the subtree being traversed
     */
    public void postorderTraversal(TreeNode root) {
        // Base case
        if (root == null) {
            return;
        }

        // 1. Traverse left subtree
        postorderTraversal(root.left);

        // 2. Traverse right subtree
        postorderTraversal(root.right);

        // 3. Visit (process/print) current root node last
        System.out.print(root.val + " ");
    }

    /**
     * Level-Order Traversal (BFS): Visits nodes level by level from top to bottom, left to right.
     *
     * Mechanism: Uses a First-In-First-Out (FIFO) queue to stage discovered child nodes.
     *
     * Time Complexity:  Theta(n)
     * Space Complexity: O(w) where w is the maximum width of the tree (up to n / 2 in a full binary tree).
     *
     * @param root root of the tree
     */
    public void levelOrderTraversal(TreeNode root) {
        // Guard against empty tree
        if (root == null) {
            return;
        }

        // Initialize FIFO queue for breadth-first exploration
        Queue<TreeNode> queue = new LinkedList<>();

        // Enqueue the root node (level 0)
        queue.offer(root);

        // Process nodes until the queue is completely exhausted
        while (!queue.isEmpty()) {
            // Remove the next node in line from the front of the queue
            TreeNode current = queue.poll();

            // Visit the node
            System.out.print(current.val + " ");

            // If left child exists, stage it in the queue for subsequent processing
            if (current.left != null) {
                queue.offer(current.left);
            }

            // If right child exists, stage it in the queue for subsequent processing
            if (current.right != null) {
                queue.offer(current.right);
            }
        }
    }

    /**
     * Deserializes a binary tree from level-order input values read from a Scanner.
     * Uses -1 to represent null children.
     *
     * Example: "1 2 3 -1 4 5 6"
     *   - Root = 1
     *   - Left child of 1 = 2, Right child of 1 = 3
     *   - Left child of 2 = -1 (null), Right child of 2 = 4
     *   - Left child of 3 = 5, Right child of 3 = 6
     *
     * @param scanner scanner providing integer tokens
     * @return constructed root TreeNode
     */
    public static TreeNode buildTree(Scanner scanner) {
        if (!scanner.hasNextInt()) {
            throw new IllegalArgumentException("A root value is required.");
        }

        int rootValue = scanner.nextInt();
        // -1 as the very first token denotes an empty tree
        if (rootValue == -1) {
            return null;
        }

        // Create root node and push into reconstruction queue
        TreeNode root = new TreeNode(rootValue);
        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);

        // While there are parent nodes awaiting child assignment
        while (!queue.isEmpty()) {
            TreeNode parent = queue.poll();

            // Read and attach left child
            parent.left = readChild(scanner, queue, "left", parent.val);

            // Read and attach right child
            parent.right = readChild(scanner, queue, "right", parent.val);
        }

        return root;
    }

    /**
     * Helper to parse a single child value and enqueue if non-null.
     */
    private static TreeNode readChild(Scanner scanner, Queue<TreeNode> queue, String side, int parentValue) {
        if (!scanner.hasNextInt()) {
            throw new IllegalArgumentException("Missing " + side + " child value for node " + parentValue + ".");
        }

        int value = scanner.nextInt();
        // -1 represents absence of a child node
        if (value == -1) {
            return null;
        }

        // Instantiate new child node
        TreeNode child = new TreeNode(value);
        // Enqueue so its own children can be linked in subsequent level-order steps
        queue.offer(child);
        return child;
    }

    /**
     * Demonstration harness.
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        BinaryTreeTraversals traversals = new BinaryTreeTraversals();

        // If running in non-interactive mode (no piped input):
        if (!scanner.hasNextInt()) {
            System.out.println("=== Binary Tree Traversals Demonstration ===");

            // Construct reference tree:
            //         1
            //       /   \
            //      2     3
            //       \   / \
            //        4 5   6
            TreeNode root = new TreeNode(1);
            root.left = new TreeNode(2);
            root.right = new TreeNode(3);
            root.left.right = new TreeNode(4);
            root.right.left = new TreeNode(5);
            root.right.right = new TreeNode(6);

            // Inorder: (Left, Root, Right) -> 2, 4, 1, 5, 3, 6
            System.out.print("Inorder (L, Root, R):     ");
            traversals.inorderTraversal(root);

            // Preorder: (Root, Left, Right) -> 1, 2, 4, 3, 5, 6
            System.out.print("\nPreorder (Root, L, R):    ");
            traversals.preorderTraversal(root);

            // Postorder: (Left, Right, Root) -> 4, 2, 5, 6, 3, 1
            System.out.print("\nPostorder (L, R, Root):   ");
            traversals.postorderTraversal(root);

            // Level-order: (BFS) -> 1, 2, 3, 4, 5, 6
            System.out.print("\nLevel order (BFS):        ");
            traversals.levelOrderTraversal(root);
            System.out.println();
            return;
        }

        // Interactive mode if input is provided via stdin
        try {
            TreeNode root = buildTree(scanner);
            System.out.print("Inorder: ");
            traversals.inorderTraversal(root);
            System.out.print("\nPreorder: ");
            traversals.preorderTraversal(root);
            System.out.print("\nPostorder: ");
            traversals.postorderTraversal(root);
            System.out.print("\nLevel order: ");
            traversals.levelOrderTraversal(root);
            System.out.println();
        } catch (IllegalArgumentException exception) {
            System.out.println("Invalid input: " + exception.getMessage());
        }
    }
}