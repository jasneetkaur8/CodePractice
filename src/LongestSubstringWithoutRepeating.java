/*
 * Longest Substring Without Repeating Characters
 *
 * Given a string s, return the length of the longest substring in which
 * every character is distinct (no character appears twice).
 *
 * A substring is a contiguous block of characters. "pwke" is NOT a
 * substring of "pwwkew" (it skips a character); "wke" is.
 *
 * Examples:
 *   "abcabcbb" -> 3   ("abc")
 *   "bbbbb"    -> 1   ("b")
 *   "pwwkew"   -> 3   ("wke")
 *
 * Constraints:
 *   0 <= s.length <= 5 * 10^4
 *   s consists of English letters, digits, symbols and spaces
 *
 * Interview follow-ups:
 *   - Return the substring itself, not just the length.
 *   - Use int[128] last-seen index instead of a HashMap (jump `left` directly).
 *   - At most K distinct characters (LC 340) / at most 2 distinct (LC 159).
 *   - Allow each character to repeat at most k times.
 *   - Unicode input: array size no longer works -> HashMap / code points.
 *
 * Run:  java src/LongestSubstringWithoutRepeating.java
 */
import java.util.*;

public class LongestSubstringWithoutRepeating {

    public static int lengthOfLongestSubstring(String s) {
        Map<Character,Integer> charTracker = new HashMap<>();
        int left =0,best=0;
        for(int right=0;right<s.length();right++){
            Integer  prev = charTracker.get(s.charAt(right));
            if(prev!=null && prev>=left){
                left = prev+1;
            }
            charTracker.put(s.charAt(right),right);
            best = Math.max(best,right-left+1);
        }
//use int array to make it faster
        return best;
    }

    // ---------------------------------------------------------------------
    // Test harness
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        Object[][] tests = {
            // { input, expected }
            { "abcabcbb", 3 },
            { "bbbbb", 1 },
            { "pwwkew", 3 },
            { "", 0 },                 // empty string
            { " ", 1 },                // a space is a character too
            { "au", 2 },
            { "abcdef", 6 },           // whole string is distinct
            { "aab", 2 },
            { "dvdf", 3 },             // answer starts right after the first repeat
            { "abba", 2 },             // window start must never move backwards
            { "tmmzuxt", 5 },          // old repeat ('t') is outside the window
            { "a b!a", 4 },            // spaces and symbols: " b!a"
            { "abcdeafghij", 10 },     // best window comes after a repeat
        };

        int passed = 0;
        for (Object[] t : tests) {
            String s = (String) t[0];
            int expected = (Integer) t[1];
            String actual;
            boolean ok;
            try {
                int result = lengthOfLongestSubstring(s);
                actual = String.valueOf(result);
                ok = result == expected;
            } catch (Exception e) {
                actual = "threw " + e;
                ok = false;
            }
            if (ok) passed++;
            System.out.printf("%s  input=\"%s\"  expected=%d  actual=%s%n",
                    ok ? "PASS" : "FAIL", s, expected, actual);
        }
        System.out.printf("%n%d / %d passed%n", passed, tests.length);
    }
}
