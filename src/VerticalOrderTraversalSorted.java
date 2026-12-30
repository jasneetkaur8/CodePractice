/*
 * Vertical Order Traversal of a Binary Tree  (LC 987)
 *
 * (Not the same as LC 314 in VerticalOrderTraversal.java -- the tie rule
 *  is different.)
 *
 * Each node has a position (row, col): the root is (0, 0), a left child is
 * (row + 1, col - 1), a right child is (row + 1, col + 1).
 *
 * Return the columns from left to right. Within a column, order nodes by
 * row (top to bottom). If two nodes share the SAME row AND column, order
 * them by VALUE (smallest first).
 *
 * Example 1:  [3,9,20,null,null,15,7]
 *
 *         3
 *        / \
 *       9   20
 *          /  \
 *         15   7
 *
 *   Output: [[9], [3, 15], [20], [7]]
 *
 * Example 2:  [1,2,3,4,6,5,7]
 *
 *           1
 *         /   \
 *        2     3
 *       / \   / \
 *      4   6 5   7
 *
 *   6 and 5 are both at (2, 0) -> sorted by value: 5, 6
 *   Output: [[4], [2], [1, 5, 6], [3], [7]]
 *
 * Constraints:
 *   1 <= number of nodes <= 1000
 *   0 <= Node.val <= 1000
 *
 * Interview follow-ups:
 *   - Difference from LC 314: there, same (row, col) keeps LEFT-TO-RIGHT
 *       order, so BFS alone works; here you must sort by value.
 *   - Avoid one global sort: TreeMap<col, TreeMap<row, PriorityQueue<val>>>,
 *       or bucket by column (track min/max col) and sort each column by
 *       (row, val) -- still O(n log n) worst case.
 *   - DFS vs BFS: both fine here since we sort by row anyway.
 *   - Return per-column sums / only top or bottom view.
 *
 * Run:  java src/VerticalOrderTraversalSorted.java
 */
import java.util.*;

public class VerticalOrderTraversalSorted {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int val) { this.val = val; }
    }

    // ---------------------------------------------------------------------
    // Collect (col, row, val) for every node, sort by col, then row, then
    // val, and cut the sorted list into columns.
    //
    // Time O(n log n), Space O(n)
    // ---------------------------------------------------------------------
    public static List<List<Integer>> verticalTraversal(TreeNode root) {
        List<int[]> nodes = new ArrayList<>();     // {col, row, val}
        collect(root, 0, 0, nodes);
        nodes.sort((a, b) -> a[0] != b[0] ? Integer.compare(a[0], b[0])
                           : a[1] != b[1] ? Integer.compare(a[1], b[1])
                           : Integer.compare(a[2], b[2]));

        List<List<Integer>> result = new ArrayList<>();
        Integer prevCol = null;
        for (int[] n : nodes) {
            if (prevCol == null || n[0] != prevCol) {
                result.add(new ArrayList<>());
                prevCol = n[0];
            }
            result.get(result.size() - 1).add(n[2]);
        }
        return result;
    }

    private static void collect(TreeNode node, int row, int col, List<int[]> nodes) {
        if (node == null) return;
        nodes.add(new int[]{col, row, node.val});
        collect(node.left, row + 1, col - 1, nodes);
        collect(node.right, row + 1, col + 1, nodes);
    }

    // ---------------------------------------------------------------------
    // Test harness
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        Object[][] tests = {
            // { level-order input, expected output }
            { new Integer[]{3, 9, 20, null, null, 15, 7},  "[[9], [3, 15], [20], [7]]" },
            { new Integer[]{1, 2, 3, 4, 5, 6, 7},          "[[4], [2], [1, 5, 6], [3], [7]]" },
            // 6 and 5 share (2, 0): sorted by value, NOT left-to-right
            { new Integer[]{1, 2, 3, 4, 6, 5, 7},          "[[4], [2], [1, 5, 6], [3], [7]]" },
            { new Integer[]{1},                            "[[1]]" },
            // two 2's at (2, 0) plus the root above them
            { new Integer[]{3, 1, 4, 0, 2, 2},             "[[0], [1], [3, 2, 2], [4]]" },
            // left chain: one column per node
            { new Integer[]{1, 2, null, 3},                "[[3], [2], [1]]" },
            // zig-zag: ROW beats value -- in column -1, 9 (row 1) comes before 1 (row 3)
            { new Integer[]{0, 9, null, null, 5, 1},       "[[9, 1], [0, 5]]" },
        };

        int passed = 0;
        for (Object[] t : tests) {
            Integer[] input = (Integer[]) t[0];
            String expected = (String) t[1];
            String actual;
            try {
                actual = String.valueOf(verticalTraversal(buildTree(input)));
            } catch (Exception e) {
                actual = "threw " + e;
            }
            boolean ok = expected.equals(actual);
            if (ok) passed++;
            System.out.printf("%s  input=%s  expected=%s  actual=%s%n",
                    ok ? "PASS" : "FAIL", Arrays.toString(input), expected, actual);
        }
        System.out.printf("%n%d / %d passed%n", passed, tests.length);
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
