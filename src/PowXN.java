/*
 * Pow(x, n)
 *
 * Implement pow(x, n): compute x raised to the power n.
 * n is an integer and can be NEGATIVE (x^-n = 1 / x^n).
 *
 * Don't use Math.pow -- the point is to implement it yourself.
 *
 * Examples:
 *   x = 2.0,  n = 10  -> 1024.0
 *   x = 2.1,  n = 3   -> 9.261
 *   x = 2.0,  n = -2  -> 0.25
 *
 * Constraints:
 *   -100.0 < x < 100.0
 *   Integer.MIN_VALUE <= n <= Integer.MAX_VALUE   (-2^31 .. 2^31 - 1)
 *   either x != 0 or n > 0
 *   -10^4 <= x^n <= 10^4
 *
 * Answers within a tiny relative error (1e-9) are accepted.
 *
 * Interview follow-ups:
 *   - Integer.MIN_VALUE: -n overflows int -> use long before negating.
 *   - Iterative fast exponentiation (bit by bit) instead of recursion.
 *   - Modular exponentiation: (x^n) mod m for big ints (avoid overflow with
 *       long multiplication; (a*b) % m).
 *   - Matrix exponentiation: nth Fibonacci in O(log n).
 *   - Square root without Math.sqrt (LC 69): binary search / Newton's method.
 *   - Precision issues with doubles for large n.
 *
 * Run:  java src/PowXN.java
 */
public class PowXN {

    public static double myPow(double x, int n) {
      long N = n;
       if(N<0){
           x = 1/x;
           N = -N;
       }

        return myPowHelper(x,N);
    }
    private static double myPowHelper(double x, long n){
        if(n==0){
            return 1;
        }
        double half = myPowHelper(x,n/2);
        return n%2!=0?x*half*half: half*half;

    }
    /*
    double result = 1;
while (N > 0) {
    if ((N & 1) == 1) result *= x;   // this bit is set → include this power of x
    x *= x;                          // x, x², x⁴, x⁸, ...
    N >>= 1;                         // move to the next bit
}
return result;
     */


    // ---------------------------------------------------------------------
    // Test harness: expected values come from Math.pow, compared with a
    // small relative tolerance.
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        Object[][] tests = {
            // { x, n }
            { 2.0, 10 },
            { 2.1, 3 },
            { 2.0, -2 },
            { 5.0, 0 },                        // anything^0 = 1
            { 0.0, 5 },
            { 1.0, 1 },
            { -2.0, 3 },                       // negative base, odd power
            { -2.0, 4 },                       // negative base, even power
            { -2.0, -3 },                      // negative base, negative power
            { 0.5, -4 },
            { 1.00001, 123456 },               // big n: a simple loop works but is slow
            // edge cases with the extreme n values
            { 1.0, Integer.MIN_VALUE },        // -n overflows an int!
            { -1.0, Integer.MIN_VALUE },       // even exponent -> 1
            { 2.0, Integer.MIN_VALUE },        // tiny result -> 0.0
            { -1.0, Integer.MAX_VALUE },       // odd exponent -> -1
            { 0.00001, Integer.MAX_VALUE },    // 2^31 loop iterations would take seconds
        };

        int passed = 0;
        for (Object[] t : tests) {
            double x = (Double) t[0];
            int n = (Integer) t[1];
            double expected = Math.pow(x, n);
            String actual;
            boolean ok;
            long start = System.nanoTime();
            try {
                double result = myPow(x, n);
                actual = String.valueOf(result);
                ok = close(result, expected);
            } catch (Exception | StackOverflowError e) {
                actual = "threw " + e;
                ok = false;
            }
            long ms = (System.nanoTime() - start) / 1_000_000;
            if (ok) passed++;
            System.out.printf("%s  x=%s  n=%d  expected=%s  actual=%s  (%d ms)%n",
                    ok ? "PASS" : "FAIL", x, n, expected, actual, ms);
        }
        System.out.printf("%n%d / %d passed%n", passed, tests.length);
    }

    private static boolean close(double a, double b) {
        if (Double.isNaN(a) || Double.isInfinite(a)) return false;
        return Math.abs(a - b) <= 1e-9 * Math.max(1.0, Math.abs(b));
    }
}
