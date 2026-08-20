import java.util.LinkedList;
import java.util.Queue;
import java.util.Scanner;

/**
 * Demonstrates the four standard traversals of a binary tree.
 *
 * <p>The program reads a tree in level-order. Use {@code -1} for a missing
 * child; therefore, {@code -1} cannot be used as a node value in the input.
 * The traversals visit every node exactly once.</p>
 *
 * <ul>
 *   <li>Inorder: left, root, right</li>
 *   <li>Preorder: root, left, right</li>
 *   <li>Postorder: left, right, root</li>
 *   <li>Level order: top to bottom, left to right</li>
 * </ul>
 *
 * <p>Depth-first traversals take O(n) time and O(h) auxiliary space, where
 * {@code n} is the number of nodes and {@code h} is the tree height. Level
 * order takes O(n) time and O(w) auxiliary space, where {@code w} is the
 * maximum width of the tree.</p>
 */
public class BinaryTreeTraversals {

    /** A node containing a value and references to its two children. */
    public static final class TreeNode {
        private final int val;
        private TreeNode left;
        private TreeNode right;

        private TreeNode(int val) {
            this.val = val;
        }
    }

    /**
     * Prints the tree in inorder: left subtree, root, right subtree.
     *
     * @param root root of the subtree to traverse
     */
    public void inorderTraversal(TreeNode root) {
        if (root == null) {
            return;
        }
        inorderTraversal(root.left);
        System.out.print(root.val + " ");
        inorderTraversal(root.right);
    }

    /**
     * Prints the tree in postorder: left subtree, right subtree, root.
     *
     * @param root root of the subtree to traverse
     */
    public void postorderTraversal(TreeNode root) {
        if (root == null) {
            return;
        }
        postorderTraversal(root.left);
        postorderTraversal(root.right);
        System.out.print(root.val + " ");
    }

    /**
     * Prints the tree in preorder: root, left subtree, right subtree.
     *
     * @param root root of the subtree to traverse
     */
    public void preorderTraversal(TreeNode root) {
        if (root == null) {
            return;
        }
        System.out.print(root.val + " ");
        preorderTraversal(root.left);
        preorderTraversal(root.right);
    }

    /**
     * Prints nodes level by level using a queue.
     *
     * @param root root of the tree to traverse
     */
    public void levelOrderTraversal(TreeNode root) {
        if (root == null) {
            return;
        }

        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);
        while (!queue.isEmpty()) {
            TreeNode current = queue.poll();
            System.out.print(current.val + " ");
            if (current.left != null) {
                queue.offer(current.left);
            }
            if (current.right != null) {
                queue.offer(current.right);
            }
        }
    }

    /**
     * Builds a binary tree from level-order values.
     *
     * <p>For example, {@code 1 2 3 -1 4} creates a root 1, children 2 and 3,
     * and a right child 4 under node 2. The input must contain at least one
     * value. A first value of {@code -1} represents an empty tree.</p>
     *
     * @param scanner scanner containing the level-order values
     * @return the constructed tree, or {@code null} for an empty tree
     * @throws IllegalArgumentException if a value is missing or the input
     *                                  contains an invalid tree description
     */
    public static TreeNode buildTree(Scanner scanner) {
        if (!scanner.hasNextInt()) {
            throw new IllegalArgumentException("A root value is required.");
        }

        int rootValue = scanner.nextInt();
        if (rootValue == -1) {
            return null;
        }

        TreeNode root = new TreeNode(rootValue);
        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);

        while (!queue.isEmpty()) {
            TreeNode parent = queue.poll();
            parent.left = readChild(scanner, queue, "left", parent.val);
            parent.right = readChild(scanner, queue, "right", parent.val);
        }
        return root;
    }

    private static TreeNode readChild(Scanner scanner, Queue<TreeNode> queue,
                                      String side, int parentValue) {
        if (!scanner.hasNextInt()) {
            throw new IllegalArgumentException(
                    "Missing " + side + " child value for node " + parentValue + ".");
        }
        int value = scanner.nextInt();
        if (value == -1) {
            return null;
        }
        TreeNode child = new TreeNode(value);
        queue.offer(child);
        return child;
    }

    /** Runs the interactive tree-building and traversal demonstration. */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter level-order values (-1 means no child).");
        System.out.println("Example: 1 2 3 -1 4 5 6");
        System.out.print("Input: ");

        try {
            TreeNode root = buildTree(scanner);
            BinaryTreeTraversals traversals = new BinaryTreeTraversals();

            System.out.print("Inorder: ");
            traversals.inorderTraversal(root);
            System.out.println();

            System.out.print("Preorder: ");
            traversals.preorderTraversal(root);
            System.out.println();

            System.out.print("Postorder: ");
            traversals.postorderTraversal(root);
            System.out.println();

            System.out.print("Level order: ");
            traversals.levelOrderTraversal(root);
            System.out.println();
        } catch (IllegalArgumentException exception) {
            System.out.println("Invalid input: " + exception.getMessage());
        }
    }
}

/*
 * Documentation summary
 * ---------------------
 * What it does: Builds a binary tree from level-order input and prints four
 * traversals: inorder, preorder, postorder, and level order.
 *
 * Algorithm: Recursive depth-first traversals follow their named visit order.
 * Level-order traversal stores pending nodes in a FIFO queue.
 *
 * Complexity: Every traversal visits n nodes once, so each takes O(n) time.
 * Inorder, preorder, and postorder use O(h) call-stack space. Level order
 * uses O(w) queue space, where h is height and w is maximum width.
 *
 * Example input:
 * 1 2 3 -1 4 5 6
 *
 * Example output:
 * Inorder: 2 4 1 5 3 6
 * Preorder: 1 2 4 3 5 6
 * Postorder: 4 2 5 6 3 1
 * Level order: 1 2 3 4 5 6
 */