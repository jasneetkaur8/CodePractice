/*
 * All Nodes Distance K in Binary Tree  (LC 863)
 *
 * Given the root of a binary tree, a target node in it, and an integer k,
 * return the values of all nodes that are exactly k EDGES away from target.
 * The path may go UP through parents, not just down. Any order is fine.
 *
 * Example:  [3,5,1,6,2,0,8,null,null,7,4], target = 5, k = 2
 *
 *            3
 *          /   \
 *        [5]    1          distance 2 from 5:
 *        / \   / \           down: 7, 4   (5 -> 2 -> 7 / 4)
 *       6   2 0   8          up:   1      (5 -> 3 -> 1)
 *          / \
 *         7   4
 *
 *   Output: [7, 4, 1]  (any order)
 *
 * Example:  [1], target = 1, k = 3  -> []
 *
 * Constraints:
 *   1 <= number of nodes <= 500
 *   0 <= Node.val <= 500, all values unique
 *   target is a node in the tree
 *   0 <= k <= 1000
 *
 * Interview follow-ups:
 *   - No extra parent map: one DFS that returns the distance from each node
 *       to target, and collects the "other side" subtree at distance
 *       k - dist - 1 (O(h) space instead of O(n)).
 *   - Nodes have parent pointers already: just BFS with a visited set.
 *   - Return nodes at distance <= k, or grouped by distance.
 *   - Target given as a VALUE that might not exist in the tree.
 *   - Generalize: this is BFS on an undirected graph -- why do you need the
 *       visited set? (parent <-> child edges go both ways).
 *
 * Run:  java src/AllNodesDistanceK.java
 */
import java.util.*;

public class AllNodesDistanceK {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int val) { this.val = val; }
    }

    // ---------------------------------------------------------------------
    // Turn the tree into an undirected graph by recording each node's parent,
    // then BFS outward from target for k levels.
    //
    // Time O(n), Space O(n)
    // ---------------------------------------------------------------------
    public static List<Integer> distanceK(TreeNode root, TreeNode target, int k) {
        Map<TreeNode, TreeNode> parent = new HashMap<>();
        recordParents(root, null, parent);

        Deque<TreeNode> queue = new ArrayDeque<>();
        Set<TreeNode> visited = new HashSet<>();
        queue.add(target);
        visited.add(target);

        for (int dist = 0; dist < k && !queue.isEmpty(); dist++) {
            int size = queue.size();
            for (int i = 0; i < size; i++) {
                TreeNode node = queue.poll();
                for (TreeNode next : new TreeNode[]{node.left, node.right, parent.get(node)}) {
                    if (next != null && visited.add(next)) queue.add(next);
                }
            }
        }

        List<Integer> result = new ArrayList<>();
        for (TreeNode node : queue) result.add(node.val);
        return result;
    }

    private static void recordParents(TreeNode node, TreeNode par, Map<TreeNode, TreeNode> parent) {
        if (node == null) return;
        parent.put(node, par);
        recordParents(node.left, node, parent);
        recordParents(node.right, node, parent);
    }

    // ---------------------------------------------------------------------
    // Test harness
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        Integer[] tree = {3, 5, 1, 6, 2, 0, 8, null, null, 7, 4};
        Object[][] tests = {
            // { level-order tree, target value, k, expected (sorted) }
            { tree, 5, 2, "[1, 4, 7]" },
            { tree, 5, 0, "[5]" },
            { tree, 3, 1, "[1, 5]" },
            { tree, 7, 3, "[3, 6]" },           // up two, then across
            { tree, 7, 4, "[1]" },              // all the way over the root
            { tree, 7, 9, "[]" },               // k larger than any distance
            { tree, 6, 2, "[2, 3]" },           // up to parent, then sibling / grandparent
            { new Integer[]{1}, 1, 3, "[]" },
            { new Integer[]{0, 1, null, 3, 2}, 2, 1, "[1]" },
            { new Integer[]{0, 2, 1, null, null, 3}, 3, 3, "[2]" },
        };

        int passed = 0;
        for (Object[] t : tests) {
            Integer[] input = (Integer[]) t[0];
            int targetVal = (Integer) t[1];
            int k = (Integer) t[2];
            String expected = (String) t[3];
            String actual;
            try {
                TreeNode root = buildTree(input);
                List<Integer> result = new ArrayList<>(distanceK(root, find(root, targetVal), k));
                Collections.sort(result);
                actual = result.toString();
            } catch (Exception e) {
                actual = "threw " + e;
            }
            boolean ok = expected.equals(actual);
            if (ok) passed++;
            System.out.printf("%s  tree=%s  target=%d  k=%d  expected=%s  actual=%s%n",
                    ok ? "PASS" : "FAIL", Arrays.toString(input), targetVal, k, expected, actual);
        }
        System.out.printf("%n%d / %d passed%n", passed, tests.length);
    }

    private static TreeNode find(TreeNode node, int val) {
        if (node == null) return null;
        if (node.val == val) return node;
        TreeNode left = find(node.left, val);
        return left != null ? left : find(node.right, val);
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
