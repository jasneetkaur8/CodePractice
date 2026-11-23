/*
 * Binary Tree Vertical Order Traversal
 *
 * Given the root of a binary tree, return the vertical order traversal of its
 * node values: column by column, from left to right.
 *
 *   - The root is in column 0. A left child is in column (parent - 1),
 *     a right child is in column (parent + 1).
 *   - Within a column, list nodes from top to bottom.
 *   - If two nodes are in the same row AND the same column, the left one
 *     comes first.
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
 * Example 2:  [3,9,8,4,0,1,7]
 *
 *           3
 *         /   \
 *        9     8
 *       / \   / \
 *      4   0 1   7
 *
 *   Output: [[4], [9], [3, 0, 1], [8], [7]]
 *
 * Constraints:
 *   0 <= number of nodes <= 100
 *   -100 <= Node.val <= 100
 *
 * Run:  java src/VerticalOrderTraversal.java
 */
import java.util.*;
import java.util.stream.Collectors;

public class VerticalOrderTraversal {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int val) { this.val = val; }
    }
    public static class Item {
        int column;
        TreeNode node;
        Item(int column, TreeNode node){
            this.column = column;
            this.node = node;
        }
    }

    public static List<List<Integer>> verticalOrder(TreeNode root) {
        List<List<Integer>> result = new ArrayList<>();
        Map<Integer, List<Integer>> nodeValueToColumnMap = new TreeMap<>();
        if(root==null) return new ArrayList<>();
        Deque<Item> queue = new ArrayDeque<>();
        Item item = new Item(0,root);
        queue.add(item);
        while(!queue.isEmpty()){
            Item dequeuedItem = queue.poll();
            nodeValueToColumnMap.computeIfAbsent(dequeuedItem.column,k->new ArrayList<>()).add(dequeuedItem.node.val);
            if(dequeuedItem.node.left!=null){
                queue.add(new Item(dequeuedItem.column-1,dequeuedItem.node.left));
            }
            if(dequeuedItem.node.right!=null){
                queue.add(new Item(dequeuedItem.column+1, dequeuedItem.node.right));
            }
        }

        return new ArrayList<>(nodeValueToColumnMap.values());
    }

    // ---------------------------------------------------------------------
    // Test harness
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        Object[][] tests = {
            // { level-order input, expected output }
            { new Integer[]{3, 9, 20, null, null, 15, 7},
              "[[9], [3, 15], [20], [7]]" },
            { new Integer[]{3, 9, 8, 4, 0, 1, 7},
              "[[4], [9], [3, 0, 1], [8], [7]]" },
            { new Integer[]{3, 9, 8, 4, 0, 1, 7, null, null, null, 2, 5},
              "[[4], [9, 5], [3, 0, 1], [8, 2], [7]]" },
            { new Integer[]{},
              "[]" },
            { new Integer[]{1},
              "[[1]]" },
            // same row + same column: left (4) must come before right (5)
            { new Integer[]{1, 2, 3, null, 4, 5},
              "[[2], [1, 4, 5], [3]]" },
            // top-to-bottom: 3 (row 1) must come before 5 (row 3)
            { new Integer[]{1, 2, 3, null, 4, null, null, null, 5},
              "[[2], [1, 4], [3, 5]]" },
            // left-leaning chain
            { new Integer[]{1, 2, null, 3, null, 4},
              "[[4], [3], [2], [1]]" },
        };

        int passed = 0;
        for (Object[] t : tests) {
            Integer[] input = (Integer[]) t[0];
            String expected = (String) t[1];
            String actual;
            try {
                actual = String.valueOf(verticalOrder(buildTree(input)));
            } catch (Exception e) {
                actual = "threw " + e;
            }
            boolean ok = expected.equals(actual);
            if (ok) passed++;
            System.out.printf("%s  input=%s%n      expected=%s%n      actual  =%s%n",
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
