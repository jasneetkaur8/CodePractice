/*
 * Lowest Common Ancestor of a Binary Tree
 *
 * Given a binary tree and two nodes p and q in it, return their lowest common
 * ancestor (LCA): the lowest (deepest) node that has both p and q as
 * descendants. A node is allowed to be a descendant of itself.
 *
 * Example:  [3,5,1,6,2,0,8,null,null,7,4]
 *
 *            3
 *          /   \
 *         5     1
 *        / \   / \
 *       6   2 0   8
 *          / \
 *         7   4
 *
 *   p = 5, q = 1  ->  3
 *   p = 5, q = 4  ->  5   (5 is an ancestor of 4, and of itself)
 *   p = 7, q = 4  ->  2
 *
 * Constraints:
 *   2 <= number of nodes <= 10^5
 *   All node values are unique
 *   p != q, and both p and q exist in the tree
 *
 * Note: this is a plain binary tree, NOT a binary search tree.
 *
 * Interview follow-ups:
 *   - p or q might NOT exist in the tree (LC 1644): track whether both were found.
 *   - Nodes have PARENT pointers (LC 1650): like intersection of two linked
 *       lists -- two pointers that switch heads, O(1) space.
 *   - It IS a BST (LC 235): walk down using value comparisons, O(h).
 *   - LCA of MANY nodes (LC 1676): put targets in a set, same recursion.
 *   - Iterative version (deep tree): parent map via BFS/DFS, then ancestor set.
 *   - Many LCA queries on the same tree: binary lifting / Euler tour + RMQ.
 *
 * Run:  java src/LowestCommonAncestor.java
 */
import java.util.*;

public class LowestCommonAncestor {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int val) { this.val = val; }
    }

    public static TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {
        if (root == null || root == p || root == q) return root;
        TreeNode l = lowestCommonAncestor(root.left, p, q), r = lowestCommonAncestor(root.right, p, q);
        return l != null && r != null ? root : (l != null ? l : r);   // split point = LCA
    }

    // ---------------------------------------------------------------------
    // Test harness
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        Integer[] big = {3, 5, 1, 6, 2, 0, 8, null, null, 7, 4};
        Object[][] tests = {
            // { level-order tree, p value, q value, expected LCA value }
            { big, 5, 1, 3 },                       // split at the root
            { big, 5, 4, 5 },                       // p is an ancestor of q
            { big, 4, 5, 5 },                       // same, with p and q swapped
            { big, 6, 4, 5 },
            { big, 7, 4, 2 },                       // deep in the left subtree
            { big, 7, 8, 3 },                       // opposite sides, different depths
            { big, 0, 8, 1 },                       // right subtree only
            { new Integer[]{1, 2}, 1, 2, 1 },       // root is one of the nodes
            { new Integer[]{1, 2}, 2, 1, 1 },
            { new Integer[]{1, 2, null, 3, null, 4}, 4, 2, 2 }, // left-leaning chain
            // NOT a BST: comparing values to decide left/right will fail here
            { new Integer[]{10, 50, 2, 1, 70}, 1, 70, 50 },
        };

        int passed = 0;
        for (Object[] t : tests) {
            Integer[] vals = (Integer[]) t[0];
            int pv = (Integer) t[1], qv = (Integer) t[2], expected = (Integer) t[3];
            TreeNode root = buildTree(vals);
            TreeNode p = find(root, pv), q = find(root, qv);
            String actual;
            boolean ok;
            try {
                TreeNode res = lowestCommonAncestor(root, p, q);
                actual = res == null ? "null" : String.valueOf(res.val);
                ok = res != null && res == find(root, expected);
            } catch (Exception e) {
                actual = "threw " + e;
                ok = false;
            }
            if (ok) passed++;
            System.out.printf("%s  tree=%s  p=%d  q=%d  expected=%d  actual=%s%n",
                    ok ? "PASS" : "FAIL", Arrays.toString(vals), pv, qv, expected, actual);
        }
        System.out.printf("%n%d / %d passed%n", passed, tests.length);
    }

    // Finds the node with the given value (values are unique).
    private static TreeNode find(TreeNode node, int val) {
        if (node == null) return null;
        if (node.val == val) return node;
        TreeNode l = find(node.left, val);
        return l != null ? l : find(node.right, val);
    }

    // Builds a tree from LeetCode-style level-order input (null = missing node).
    private static TreeNode buildTree(Integer[] vals) {
        if (vals.length == 0 || vals[0] == null) return null;
        TreeNode root = new TreeNode(vals[0]);
        Queue<TreeNode> q = new LinkedList<>();
        q.add(root);
        int i = 1;
        while (!q.isEmpty() && i < vals.length) {
            TreeNode node = q.poll();
            if (i < vals.length && vals[i] != null) {
                node.left = new TreeNode(vals[i]);
                q.add(node.left);
            }
            i++;
            if (i < vals.length && vals[i] != null) {
                node.right = new TreeNode(vals[i]);
                q.add(node.right);
            }
            i++;
        }
        return root;
    }
}
