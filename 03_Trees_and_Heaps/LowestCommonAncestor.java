/*
 * Learning perspective for LowestCommonAncestor
 *
 * 1. Core idea:
 *    The Lowest Common Ancestor (LCA) of two nodes p and q in a tree is the deepest node
 *    that has both p and q as descendants (where a node is allowed to be a descendant of itself).
 *
 * 2. Why it matters:
 *    - In network routing, LCA represents the optimal convergence/switching router between two nodes.
 *    - In phylogenetic biology, LCA represents the most recent common ancestor between two species.
 *    - In tree algorithms, the shortest path distance between nodes u and v is:
 *        dist(u, v) = depth(u) + depth(v) - 2 * depth(LCA(u, v)).
 *
 * 3. Line-by-Line Mental Model:
 *    - General Binary Tree (Postorder DFS):
 *        If root is null, p, or q -> return root.
 *        left = LCA(root.left), right = LCA(root.right).
 *        If BOTH left and right are non-null -> root is the divergence point (LCA)!
 *        If only one is non-null -> propagate that non-null result upward.
 *    - Binary Search Tree (BST) Optimization:
 *        Exploit ordering:
 *        If both p and q are < curr.val -> LCA must be in left subtree (curr = curr.left).
 *        If both p and q are > curr.val -> LCA must be in right subtree (curr = curr.right).
 *        Otherwise -> paths diverge right here at curr! Return curr in O(1) space!
 */

import java.util.*;

/**
 * Lowest Common Ancestor (LCA) in Binary Trees and Binary Search Trees.
 */
public class LowestCommonAncestor {

    /**
     * Binary Tree Node structure.
     */
    public static class TreeNode {
        public int val;
        public TreeNode left;
        public TreeNode right;

        public TreeNode(int val) {
            this.val = val;
            this.left = null;
            this.right = null;
        }
    }

    /**
     * 1. Finds LCA in a general Binary Tree using postorder bottom-up recursion.
     *
     * Time Complexity:  Theta(n) - In the worst case, visits all n nodes.
     * Space Complexity: O(h) - Auxiliary call-stack memory (h = tree height).
     *
     * @param root tree root
     * @param p    first target node
     * @param q    second target node
     * @return Lowest Common Ancestor TreeNode
     */
    public static TreeNode lowestCommonAncestorBT(TreeNode root, TreeNode p, TreeNode q) {
        // Base case:
        // 1. If root is null, we reached a dead end; return null.
        // 2. If root is equal to p or q, we found one of the targets!
        //    Return root immediately. Notice: if q is a descendant of p, returning p here
        //    correctly identifies p as the LCA without needing to search deeper!
        if (root == null || root == p || root == q) {
            return root;
        }

        // Postorder DFS: Search for p and q in the left subtree
        TreeNode left = lowestCommonAncestorBT(root.left, p, q);

        // Postorder DFS: Search for p and q in the right subtree
        TreeNode right = lowestCommonAncestorBT(root.right, p, q);

        // Combine Step:
        // Case 1: Both 'left' and 'right' returned non-null!
        // This means one target (e.g. p) was found in the left subtree, and the other (q)
        // was found in the right subtree.
        // Therefore, 'root' is the EXACT point of divergence where their ancestor paths meet!
        if (left != null && right != null) {
            return root;
        }

        // Case 2: Only one side returned non-null (or both null).
        // If left is non-null, both targets (or their common ancestor) are in the left subtree.
        // If right is non-null, they are in the right subtree.
        // Return whichever side found a target (or null if neither did).
        return left != null ? left : right;
    }

