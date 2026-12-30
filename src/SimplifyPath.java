/*
 * Simplify Path
 *
 * Given an absolute Unix-style path (it always starts with '/'), return its
 * simplified canonical form.
 *
 * Rules for the input:
 *   - "."  means the current directory (ignore it)
 *   - ".." means go up one directory (at the root "/", it stays at "/")
 *   - Multiple slashes in a row ("//", "///") count as a single '/'
 *   - Any other name, including "..." or "..hidden", is a normal directory name
 *
 * The canonical path must:
 *   - start with a single '/'
 *   - have exactly one '/' between directory names
 *   - not end with '/' (unless it is just "/")
 *   - not contain "." or ".." parts
 *
 * Examples:
 *   "/home/"                            -> "/home"
 *   "/home//foo/"                       -> "/home/foo"
 *   "/home/user/Documents/../Pictures"  -> "/home/user/Pictures"
 *   "/../"                              -> "/"
 *   "/.../a/../b/c/../d/./"             -> "/.../b/d"
 *
 * Constraints:
 *   1 <= path.length <= 3000
 *   path contains English letters, digits, '.', '/' or '_'
 *   path is a valid absolute Unix path
 *
 * Interview follow-ups:
 *   - Support a RELATIVE path plus a current working directory (cd command).
 *   - Symlinks: how would resolution change?
 *   - Use a Deque so you can build the result from the front without reversing.
 *   - Parse without split() (single pass with index) -- O(n), no regex.
 *   - Windows paths / escaped slashes / validation of invalid input.
 *
 * Run:  java src/SimplifyPath.java
 */
import java.util.*;

public class SimplifyPath {

    public static String simplifyPath(String path) {
        Deque<String> stack = new ArrayDeque<>();
        String[] pathArray = path.split("/");
        for(String s: pathArray){
            if(s.equals("..") ){
                if(!stack.isEmpty()) stack.pop();
                continue;
            }
            if(!s.isEmpty() && !s.equals(".")){
                stack.push(s);
            }
        }
        if(stack.isEmpty()) return "/";
        StringBuilder sb = new StringBuilder();
        while (!stack.isEmpty()){
            sb.append("/");
            sb.append(stack.pollLast());
        }
        return sb.toString();
    }

    // ---------------------------------------------------------------------
    // Test harness
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        String[][] tests = {
            // { input, expected }
            { "/home/",                           "/home" },
            { "/home//foo/",                      "/home/foo" },
            { "/home/user/Documents/../Pictures", "/home/user/Pictures" },
            { "/../",                             "/" },
            { "/.../a/../b/c/../d/./",            "/.../b/d" },
            { "/",                                "/" },
            { "/.",                               "/" },
            { "/a/./b/../../c/",                  "/c" },
            { "/a//b////c/d//././/..",            "/a/b/c" },
            { "/a/../../b/../c//.//",             "/c" },     // ".." past the root
            { "/..hidden",                        "/..hidden" }, // not a special name
            { "/abc/...",                         "/abc/..." },
            { "/a/b/c/../../../..",               "/" },
            { "/___/_x_/./1",                     "/___/_x_/1" },
        };

        int passed = 0;
        for (String[] t : tests) {
            String input = t[0], expected = t[1];
            String actual;
            try {
                actual = simplifyPath(input);
            } catch (Exception e) {
                actual = "threw " + e;
            }
            boolean ok = expected.equals(actual);
            if (ok) passed++;
            System.out.printf("%s  input=\"%s\"  expected=\"%s\"  actual=\"%s\"%n",
                    ok ? "PASS" : "FAIL", input, expected, actual);
        }
        System.out.printf("%n%d / %d passed%n", passed, tests.length);
    }
}
