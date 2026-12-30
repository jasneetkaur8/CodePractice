/*
 * Dot Product of Two Sparse Vectors
 *
 * A sparse vector is one where most values are 0. Implement the class:
 *
 *   SparseVector(int[] nums)          stores the vector nums
 *   int dotProduct(SparseVector vec)  returns this · vec
 *
 * The dot product of a and b is  a[0]*b[0] + a[1]*b[1] + ... + a[n-1]*b[n-1].
 *
 * Store the vector EFFICIENTLY: don't keep (or loop over) all the zeros.
 * The constructor runs once per vector; dotProduct may be called many times.
 *
 * Example:
 *   v1 = [1, 0, 0, 2, 3]
 *   v2 = [0, 3, 0, 4, 0]
 *   v1.dotProduct(v2) = 1*0 + 0*3 + 0*0 + 2*4 + 3*0 = 8
 *
 * Constraints:
 *   n == nums1.length == nums2.length
 *   1 <= n <= 10^5
 *   0 <= nums[i] <= 100
 *
 * Follow-up: what if only ONE of the two vectors is sparse?
 *
 * Interview follow-ups:
 *   - Only ONE vector is sparse: iterate over the sparse one's nonzeros and
 *       index into the dense one directly.
 *   - HashMap vs list of (index, value) pairs: hashing cost, memory, and why
 *       interviewers prefer sorted pairs + two pointers.
 *   - Both sparse but very different sizes: binary search the longer list for
 *       each index of the shorter one -> O(m log n).
 *   - Vectors too big for memory / distributed: shard by index range.
 *   - Sparse MATRIX multiplication (LC 311).
 *
 * Run:  java src/SparseVector.java
 */
import java.util.*;
import java.util.function.ToIntBiFunction;

public class SparseVector {

    // ---------------------------------------------------------------------
    // Storage: only the nonzero entries, as two parallel arrays sorted by
    // index.  idx[i] is a position in the original vector, val[i] its value.
    //   [1, 0, 0, 2, 3]  ->  idx = [0, 3, 4],  val = [1, 2, 3]
    // Plain int arrays use far less memory than a HashMap<Integer, Integer>
    // (no boxing, no hash buckets). Building them copies the data, so later
    // changes to the caller's array don't affect this vector.
    // ---------------------------------------------------------------------
    private final int[] idx;
    private final int[] val;

    public SparseVector(int[] nums) {
        int count = 0;
        for (int x : nums) if (x != 0) count++;

        idx = new int[count];
        val = new int[count];
        int k = 0;
        for (int i = 0; i < nums.length; i++) {
            if (nums[i] != 0) {
                idx[k] = i;
                val[k] = nums[i];
                k++;
            }
        }
    }

    // ---------------------------------------------------------------------
    // Solution: two pointers over both index lists, like merging two sorted
    // lists. Only matching indexes contribute to the sum.
    // O(k1 + k2) time, where k1 and k2 are the numbers of nonzeros.
    // ---------------------------------------------------------------------
    public int dotProduct(SparseVector vec) {
        int i = 0, j = 0, result = 0;
        while (i < idx.length && j < vec.idx.length) {
            if (idx[i] == vec.idx[j]) {
                result += val[i] * vec.val[j];
                i++;
                j++;
            } else if (idx[i] < vec.idx[j]) {
                i++;
            } else {
                j++;
            }
        }
        return result;
    }

    // ---------------------------------------------------------------------
    // Follow-up: only ONE vector is sparse.
    //
    // With two pointers, the cost is O(k1 + k2): if one vector is dense
    // (k2 ~ n), every call walks all n entries. Instead, loop over the SMALLER
    // list and binary search each index in the larger one:
    //   O(k_small * log k_large)
    // e.g. 50 nonzeros vs 100,000:  ~50 * 17 = 850 steps instead of ~100,000.
    //
    // Each search starts where the previous one ended ('from'), since the
    // indexes are sorted -- the next match can only be further right.
    // ---------------------------------------------------------------------
    public int dotProductBinarySearch(SparseVector vec) {
        SparseVector small = idx.length <= vec.idx.length ? this : vec;
        SparseVector large = (small == this) ? vec : this;

        int result = 0, from = 0;
        for (int i = 0; i < small.idx.length; i++) {
            int pos = Arrays.binarySearch(large.idx, from, large.idx.length, small.idx[i]);
            if (pos >= 0) {
                result += small.val[i] * large.val[pos];
                from = pos + 1;
            } else {
                from = -pos - 1;          // insertion point: where it would have been
            }
        }
        return result;
    }

    // ---------------------------------------------------------------------
    // Test harness: runs every test against both versions, plus a
    // sparse-times-dense performance test for the follow-up.
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        int passed = 0, total = 0;

        int[] r = suite("dotProduct (two pointers)", SparseVector::dotProduct, false);
        passed += r[0]; total += r[1];
        r = suite("dotProductBinarySearch (follow-up, one vector dense)", SparseVector::dotProductBinarySearch, true);
        passed += r[0]; total += r[1];

