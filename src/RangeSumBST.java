/*
 * Range Sum of BST  (LC 938)
 *
 * Given the root of a binary SEARCH tree and two integers low and high,
 * return the sum of all node values in the inclusive range [low, high].
 *
 * Example:  [10,5,15,3,7,null,18],  low = 7, high = 15
 *
 *            10
 *           /  \
 *          5    15
 *         / \     \
 *        3   7     18
 *
 *   In range: 7, 10, 15  ->  32
 *
 * Example:  [10,5,15,3,7,13,18,1,null,6],  low = 6, high = 10  ->  23  (6+7+10)
 *
 * Constraints:
 *   1 <= number of nodes <= 2 * 10^4
 *   1 <= Node.val <= 10^5, all values unique
 *   1 <= low <= high <= 10^5
 *
 * Interview follow-ups:
 *   - Use the BST property to PRUNE: if node.val < low, the whole left
 *       subtree is too small -- skip it. If node.val > high, skip the right.
 *   - Complexity with pruning: O(h + m) where m = nodes in range (vs O(n)).
 *   - Iterative with a stack (avoid recursion on a skewed tree).
 *   - Many range queries on a static tree: in-order into a sorted array +
 *       prefix sums, then binary search each query -> O(log n) per query.
 *   - Many queries AND updates: augment each node with its subtree sum.
 *   - Count nodes in range / return them sorted (in-order with pruning).
 *
 * Run:  java src/RangeSumBST.java
 */
import java.util.*;

public class RangeSumBST {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int val) { this.val = val; }
    }

    // ---------------------------------------------------------------------
    // DFS that skips subtrees that can't contain values in [low, high].
    //
    // Time O(n) worst case, O(h + m) typical with pruning; Space O(h)
    // ---------------------------------------------------------------------
    public static int rangeSumBST(TreeNode root, int low, int high) {
        if (root == null) return 0;
        if (root.val < low)  return rangeSumBST(root.right, low, high);  // left side all too small
        if (root.val > high) return rangeSumBST(root.left, low, high);   // right side all too big
        return root.val + rangeSumBST(root.left, low, high) + rangeSumBST(root.right, low, high);
    }

    // ---------------------------------------------------------------------
    // Alternative: iterative DFS with an explicit stack, same pruning.
    //
    // Time O(n) worst case, Space O(h)
    // ---------------------------------------------------------------------
    public static int rangeSumBSTIterative(TreeNode root, int low, int high) {
        int sum = 0;
        Deque<TreeNode> stack = new ArrayDeque<>();
        if (root != null) stack.push(root);
        while (!stack.isEmpty()) {
            TreeNode node = stack.pop();
            if (node.val >= low && node.val <= high) sum += node.val;
            if (node.left != null && node.val > low)   stack.push(node.left);   // smaller values may be in range
            if (node.right != null && node.val < high) stack.push(node.right);  // larger values may be in range
        }
        return sum;
    }

    // ---------------------------------------------------------------------
    // Test harness
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        Integer[] tree1 = {10, 5, 15, 3, 7, null, 18};
        Integer[] tree2 = {10, 5, 15, 3, 7, 13, 18, 1, null, 6};
        Object[][] tests = {
            // { level-order BST, low, high, expected }
            { tree1, 7, 15, 32 },
            { tree2, 6, 10, 23 },
            { tree1, 1, 100, 58 },        // everything
            { tree1, 19, 25, 0 },         // nothing (above all)
            { tree1, 1, 2, 0 },           // nothing (below all)
            { tree1, 10, 10, 10 },        // just the root
            { tree1, 3, 3, 3 },           // just a leaf
            { tree2, 13, 13, 13 },
            { new Integer[]{5}, 5, 5, 5 },
            { new Integer[]{5}, 6, 9, 0 },
        };

        int passed = 0;
        passed += runAll("rangeSumBST (recursive)", RangeSumBST::rangeSumBST, tests);
        passed += runAll("rangeSumBSTIterative", RangeSumBST::rangeSumBSTIterative, tests);
        System.out.printf("%n%d / %d passed%n", passed, tests.length * 2);
    }

    interface RangeSum { int apply(TreeNode root, int low, int high); }

    private static int runAll(String name, RangeSum f, Object[][] tests) {
        System.out.println("=== " + name + " ===");
        int passed = 0;
        for (Object[] t : tests) {
            Integer[] input = (Integer[]) t[0];
            int low = (Integer) t[1], high = (Integer) t[2], expected = (Integer) t[3];
            String actual;
            boolean ok;
            try {
                TreeNode root = buildTree(input);
                int result = f.apply(root, low, high);
                actual = String.valueOf(result);
                ok = result == expected;
            } catch (Exception e) {
                actual = "threw " + e;
                ok = false;
            }
            if (ok) passed++;
            System.out.printf("%s  tree=%s  range=[%d, %d]  expected=%d  actual=%s%n",
                    ok ? "PASS" : "FAIL", Arrays.toString(input), low, high, expected, actual);
        }
        return passed;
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
