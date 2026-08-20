import java.util.LinkedList;
import java.util.Queue;
import java.util.Scanner;

/**
 * Demonstrates common operations on a binary search tree (BST).
 * Values smaller than a node are stored on the left; equal or larger values
 * are stored on the right. The examples use recursion for tree operations and
 * a queue for level-order traversal.
 *
 * <p>Most operations take O(h) time, where h is the tree height. Traversals
 * take O(n) time. The existing balance check takes O(n²) time because it
 * recalculates subtree heights. Recursive operations use O(h) stack space,
 * while level-order traversal uses O(w) queue space, where w is the maximum
 * tree width.</p>
 */
public class BinarySearchTree {
    public static final class TreeNode {
        private int val;
        private TreeNode left;
        private TreeNode right;

        private TreeNode(int val) {
            this.val = val;
        }
    }
    /** Returns the node with the smallest value in the given subtree. */
    public TreeNode findMin(TreeNode root) {
        if(root == null) {
            return null;
        }
        while(root.left != null) {
            root = root.left;
        }
        return root;
    }
    /** Returns the node with the largest value in the given subtree. */
    public TreeNode findMax(TreeNode root) {
        if(root == null) {
            return null;
        }
        while(root.right != null) {
            root = root.right;
        }
        return root;
    }
    /**
     * Inserts a value into a non-empty BST. Duplicate values go right.
     * Time complexity is O(h), and recursive space complexity is O(h).
     */
    public void insert(TreeNode root, int val) {
        if(val< root.val) {
            if(root.left == null) {
                root.left = new TreeNode(val);
            } else {
                insert(root.left, val);
            }
        } else {
            if(root.right == null) {
                root.right = new TreeNode(val);
            } else {
                insert(root.right, val);
            }
        }
    }
    /** Returns true when the value exists in the BST; time complexity is O(h). */
    public boolean search (TreeNode root, int val) {
        if(root == null) {
            return false;
        }
        if(root.val == val) {
            return true;
        }
        if(root.val >val) {
            return search(root.left,val);
        } else {
            return search(root.right, val);
        }
    }
    /**
     * Deletes a value while preserving the BST ordering.
     *
    * @param root root of the subtree to modify
    * @param val value to delete
     * @return the updated subtree root, which may be {@code null}
     */
    public TreeNode delete(TreeNode root, int val) {
        if(root == null) {
            return null;
        }   
        if(root.val > val){
            root.left = delete(root.left, val);
        } else if(root.val < val) {
            root.right = delete(root.right, val);
        } else {
            if(root.left == null && root.right == null) {
                return null;
            } else if(root.left == null) {
                return root.right;
            } else if(root.right == null) {
                return root.left;
            } else {
                // The inorder successor preserves ordering when both children exist.
                TreeNode minNode = findMin(root.right);
                root.val = minNode.val;
                root.right = delete(root.right, minNode.val);
            }
        }
        return root;
    }

    /** Prints values in left-root-right order. */
        public void inorderTraversal(TreeNode root) {
            if (root == null) {
                return;
            }
            inorderTraversal(root.left);
            System.out.print(root.val + " ");
            inorderTraversal(root.right);
        } 
        /** Prints values in root-left-right order. */
        public void preorderTraversal(TreeNode root) {
            if (root == null) {
                return;
            }
            System.out.print(root.val + " ");
            preorderTraversal(root.left);
            preorderTraversal(root.right);
        }
        /** Prints values in left-right-root order. */
        public void postorderTraversal(TreeNode root) {
            if (root == null) {
                return;
            }
            postorderTraversal(root.left);
            postorderTraversal(root.right);
            System.out.print(root.val + " ");
        }
        /** Prints values level by level using a FIFO queue. */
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
        /** Returns tree height in edges; an empty tree has height -1. */
        public int findHeight(TreeNode root) {
            if(root == null) {
                return -1;
            }
            int leftHeight = findHeight(root.left);
            int rightHeight = findHeight(root.right);
            return Math.max(leftHeight, rightHeight) + 1;
        }
        /** Returns true when every node's subtree heights differ by at most one. */
        public boolean isBalanced(TreeNode root) {
            if (root == null) {
                return true;
            }           
            int leftHeight  = findHeight(root.left);
            int rightHeight = findHeight(root.right);
            if(Math.abs(leftHeight - rightHeight) > 1) {
                return false;
            }
            return isBalanced(root.left) && isBalanced(root.right);
        }
        private boolean isValidBSTHelper(TreeNode node, long min, long max) {
            if (node == null) {
                return true;
            }
            if(node.val < min || node.val >= max) {
                return false;
            }
            return isValidBSTHelper(node.left, min, node.val) && isValidBSTHelper(node.right, node.val, max);
        }
        /** Validates the BST ordering in O(n) time and O(h) stack space. */
        public boolean isValidBST(TreeNode root) {
            return isValidBSTHelper(root, Long.MIN_VALUE, Long.MAX_VALUE);
        } 
        
