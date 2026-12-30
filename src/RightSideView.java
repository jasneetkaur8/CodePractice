/*
 * Binary Tree Right Side View
 *
 * Given the root of a binary tree, imagine standing on its right side.
 * Return the values of the nodes you can see, ordered from top to bottom.
 * (In other words: the rightmost node of each level.)
 *
 * Example 1:  [1,2,3,null,5,null,4]
 *
 *        1        <- see 1
 *       / \
 *      2   3      <- see 3
 *       \   \
 *        5   4    <- see 4
 *
 *   Output: [1, 3, 4]
 *
 * Example 2:  [1,2,3,4]
 *
 *        1        <- see 1
 *       / \
 *      2   3      <- see 3
 *     /
 *    4            <- see 4 (nothing is to its right on this level)
 *
 *   Output: [1, 3, 4]
 *
 * Constraints:
 *   0 <= number of nodes <= 100
 *   -100 <= Node.val <= 100
 *
 * Interview follow-ups:
 *   - DFS version: visit right child first; record the first node at each depth.
 *   - Left side view: take the first node per level (or visit left first).
 *   - Return BOTH left and right views / the full boundary of the tree.
 *   - Bottom view / top view (needs columns, like vertical order).
 *   - Space: BFS is O(width), DFS is O(height) -- which is better when?
 *
 * Run:  java src/RightSideView.java
 */
import java.util.*;

public class RightSideView {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int val) { this.val = val; }
    }

    public static List<Integer> rightSideView(TreeNode root) {

        // DFS version:
        // List<Integer> result = new ArrayList<>();
        // rightSideView(root,0,result);
        // return result;

        // BFS version:
        return bfsVersion(root);
    }

    private static void rightSideView(TreeNode node, int depth, List<Integer> result){
        if(node==null) return ;

        if(depth==result.size()) result.add(node.val);
        rightSideView(node.right,depth+1,result);
        rightSideView(node.left,depth+1,result);

    }
    private static List<Integer> bfsVersion(TreeNode root){
        List<Integer> result = new ArrayList<>();
        if(root==null) return result;
        Deque<TreeNode> queue = new ArrayDeque<>();
        queue.add(root);
        while(!queue.isEmpty()){
            int levelSize = queue.size();                  // nodes on the current level
            for(int i=0;i<levelSize;i++){
                TreeNode node = queue.poll();
                if(i==levelSize-1) result.add(node.val);   // last node of the level = rightmost
                if(node.left!=null) queue.add(node.left);
                if(node.right!=null) queue.add(node.right);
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
            { new Integer[]{1, 2, 3, null, 5, null, 4},       "[1, 3, 4]" },
            { new Integer[]{1, null, 3},                       "[1, 3]" },
            { new Integer[]{},                                 "[]" },
            { new Integer[]{1},                                "[1]" },
            // left subtree is deeper: its bottom node is visible
            { new Integer[]{1, 2, 3, 4},                       "[1, 3, 4]" },
            { new Integer[]{1, 2},                             "[1, 2]" },
            { new Integer[]{1, 2, 3, 4, 5, 6, 7},              "[1, 3, 7]" },
            // left-leaning chain: every node is visible
            { new Integer[]{1, 2, null, 3, null, 4},           "[1, 2, 3, 4]" },
            // visible node switches sides as you go down
            { new Integer[]{1, 2, 3, null, 5, null, null, 6},  "[1, 3, 5, 6]" },
        };

        int passed = 0;
        for (Object[] t : tests) {
            Integer[] input = (Integer[]) t[0];
            String expected = (String) t[1];
            String actual;
            try {
                actual = String.valueOf(rightSideView(buildTree(input)));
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
