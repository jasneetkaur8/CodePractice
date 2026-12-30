/*
 * Merge Two Sorted Lists  (LC 21)
 *
 * You are given the heads of two sorted linked lists list1 and list2.
 * Merge them into one sorted list by SPLICING their nodes together (don't
 * create new nodes), and return the head of the merged list.
 *
 * Examples:
 *   [1,2,4] + [1,3,4]  -> [1,1,2,3,4,4]
 *   []      + []       -> []
 *   []      + [0]      -> [0]
 *
 * Constraints:
 *   0 <= length of each list <= 50
 *   -100 <= Node.val <= 100
 *   Both lists are sorted in non-decreasing order
 *
 * Interview follow-ups:
 *   - Why a dummy head? Avoids special-casing "which list gives the first
 *       node" and an empty result.
 *   - Recursive version: elegant, but O(n + m) stack depth -- can overflow
 *       on long lists. Iterative is O(1) space.
 *   - Stability: use <= so equal values from list1 come first.
 *   - Merge k sorted lists (LC 23): heap or pairwise divide and conquer.
 *   - Lists sorted in DESCENDING order / remove duplicates while merging.
 *   - Merge Sorted Array (LC 88): merge in place from the BACK.
 *   - Sort a linked list (LC 148): merge sort uses this as its merge step.
 *
 * Run:  java src/MergeTwoSortedLists.java
 */
import java.util.*;
import java.util.function.BinaryOperator;

public class MergeTwoSortedLists {

    static class ListNode {
        int val;
        ListNode next;
        ListNode(int val) { this.val = val; }
    }

    // ---------------------------------------------------------------------
    // Iterative with a dummy head: repeatedly attach the smaller front node,
    // then attach whatever is left of the other list.
    //
    // Time O(n + m), Space O(1)
    // ---------------------------------------------------------------------
    public static ListNode mergeTwoLists(ListNode list1, ListNode list2) {
        ListNode dummy = new ListNode(0), tail = dummy;
        while (list1 != null && list2 != null) {
            if (list1.val <= list2.val) { tail.next = list1; list1 = list1.next; }
            else                        { tail.next = list2; list2 = list2.next; }
            tail = tail.next;
        }
        tail.next = (list1 != null) ? list1 : list2;
        return dummy.next;
    }

    // ---------------------------------------------------------------------
    // Alternative: recursive. The smaller head wins; its next is the merge
    // of the rest.
    //
    // Time O(n + m), Space O(n + m) recursion
    // ---------------------------------------------------------------------
    public static ListNode mergeTwoListsRecursive(ListNode list1, ListNode list2) {
        if (list1 == null) return list2;
        if (list2 == null) return list1;
        if (list1.val <= list2.val) {
            list1.next = mergeTwoListsRecursive(list1.next, list2);
            return list1;
        }
        list2.next = mergeTwoListsRecursive(list1, list2.next);
        return list2;
    }

    // ---------------------------------------------------------------------
    // Test harness
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        Object[][] tests = {
            { new int[]{1, 2, 4},  new int[]{1, 3, 4},  "[1, 1, 2, 3, 4, 4]" },
            { new int[]{},         new int[]{},         "[]" },
            { new int[]{},         new int[]{0},        "[0]" },
            { new int[]{5},        new int[]{},         "[5]" },
            { new int[]{1, 2, 3},  new int[]{4, 5, 6},  "[1, 2, 3, 4, 5, 6]" },   // all of list1 first
            { new int[]{4, 5, 6},  new int[]{1, 2, 3},  "[1, 2, 3, 4, 5, 6]" },   // all of list2 first
            { new int[]{1, 1, 1},  new int[]{1, 1},     "[1, 1, 1, 1, 1]" },      // all equal
            { new int[]{-5, 0, 9}, new int[]{-7, 2},    "[-7, -5, 0, 2, 9]" },
            { new int[]{2},        new int[]{1, 3, 5, 7}, "[1, 2, 3, 5, 7]" },   // very different lengths
        };

        int passed = 0;
        passed += runAll("mergeTwoLists (iterative)", MergeTwoSortedLists::mergeTwoLists, tests);
        passed += runAll("mergeTwoListsRecursive", MergeTwoSortedLists::mergeTwoListsRecursive, tests);
        System.out.printf("%n%d / %d passed%n", passed, tests.length * 2);
    }

    private static int runAll(String name, BinaryOperator<ListNode> f, Object[][] tests) {
        System.out.println("=== " + name + " ===");
        int passed = 0;
        for (Object[] t : tests) {
            int[] a = (int[]) t[0], b = (int[]) t[1];
            String expected = (String) t[2];
            String actual;
            try {
                actual = toList(f.apply(build(a), build(b))).toString();
            } catch (Exception e) {
                actual = "threw " + e;
            }
            boolean ok = expected.equals(actual);
            if (ok) passed++;
            System.out.printf("%s  list1=%s  list2=%s  expected=%s  actual=%s%n",
                    ok ? "PASS" : "FAIL", Arrays.toString(a), Arrays.toString(b), expected, actual);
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
            if (out.size() > 10_000) throw new IllegalStateException("cycle in result list");
        }
        return out;
    }
}
