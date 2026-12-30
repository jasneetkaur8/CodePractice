/*
 * Lowest Common Ancestor of a Binary Tree III  (LC 1650)
 *
 * Every node has a pointer to its PARENT (the root's parent is null).
 * You are given two nodes p and q -- but NOT the root. Return their lowest
 * common ancestor: the deepest node that has both p and q as descendants
 * (a node is a descendant of itself).
 *
 *   class Node { int val; Node left, right, parent; }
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
 *   p = 5, q = 4  ->  5
 *   p = 7, q = 4  ->  2
 *
 * Constraints:
 *   2 <= number of nodes <= 10^5
 *   All values unique, p != q, both exist in the tree
 *
 * Interview follow-ups:
 *   - Why does the two-pointer trick work? Each pointer walks
 *       depth(p) + depth(q) steps total, so they line up at the LCA -- same
 *       as Intersection of Two Linked Lists (LC 160).
 *   - Ancestor-set version: O(h) space, simpler to explain.
 *   - Depth-difference version: measure both depths, lift the deeper node,
 *       then walk up together. O(1) space, no "switch heads" trick.
 *   - What if p and q are in DIFFERENT trees? Two-pointer ends with both null
 *       (after at most depth(p) + depth(q) steps) -> return null.
 *   - Many queries: binary lifting.
 *
 * Run:  java src/LowestCommonAncestorIII.java
 */
import java.util.*;
import java.util.function.BinaryOperator;

public class LowestCommonAncestorIII {

    static class Node {
        int val;
        Node left, right, parent;
        Node(int val) { this.val = val; }
    }

    // ---------------------------------------------------------------------
    // Two pointers walk upward. When one falls off the root, it restarts at
    // the OTHER starting node. Both travel depth(p) + depth(q) + 2 steps at
    // most, so they meet at the LCA.
    //
    // Time O(h), Space O(1)
    // ---------------------------------------------------------------------
    public static Node lowestCommonAncestor(Node p, Node q) {
        Node a = p, b = q;
        while (a != b) {
            a = (a == null) ? q : a.parent;
            b = (b == null) ? p : b.parent;
        }
        return a;
    }

    // ---------------------------------------------------------------------
    // Alternative: store every ancestor of p, walk up from q until we hit one.
    //
    // Time O(h), Space O(h)
    // ---------------------------------------------------------------------
    public static Node lowestCommonAncestorSet(Node p, Node q) {
        Set<Node> ancestors = new HashSet<>();
        for (Node n = p; n != null; n = n.parent) ancestors.add(n);
        for (Node n = q; n != null; n = n.parent) if (ancestors.contains(n)) return n;
        return null;
    }

    // ---------------------------------------------------------------------
    // Test harness
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        Integer[] tree = {3, 5, 1, 6, 2, 0, 8, null, null, 7, 4};
        Object[][] tests = {
            // { level-order tree, p, q, expected LCA value }
            { tree, 5, 1, 3 },
            { tree, 5, 4, 5 },     // p is an ancestor of q
            { tree, 4, 5, 5 },     // ... and the other way round
            { tree, 7, 4, 2 },
            { tree, 6, 4, 5 },     // different depths
            { tree, 7, 8, 3 },     // deep on the left, shallow on the right
            { tree, 0, 8, 1 },
            { tree, 3, 7, 3 },     // one of them is the root
            { new Integer[]{1, 2}, 1, 2, 1 },
            { new Integer[]{1, 2, null, 3, null, 4}, 4, 2, 2 },   // chain
        };

        int passed = 0;
        passed += runAll("lowestCommonAncestor (two pointers)", LowestCommonAncestorIII::lowestCommonAncestor, tests);
        passed += runAll("lowestCommonAncestorSet", LowestCommonAncestorIII::lowestCommonAncestorSet, tests);
        System.out.printf("%n%d / %d passed%n", passed, tests.length * 2);
    }

    private static int runAll(String name, BinaryOperator<Node> f, Object[][] tests) {
        System.out.println("=== " + name + " ===");
        int passed = 0;
        for (Object[] t : tests) {
            Integer[] input = (Integer[]) t[0];
            int p = (Integer) t[1], q = (Integer) t[2], expected = (Integer) t[3];
            String actual;
            try {
                Map<Integer, Node> byVal = new HashMap<>();
                buildTree(input, byVal);
                Node lca = f.apply(byVal.get(p), byVal.get(q));
                actual = lca == null ? "null" : String.valueOf(lca.val);
            } catch (Exception e) {
                actual = "threw " + e;
            }
            boolean ok = String.valueOf(expected).equals(actual);
            if (ok) passed++;
            System.out.printf("%s  tree=%s  p=%d  q=%d  expected=%d  actual=%s%n",
                    ok ? "PASS" : "FAIL", Arrays.toString(input), p, q, expected, actual);
        }
        return passed;
    }

    // Builds a tree from level-order input, sets parent pointers, and indexes
    // every node by value (the function under test never sees the root).
    private static Node buildTree(Integer[] vals, Map<Integer, Node> byVal) {
        if (vals.length == 0 || vals[0] == null) return null;
        Node root = new Node(vals[0]);
        byVal.put(root.val, root);
        Queue<Node> q = new LinkedList<>();
        q.add(root);
        int i = 1;
        while (!q.isEmpty() && i < vals.length) {
            Node node = q.poll();
            if (i < vals.length && vals[i] != null) {
                node.left = new Node(vals[i]);
                node.left.parent = node;
                byVal.put(vals[i], node.left);
                q.add(node.left);
            }
            i++;
            if (i < vals.length && vals[i] != null) {
                node.right = new Node(vals[i]);
                node.right.parent = node;
                byVal.put(vals[i], node.right);
                q.add(node.right);
            }
            i++;
        }
        return root;
    }
}
