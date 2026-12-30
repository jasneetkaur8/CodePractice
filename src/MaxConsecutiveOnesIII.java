/*
 * Max Consecutive Ones III  (LC 1004)
 *
 * Given a binary array nums and an integer k, return the maximum number of
 * consecutive 1's you can get if you are allowed to flip AT MOST k 0's.
 *
 * Equivalently: the longest subarray containing at most k zeros.
 *
 * Examples:
 *   nums = [1,1,1,0,0,0,1,1,1,1,0], k = 2  -> 6
 *       flip the two 0's at indexes 5 and 10:  [1,1,1,0,0,(1),1,1,1,1,(1)]
 *   nums = [0,0,1,1,0,0,1,1,1,0,1,1,0,0,0,1,1,1,1], k = 3  -> 10
 *   nums = [1,1,1], k = 0  -> 3
 *
 * Constraints:
 *   1 <= nums.length <= 10^5
 *   nums[i] is 0 or 1
 *   0 <= k <= nums.length
 *
 * Interview follow-ups:
 *   - Sliding window: why is it O(n)? Each index enters and leaves the window
 *       at most once.
 *   - Non-shrinking window trick: move `left` by at most one per step; the
 *       window size never decreases, and the final size is the answer.
 *   - k = 1 (Max Consecutive Ones II, LC 487), and the input is an infinite
 *       STREAM: you can't go back to move `left`. Remember the index of the
 *       last zero (or a queue of the last k+1 zero indexes) instead.
 *   - Return the window itself (start/end), or which zeros to flip.
 *   - Generalize: longest substring with at most k "bad" characters --
 *       Longest Repeating Character Replacement (LC 424).
 *
 * Run:  java src/MaxConsecutiveOnesIII.java
 */
import java.util.*;

public class MaxConsecutiveOnesIII {

    // ---------------------------------------------------------------------
    // Sliding window [left, right] that holds at most k zeros. Grow right;
    // when there are too many zeros, shrink from the left until there are k.
    //
    // Time O(n), Space O(1)
    // ---------------------------------------------------------------------
    public static int longestOnes(int[] nums, int k) {
        int left = 0, zeros = 0, best = 0;
        for (int right = 0; right < nums.length; right++) {
            if (nums[right] == 0) zeros++;
            while (zeros > k) {
                if (nums[left] == 0) zeros--;
                left++;
            }
            best = Math.max(best, right - left + 1);
        }
        return best;
    }

    // ---------------------------------------------------------------------
    // Alternative for the streaming follow-up: keep the indexes of the zeros
    // inside the window in a queue. When a (k+1)-th zero arrives, the window
    // jumps to start just after the oldest zero. No need to revisit old input.
    //
    // Time O(n), Space O(k)
    // ---------------------------------------------------------------------
    public static int longestOnesStreaming(int[] nums, int k) {
        Deque<Integer> zeroIdx = new ArrayDeque<>();
        int left = 0, best = 0;
        for (int right = 0; right < nums.length; right++) {
            if (nums[right] == 0) {
                zeroIdx.addLast(right);
                if (zeroIdx.size() > k) left = zeroIdx.pollFirst() + 1;
            }
            best = Math.max(best, right - left + 1);
        }
        return best;
    }

    // ---------------------------------------------------------------------
    // Test harness
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        Object[][] tests = {
            { new int[]{1, 1, 1, 0, 0, 0, 1, 1, 1, 1, 0}, 2, 6 },
            { new int[]{0, 0, 1, 1, 0, 0, 1, 1, 1, 0, 1, 1, 0, 0, 0, 1, 1, 1, 1}, 3, 10 },
            { new int[]{1, 1, 1}, 0, 3 },           // nothing to flip
            { new int[]{0, 0, 0}, 0, 0 },           // can't flip anything
            { new int[]{0, 0, 0}, 5, 3 },           // k bigger than the number of zeros
            { new int[]{0}, 1, 1 },
            { new int[]{1, 0, 1, 0, 1}, 1, 3 },
            { new int[]{1, 0, 1, 0, 1}, 2, 5 },
            { new int[]{0, 1, 1, 1, 0, 1, 1, 0, 1}, 1, 6 },   // best window is in the middle
            { new int[]{1, 1, 0, 0, 1, 1, 1, 1, 1}, 0, 5 },   // k = 0: plain longest run of 1's
        };

        int passed = 0;
        for (String method : new String[]{"longestOnes (sliding window)", "longestOnesStreaming"}) {
            System.out.println("=== " + method + " ===");
            for (Object[] t : tests) {
                int[] nums = (int[]) t[0];
                int k = (Integer) t[1], expected = (Integer) t[2];
                String actual;
                boolean ok;
                try {
                    int result = method.startsWith("longestOnes ") ? longestOnes(nums, k) : longestOnesStreaming(nums, k);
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
        }
        System.out.printf("%n%d / %d passed%n", passed, tests.length * 2);
    }
}
