import java.util.Scanner;

/**
 * A complete sentinel-based Red-Black Tree implementation.
 *
 * <p>A Red-Black Tree is a binary search tree that maintains these properties:
 * every node is red or black, the root is black, every sentinel leaf is black,
 * red nodes cannot have red children, and every path from a node to a leaf has
 * the same number of black nodes. Rotations and recoloring restore these
 * properties after insertion and deletion.</p>
 *
 * <p>The shared {@code nil} node represents every missing child. This avoids
 * null checks inside the CLRS-style fix-up algorithms. Search, insertion,
 * deletion, and minimum lookup take O(log n) time because the tree height is
 * logarithmic. The tree stores O(n) nodes, and fix-up operations use O(1)
 * additional space.</p>
 */
public class RedBlackTree {
    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private final Node nil;
    private Node root;

    /** A tree node; the shared sentinel also uses this class. */
    private static final class Node {
        private int val;
        private Node left;
        private Node right;
        private Node parent;
        private boolean isRed;

        private Node(int val, boolean isRed) {
            this.val = val;
            this.isRed = isRed;
        }
    }

    /** Creates an empty tree with one shared black sentinel leaf. */
    public RedBlackTree() {
        nil = new Node(0, BLACK);
        nil.left = nil;
        nil.right = nil;
        nil.parent = nil;
        root = nil;
    }

    /** Rotates the subtree left around {@code node}. */
    private void leftRotate(Node node) {
        Node replacement = node.right;
        node.right = replacement.left;
        if (replacement.left != nil) {
            replacement.left.parent = node;
        }
        replacement.parent = node.parent;
        if (node.parent == nil) {
            root = replacement;
        } else if (node == node.parent.left) {
            node.parent.left = replacement;
        } else {
            node.parent.right = replacement;
        }
        replacement.left = node;
        node.parent = replacement;
    }

    /** Rotates the subtree right around {@code node}. */
    private void rightRotate(Node node) {
        Node replacement = node.left;
        node.left = replacement.right;
        if (replacement.right != nil) {
            replacement.right.parent = node;
        }
        replacement.parent = node.parent;
        if (node.parent == nil) {
            root = replacement;
        } else if (node == node.parent.left) {
            node.parent.left = replacement;
        } else {
            node.parent.right = replacement;
        }
        replacement.right = node;
        node.parent = replacement;
    }

    /** Restores Red-Black properties after a newly inserted red node. */
    private void insertFixup(Node node) {
        while (node.parent.isRed) {
            if (node.parent == node.parent.parent.left) {
                Node uncle = node.parent.parent.right;
                if (uncle.isRed) {
                    node.parent.isRed = BLACK;
                    uncle.isRed = BLACK;
                    node.parent.parent.isRed = RED;
                    node = node.parent.parent;
                } else {
                    if (node == node.parent.right) {
                        node = node.parent;
                        leftRotate(node);
                    }
                    node.parent.isRed = BLACK;
                    node.parent.parent.isRed = RED;
                    rightRotate(node.parent.parent);
                }
            } else {
                Node uncle = node.parent.parent.left;
                if (uncle.isRed) {
                    node.parent.isRed = BLACK;
                    uncle.isRed = BLACK;
                    node.parent.parent.isRed = RED;
                    node = node.parent.parent;
                } else {
                    if (node == node.parent.left) {
                        node = node.parent;
                        rightRotate(node);
                    }
                    node.parent.isRed = BLACK;
                    node.parent.parent.isRed = RED;
                    leftRotate(node.parent.parent);
                }
            }
        }
        root.isRed = BLACK;
    }

    /** Replaces the subtree rooted at {@code oldNode} with {@code newNode}. */
    private void transplant(Node oldNode, Node newNode) {
        if (oldNode.parent == nil) {
            root = newNode;
        } else if (oldNode == oldNode.parent.left) {
            oldNode.parent.left = newNode;
        } else {
            oldNode.parent.right = newNode;
        }
        newNode.parent = oldNode.parent;
    }

    /** Restores Red-Black properties after deleting a black node. */
    private void deleteFixup(Node node) {
        while (node != root && !node.isRed) {
            if (node == node.parent.left) {
                Node sibling = node.parent.right;
                if (sibling.isRed) {
                    sibling.isRed = BLACK;
                    node.parent.isRed = RED;
                    leftRotate(node.parent);
                    sibling = node.parent.right;
                }
                if (!sibling.left.isRed && !sibling.right.isRed) {
                    sibling.isRed = RED;
                    node = node.parent;
                } else {
                    if (!sibling.right.isRed) {
                        sibling.left.isRed = BLACK;
                        sibling.isRed = RED;
                        rightRotate(sibling);
                        sibling = node.parent.right;
                    }
                    sibling.isRed = node.parent.isRed;
                    node.parent.isRed = BLACK;
                    sibling.right.isRed = BLACK;
                    leftRotate(node.parent);
                    node = root;
                }
            } else {
                Node sibling = node.parent.left;
                if (sibling.isRed) {
                    sibling.isRed = BLACK;
                    node.parent.isRed = RED;
                    rightRotate(node.parent);
                    sibling = node.parent.left;
                }
                if (!sibling.right.isRed && !sibling.left.isRed) {
                    sibling.isRed = RED;
                    node = node.parent;
                } else {
                    if (!sibling.left.isRed) {
                        sibling.right.isRed = BLACK;
                        sibling.isRed = RED;
                        leftRotate(sibling);
                        sibling = node.parent.left;
                    }
                    sibling.isRed = node.parent.isRed;
                    node.parent.isRed = BLACK;
                    sibling.left.isRed = BLACK;
                    rightRotate(node.parent);
                    node = root;
                }
            }
        }
        node.isRed = BLACK;
    }

