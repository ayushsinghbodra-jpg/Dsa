import java.util.Scanner;

/**
 * An AVL tree is a binary search tree that keeps its height balanced.
 * For every node, the height difference between its left and right subtrees
 * is at most one. Rotations restore this condition after insertion or deletion.
 *
 * <p>Search, insertion, deletion, and minimum/maximum lookup take O(log n)
 * time because the AVL height is O(log n). Recursive operations use O(log n)
 * stack space.</p>
 */
public class AvlTree {
    public static final class Node {
        private int val;
        Node left;
        Node right;
        int height;
        Node(int val) {
            this.val = val;
            this.height = 1;
        }
    }
    /** Returns the node with the smallest value in the subtree. */
    public Node findMin(Node node) {
        if(node == null) {
            return null;
        }
        while(node.left != null) {
            node = node.left;
        }
        return node;
    }
    /** Returns the node with the largest value in the subtree. */
    public Node findMax(Node node) {
        if(node == null) {
            return null;
        }
        while(node.right != null) {
            node = node.right;
        }
        return node;
    }
    /** Returns a node height; an empty subtree has height zero. */
    public int getHeight(Node node) {
        return node == null ? 0 : node.height;
    }
    /** Returns left height minus right height for the node. */
    public int getBalance(Node node) {
        return node == null ? 0 : getHeight(node.left) - getHeight(node.right);
    }
    /** Performs a left rotation and returns the new subtree root. */
    public Node leftRotate(Node node) {
        Node newroot = node.right;
        Node temp = newroot.left;
        newroot.left = node;
        node.right = temp;
        node.height = 1 + Math.max(getHeight(node.left), getHeight(node.right));
        newroot.height = 1 + Math.max(getHeight(newroot.left), getHeight(newroot.right));
        return newroot;
    }
    /** Performs a right rotation and returns the new subtree root. */
    public Node rightRotate(Node node) {
        Node newNode = node.left;
        Node temp = newNode.right;
        newNode.right= node;
        node.left = temp;
        node.height = 1 + Math.max(getHeight(node.left), getHeight(node.right));
        newNode.height = 1 + Math.max(getHeight(newNode.left), getHeight(newNode.right));
        return newNode;
    }
    /**
     * Inserts a value and rebalances the affected path.
     * Duplicate values are ignored.
     *
     * @param node root of the subtree
     * @param val value to insert
     * @return updated root of the subtree
     */
    public Node insert(Node node, int val) {
        if(node == null) {
            return new Node(val);
        }
        if(val < node.val) {
            node.left = insert(node.left, val);
        }else if(val > node.val) {
            node.right = insert(node.right, val);
        }else {
            return node;
        }
        node.height = 1+Math.max(getHeight(node.left),getHeight(node.right));
        int balance = getBalance(node);
        if(balance > 1 && val < node.left.val) {
            return rightRotate(node);
        }
        if(balance < -1 && val > node.right.val) {
            return leftRotate(node);
        }
        if(balance > 1 && val > node.left.val) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }
        if(balance <-1 && val < node.right.val) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }
        return node;
    }
    /**
     * Deletes a value and rebalances the affected path.
     *
     * @param node root of the subtree
     * @param val value to delete
     * @return updated root of the subtree
     */
    /** Deletes a value and rebalances the affected path. */
    public Node delete(Node node, int val) {
        if (node == null) {
            return null;
        }
        if (val < node.val) { 
            node.left = delete(node.left, val);
        }else if (val > node.val) {
            node.right = delete(node.right, val);
        } else {
            if (node.left == null) {
                return node.right;
            } else if (node.right == null) {
                return node.left;
            } else {
                Node minNode = findMin(node.right);
                node.val = minNode.val;
                node.right = delete(node.right, minNode.val);
            }
        }
        node.height = 1 + Math.max(getHeight(node.left), getHeight(node.right));
        int balance = getBalance(node);

        if(balance > 1 && getBalance(node.left) >= 0) {
            return rightRotate(node);
        }
        if(balance > 1 && getBalance(node.left) < 0) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }
        if(balance < -1 && getBalance(node.right) <= 0) {
            return leftRotate(node);
        }
        if(balance < -1 && getBalance(node.right) > 0) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }
        return node;
    }

    /** Prints the AVL tree in sorted inorder order. */
    public void inorderTraversal(Node node) {
        if(node == null) {
            return;
        }
        inorderTraversal(node.left);
        System.out.print(node.val + " ");
        inorderTraversal(node.right);
    }

    /** Searches for a value in O(log n) time. */
    public Node search(Node node, int val) {
        if(node == null || node.val == val) {
            return node;
        }
        return val < node.val ? search(node.left, val) : search(node.right, val);
    }

    /** Runs an interactive AVL insertion, search, and deletion demonstration. */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        AvlTree tree = new AvlTree();
        try {
            System.out.print("Enter number of values: ");
            int count = readNonNegativeInt(scanner);
            Node root = null;
            System.out.println("Enter " + count + " values:");
            for(int index = 0; index < count; index++) {
                root = tree.insert(root, readInt(scanner));
            }

            System.out.print("Inorder: ");
            tree.inorderTraversal(root);
            System.out.println();
            System.out.println("Height: " + tree.getHeight(root));
            if(root != null) {
                System.out.print("Enter a value to search: ");
                System.out.println("Found: " + (tree.search(root, readInt(scanner)) != null));
                System.out.print("Enter a value to delete: ");
                root = tree.delete(root, readInt(scanner));
                System.out.print("Inorder after deletion: ");
                tree.inorderTraversal(root);
                System.out.println();
            }
        } catch(IllegalArgumentException exception) {
            System.out.println("Invalid input: " + exception.getMessage());
        }
    }

    private static int readInt(Scanner scanner) {
        if(!scanner.hasNextInt()) {
            throw new IllegalArgumentException("expected an integer");
        }
        return scanner.nextInt();
    }

    private static int readNonNegativeInt(Scanner scanner) {
        int value = readInt(scanner);
        if(value < 0) {
            throw new IllegalArgumentException("count cannot be negative");
        }
        return value;
    }
}

/*
 * Documentation summary
 * ---------------------
 * What it does: Builds an AVL tree, searches for a value, deletes a value,
 * and prints the sorted contents before and after deletion.
 * Algorithm: Insert and delete use ordinary BST rules, then update heights
 * and apply LL, RR, LR, or RL rotations when the balance factor is outside
 * the range [-1, 1].
 * Time complexity: Search, insertion, deletion, and min/max lookup are
 * O(log n) because AVL rotations maintain logarithmic height.
 * Space complexity: Recursive operations use O(log n) call-stack space.
 * Example input:
 * 6
 * 30 20 10 25 40 50
 * 25
 * 20
 * Example output includes: Inorder: 10 20 25 30 40 50 and Found: true.
 */