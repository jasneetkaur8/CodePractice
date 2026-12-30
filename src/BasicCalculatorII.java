/*
 * Basic Calculator II
 *
 * Given a string s representing a valid expression, evaluate it and return
 * its value.
 *
 *   - Operators: + - * /
 *   - Integer division truncates toward zero:  7/2 = 3
 *   - Normal precedence: * and / happen before + and -
 *   - Operators of the same precedence go left to right:  100/10/2 = 5
 *   - The string may contain spaces anywhere.
 *   - No parentheses, and no unary minus ("-3" will not appear on its own).
 *
 * Don't use eval-style library functions -- implement it yourself.
 *
 * Examples:
 *   "3+2*2"      -> 7
 *   " 3/2 "      -> 1
 *   " 3+5 / 2 "  -> 5
 *
 * Constraints:
 *   1 <= s.length <= 3 * 10^5
 *   s is a valid expression; every number is in [0, 2^31 - 1]
 *   The answer, and every intermediate result, fits in a 32-bit int.
 *
 * Follow-up: solve it with O(1) extra space (no stack).
 *
 * Interview follow-ups:
 *   - O(1) space: keep `result` + `lastTerm` instead of a stack; on +/- fold
 *       lastTerm into result, on * / update lastTerm in place.
 *   - Add parentheses (Basic Calculator III, LC 772): recurse on '(' or push
 *       (result, sign) state onto a stack.
 *   - Support unary minus ("-3+2", "2*-3"): treat '-' after an operator or at
 *       the start as part of the number.
 *   - Overflow: what if intermediates don't fit in int? (use long / detect).
 *   - Invalid input: how would you validate and report errors?
 *
 * Run:  java src/BasicCalculatorII.java
 */
import java.util.*;
import java.util.function.ToIntFunction;

public class BasicCalculatorII {

    // ---------------------------------------------------------------------
    // Solution: a stack of "terms".  O(n) time, O(n) space.
    //
    // The expression is a sum of terms, where each term is a run of * and /:
    //     1 + 2*3 - 4/2   =   (1) + (2*3) + (-4/2)
    // '+' / '-' start a new term (push it, negated for '-').
    // '*' / '/' continue the current term (pop it, combine, push it back).
    // At the end, add up the stack.
    // ---------------------------------------------------------------------
    public static int calculate(String s) {
        Deque<Integer> stack = new ArrayDeque<>();
        int num = 0;
        char op = '+';                        // the operator BEFORE the current number

        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isDigit(c)) {
                num = num * 10 + (c - '0');   // build multi-digit numbers
            }
            // The number is complete at the next operator, or at the end of the string.
            if ((!Character.isDigit(c) && c != ' ') || i == s.length() - 1) {
                if (op == '+')      stack.push(num);
                else if (op == '-') stack.push(-num);
                else if (op == '*') stack.push(stack.pop() * num);
                else                stack.push(stack.pop() / num);
                op = c;                       // this operator applies to the NEXT number
                num = 0;
            }
        }

        int result = 0;
        for (int x : stack) result += x;
        return result;
    }

    // ---------------------------------------------------------------------
    // Follow-up: O(1) extra space.
    //
    // Only the top of the stack is ever popped, so keep just two values:
    //   result = sum of all finished terms (everything below the top)
    //   last   = the term still being built (the top of the stack)
    // ---------------------------------------------------------------------
    public static int calculateConstantSpace(String s) {
        int result = 0, last = 0, num = 0;
        char op = '+';

        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isDigit(c)) {
                num = num * 10 + (c - '0');
            }
            if ((!Character.isDigit(c) && c != ' ') || i == s.length() - 1) {
                if (op == '+' || op == '-') {
                    result += last;                    // previous term is finished
                    last = (op == '+') ? num : -num;   // start a new term
                } else if (op == '*') {
                    last = last * num;
                } else {
                    last = last / num;
                }
                op = c;
                num = 0;
            }
        }
        return result + last;
    }

    // ---------------------------------------------------------------------
    // Test harness: runs every test against both versions.
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        // A long expression: "1+1+...+1" with 100,000 ones (about 2 * 10^5 characters).
        StringBuilder longExpr = new StringBuilder("1");
        for (int i = 1; i < 100_000; i++) longExpr.append("+1");

        Object[][] tests = {
            // { expression, expected }
            { "3+2*2", 7 },
            { " 3/2 ", 1 },
            { " 3+5 / 2 ", 5 },
            { "42", 42 },                                // a single number
            { "0", 0 },
            { "  12  +  34  ", 46 },                     // multi-digit numbers, lots of spaces
            { "1-1+1", 1 },                              // left to right: (1-1)+1, not 1-(1+1)
            { "2*3*4", 24 },
            { "100/10/2", 5 },                           // left to right: (100/10)/2, not 100/(10/2)
            { "14-3/2", 13 },
            { "7-8/3", 5 },                              // 8/3 truncates to 2
            { "2-3/4", 2 },                              // 3/4 truncates to 0
            { "1 - 2 * 3", -5 },                         // negative result
            { "1+2*3-4/2", 5 },
            { "1*2-3/4+5*6-7*8+9/10", -24 },
            { "2*3+4*5-6/2", 23 },
            { "2147483647", 2147483647 },                // largest number
            { "0-2147483647", -2147483647 },
            { longExpr.toString(), 100_000 },            // long input
        };

        int passed = 0;
        passed += runAll("calculate (stack)", BasicCalculatorII::calculate, tests);
        passed += runAll("calculateConstantSpace (follow-up, O(1) space)", BasicCalculatorII::calculateConstantSpace, tests);
        System.out.printf("%n%d / %d passed%n", passed, tests.length * 2);
    }

    private static int runAll(String name, ToIntFunction<String> f, Object[][] tests) {
        System.out.println("=== " + name + " ===");
        int passed = 0;
        for (Object[] t : tests) {
            String s = (String) t[0];
            int expected = (Integer) t[1];
            String actual;
            boolean ok;
            long start = System.nanoTime();
            try {
                int result = f.applyAsInt(s);
                actual = String.valueOf(result);
                ok = result == expected;
            } catch (Exception e) {
                actual = "threw " + e;
                ok = false;
            }
            long ms = (System.nanoTime() - start) / 1_000_000;
            if (ok) passed++;
            String shown = s.length() <= 40 ? "\"" + s + "\"" : "[" + s.length() + "-char expression]";
            System.out.printf("%s  s=%s  expected=%d  actual=%s  (%d ms)%n",
                    ok ? "PASS" : "FAIL", shown, expected, actual, ms);
        }
        return passed;
    }
}
