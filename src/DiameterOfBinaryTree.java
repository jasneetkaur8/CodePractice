/*
 * Diameter of Binary Tree
 *
 * Given the root of a binary tree, return the length of its DIAMETER: the
 * number of EDGES on the longest path between any two nodes in the tree.
 *
 * The path does NOT have to pass through the root.
 *
 * Example 1:  [1,2,3,4,5]
 *
 *          1
 *         / \
 *        2   3
 *       / \
 *      4   5
 *
 *   Longest path: 4 -> 2 -> 1 -> 3  (or 5 -> 2 -> 1 -> 3) = 3 edges
 *   Output: 3
 *
 * Example 2:  the longest path skips the root
 *
 *          1
 *         /
 *        2
 *       / \
 *      3   4
 *     /     \
 *    5       6
 *   /         \
 *  7           8
 *
 *   Longest path: 7 -> 5 -> 3 -> 2 -> 4 -> 6 -> 8 = 6 edges
 *   Output: 6
 *
 * Constraints:
 *   1 <= number of nodes <= 10^4
 *   -100 <= Node.val <= 100
 *
 * Follow-up: solve it WITHOUT recursion, so a very deep tree (say 200,000
 * nodes in a chain) can't overflow the call stack.
 *
 * Interview follow-ups:
 *   - Iterative: post-order with an explicit stack + a Map<node, depth>.
 *   - Return the actual PATH (node list), not just its length.
 *   - N-ary tree: keep the top two child depths at each node.
 *   - Diameter of a general tree/graph given as edges: BFS from any node to the
 *       farthest node A, then BFS from A; the farthest distance is the diameter.
 *   - Weighted edges / count nodes instead of edges (off-by-one check).
 *   - Max path SUM instead of length (Binary Tree Maximum Path Sum, LC 124).
 *
 * Run:  java src/DiameterOfBinaryTree.java
 */
import java.util.*;
import java.util.function.ToIntFunction;

public class    DiameterOfBinaryTree {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int val) { this.val = val; }
    }

    // ---------------------------------------------------------------------
    // Solution: one recursive pass.  O(n) time, O(h) stack space.
    //
    // Every path has one highest node where it "bends". The longest path that
    // bends at a node = height(left subtree) + height(right subtree).
    // height() returns the height (in nodes) to the parent, and records the
    // best bend it has seen in 'best' along the way.
    // ---------------------------------------------------------------------
    private static int best;

    public static int diameterOfBinaryTree(TreeNode root) {
        best = 0;                       // reset: the method is called many times
        height(root);
        return best;
    }

    private static int height(TreeNode node) {
        if (node == null) return 0;
        int left = height(node.left);
        int right = height(node.right);
        best = Math.max(best, left + right);   // longest path bending here
        return 1 + Math.max(left, right);      // the parent can only extend ONE side
    }

    // ---------------------------------------------------------------------
    // Follow-up: iterative post-order traversal with an explicit stack.
    //
    // A node can only be finished once both children are finished, so it stays
    // on the stack until then. Finished heights are kept in a map (TreeNode
    // doesn't override equals/hashCode, so the map uses object identity).
    // The explicit stack lives on the heap, so depth is no longer limited by
    // the call stack.  O(n) time, O(n) space.
    // ---------------------------------------------------------------------
    public static int diameterIterative(TreeNode root) {
        if (root == null) return 0;
        Map<TreeNode, Integer> height = new HashMap<>();
        Deque<TreeNode> stack = new ArrayDeque<>();
        stack.push(root);
        int bestSoFar = 0;

        while (!stack.isEmpty()) {
            TreeNode node = stack.peek();
            boolean leftDone = node.left == null || height.containsKey(node.left);
            boolean rightDone = node.right == null || height.containsKey(node.right);

            if (leftDone && rightDone) {
                stack.pop();
                int l = node.left == null ? 0 : height.get(node.left);
                int r = node.right == null ? 0 : height.get(node.right);
                bestSoFar = Math.max(bestSoFar, l + r);
                height.put(node, 1 + Math.max(l, r));
            } else {
                if (!leftDone) stack.push(node.left);     // finish the children first
                if (!rightDone) stack.push(node.right);
            }
        }
        return bestSoFar;
    }

    // ---------------------------------------------------------------------
    // Test harness: runs every test against both versions, plus a very deep
    // tree for the iterative follow-up only.
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        Object[][] tests = {
            // { level-order input, expected }
            { new Integer[]{1, 2, 3, 4, 5}, 3 },
            { new Integer[]{1, 2}, 1 },
            { new Integer[]{1}, 0 },                                    // one node: no edges
            { new Integer[]{1, 2, 3}, 2 },
            { new Integer[]{1, 2, null, 3, null, 4}, 3 },               // left-leaning chain
            { new Integer[]{1, 2, 3, 4, 5, 6, 7}, 4 },                  // full tree
            // longest path does NOT go through the root
            { new Integer[]{1, 2, null, 3, 4, 5, null, null, 6, 7, null, null, 8}, 6 },
            { new Integer[]{4, -7, -3, null, null, -9, -3, 9, -7, -4, null, 6, null,
                            -6, -6, null, null, 0, 6, 5, null, 9, null, null, -1,
                            -4, null, null, null, -2}, 8 },
        };

        int passed = 0, total = 0;
        String[] names = { "diameterOfBinaryTree (recursive)", "diameterIterative (follow-up, no recursion)" };
        List<ToIntFunction<TreeNode>> fns = List.of(
                DiameterOfBinaryTree::diameterOfBinaryTree,
                DiameterOfBinaryTree::diameterIterative);

        for (int v = 0; v < 2; v++) {
            System.out.println("=== " + names[v] + " ===");
            for (Object[] t : tests) {
                total++;
                Integer[] input = (Integer[]) t[0];
                passed += run(fns.get(v), Arrays.toString(input), buildTree(input), (Integer) t[1]) ? 1 : 0;
            }
            // 10^4-node chain (the maximum size allowed): diameter 9999.
            total++;
            passed += run(fns.get(v), "[chain of 10^4 nodes]", chain(10_000), 9_999) ? 1 : 0;
        }

        // Follow-up only: far deeper than the call stack can handle.
        System.out.println("=== diameterIterative: very deep tree ===");
        total++;
        passed += run(DiameterOfBinaryTree::diameterIterative,
                "[chain of 200,000 nodes]", chain(200_000), 199_999) ? 1 : 0;

        System.out.printf("%n%d / %d passed%n", passed, total);
    }

    private static TreeNode chain(int nodes) {
        TreeNode root = new TreeNode(0), cur = root;
        for (int i = 1; i < nodes; i++) { cur.left = new TreeNode(i % 100); cur = cur.left; }
        return root;
    }

    private static boolean run(ToIntFunction<TreeNode> f, String shown, TreeNode root, int expected) {
        String actual;
        boolean ok;
        long start = System.nanoTime();
        try {
            int result = f.applyAsInt(root);
            actual = String.valueOf(result);
            ok = result == expected;
        } catch (Exception | StackOverflowError e) {
            actual = "threw " + e;
            ok = false;
        }
        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.printf("%s  tree=%s  expected=%d  actual=%s  (%d ms)%n",
                ok ? "PASS" : "FAIL", shown, expected, actual, ms);
        return ok;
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
