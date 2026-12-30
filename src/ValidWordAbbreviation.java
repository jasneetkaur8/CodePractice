/*
 * Valid Word Abbreviation
 *
 * A word can be abbreviated by replacing any number of non-adjacent,
 * non-empty substrings with their lengths. In the abbreviation, a number
 * means "skip that many characters".
 *
 * Given a word and an abbreviation abbr, return true if abbr is a valid
 * abbreviation of word.
 *
 * Rules:
 *   - Letters in abbr must match the word's letters exactly, in order.
 *   - Consecutive digits form ONE number:  "s10n" means s + skip 10 + n,
 *     not s + skip 1 + skip 0 + n.
 *   - Numbers must NOT have leading zeros:  "s010n" is invalid.
 *   - A skip can't be zero (that would be replacing an empty substring):
 *     "s0ubstitution" is invalid.
 *   - The abbreviation must cover the WHOLE word, exactly -- no characters
 *     left over and no skipping past the end.
 *
 * Examples:
 *   word = "internationalization", abbr = "i12iz4n"  -> true
 *   word = "apple",                abbr = "a2e"      -> false  (a + pp + e misses the 'l')
 *   word = "substitution",         abbr = "s10n"     -> true
 *   word = "substitution",         abbr = "s010n"    -> false  (leading zero)
 *
 * Constraints:
 *   1 <= word.length <= 20,  word is lowercase English letters
 *   1 <= abbr.length <= 10,  abbr is lowercase English letters and digits
 *   (Note: abbr can hold a 10-digit number, which does not fit in an int!)
 *
 * Follow-up (Generalized Abbreviation): generate EVERY valid abbreviation
 * of a word. For "word" there are 16:
 *   4, 3d, 2r1, 2rd, 1o2, 1o1d, 1or1, 1ord, w3, w2d, w1r1, w1rd, wo2, wo1d, wor1, word
 *
 * Interview follow-ups:
 *   - Generalized Abbreviation (LC 320): backtracking, 2^n results.
 *   - Leading zeros ALLOWED / zero skips allowed: which checks to drop?
 *   - Number overflow: abbr can hold a 10-digit number -> use long or bail out
 *       as soon as the skip passes word.length().
 *   - Uppercase / non-letter characters in the word.
 *   - Minimum Unique Word Abbreviation (LC 411) / unique abbreviations (LC 288).
 *
 * Run:  java src/ValidWordAbbreviation.java
 */
import java.util.*;

public class ValidWordAbbreviation {

    // ---------------------------------------------------------------------
    // Solution: two pointers.  O(len(abbr)) time, O(1) space.
    //
    // i walks the word, j walks the abbreviation.
    //   - A letter in abbr must equal word[i]; advance both.
    //   - A number in abbr: reject a leading '0', read the whole number, and
    //     jump i forward by it (rejecting jumps past the end of the word).
    // Valid only if BOTH pointers finish exactly at the end.
    // ---------------------------------------------------------------------
    public static boolean validWordAbbreviation(String word, String abbr) {
        int i = 0, j = 0;

        while (i < word.length() && j < abbr.length()) {
            char c = abbr.charAt(j);

            if (Character.isDigit(c)) {
                if (c == '0') return false;            // leading zero, or a zero-length skip
                long skip = 0;                         // long: a 10-digit number overflows an int
                while (j < abbr.length() && Character.isDigit(abbr.charAt(j))) {
                    skip = skip * 10 + (abbr.charAt(j) - '0');
                    j++;
                }
                if (skip > word.length() - i) return false;   // skips past the end
                i += (int) skip;
            } else {
                if (word.charAt(i) != c) return false;
                i++;
                j++;
            }
        }
        return i == word.length() && j == abbr.length();
    }

    // ---------------------------------------------------------------------
    // Follow-up: generate every valid abbreviation (backtracking).
    // O(n * 2^n) time: each of the n letters is either KEPT or ABBREVIATED,
    // so there are exactly 2^n abbreviations.
    //
    // 'count' is how many letters in a row we are currently abbreviating.
    // When we keep a letter (or reach the end), that run is written out as a
    // number first. Because a run only ends by keeping a letter, two numbers
    // can never end up next to each other -- which is the "non-adjacent" rule.
    // ---------------------------------------------------------------------
    public static List<String> generateAbbreviations(String word) {
        List<String> result = new ArrayList<>();
        backtrack(word, 0, 0, new StringBuilder(), result);
        return result;
    }

