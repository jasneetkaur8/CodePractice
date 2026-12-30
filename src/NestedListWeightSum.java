/*
 * Nested List Weight Sum  (LC 339)
 *
 * You are given a nested list of integers. Each element is either an integer
 * or a list whose elements may also be integers or other lists.
 *
 * The DEPTH of an integer is the number of lists it is inside. Return the
 * sum of every integer multiplied by its depth.
 *
 * The input is given through this interface (LeetCode provides it):
 *
 *   interface NestedInteger {
 *       boolean isInteger();           // true if this holds a single integer
 *       Integer getInteger();          // the integer (null if it's a list)
 *       List<NestedInteger> getList(); // the list (null if it's an integer)
 *   }
 *
 * Examples:
 *   [[1,1],2,[1,1]]  -> 10    four 1's at depth 2, one 2 at depth 1
 *                              = 1*2 + 1*2 + 2*1 + 1*2 + 1*2
 *   [1,[4,[6]]]      -> 27    1*1 + 4*2 + 6*3
 *   [0]              -> 0
 *
 * Constraints:
 *   1 <= nestedList.length <= 50
 *   -100 <= integer values <= 100
 *   Max depth <= 50
 *
 * Interview follow-ups:
 *   - BFS version: process one level at a time, multiply by the level number.
 *   - Inverse weights (LC 364): weight = maxDepth - depth + 1. Either find
 *       maxDepth first (two passes), or BFS keeping a running "unweighted"
 *       sum that you add to the total once per level (one pass).
 *   - Very deep nesting: recursion depth = nesting depth; use an explicit
 *       stack of (NestedInteger, depth).
 *   - Parse the nested list from a STRING yourself ("Mini Parser", LC 385) --
 *       see parse() in the test harness below.
 *   - Flatten Nested List Iterator (LC 341).
 *
 * Run:  java src/NestedListWeightSum.java
 */
import java.util.*;

public class NestedListWeightSum {

    interface NestedInteger {
        boolean isInteger();
        Integer getInteger();
        List<NestedInteger> getList();
    }

    // ---------------------------------------------------------------------
    // DFS: recurse into each sub-list with depth + 1.
    //
    // Time O(N) where N = total integers + lists, Space O(D) recursion depth
    // ---------------------------------------------------------------------
    public static int depthSum(List<NestedInteger> nestedList) {
        return dfs(nestedList, 1);
    }

    private static int dfs(List<NestedInteger> list, int depth) {
        int sum = 0;
        for (NestedInteger ni : list) {
            if (ni.isInteger()) sum += ni.getInteger() * depth;
            else                sum += dfs(ni.getList(), depth + 1);
        }
        return sum;
    }

    // ---------------------------------------------------------------------
    // Alternative: BFS, level by level.
    //
    // Time O(N), Space O(W) where W = most elements on one level
    // ---------------------------------------------------------------------
    public static int depthSumBfs(List<NestedInteger> nestedList) {
        Deque<NestedInteger> queue = new ArrayDeque<>(nestedList);
        int sum = 0, depth = 1;
        while (!queue.isEmpty()) {
            int size = queue.size();
            for (int i = 0; i < size; i++) {
                NestedInteger ni = queue.poll();
                if (ni.isInteger()) sum += ni.getInteger() * depth;
                else                queue.addAll(ni.getList());
            }
            depth++;
        }
        return sum;
    }

    // ---------------------------------------------------------------------
    // Test harness
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        Object[][] tests = {
            { "[[1,1],2,[1,1]]",     10 },
            { "[1,[4,[6]]]",         27 },
            { "[0]",                  0 },
            { "[5]",                  5 },
            { "[[[[3]]]]",           12 },   // one integer at depth 4
            { "[[],[[]]]",            0 },   // empty lists contribute nothing
            { "[-1,[-2]]",           -5 },   // negatives: -1*1 + -2*2
            { "[1,[2,[3,[4]]],5]",   35 },   // 1 + 4 + 9 + 16 + 5
            { "[[1],[2],[3]]",       12 },   // siblings at the same depth
        };

        int passed = 0;
        for (String method : new String[]{"depthSum (DFS)", "depthSumBfs"}) {
            System.out.println("=== " + method + " ===");
            for (Object[] t : tests) {
                String input = (String) t[0];
                int expected = (Integer) t[1];
                String actual;
                boolean ok;
                try {
                    List<NestedInteger> list = parse(input).getList();
                    int result = method.startsWith("depthSum ") ? depthSum(list) : depthSumBfs(list);
                    actual = String.valueOf(result);
                    ok = result == expected;
                } catch (Exception e) {
                    actual = "threw " + e;
                    ok = false;
                }
                if (ok) passed++;
                System.out.printf("%s  input=%s  expected=%d  actual=%s%n",
                        ok ? "PASS" : "FAIL", input, expected, actual);
            }
        }
        System.out.printf("%n%d / %d passed%n", passed, tests.length * 2);
    }

    // Simple NestedInteger implementation for testing.
    static class NI implements NestedInteger {
        private final Integer value;
        private final List<NestedInteger> list;
        NI(int value) { this.value = value; this.list = null; }
        NI() { this.value = null; this.list = new ArrayList<>(); }
        public boolean isInteger() { return value != null; }
        public Integer getInteger() { return value; }
        public List<NestedInteger> getList() { return list; }
    }

    // Parses "[1,[2,3],[]]" into a NestedInteger list (a small recursive descent parser).
    private static NestedInteger parse(String s) {
        int[] pos = {0};
        return parseValue(s, pos);
    }

    private static NestedInteger parseValue(String s, int[] pos) {
        if (s.charAt(pos[0]) == '[') {
            pos[0]++;                                   // skip '['
            NI list = new NI();
            while (s.charAt(pos[0]) != ']') {
                list.getList().add(parseValue(s, pos));
                if (s.charAt(pos[0]) == ',') pos[0]++;
            }
            pos[0]++;                                   // skip ']'
            return list;
        }
        int start = pos[0];
        if (s.charAt(pos[0]) == '-') pos[0]++;
        while (Character.isDigit(s.charAt(pos[0]))) pos[0]++;
        return new NI(Integer.parseInt(s.substring(start, pos[0])));
    }
}
