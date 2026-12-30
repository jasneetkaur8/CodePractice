/*
 * Kth Largest Element in an Array
 *
 * Given an integer array nums and an integer k, return the k-th largest
 * element in the array.
 *
 * It is the k-th largest in SORTED ORDER, not the k-th largest DISTINCT
 * value: duplicates count separately.
 *
 * Examples:
 *   nums = [3,2,1,5,6,4],       k = 2  -> 5
 *   nums = [3,2,3,1,2,4,5,5,6], k = 4  -> 4   (sorted desc: 6,5,5,4,...)
 *   nums = [7,7,7],             k = 2  -> 7
 *
 * Constraints:
 *   1 <= k <= nums.length <= 10^5
 *   -10^4 <= nums[i] <= 10^4
 *
 * Can you solve it without fully sorting the array?
 *
 * Interview follow-ups:
 *   - Min-heap of size k: O(n log k), O(k) space.
 *   - Quickselect: O(n) average, O(n^2) worst; randomize the pivot. Use 3-way
 *       partition to handle many duplicates.
 *   - Counting sort: values are bounded to [-10^4, 10^4], so O(n + range).
 *   - Streaming (Kth Largest in a Stream, LC 703): keep the size-k min-heap.
 *   - k-th largest DISTINCT value.
 *   - Data too big for one machine: per-shard top-k, then merge.
 *
 * Run:  java src/KthLargestElement.java
 */
import java.util.*;

public class KthLargestElement {

    public static int findKthLargest(int[] nums, int k) {
        PriorityQueue<Integer> heap = new PriorityQueue<>(k);
        for(int n:nums){
            heap.add(n);
            if(heap.size()>k){
                heap.poll();
            }

        }
        return heap.peek()==null?0:heap.peek();
    }

    // ---------------------------------------------------------------------
    // Test harness
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        int n = 100_000;
        int[] allSame = new int[n];
        Arrays.fill(allSame, 5);
        int[] ascending = new int[n];
        for (int i = 0; i < n; i++) ascending[i] = i / 5 - 10_000;   // sorted: -10000 .. 9999

        Object[][] tests = {
            // { nums, k, expected }
            { new int[]{3, 2, 1, 5, 6, 4}, 2, 5 },
            { new int[]{3, 2, 3, 1, 2, 4, 5, 5, 6}, 4, 4 },
            { new int[]{1}, 1, 1 },
            { new int[]{2, 1}, 1, 2 },
            { new int[]{2, 1}, 2, 1 },
            { new int[]{7, 7, 7, 7}, 2, 7 },              // duplicates count separately
            { new int[]{5, 3, 9, 1, 9}, 2, 9 },           // duplicate largest value
            { new int[]{-1, -2, -3}, 1, -1 },             // negatives
            { new int[]{-1, -2, -3}, 3, -3 },
            { new int[]{3, 1, 2, 4}, 4, 1 },              // k = n  -> smallest
            { new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10}, 3, 8 },
            // performance: these are slow for a naive quickselect (O(n^2))
            { allSame, 50_000, 5 },
            { ascending, 1, 9_999 },
            { ascending, n, -10_000 },
        };

        int passed = 0;
        for (Object[] t : tests) {
            int[] nums = (int[]) t[0];
            int k = (Integer) t[1], expected = (Integer) t[2];
            String actual;
            boolean ok;
            long start = System.nanoTime();
            try {
                int result = findKthLargest(nums.clone(), k);
                actual = String.valueOf(result);
                ok = result == expected;
            } catch (Exception | StackOverflowError e) {
                actual = "threw " + e;
                ok = false;
            }
            long ms = (System.nanoTime() - start) / 1_000_000;
            if (ok) passed++;
            String shown = nums.length <= 12 ? Arrays.toString(nums) : "[" + nums.length + " elements]";
            System.out.printf("%s  nums=%s  k=%d  expected=%d  actual=%s  (%d ms)%n",
                    ok ? "PASS" : "FAIL", shown, k, expected, actual, ms);
        }
        System.out.printf("%n%d / %d passed%n", passed, tests.length);
    }
}