    private static void backtrack(String word, int i, int count, StringBuilder sb, List<String> result) {
        int lengthBefore = sb.length();

        if (i == word.length()) {
            if (count > 0) sb.append(count);
            result.add(sb.toString());
        } else {
            // Option 1: abbreviate word[i] (extend the current run)
            backtrack(word, i + 1, count + 1, sb, result);

            // Option 2: keep word[i] (write out the run first, if any)
            if (count > 0) sb.append(count);
            sb.append(word.charAt(i));
            backtrack(word, i + 1, 0, sb, result);
        }

        sb.setLength(lengthBefore);   // undo our changes before returning
    }

    // ---------------------------------------------------------------------
    // Test harness
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        Object[][] tests = {
            // { word, abbr, expected }
            { "internationalization", "i12iz4n", true },
            { "apple", "a2e", false },
            { "substitution", "s10n", true },
            { "substitution", "sub4u4", true },
            { "substitution", "12", true },               // whole word skipped
            { "substitution", "su3i1u2on", true },
            { "substitution", "substitution", true },     // no abbreviation at all
            { "substitution", "s55n", false },            // 55 is one number, not 5 and 5
            { "substitution", "s010n", false },           // leading zero
            { "substitution", "s0ubstitution", false },   // zero-length skip
            { "a", "01", false },
            { "a", "1", true },
            { "a", "2", false },                          // skips past the end
            { "hi", "2i", false },                        // letter left over in abbr
            { "hi", "1", false },                         // word not fully covered
            { "hi", "h1", true },
            { "word", "3", false },
            { "word", "w2d", true },
            { "word", "w2x", false },                     // last letter doesn't match
            { "abc", "a10", false },                      // number bigger than what's left
            { "a", "4294967297", false },                 // overflows an int (wraps to 1!)
        };

        int passed = 0, total = 0;
        System.out.println("=== validWordAbbreviation ===");
        for (Object[] t : tests) {
            total++;
            String word = (String) t[0], abbr = (String) t[1];
            boolean expected = (Boolean) t[2];
            String actual;
            boolean ok;
            try {
                boolean result = validWordAbbreviation(word, abbr);
                actual = String.valueOf(result);
                ok = result == expected;
            } catch (Exception e) {
                actual = "threw " + e;
                ok = false;
            }
            if (ok) passed++;
            System.out.printf("%s  word=\"%s\"  abbr=\"%s\"  expected=%s  actual=%s%n",
                    ok ? "PASS" : "FAIL", word, abbr, expected, actual);
        }

        // Follow-up: each word must produce exactly 2^n abbreviations, all
        // different, and every one must be valid by validWordAbbreviation.
        System.out.println("=== generateAbbreviations (follow-up) ===");
        List<String> wordExpected = Arrays.asList("4", "3d", "2r1", "2rd", "1o2", "1o1d", "1or1", "1ord",
                "w3", "w2d", "w1r1", "w1rd", "wo2", "wo1d", "wor1", "word");
        for (String word : new String[]{ "a", "ab", "word", "abcdefghij", "internation" }) {
            total++;
            String err = null;
            List<String> result = null;
            try {
                result = generateAbbreviations(word);
                Set<String> unique = new HashSet<>(result);
                int expectedCount = 1 << word.length();
                if (result.size() != expectedCount) {
                    err = "expected " + expectedCount + " abbreviations, got " + result.size();
                } else if (unique.size() != result.size()) {
                    err = "contains duplicates";
                } else {
                    for (String abbr : result) {
                        if (!validWordAbbreviation(word, abbr)) { err = "invalid abbreviation: " + abbr; break; }
                    }
                }
                if (err == null && word.equals("word")) {
                    List<String> sortedGot = new ArrayList<>(result), sortedExp = new ArrayList<>(wordExpected);
                    Collections.sort(sortedGot);
                    Collections.sort(sortedExp);
                    if (!sortedGot.equals(sortedExp)) err = "wrong set, got " + result;
                }
            } catch (Exception e) {
                err = "threw " + e;
            }
            if (err == null) passed++;
            String shown = result == null ? "" : result.size() <= 16 ? result.toString() : "[" + result.size() + " abbreviations]";
            System.out.printf("%s  word=\"%s\"  result=%s%s%n",
                    err == null ? "PASS" : "FAIL", word, shown, err == null ? "" : "\n      -> " + err);
        }

        System.out.printf("%n%d / %d passed%n", passed, total);
    }
}
