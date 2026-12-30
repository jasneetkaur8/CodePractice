/*
 * Valid Palindrome II
 *
 * Given a string s, return true if s can be a palindrome after deleting
 * AT MOST one character from it.
 *
 * Examples:
 *   "aba"   -> true    (already a palindrome)
 *   "abca"  -> true    (delete 'b' or 'c')
 *   "abc"   -> false
 *
 * Constraints:
 *   1 <= s.length <= 10^5
 *   s consists of lowercase English letters
 *
 * Interview follow-ups:
 *   - Delete up to K characters (Valid Palindrome III, LC 1216): min deletions
 *       = n - LPS(s), O(n^2) DP with O(n) space. See validPalindromeK below.
 *   - Return the index to delete (or -1).
 *   - Ignore non-alphanumerics and case (combine with Valid Palindrome I).
 *   - Why only one mismatch needs checking, and why BOTH skips must be tried
 *       ("cbbcc" / "ccbbc").
 *   - Recursive version and stack depth for n = 10^5.
 *   - Linked list input: find middle, reverse second half, compare with one skip.
 *
 * Run:  java src/ValidPalindromeII.java
 */
public class ValidPalindromeII {

    public static boolean validPalindrome(String s) {
        int i=0, j= s.length()-1;
        while(i<j){
            if(s.charAt(i)!=s.charAt(j)){
                boolean firstSkip = isPalindrome(s,i+1,j);
                boolean secondSkip = isPalindrome(s,i,j-1);
                return firstSkip||secondSkip;
            }
            i++;j--;
        }

        return true;
    }
    private static boolean isPalindrome(String s, int left, int right){

        while(left<right){
            char leftChar = s.charAt(left++);
            char rightChar = s.charAt(right--);
            if(leftChar!=rightChar) return false;
        }
        return true;
    }

    // ---------------------------------------------------------------------
    // Follow-up: Valid Palindrome III (LC 1216) — delete AT MOST k chars.
    //
    // min deletions to make s a palindrome = n - LPS(s).
    // dp[j] (for current i) = min deletions to make s[i..j] a palindrome.
    //   s[i]==s[j] -> dp[i+1][j-1]
    //   else       -> 1 + min(dp[i+1][j], dp[i][j-1])
    // Rolled into a 1D array; `diag` holds dp[i+1][j-1].
    //
    // Time O(n^2), Space O(n)
    // ---------------------------------------------------------------------
    @SuppressWarnings("unused")
    private static boolean validPalindromeK(String s, int k) {
        int n = s.length();
        int[] dp = new int[n];              // row i+1 initially (all zeros = base case)
        for (int i = n - 2; i >= 0; i--) {
            int diag = 0;                   // dp[i+1][i] = 0 (empty range)
            for (int j = i + 1; j < n; j++) {
                int below = dp[j];          // dp[i+1][j], before overwrite
                if (s.charAt(i) == s.charAt(j)) {
                    dp[j] = diag;
                } else {
                    dp[j] = 1 + Math.min(below, dp[j - 1]); // dp[j-1] is already dp[i][j-1]
                }
                diag = below;
            }
        }
        return n == 0 || dp[n - 1] <= k;
    }

    // ---------------------------------------------------------------------
    // Test harness
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        Object[][] tests = {
            { "aba", true },
            { "abca", true },
            { "abc", false },
            { "a", true },
            { "ab", true },                    // delete either character
            { "racecar", true },               // already a palindrome
            { "deeee", true },                 // delete the first character
            { "eeeed", true },                 // delete the last character
            { "abcdba", true },                // delete 'c' or 'd' in the middle
            { "cbbcc", true },                 // only deleting the RIGHT side works
            { "ccbbc", true },                 // only deleting the LEFT side works
            { "tebbem", false },               // both options fail
            { "abcdef", false },
            { "ebcbbececabbacecbbcbe", true }, // must try both sides at the mismatch
            { "eeccccbebaeeabebccceea", false },
        };

        int passed = 0;
        for (Object[] t : tests) {
            String s = (String) t[0];
            boolean expected = (Boolean) t[1];
            String actual;
            boolean ok;
            try {
                boolean result = validPalindrome(s);
                actual = String.valueOf(result);
                ok = result == expected;
            } catch (Exception e) {
                actual = "threw " + e;
                ok = false;
            }
            if (ok) passed++;
            System.out.printf("%s  input=\"%s\"  expected=%s  actual=%s%n",
                    ok ? "PASS" : "FAIL", s, expected, actual);
        }
        System.out.printf("%n%d / %d passed%n", passed, tests.length);
    }
}
