/*
 * Merge k Sorted Lists  (LC 23)
 *
 * You are given an array of k linked lists; each list is sorted in ascending
 * order. Merge all of them into ONE sorted linked list and return its head.
 *
 * Examples:
 *   [[1,4,5],[1,3,4],[2,6]]  -> [1,1,2,3,4,4,5,6]
 *   []                       -> []
 *   [[]]                     -> []
 *
 * Constraints:
 *   0 <= k <= 10^4
 *   0 <= lists[i].length <= 500
 *   -10^4 <= lists[i][j] <= 10^4
 *   Total number of nodes N <= 10^4
 *
 * Interview follow-ups:
 *   - Heap vs divide-and-conquer: both O(N log k). Heap uses O(k) extra space;
 *       iterative pairwise merging uses O(1).
 *   - Why not merge one list at a time into the result? O(N * k).
 *   - Merge k sorted ARRAYS: heap of (value, arrayIndex, elementIndex).
 *   - Lists too big for memory (external merge sort): stream each file, the
 *       heap holds only one head per file.
 *   - Kth smallest element across k sorted lists: pop k times.
 *   - Smallest range covering an element from each list (LC 632).
 *
 * Run:  java src/MergeKSortedLists.java
 */
import java.util.*;
import java.util.function.Function;

public class MergeKSortedLists {

    static class ListNode {
        int val;
        ListNode next;
        ListNode(int val) { this.val = val; }
    }

    // ---------------------------------------------------------------------
    // Min-heap holding the current head of each list. Pop the smallest,
    // append it, push its successor.
    //
    // Time O(N log k), Space O(k)
    // ---------------------------------------------------------------------
    public static ListNode mergeKLists(ListNode[] lists) {
        PriorityQueue<ListNode> heap = new PriorityQueue<>((a, b) -> Integer.compare(a.val, b.val));
        for (ListNode head : lists) if (head != null) heap.add(head);

        ListNode dummy = new ListNode(0), tail = dummy;
        while (!heap.isEmpty()) {
            ListNode node = heap.poll();
            tail.next = node;
            tail = node;
            if (node.next != null) heap.add(node.next);
        }
        return dummy.next;
    }

    // ---------------------------------------------------------------------
    // Alternative: divide and conquer. Merge lists in pairs (0+1, 2+3, ...),
    // then pairs of pairs, ... -- log k rounds, each touching all N nodes.
    //
    // Time O(N log k), Space O(1)
    // ---------------------------------------------------------------------
    public static ListNode mergeKListsDivideAndConquer(ListNode[] lists) {
        if (lists.length == 0) return null;
        for (int step = 1; step < lists.length; step *= 2) {
            for (int i = 0; i + step < lists.length; i += 2 * step) {
                lists[i] = mergeTwo(lists[i], lists[i + step]);
            }
        }
        return lists[0];
    }

    private static ListNode mergeTwo(ListNode a, ListNode b) {
        ListNode dummy = new ListNode(0), tail = dummy;
        while (a != null && b != null) {
            if (a.val <= b.val) { tail.next = a; a = a.next; }
            else                { tail.next = b; b = b.next; }
            tail = tail.next;
        }
        tail.next = (a != null) ? a : b;
        return dummy.next;
    }

    // ---------------------------------------------------------------------
    // Test harness
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        Object[][] tests = {
            { new int[][]{{1, 4, 5}, {1, 3, 4}, {2, 6}},   "[1, 1, 2, 3, 4, 4, 5, 6]" },
            { new int[][]{},                               "[]" },
            { new int[][]{{}},                             "[]" },
            { new int[][]{{}, {1}},                        "[1]" },
            { new int[][]{{5}},                            "[5]" },
            { new int[][]{{1, 2, 3}, {4, 5, 6}},           "[1, 2, 3, 4, 5, 6]" },   // no interleaving
            { new int[][]{{-3, 0}, {-3, 0}, {-3, 0}},      "[-3, -3, -3, 0, 0, 0]" }, // duplicates
            { new int[][]{{2}, {}, {1}, {}, {3}},          "[1, 2, 3]" },            // empties in between
            { new int[][]{{1, 9}, {2}, {3}, {4}, {5, 6}},  "[1, 2, 3, 4, 5, 6, 9]" }, // odd k
        };

        int passed = 0;
        passed += runAll("mergeKLists (heap)", MergeKSortedLists::mergeKLists, tests);
        passed += runAll("mergeKListsDivideAndConquer", MergeKSortedLists::mergeKListsDivideAndConquer, tests);
        System.out.printf("%n%d / %d passed%n", passed, tests.length * 2);
    }

    private static int runAll(String name, Function<ListNode[], ListNode> f, Object[][] tests) {
        System.out.println("=== " + name + " ===");
        int passed = 0;
        for (Object[] t : tests) {
            int[][] input = (int[][]) t[0];
            String expected = (String) t[1];
            String actual;
            try {
                ListNode[] lists = new ListNode[input.length];
                for (int i = 0; i < input.length; i++) lists[i] = build(input[i]);
                actual = toList(f.apply(lists)).toString();
            } catch (Exception e) {
                actual = "threw " + e;
            }
            boolean ok = expected.equals(actual);
            if (ok) passed++;
            System.out.printf("%s  input=%s  expected=%s  actual=%s%n",
                    ok ? "PASS" : "FAIL", Arrays.deepToString(input), expected, actual);
        }
        return passed;
    }

    private static ListNode build(int[] vals) {
        ListNode dummy = new ListNode(0), tail = dummy;
        for (int v : vals) { tail.next = new ListNode(v); tail = tail.next; }
        return dummy.next;
    }

    private static List<Integer> toList(ListNode head) {
        List<Integer> out = new ArrayList<>();
        for (ListNode n = head; n != null; n = n.next) {
            out.add(n.val);
            if (out.size() > 100_000) throw new IllegalStateException("cycle in result list");
        }
        return out;
    }
}
