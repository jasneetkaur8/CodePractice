/*
 * Buildings With an Ocean View
 *
 * There are n buildings in a line; heights[i] is the height of building i.
 * The ocean is to the RIGHT of all the buildings.
 *
 * A building has an ocean view if every building to its right is STRICTLY
 * shorter than it. Return the indexes of the buildings with an ocean view,
 * sorted in ascending order.
 *
 *   heights = [4, 2, 3, 1]              ~~~ ocean
 *              #
 *              #     #
 *              #  #  #
 *              #  #  #  #
 *   index:     0  1  2  3
 *
 *   Building 1 (height 2) is blocked by building 2 (height 3).
 *   Output: [0, 2, 3]
 *
 * Examples:
 *   [4,2,3,1] -> [0,2,3]
 *   [4,3,2,1] -> [0,1,2,3]   (every building sees the ocean)
 *   [1,3,2,4] -> [3]         (only the last one)
 *   [2,2,2,2] -> [3]         (an EQUAL height to the right also blocks the view)
 *
 * Constraints:
 *   1 <= heights.length <= 10^5
 *   1 <= heights[i] <= 10^9
 *
 * Follow-up: the buildings arrive one at a time from LEFT to right (a stream),
 * and you can't look ahead. How do you keep the answer up to date?
 *
 * Interview follow-ups:
 *   - Streaming from the LEFT: keep a monotonic decreasing stack of indexes; pop
 *       every index with height <= the new one, then push it. Stack = answer.
 *   - Ocean on the LEFT, or on BOTH sides: scan the other way / union of both.
 *   - Return the indexes without an extra reverse step (fill an array from the
 *       back, or collect then reverse once).
 *   - Count only (no list): O(1) extra space.
 *
 * Run:  java src/BuildingsWithOceanView.java
 */
import java.util.*;
import java.util.function.Function;

public class BuildingsWithOceanView {

    // ---------------------------------------------------------------------
    // Solution: scan from RIGHT to left, tracking the tallest building seen.
    // A building sees the ocean exactly when it is taller than everything
    // already scanned (everything to its right).  O(n) time, O(1) extra space
    // besides the output.
    // ---------------------------------------------------------------------
    public static int[] findBuildings(int[] heights) {
        int n = heights.length;
        int[] found = new int[n];           // indexes found, in DESCENDING order
        int count = 0, maxToRight = 0;      // heights are >= 1, so 0 means "nothing yet"

        for (int i = n - 1; i >= 0; i--) {
            if (heights[i] > maxToRight) {  // strictly taller than everything to its right
                found[count++] = i;
                maxToRight = heights[i];
            }
        }

        int[] result = new int[count];      // reverse into ascending order
        for (int j = 0; j < count; j++) result[j] = found[count - 1 - j];
        return result;
    }

    // ---------------------------------------------------------------------
    // Follow-up: process buildings LEFT to right with a monotonic stack.
    //
    // The stack always holds the current answer (indexes with an ocean view so
    // far, heights strictly decreasing). When a new building arrives, every
    // building on the stack that is not taller than it has just lost its view,
    // so pop those. Then push the new building -- it is the last one, so it
    // always sees the ocean.  Each index is pushed and popped at most once:
    // O(n) total time, O(n) space.
    // ---------------------------------------------------------------------
    public static int[] findBuildingsLeftToRight(int[] heights) {
        int[] stack = new int[heights.length];
        int top = 0;

        for (int i = 0; i < heights.length; i++) {
            while (top > 0 && heights[stack[top - 1]] <= heights[i]) {
                top--;                      // blocked by the new building
            }
            stack[top++] = i;
        }
        return Arrays.copyOf(stack, top);   // already in ascending order
    }

    // ---------------------------------------------------------------------
    // Test harness: runs every test against both versions.
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        int n = 100_000;
        int[] ascending = new int[n], descending = new int[n];
        for (int i = 0; i < n; i++) {
            ascending[i] = i + 1;
            descending[i] = n - i;
        }
        int[] allIndexes = new int[n];
        for (int i = 0; i < n; i++) allIndexes[i] = i;

        Object[][] tests = {
            // { heights, expected }
            { new int[]{4, 2, 3, 1},       new int[]{0, 2, 3} },
            { new int[]{4, 3, 2, 1},       new int[]{0, 1, 2, 3} },
            { new int[]{1, 3, 2, 4},       new int[]{3} },
            { new int[]{2, 2, 2, 2},       new int[]{3} },          // equal heights block
            { new int[]{1},                new int[]{0} },          // single building
            { new int[]{5, 5, 3},          new int[]{1, 2} },
            { new int[]{3, 1, 3, 1},       new int[]{2, 3} },
            { new int[]{10, 9, 8, 10},     new int[]{3} },          // last building blocks everything
            { new int[]{1, 2, 3, 4, 5},    new int[]{4} },
            { new int[]{1000000000, 1},    new int[]{0, 1} },       // large heights
            // performance: 10^5 buildings
            { ascending,                   new int[]{n - 1} },
            { descending,                  allIndexes },            // O(n^2) is too slow here
        };

        int passed = 0;
        passed += runAll("findBuildings (right to left)", BuildingsWithOceanView::findBuildings, tests);
        passed += runAll("findBuildingsLeftToRight (follow-up, monotonic stack)",
                BuildingsWithOceanView::findBuildingsLeftToRight, tests);
        System.out.printf("%n%d / %d passed%n", passed, tests.length * 2);
    }

    private static int runAll(String name, Function<int[], int[]> f, Object[][] tests) {
        System.out.println("=== " + name + " ===");
        int passed = 0;
        for (Object[] t : tests) {
            int[] heights = (int[]) t[0];
            int[] expected = (int[]) t[1];
            String actual;
            boolean ok;
            long start = System.nanoTime();
            try {
                int[] result = f.apply(heights.clone());
                ok = Arrays.equals(result, expected);
                actual = show(result);
            } catch (Exception e) {
                actual = "threw " + e;
                ok = false;
            }
            long ms = (System.nanoTime() - start) / 1_000_000;
            if (ok && ms > 500) {
                ok = false;
                actual += "  <-- correct but too slow (limit 500 ms)";
            }
            if (ok) passed++;
            System.out.printf("%s  heights=%s  expected=%s  actual=%s  (%d ms)%n",
                    ok ? "PASS" : "FAIL", show(heights), show(expected), actual, ms);
        }
        return passed;
    }

    private static String show(int[] a) {
        return a == null ? "null" : a.length <= 10 ? Arrays.toString(a) : "[" + a.length + " elements]";
    }
}