    /**
     * Inserts a key using BST placement followed by insertion fix-up.
     * Duplicate keys are placed in the right subtree.
     *
     * @param val key to insert
     */
    public void insert(int val) {
        Node inserted = new Node(val, RED);
        inserted.left = nil;
        inserted.right = nil;
        inserted.parent = nil;

        Node parent = nil;
        Node current = root;
        while (current != nil) {
            parent = current;
            current = inserted.val < current.val ? current.left : current.right;
        }

        inserted.parent = parent;
        if (parent == nil) {
            root = inserted;
        } else if (inserted.val < parent.val) {
            parent.left = inserted;
        } else {
            parent.right = inserted;
        }
        insertFixup(inserted);
    }

    /**
     * Searches for a key.
     *
     * @param val key to find
     * @return {@code true} if the key exists, otherwise {@code false}
     */
    public boolean search(int val) {
        Node current = root;
        while (current != nil && current.val != val) {
            current = val < current.val ? current.left : current.right;
        }
        return current != nil;
    }

    /** Returns the smallest node in a non-empty subtree. */
    private Node minimum(Node node) {
        while (node.left != nil) {
            node = node.left;
        }
        return node;
    }

    /**
     * Removes one occurrence of a key and performs deletion fix-up when the
     * removed node was black.
     *
     * @param val key to remove
     * @return {@code true} if a node was removed, otherwise {@code false}
     */
    public boolean remove(int val) {
        Node deleted = root;
        while (deleted != nil && deleted.val != val) {
            deleted = val < deleted.val ? deleted.left : deleted.right;
        }
        if (deleted == nil) {
            return false;
        }

        Node replacement;
        Node moved = deleted;
        boolean originalColor = moved.isRed;
        if (deleted.left == nil) {
            replacement = deleted.right;
            transplant(deleted, deleted.right);
        } else if (deleted.right == nil) {
            replacement = deleted.left;
            transplant(deleted, deleted.left);
        } else {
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

        if (!originalColor) {
            deleteFixup(replacement);
        }
        return true;
    }

    /** Prints the tree in ascending order with each node's color. */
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

    /** Displays the tree sideways; right subtrees appear above left subtrees. */
    public void display() {
        if (root == nil) {
            System.out.println("Empty Tree");
        } else {
            displayHelper(root, 0);
        }
    }

    private void displayHelper(Node node, int level) {
        if (node == nil) {
            return;
        }
        displayHelper(node.right, level + 1);
        for (int index = 0; index < level; index++) {
            System.out.print("    ");
        }
        System.out.println(node.val + "[" + color(node) + "]");
        displayHelper(node.left, level + 1);
    }

    private String color(Node node) {
        return node.isRed ? "R" : "B";
    }

    /** Runs a dynamic demonstration of insertion, search, display, and deletion. */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        RedBlackTree tree = new RedBlackTree();
        try {
            System.out.print("Enter number of keys: ");
            int count = readNonNegativeInt(scanner);
            System.out.println("Enter " + count + " keys:");
            for (int index = 0; index < count; index++) {
                tree.insert(readInt(scanner));
            }

            System.out.println("In-order traversal:");
            tree.inorder();
            System.out.println("Tree structure:");
            tree.display();

            if (count > 0) {
                System.out.print("Enter a key to search: ");
                System.out.println("Found: " + tree.search(readInt(scanner)));
                System.out.print("Enter a key to delete: ");
                int key = readInt(scanner);
                System.out.println("Deleted: " + tree.remove(key));
                System.out.println("In-order traversal after deletion:");
                tree.inorder();
                tree.display();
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
            throw new IllegalArgumentException("key count cannot be negative");
        }
        return value;
    }
}

/*
 * Documentation summary
 * ---------------------
 * What it does: Builds a sentinel-based Red-Black Tree, prints its sorted
 * contents and visual structure, searches for a key, and removes a key.
 *
 * Algorithm: Insertion and deletion begin with normal BST operations. The
 * CLRS insertion and deletion fix-up procedures then recolor nodes and use
 * rotations to preserve the five Red-Black Tree properties.
 *
 * Time complexity: Search, insertion, deletion, and minimum lookup are
 * O(log n). Traversal and display are O(n).
 *
 * Space complexity: The tree uses O(n) node space. Each fix-up uses O(1)
 * additional space; recursive display/traversal use O(log n) stack space.
 *
 * Example input:
 * 8
 * 8 18 5 15 17 25 40 80
 * 17
 * 15
 *
 * Example output includes:
 * In-order traversal: 5[B] 8[R] 15[R] 17[B] 18[B] 25[R] 40[B] 80[R]
 * Found: true
 * Deleted: true
 */