        /** Returns the inorder successor of the supplied node, if one exists. */
        public TreeNode findInorderSuccessor(TreeNode root, TreeNode p) {
            if (p.right != null) {
                return findMin(p.right);
            }
            TreeNode successor = null;
            while (root != null) {
                if (p.val < root.val) {
                    successor = root;
                    root = root.left;
                } else if (p.val > root.val) {
                    root = root.right;
                } else {
                    break;
                }
            }
            return successor;
        }
        /** Returns the inorder predecessor of the supplied node, if one exists. */
        public TreeNode findInorderPredecessor(TreeNode root, TreeNode p) {
            if (p.left != null) {
                return findMax(p.left);
            }
            TreeNode predecessor = null;
            while (root != null) {
                if (p.val > root.val) {
                    predecessor = root;
                    root = root.right;
                } else if (p.val < root.val) {
                    root = root.left;
                } else {
                    break;
                }
            }
            return predecessor;
        }
    }

    /**
     * Builds a BST from user input and demonstrates its operations.
     * The first number is the node count, followed by the node values, a value
     * to search, and a value to delete.
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        BinarySearchTree tree = new BinarySearchTree();

        try {
            System.out.print("Enter number of nodes: ");
            int count = readNonNegativeInt(scanner);
            TreeNode root = null;

            System.out.println("Enter " + count + " node values:");
            if (count > 0) {
                root = new TreeNode(readInt(scanner));
                for (int index = 1; index < count; index++) {
                    tree.insert(root, readInt(scanner));
                }
            }

            System.out.print("Inorder: ");
            tree.inorderTraversal(root);
            System.out.println();
            System.out.print("Preorder: ");
            tree.preorderTraversal(root);
            System.out.println();
            System.out.print("Postorder: ");
            tree.postorderTraversal(root);
            System.out.println();
            System.out.print("Level order: ");
            tree.levelOrderTraversal(root);
            System.out.println();

            System.out.println("Minimum: " + valueOf(tree.findMin(root)));
            System.out.println("Maximum: " + valueOf(tree.findMax(root)));
            System.out.println("Height: " + tree.findHeight(root));
            System.out.println("Balanced: " + tree.isBalanced(root));
            System.out.println("Valid BST: " + tree.isValidBST(root));

            if (root != null) {
                System.out.print("Enter a value to search: ");
                int searchValue = readInt(scanner);
                System.out.println("Found: " + tree.search(root, searchValue));

                System.out.print("Enter a value to delete: ");
                root = tree.delete(root, readInt(scanner));
                System.out.print("Inorder after deletion: ");
                tree.inorderTraversal(root);
                System.out.println();
            }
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

/*
 * Documentation summary
 * ---------------------
 * What it does: Builds a BST, prints four traversals, and demonstrates search,
 * deletion, minimum/maximum lookup, height, balance, and validation.
 * Algorithm: Compare each value with the current node and continue left or
 * right. A two-child deletion copies the inorder successor's value.
 * Time complexity: Basic BST operations are O(h); traversals and validation
 * are O(n). Space complexity: Recursive operations use O(h) stack space;
 * level order uses O(w) queue space.
 * Example input:
 * 7
 * 50 30 70 20 40 60 80
 * 40
 * 70
 * Example output includes: Inorder: 20 30 40 50 60 70 80 and Found: true.
 */