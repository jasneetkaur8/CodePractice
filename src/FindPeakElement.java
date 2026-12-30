/*
 * Find Peak Element  (LC 162)
 *
 * A peak element is one that is STRICTLY greater than its neighbours.
 * Given an integer array nums, return the index of ANY peak.
 *
 * Imagine nums[-1] = nums[n] = -infinity, so the first or last element can
 * be a peak, and a peak always exists.
 *
 * You must solve it in O(log n) time.
 *
 * Examples:
 *   [1,2,3,1]        -> 2          (3 is a peak)
 *   [1,2,1,3,5,6,4]  -> 1 or 5     (2 and 6 are both peaks; either is fine)
 *   [1]              -> 0
 *
 * Constraints:
 *   1 <= nums.length <= 1000
 *   -2^31 <= nums[i] <= 2^31 - 1
 *   nums[i] != nums[i + 1] for every valid i   (no equal neighbours)
 *
 * Interview follow-ups:
 *   - Why does binary search work on an UNSORTED array? If nums[mid] <
 *       nums[mid+1], walking right keeps climbing and must hit a peak
 *       before falling off the -infinity edge. So a peak exists on that side.
 *   - Why compare with mid+1 and not mid-1? mid is always < hi, so mid+1 is
 *       in bounds; with lo < hi the loop ends on a single index.
 *   - Equal neighbours ALLOWED: worst case is O(n) ([1,1,1,...,2,1,1]) --
 *       binary search can't tell which side to go.
 *   - Find a peak in a 2D grid (LC 1901): binary search on columns, take the
 *       max of the middle column. O(m log n).
 *   - Find the GLOBAL max / all peaks: needs O(n).
 *   - Peak Index in a Mountain Array (LC 852): same code.
 *
 * Run:  java src/FindPeakElement.java
 */
import java.util.*;

public class FindPeakElement {

    // ---------------------------------------------------------------------
    // Binary search on the slope. If we're going uphill to the right
    // (nums[mid] < nums[mid+1]) a peak is in (mid, hi]; otherwise we're going
    // downhill and a peak is in [lo, mid].
    //
    // Time O(log n), Space O(1)
    // ---------------------------------------------------------------------
    public static int findPeakElement(int[] nums) {
        int lo = 0, hi = nums.length - 1;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (nums[mid] < nums[mid + 1]) lo = mid + 1;   // uphill: peak to the right
            else                           hi = mid;       // downhill: mid could be the peak
        }
        return lo;
    }

    // ---------------------------------------------------------------------
    // Test harness: any peak is accepted, so check the returned index.
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        int[][] tests = {
            {1, 2, 3, 1},
            {1, 2, 1, 3, 5, 6, 4},
            {1},
            {1, 2},                      // peak at the right edge
            {2, 1},                      // peak at the left edge
            {1, 2, 3, 4, 5},             // strictly increasing
            {5, 4, 3, 2, 1},             // strictly decreasing
            {3, 1, 3},                   // valley in the middle: both ends are peaks
            {1, 3, 2, 4, 3, 5, 4},       // many peaks
            {Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE},
            {Integer.MIN_VALUE},         // still a peak (neighbours are -infinity)
        };

        int passed = 0;
        for (int[] nums : tests) {
            String actual;
            boolean ok;
            try {
                int idx = findPeakElement(nums);
                actual = String.valueOf(idx);
                ok = isPeak(nums, idx);
            } catch (Exception e) {
                actual = "threw " + e;
                ok = false;
            }
            if (ok) passed++;
            System.out.printf("%s  input=%s  peaks=%s  actual=%s%n",
                    ok ? "PASS" : "FAIL", Arrays.toString(nums), allPeaks(nums), actual);
        }
        System.out.printf("%n%d / %d passed%n", passed, tests.length);
    }

    private static boolean isPeak(int[] nums, int i) {
        if (i < 0 || i >= nums.length) return false;
        boolean leftOk = i == 0 || nums[i] > nums[i - 1];
        boolean rightOk = i == nums.length - 1 || nums[i] > nums[i + 1];
        return leftOk && rightOk;
    }

    private static List<Integer> allPeaks(int[] nums) {
        List<Integer> peaks = new ArrayList<>();
        for (int i = 0; i < nums.length; i++) if (isPeak(nums, i)) peaks.add(i);
        return peaks;
    }
}
