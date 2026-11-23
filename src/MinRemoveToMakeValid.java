/*
 * Minimum Remove to Make Valid Parentheses
 *
 * Given a string s of '(' , ')' and lowercase English letters, remove the
 * minimum number of parentheses so that the resulting string is valid.
 * Return ANY valid result.
 *
 * A string is valid if:
 *   - it is empty or contains only letters, or
 *   - it can be written as AB, where A and B are valid, or
 *   - it can be written as (A), where A is valid.
 *
 * Examples:
 *   "lee(t(c)o)de)"  -> "lee(t(c)o)de"   (also OK: "lee(t(co)de)", "lee(t(c)ode)")
 *   "a)b(c)d"        -> "ab(c)d"
 *   "))(("           -> ""
 *
 * Constraints:
 *   1 <= s.length <= 10^5
 *   s[i] is '(', ')' or a lowercase letter
 *
 * Run:  java src/MinRemoveToMakeValid.java
 */
import java.util.*;
public class MinRemoveToMakeValid {

    public static String minRemoveToMakeValid(String s) {
        List<Character> noncharacterList = List.of('(',')');
        Deque<Integer> stack = new ArrayDeque<>();
        char[] stringArray = s.toCharArray();
        boolean[] remove = new boolean[s.length()];
        for(int i=0;i<s.length();i++){
            char c= stringArray[i];
            if(c=='('){
                stack.push(i);
            } else if(c==')' && !stack.isEmpty()){
                stack.pop();
            } else if (noncharacterList.contains(c)){
               remove[i]=true;
            }
        }
        while(!stack.isEmpty()){
            int removal = stack.pop();
            remove[removal]=true;
        }
        StringBuilder sb = new StringBuilder();
        for(int j=0;j<s.length();j++){
            if(!remove[j]){
                sb.append(stringArray[j]);
            }
        }
        s = sb.toString();

        // TODO: write your solution here
        return s;
    }

    private static void removeChar(String s, int indexToRemoveFrom){
        StringBuilder sb = new StringBuilder(s.substring(0,indexToRemoveFrom));
        sb = sb.append(s.substring(indexToRemoveFrom+1, s.length()));
        s = sb.toString();
    }

    // ---------------------------------------------------------------------
    // Test harness: since any valid answer is accepted, each result is checked
    // for (1) validity, (2) being a subsequence of the input that only drops
    // parentheses, and (3) having the optimal (maximum possible) length.
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        String[] tests = {
            "lee(t(c)o)de)",
            "a)b(c)d",
            "))((",
            "(a(b(c)d)",
            "abc",
            "(",
            ")",
            "()",
            "())()(((",
            "((a)b)c)d(e(f",
            ")(a)(",
        };

        int passed = 0;
        for (String s : tests) {
            String out;
            try {
                out = minRemoveToMakeValid(s);
            } catch (Exception e) {
                System.out.printf("FAIL  input=\"%s\"  threw %s%n", s, e);
                continue;
            }
            String err = check(s, out);
            if (err == null) {
                passed++;
                System.out.printf("PASS  input=\"%s\"  output=\"%s\"%n", s, out);
            } else {
                System.out.printf("FAIL  input=\"%s\"  output=\"%s\"  -> %s%n", s, out, err);
            }
        }
        System.out.printf("%n%d / %d passed%n", passed, tests.length);
    }

    private static String check(String in, String out) {
        if (out == null) return "returned null";
        if (!isValid(out)) return "result is not valid";
        if (!onlyDropsParens(in, out)) return "result must be the input with only some parentheses removed";
        int expectedLen = in.length() - minRemovals(in);
        if (out.length() != expectedLen)
            return "removed " + (in.length() - out.length()) + " chars, minimum is " + (in.length() - expectedLen);
        return null;
    }

    private static boolean isValid(String s) {
        int bal = 0;
        for (char c : s.toCharArray()) {
            if (c == '(') bal++;
            else if (c == ')' && --bal < 0) return false;
        }
        return bal == 0;
    }

    private static boolean onlyDropsParens(String in, String out) {
        int j = 0;
        for (int i = 0; i < in.length(); i++) {
            char c = in.charAt(i);
            if (j < out.length() && out.charAt(j) == c) j++;
            else if (c != '(' && c != ')') return false; // a letter was dropped
        }
        return j == out.length();
    }

    private static int minRemovals(String s) {
        int open = 0, unmatchedClose = 0;
        for (char c : s.toCharArray()) {
            if (c == '(') open++;
            else if (c == ')') {
                if (open > 0) open--;
                else unmatchedClose++;
            }
        }
        return open + unmatchedClose;
    }
}