        System.out.printf("%n%d / %d passed%n", passed, total);
    }

    // Returns { passed, total }.
    private static int[] suite(String name, ToIntBiFunction<SparseVector, SparseVector> dot, boolean sparseTimesDense) {
        System.out.println("=== " + name + " ===");
        Object[][] tests = {
            // { nums1, nums2, expected }
            { new int[]{1, 0, 0, 2, 3},       new int[]{0, 3, 0, 4, 0},       8 },
            { new int[]{0, 1, 0, 0, 0},       new int[]{0, 0, 0, 0, 2},       0 },  // no shared nonzero index
            { new int[]{0, 1, 0, 0, 2, 0, 0}, new int[]{1, 0, 0, 0, 3, 0, 4}, 6 },
            { new int[]{0},                   new int[]{0},                   0 },
            { new int[]{5},                   new int[]{7},                   35 },
            { new int[]{0, 0, 0, 0},          new int[]{1, 2, 3, 4},          0 },  // one vector all zeros
            { new int[]{1, 2, 3},             new int[]{4, 5, 6},             32 }, // fully dense
            { new int[]{0, 0, 0, 9},          new int[]{1, 1, 1, 1},          9 },  // sparse x dense
            { new int[]{100, 0, 100},         new int[]{100, 0, 100},         20000 },
        };

        int passed = 0, total = 0;
        for (Object[] t : tests) {
            total++;
            int[] a = (int[]) t[0], b = (int[]) t[1];
            int expected = (Integer) t[2];
            String actual;
            boolean ok;
            try {
                SparseVector v1 = new SparseVector(a.clone());
                SparseVector v2 = new SparseVector(b.clone());
                int r1 = dot.applyAsInt(v1, v2);
                int r2 = dot.applyAsInt(v2, v1);          // must be the same either way round
                actual = r1 == r2 ? String.valueOf(r1) : r1 + " (but reversed gave " + r2 + ")";
                ok = r1 == expected && r2 == expected;
            } catch (Exception e) {
                actual = "threw " + e;
                ok = false;
            }
            if (ok) passed++;
            System.out.printf("%s  v1=%s  v2=%s  expected=%d  actual=%s%n",
                    ok ? "PASS" : "FAIL", Arrays.toString(a), Arrays.toString(b), expected, actual);
        }

        // A vector dotted with itself.
        total++;
        {
            String actual;
            boolean ok;
            try {
                SparseVector v = new SparseVector(new int[]{1, 0, 2, 0, 3});
                int res = dot.applyAsInt(v, v);
                actual = String.valueOf(res);
                ok = res == 14;
            } catch (Exception e) {
                actual = "threw " + e;
                ok = false;
            }
            if (ok) passed++;
            System.out.printf("%s  v=[1, 0, 2, 0, 3] dotted with itself  expected=14  actual=%s%n",
                    ok ? "PASS" : "FAIL", actual);
        }

        // The constructor must copy what it needs: changing the input array
        // afterwards must not change the vector.
        total++;
        {
            String actual;
            boolean ok;
            try {
                int[] a = {1, 0, 2};
                SparseVector v1 = new SparseVector(a);
                SparseVector v2 = new SparseVector(new int[]{1, 1, 1});
                a[0] = 50;
                int res = dot.applyAsInt(v1, v2);
                actual = String.valueOf(res);
                ok = res == 3;
            } catch (Exception e) {
                actual = "threw " + e;
                ok = false;
            }
            if (ok) passed++;
            System.out.printf("%s  input array changed after construction  expected=3  actual=%s%n",
                    ok ? "PASS" : "FAIL", actual);
        }

        // Performance: long, very sparse vectors and many dot products.
        total++;
        passed += perfTest(dot, "large sparse vectors (n=10^5, ~70 nonzeros each, 100000 dot products)",
                false, 100_000) ? 1 : 0;

        // Follow-up only: one sparse vector times one fully dense vector.
        if (sparseTimesDense) {
            total++;
            passed += perfTest(dot, "sparse x DENSE (n=10^5, ~70 nonzeros vs 10^5 nonzeros, 20000 dot products)",
                    true, 20_000) ? 1 : 0;
        }
        return new int[]{passed, total};
    }

    private static boolean perfTest(ToIntBiFunction<SparseVector, SparseVector> dot, String label,
                                    boolean secondDense, int calls) {
        int n = 100_000, nonZeros = 50;
        Random rnd = new Random(7);
        int[] a = new int[n], b = new int[n];
        for (int i = 0; i < nonZeros; i++) {
            a[rnd.nextInt(n)] = 1 + rnd.nextInt(100);
            b[rnd.nextInt(n)] = 1 + rnd.nextInt(100);
        }
        for (int i = 0; i < 20; i++) {                 // guarantee some overlap
            int at = rnd.nextInt(n);
            a[at] = 1 + rnd.nextInt(100);
            b[at] = 1 + rnd.nextInt(100);
        }
        if (secondDense) {
            for (int i = 0; i < n; i++) if (b[i] == 0) b[i] = 1 + rnd.nextInt(100);
        }
        int expected = 0;
        for (int i = 0; i < n; i++) expected += a[i] * b[i];

        String actual;
        boolean ok;
        long start = System.nanoTime();
        try {
            SparseVector v1 = new SparseVector(a.clone());
            SparseVector v2 = new SparseVector(b.clone());
            int res = 0;
            for (int i = 0; i < calls; i++) res = dot.applyAsInt(v1, v2);
            actual = String.valueOf(res);
            ok = res == expected;
        } catch (Exception e) {
            actual = "threw " + e;
            ok = false;
        }
        long ms = (System.nanoTime() - start) / 1_000_000;
        if (ok && ms > 500) {
            ok = false;
            actual += "  <-- correct but too slow (limit 500 ms)";
        }
        System.out.printf("%s  %s  expected=%d  actual=%s  (%d ms)%n",
                ok ? "PASS" : "FAIL", label, expected, actual, ms);
        return ok;
    }
}
