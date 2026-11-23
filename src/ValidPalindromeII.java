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
