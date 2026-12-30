/*
 * Copy List with Random Pointer  (LC 138)
 *
 * A linked list of length n is given where each node has an extra pointer
 * `random`, which points to ANY node in the list, or null.
 *
 *   class Node { int val; Node next; Node random; }
 *
 * Return a DEEP COPY of the list: n brand-new nodes, where each copy's next
 * and random point to the corresponding COPIES (never to an original node).
 *
 * The list is written as [val, randomIndex] pairs (randomIndex = null if
 * random is null):
 *
 *   [[7,null],[13,0],[11,4],[10,2],[1,0]]
 *
 *     7 -> 13 -> 11 -> 10 -> 1 -> null
 *     13.random = 7,  11.random = 1,  10.random = 11,  1.random = 7
 *
 * Examples:
 *   [[7,null],[13,0],[11,4],[10,2],[1,0]] -> same structure, new nodes
 *   [[1,1],[2,1]]                         -> [[1,1],[2,1]]
 *   []                                    -> []
 *
 * Constraints:
 *   0 <= n <= 1000
 *   -10^4 <= Node.val <= 10^4
 *   random is null or points to a node in the list
 *
 * Interview follow-ups:
 *   - O(1) extra space: interleave copies (A -> A' -> B -> B'), set
 *       A'.random = A.random.next, then split the lists apart. You MUST
 *       restore the original list.
 *   - One-pass hash map version: create copies lazily with getOrCreate.
 *   - Recursive version with memo map (watch recursion depth for n = 10^5).
 *   - Clone Graph (LC 133) / Clone Binary Tree With Random Pointer (LC 1485):
 *       same map-from-original-to-copy idea.
 *   - How do you TEST a deep copy? Check values, check every pointer lands on
 *       a copy (not an original), and check the original is unchanged.
 *
 * Run:  java src/CopyListWithRandomPointer.java
 */
import java.util.*;
import java.util.function.UnaryOperator;

public class CopyListWithRandomPointer {

    static class Node {
        int val;
        Node next, random;
        Node(int val) { this.val = val; }
    }

    // ---------------------------------------------------------------------
    // Pass 1: map every original node to a new copy.
    // Pass 2: wire up next and random through the map.
    //
    // Time O(n), Space O(n)
    // ---------------------------------------------------------------------
    public static Node copyRandomList(Node head) {
        Map<Node, Node> copyOf = new HashMap<>();
        for (Node n = head; n != null; n = n.next) copyOf.put(n, new Node(n.val));
        for (Node n = head; n != null; n = n.next) {
            Node copy = copyOf.get(n);
            copy.next = copyOf.get(n.next);       // get(null) -> null
            copy.random = copyOf.get(n.random);
        }
        return copyOf.get(head);
    }

    // ---------------------------------------------------------------------
    // Alternative: interleave the copies into the original list, so each
    // copy sits right after its original. Then:
    //   copy.random = original.random.next
    // and finally unzip the two lists.
    //
    // Time O(n), Space O(1) extra (besides the output)
    // ---------------------------------------------------------------------
    public static Node copyRandomListInterleave(Node head) {
        if (head == null) return null;

        // 1. A -> B -> C   becomes   A -> A' -> B -> B' -> C -> C'
        for (Node n = head; n != null; n = n.next.next) {
            Node copy = new Node(n.val);
            copy.next = n.next;
            n.next = copy;
        }
        // 2. Set random pointers on the copies.
        for (Node n = head; n != null; n = n.next.next) {
            if (n.random != null) n.next.random = n.random.next;
        }
        // 3. Unzip: restore the original list and link the copies together.
        Node copyHead = head.next;
        for (Node n = head; n != null; n = n.next) {
            Node copy = n.next;
            n.next = copy.next;
            copy.next = (copy.next != null) ? copy.next.next : null;
        }
        return copyHead;
    }

    // ---------------------------------------------------------------------
    // Test harness
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        Integer[][][] tests = {
            { {7, null}, {13, 0}, {11, 4}, {10, 2}, {1, 0} },
            { {1, 1}, {2, 1} },
            { {3, null}, {3, 0}, {3, null} },
            { },
            { {5, null} },
            { {5, 0} },                         // random points to itself
            { {1, 2}, {2, 0}, {3, 1} },         // random forms a cycle
            { {1, null}, {2, null}, {3, null} },
        };

        int passed = 0;
        passed += runAll("copyRandomList (hash map)", CopyListWithRandomPointer::copyRandomList, tests);
        passed += runAll("copyRandomListInterleave", CopyListWithRandomPointer::copyRandomListInterleave, tests);
        System.out.printf("%n%d / %d passed%n", passed, tests.length * 2);
    }

    private static int runAll(String name, UnaryOperator<Node> f, Integer[][][] tests) {
        System.out.println("=== " + name + " ===");
        int passed = 0;
        for (Integer[][] input : tests) {
            String expected = Arrays.deepToString(input);
            String actual;
            String err;
            try {
                Node original = build(input);
                Set<Node> originals = Collections.newSetFromMap(new IdentityHashMap<>());
                for (Node n = original; n != null; n = n.next) originals.add(n);

                Node copy = f.apply(original);
                actual = Arrays.deepToString(serialize(copy));
                err = !expected.equals(actual) ? "wrong structure"
                    : !Arrays.deepToString(serialize(original)).equals(expected) ? "original list was modified"
                    : sharesNodes(copy, originals) ? "copy points at an ORIGINAL node (not a deep copy)"
                    : null;
            } catch (Exception e) {
                actual = "threw " + e;
                err = actual;
            }
            if (err == null) passed++;
            System.out.printf("%s  input=%s  actual=%s%s%n",
                    err == null ? "PASS" : "FAIL", expected, actual,
                    err == null ? "" : "\n      -> " + err);
        }
        return passed;
    }

    private static boolean sharesNodes(Node copy, Set<Node> originals) {
        for (Node n = copy; n != null; n = n.next) {
            if (originals.contains(n) || (n.random != null && originals.contains(n.random))) return true;
        }
        return false;
    }

    private static Node build(Integer[][] spec) {
        Node[] nodes = new Node[spec.length];
        for (int i = 0; i < spec.length; i++) nodes[i] = new Node(spec[i][0]);
        for (int i = 0; i < spec.length; i++) {
            if (i + 1 < spec.length) nodes[i].next = nodes[i + 1];
            if (spec[i][1] != null) nodes[i].random = nodes[spec[i][1]];
        }
        return spec.length == 0 ? null : nodes[0];
    }

    private static Integer[][] serialize(Node head) {
        Map<Node, Integer> index = new IdentityHashMap<>();
        List<Node> nodes = new ArrayList<>();
        for (Node n = head; n != null; n = n.next) {
            if (index.containsKey(n) || nodes.size() > 10_000) throw new IllegalStateException("cycle in next pointers");
            index.put(n, nodes.size());
            nodes.add(n);
        }
        Integer[][] out = new Integer[nodes.size()][];
        for (int i = 0; i < nodes.size(); i++) {
            Node r = nodes.get(i).random;
            out[i] = new Integer[]{nodes.get(i).val, r == null ? null : index.getOrDefault(r, -1)};
        }
        return out;
    }
}