    /**
     * 2. Finds LCA in a Binary Search Tree (BST) in strictly O(1) auxiliary space.
     *
     * Invariant: In a BST, for any node X, all values in its left subtree are < X.val,
     * and all values in its right subtree are > X.val.
     *
     * Time Complexity:  O(h) where h is tree height (O(log n) balanced, O(n) skewed).
     * Space Complexity: Theta(1) auxiliary space (iterative traversal).
     *
     * @param root BST root
     * @param p    first target node
     * @param q    second target node
     * @return LCA TreeNode
     */
    public static TreeNode lowestCommonAncestorBST(TreeNode root, TreeNode p, TreeNode q) {
        TreeNode curr = root;

        // Traverse down the BST iteratively
        while (curr != null) {
            // Case 1: Both target values are strictly less than current node's value.
            // Since it is a BST, both p and q must reside in the LEFT subtree!
            if (p.val < curr.val && q.val < curr.val) {
                curr = curr.left; // Walk left
            } 
            // Case 2: Both target values are strictly greater than current node's value.
            // Both p and q must reside in the RIGHT subtree!
            else if (p.val > curr.val && q.val > curr.val) {
                curr = curr.right; // Walk right
            } 
            // Case 3: Divergence point!
            // One value is <= curr.val and the other is >= curr.val.
            // Current node is the lowest common ancestor!
            else {
                return curr;
            }
        }

        return null;
    }

    /**
     * Demonstration harness.
     */
    public static void main(String[] args) {
        System.out.println("=== Lowest Common Ancestor (LCA) Demonstration ===");

        /*
         * Construct Binary Tree:
         *                 3
         *               /   \
         *              5     1
         *             / \   / \
         *            6   2 0   8
         *               / \
         *              7   4
         */
        TreeNode n3 = new TreeNode(3);
        TreeNode n5 = new TreeNode(5);
        TreeNode n1 = new TreeNode(1);
        TreeNode n6 = new TreeNode(6);
        TreeNode n2 = new TreeNode(2);
        TreeNode n0 = new TreeNode(0);
        TreeNode n8 = new TreeNode(8);
        TreeNode n7 = new TreeNode(7);
        TreeNode n4 = new TreeNode(4);

        n3.left = n5; n3.right = n1;
        n5.left = n6; n5.right = n2;
        n1.left = n0; n1.right = n8;
        n2.left = n7; n2.right = n4;

        // Test 1: LCA of 5 and 1 -> diverge at root 3
        TreeNode lca1 = lowestCommonAncestorBT(n3, n5, n1);
        System.out.println("LCA(5, 1) in Binary Tree: " + (lca1 != null ? lca1.val : "null") + " (Expected: 3)");

        // Test 2: LCA of 5 and 4 -> 5 is direct ancestor of 4, so LCA is 5!
        TreeNode lca2 = lowestCommonAncestorBT(n3, n5, n4);
        System.out.println("LCA(5, 4) in Binary Tree: " + (lca2 != null ? lca2.val : "null") + " (Expected: 5)");

        // Test 3: LCA of 7 and 4 -> diverge at node 2
        TreeNode lca3 = lowestCommonAncestorBT(n3, n7, n4);
        System.out.println("LCA(7, 4) in Binary Tree: " + (lca3 != null ? lca3.val : "null") + " (Expected: 2)");

        // Test 4: BST LCA test
        /*
         * Construct BST:
         *                 6
         *               /   \
         *              2     8
         *             / \   / \
         *            0   4 7   9
         */
        TreeNode b6 = new TreeNode(6);
        TreeNode b2 = new TreeNode(2);
        TreeNode b8 = new TreeNode(8);
        TreeNode b0 = new TreeNode(0);
        TreeNode b4 = new TreeNode(4);
        TreeNode b7 = new TreeNode(7);
        TreeNode b9 = new TreeNode(9);
        b6.left = b2; b6.right = b8;
        b2.left = b0; b2.right = b4;
        b8.left = b7; b8.right = b9;

        TreeNode bstLca = lowestCommonAncestorBST(b6, b2, b8);
        System.out.println("LCA(2, 8) in BST:         " + (bstLca != null ? bstLca.val : "null") + " (Expected: 6)");
    }
}
