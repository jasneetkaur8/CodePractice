/*
 * Merge Intervals
 *
 * Given an array of intervals where intervals[i] = [start, end], merge all
 * overlapping intervals and return an array of the non-overlapping intervals
 * that cover exactly the same ranges.
 *
 * Intervals that only TOUCH (one ends where the next starts) also merge:
 *   [1,4] and [4,5] -> [1,5]
 *
 * Examples:
 *   [[1,3],[2,6],[8,10],[15,18]]  -> [[1,6],[8,10],[15,18]]
 *   [[1,4],[4,5]]                 -> [[1,5]]
 *   [[4,7],[1,4]]                 -> [[1,7]]   (input is NOT necessarily sorted)
 *
 * Constraints:
 *   1 <= intervals.length <= 10^4
 *   intervals[i].length == 2
 *   0 <= start <= end <= 10^4
 *
 * The result may be in any order (the tests sort it before comparing).
 *
 * Interview follow-ups:
 *   - Insert one new interval into a SORTED, non-overlapping list (LC 57): O(n),
 *       no sort needed.
 *   - Intervals arrive as a stream: keep a TreeMap keyed by start.
 *   - Intersection of two sorted interval lists (LC 986): two pointers.
 *   - Minimum meeting rooms (LC 253): sort starts/ends or min-heap of ends.
 *   - Merge in place with O(1) extra space (besides the sort).
 *   - Touching intervals should NOT merge: change <= to <.
 *
 * Run:  java src/MergeIntervals.java
 */
import java.util.*;

public class MergeIntervals {

    public static int[][] merge(int[][] intervals) {
        Arrays.sort(intervals, (a,b)->Integer.compare(a[0],b[0]));
        List<int[]> result = new ArrayList<>();
        for(int[] interval:intervals){
            if(result.isEmpty() || interval[0]>result.get(result.size()-1)[1]){
                result.add(interval);
            } else{
                result.getLast()[1] = Math.max(result.getLast()[1],interval[1]);
            }
        }
        // TODO: write your solution here
        return result.toArray(new int[0][]);
    }

    // ---------------------------------------------------------------------
    // Test harness
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        Object[][] tests = {
            // { input, expected }
            { new int[][]{{1, 3}, {2, 6}, {8, 10}, {15, 18}}, new int[][]{{1, 6}, {8, 10}, {15, 18}} },
            { new int[][]{{1, 4}, {4, 5}},                    new int[][]{{1, 5}} },           // touching
            { new int[][]{{4, 7}, {1, 4}},                    new int[][]{{1, 7}} },           // unsorted
            { new int[][]{{1, 4}},                            new int[][]{{1, 4}} },           // single
            { new int[][]{{1, 2}, {3, 4}, {5, 6}},            new int[][]{{1, 2}, {3, 4}, {5, 6}} }, // no overlaps
            { new int[][]{{1, 10}, {2, 3}, {4, 5}},           new int[][]{{1, 10}} },          // contained inside
            { new int[][]{{1, 4}, {2, 3}},                    new int[][]{{1, 4}} },           // end must not shrink
            { new int[][]{{1, 4}, {0, 4}},                    new int[][]{{0, 4}} },
            { new int[][]{{1, 4}, {0, 0}},                    new int[][]{{0, 0}, {1, 4}} },
            { new int[][]{{2, 2}, {2, 2}},                    new int[][]{{2, 2}} },           // duplicates, zero length
            { new int[][]{{5, 6}, {1, 2}, {3, 4}, {2, 3}},    new int[][]{{1, 4}, {5, 6}} },   // chain merge after sorting
            { new int[][]{{2, 3}, {4, 5}, {6, 7}, {8, 9}, {1, 10}}, new int[][]{{1, 10}} },
        };

        int passed = 0;
        for (Object[] t : tests) {
            int[][] input = (int[][]) t[0];
            int[][] expected = (int[][]) t[1];
            String inputStr = Arrays.deepToString(input);
            String actual;
            boolean ok;
            try {
                int[][] result = merge(deepCopy(input));
                int[][] sorted = deepCopy(result);
                Arrays.sort(sorted, (a, b) -> a[0] != b[0] ? Integer.compare(a[0], b[0]) : Integer.compare(a[1], b[1]));
                actual = Arrays.deepToString(sorted);
                ok = actual.equals(Arrays.deepToString(expected));
            } catch (Exception e) {
                actual = "threw " + e;
                ok = false;
            }
            if (ok) passed++;
            System.out.printf("%s  input=%s%n      expected=%s%n      actual  =%s%n",
                    ok ? "PASS" : "FAIL", inputStr, Arrays.deepToString(expected), actual);
        }
        System.out.printf("%n%d / %d passed%n", passed, tests.length);
    }

    private static int[][] deepCopy(int[][] a) {
        int[][] c = new int[a.length][];
        for (int i = 0; i < a.length; i++) c[i] = a[i] == null ? null : a[i].clone();
        return c;
    }
}
