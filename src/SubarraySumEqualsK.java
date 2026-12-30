/*
 * Subarray Sum Equals K
 *
 * Given an integer array nums and an integer k, return the number of
 * contiguous subarrays whose elements sum to exactly k.
 *
 * Values can be negative or zero, so a subarray's sum can go down as well
 * as up when you extend it.
 *
 * Examples:
 *   nums = [1,1,1], k = 2   -> 2   ([1,1] at 0..1 and [1,1] at 1..2)
 *   nums = [1,2,3], k = 3   -> 2   ([1,2] and [3])
 *   nums = [1,-1,0], k = 0  -> 3   ([1,-1], [0], [1,-1,0])
 *
 * Constraints:
 *   1 <= nums.length <= 2 * 10^4
 *   -1000 <= nums[i] <= 1000
 *   -10^7 <= k <= 10^7
 *
 * Interview follow-ups:
 *   - Why sliding window fails here (negatives) and when it works (all positive).
 *   - Return the subarrays (start/end indexes), not just the count.
 *   - Longest subarray with sum k (LC 325): store the FIRST index of each prefix.
 *   - Is there a subarray with sum divisible by k / multiple of k (LC 523, 974):
 *       prefix sums modulo k (watch negative mod).
 *   - Binary array: count subarrays with equal 0s and 1s (LC 525).
 *   - 2D version: number of submatrices summing to target (LC 1074).
 *
 * Run:  java src/SubarraySumEqualsK.java
 */
import java.util.*;

public class SubarraySumEqualsK {

    public static int subarraySum(int[] nums, int k) {
        Map<Integer, Integer> seenCounter = new HashMap<>();
        int count =0,sum=0;
        seenCounter.put(0,1);
        for(int n:nums){
            sum +=n;
            count += seenCounter.getOrDefault(sum-k,0);
            seenCounter.merge(sum,1,Integer::sum);
        }
        return count;
    }

    // ---------------------------------------------------------------------
    // Test harness
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        Object[][] tests = {
            // { nums, k, expected }
            { new int[]{1, 1, 1}, 2, 2 },
            { new int[]{1, 2, 3}, 3, 2 },
            { new int[]{1}, 0, 0 },
            { new int[]{5}, 5, 1 },                    // single element equals k
            { new int[]{0}, 0, 1 },
            { new int[]{0, 0, 0}, 0, 6 },              // every subarray of zeros counts
            { new int[]{1, -1, 0}, 0, 3 },             // negatives and zero
            { new int[]{-1, -1, 1}, 0, 1 },
            { new int[]{-1, -1, 1}, 1, 1 },
            { new int[]{1, -1, 1, -1}, 0, 4 },         // overlapping answers
            { new int[]{1, 2, 1, 2, 1}, 3, 4 },
            { new int[]{3, 4, 7, 2, -3, 1, 4, 2}, 7, 4 },
            { new int[]{-2, -3, -5}, -5, 2 },          // negative k
        };

        int passed = 0;
        for (Object[] t : tests) {
            int[] nums = (int[]) t[0];
            int k = (Integer) t[1], expected = (Integer) t[2];
            String actual;
            boolean ok;
            try {
                int result = subarraySum(nums.clone(), k);
                actual = String.valueOf(result);
                ok = result == expected;
            } catch (Exception e) {
                actual = "threw " + e;
                ok = false;
            }
            if (ok) passed++;
            System.out.printf("%s  nums=%s  k=%d  expected=%d  actual=%s%n",
                    ok ? "PASS" : "FAIL", Arrays.toString(nums), k, expected, actual);
        }
        System.out.printf("%n%d / %d passed%n", passed, tests.length);
    }
}
