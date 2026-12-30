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
 * Interview follow-ups:
 *   - Avoid sorting columns: track minCol/maxCol during BFS, output in O(n).
 *   - Same row AND column sorted by VALUE (LC 987): sort (col, row, val).
 *   - Why BFS and not DFS? (DFS needs the row stored and a sort to keep top-to-
 *       bottom order).
 *   - Top view / bottom view: first / last node per column.
 *   - Diagonal traversal of a binary tree.
 *
 * Run:  java src/VerticalOrderTraversal.java
 */
import java.util.*;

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
    /*
    No sorting. O(n).
    static List<List<Integer>> verticalOrder(TreeNode root) {
    List<List<Integer>> out = new ArrayList<>();
    if (root == null) return out;
    Map<Integer, List<Integer>> cols = new HashMap<>();
    Deque<TreeNode> nodes = new ArrayDeque<>(); Deque<Integer> colOf = new ArrayDeque<>();
    nodes.add(root); colOf.add(0);
    int min = 0, max = 0;
    while (!nodes.isEmpty()) {                       // BFS keeps top-to-bottom, left-to-right order
        TreeNode n = nodes.poll(); int c = colOf.poll();
        cols.computeIfAbsent(c, k -> new ArrayList<>()).add(n.val);
        min = Math.min(min, c); max = Math.max(max, c);
        if (n.left != null) { nodes.add(n.left); colOf.add(c - 1); }
        if (n.right != null) { nodes.add(n.right); colOf.add(c + 1); }
    }
    for (int c = min; c <= max; c++) out.add(cols.get(c));   // no sorting: O(n)
    return out;
     */

    /*
     * Follow-up: LC 987 Vertical Order Traversal of a Binary Tree (Hard).
     * Same as above, except nodes sharing the same row AND column are
     * sorted by VALUE (not left-to-right).
     *
     * Approach: DFS collecting (col, row, val), sort by col -> row -> val,
     * then group consecutive entries with the same col.
     * Time O(n log n), Space O(n).
     */
    public static List<List<Integer>> verticalTraversalHard(TreeNode root) {
        List<int[]> entries = new ArrayList<>();          // {col, row, val}
        collect(root, 0, 0, entries);
        entries.sort((a, b) -> a[0] != b[0] ? Integer.compare(a[0], b[0])
                             : a[1] != b[1] ? Integer.compare(a[1], b[1])
                             : Integer.compare(a[2], b[2]));

        List<List<Integer>> result = new ArrayList<>();
        Integer prevCol = null;
        for (int[] e : entries) {
            if (prevCol == null || e[0] != prevCol) {
                result.add(new ArrayList<>());
                prevCol = e[0];
            }
            result.get(result.size() - 1).add(e[2]);
        }
        return result;
    }

    private static void collect(TreeNode node, int row, int col, List<int[]> entries) {
        if (node == null) return;
        entries.add(new int[]{col, row, node.val});
        collect(node.left, row + 1, col - 1, entries);
        collect(node.right, row + 1, col + 1, entries);
    }

    // ---------------------------------------------------------------------
    // Follow-up: tree "views" built on the same column / row logic.
    // All are BFS, so top-to-bottom and left-to-right order is guaranteed.
    // Example tree [1,2,3,4,6,5,7]:
    //
    //            1
    //          /   \
    //         2     3
    //        / \   / \
    //       4   6 5   7
    // ---------------------------------------------------------------------

    /*
     * Top view: the first (topmost) node seen in each column.
     * Example -> [4, 2, 1, 3, 7]
     * Time O(n), Space O(n).
     */
    public static List<Integer> topView(TreeNode root) {
        List<Integer> result = new ArrayList<>();
        if (root == null) return result;
        Map<Integer, Integer> first = new HashMap<>();
        int min = 0, max = 0;
        Deque<Item> queue = new ArrayDeque<>();
        queue.add(new Item(0, root));
        while (!queue.isEmpty()) {
            Item cur = queue.poll();
            first.putIfAbsent(cur.column, cur.node.val);      // keep only the first one
            min = Math.min(min, cur.column);
            max = Math.max(max, cur.column);
            if (cur.node.left != null) queue.add(new Item(cur.column - 1, cur.node.left));
            if (cur.node.right != null) queue.add(new Item(cur.column + 1, cur.node.right));
        }
        for (int c = min; c <= max; c++) result.add(first.get(c));
        return result;
    }

    /*
     * Bottom view: the last (bottommost) node seen in each column.
     * If two nodes tie at the bottom of a column, the right one wins
     * (it is dequeued later in BFS).
     * Example -> [4, 2, 5, 3, 7]   (col 0: 1, 6, 5 -> last is 5)
     * Time O(n), Space O(n).
     */
    public static List<Integer> bottomView(TreeNode root) {
        List<Integer> result = new ArrayList<>();
        if (root == null) return result;
        Map<Integer, Integer> last = new HashMap<>();
        int min = 0, max = 0;
        Deque<Item> queue = new ArrayDeque<>();
        queue.add(new Item(0, root));
        while (!queue.isEmpty()) {
            Item cur = queue.poll();
            last.put(cur.column, cur.node.val);               // overwrite: keep the latest
            min = Math.min(min, cur.column);
            max = Math.max(max, cur.column);
            if (cur.node.left != null) queue.add(new Item(cur.column - 1, cur.node.left));
            if (cur.node.right != null) queue.add(new Item(cur.column + 1, cur.node.right));
        }
        for (int c = min; c <= max; c++) result.add(last.get(c));
        return result;
    }

    /*
     * Vertical sum: sum of node values in each column, left to right.
     * Order within a column doesn't matter, so plain DFS is fine.
     * Example -> [4, 2, 12, 3, 7]   (col 0: 1 + 6 + 5)
     * Time O(n), Space O(n).
     */
    public static List<Integer> verticalSum(TreeNode root) {
        List<Integer> result = new ArrayList<>();
        if (root == null) return result;
        Map<Integer, Integer> sums = new HashMap<>();
        int[] range = {0, 0};                                 // {min, max}
        sumDfs(root, 0, sums, range);
        for (int c = range[0]; c <= range[1]; c++) result.add(sums.get(c));
        return result;
    }

    private static void sumDfs(TreeNode node, int col, Map<Integer, Integer> sums, int[] range) {
        if (node == null) return;
        sums.merge(col, node.val, Integer::sum);
        range[0] = Math.min(range[0], col);
        range[1] = Math.max(range[1], col);
        sumDfs(node.left, col - 1, sums, range);
        sumDfs(node.right, col + 1, sums, range);
    }

    /*
     * Right side view (LC 199): the last node of each level (row).
     * Example -> [1, 3, 7]
     * Time O(n), Space O(w) where w = max width.
     */
    public static List<Integer> rightSideView(TreeNode root) {
        List<Integer> result = new ArrayList<>();
        if (root == null) return result;
        Deque<TreeNode> queue = new ArrayDeque<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            int size = queue.size();                          // nodes in this level
            for (int i = 0; i < size; i++) {
                TreeNode n = queue.poll();
                if (i == size - 1) result.add(n.val);         // last in level
                if (n.left != null) queue.add(n.left);
                if (n.right != null) queue.add(n.right);
            }
        }
        return result;
    }

    /*
     * Left side view: the first node of each level (row).
     * Example -> [1, 2, 4]
     * Time O(n), Space O(w).
     */
    public static List<Integer> leftSideView(TreeNode root) {
        List<Integer> result = new ArrayList<>();
        if (root == null) return result;
        Deque<TreeNode> queue = new ArrayDeque<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            int size = queue.size();
            for (int i = 0; i < size; i++) {
                TreeNode n = queue.poll();
                if (i == 0) result.add(n.val);                // first in level
                if (n.left != null) queue.add(n.left);
                if (n.right != null) queue.add(n.right);
            }
        }
        return result;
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

        // -------- LC 987 follow-up: verticalTraversal --------
        System.out.println("\n--- verticalTraversal (same row+col sorted by value) ---");
        Object[][] tests987 = {
            { new Integer[]{3, 9, 20, null, null, 15, 7},
              "[[9], [3, 15], [20], [7]]" },
            { new Integer[]{1, 2, 3, 4, 5, 6, 7},
              "[[4], [2], [1, 5, 6], [3], [7]]" },
            // 6 and 5 share row 2, col 0 -> sorted by value: 5 before 6
            { new Integer[]{1, 2, 3, 4, 6, 5, 7},
              "[[4], [2], [1, 5, 6], [3], [7]]" },
            { new Integer[]{},
              "[]" },
            { new Integer[]{1},
              "[[1]]" },
            // top-to-bottom still wins over value: 3 (row 1) before 0 (row 3)
            { new Integer[]{1, 2, 3, null, 4, null, null, null, 0},
              "[[2], [1, 4], [3, 0]]" },
        };
        int passed987 = 0;
        for (Object[] t : tests987) {
            Integer[] input = (Integer[]) t[0];
            String expected = (String) t[1];
            String actual;
            try {
                actual = String.valueOf(verticalTraversalHard(buildTree(input)));
            } catch (Exception e) {
                actual = "threw " + e;
            }
            boolean ok = expected.equals(actual);
            if (ok) passed987++;
            System.out.printf("%s  input=%s%n      expected=%s%n      actual  =%s%n",
                    ok ? "PASS" : "FAIL", Arrays.toString(input), expected, actual);
        }
        System.out.printf("%n%d / %d passed%n", passed987, tests987.length);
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
