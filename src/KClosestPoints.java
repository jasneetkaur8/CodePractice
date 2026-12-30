/*
 * K Closest Points to Origin
 *
 * Given an array of points where points[i] = [x, y], and an integer k,
 * return the k points closest to the origin (0, 0).
 *
 * Distance is normal (Euclidean) distance:  sqrt(x^2 + y^2).
 * You may return the answer in ANY order. If several points are tied at the
 * cut-off distance, any of them may be chosen.
 *
 * Examples:
 *   points = [[1,3],[-2,2]],          k = 1  -> [[-2,2]]
 *       (1,3) is sqrt(10) away, (-2,2) is sqrt(8) away
 *   points = [[3,3],[5,-1],[-2,4]],   k = 2  -> [[3,3],[-2,4]]  (any order)
 *
 * Constraints:
 *   1 <= k <= points.length <= 10^4
 *   -10^4 <= x, y <= 10^4
 *
 * Follow-up: the heap solution is O(n log k). Can you get O(n) on average?
 *
 * Interview follow-ups:
 *   - O(n) average: Quickselect on squared distance (worst case O(n^2); mention
 *       random pivot / median-of-medians).
 *   - Heap vs quickselect trade-offs: heap works for STREAMING input and huge n
 *       with small k (O(k) memory); quickselect mutates the array.
 *   - Closest to an arbitrary point (a, b) instead of the origin.
 *   - Return the k points SORTED by distance.
 *   - Why compare x*x + y*y instead of sqrt? (precision + speed; overflow? no,
 *       max is 2*10^8 which fits in int).
 *
 * Run:  java src/KClosestPoints.java
 */
import java.util.*;
import java.util.function.BiFunction;

public class KClosestPoints {

    // Squared distance. Comparing squared distances gives the same order as
    // comparing real distances, with no slow or imprecise sqrt.
    // Max value: 10^8 + 10^8 = 2 * 10^8, which fits in an int.
    private static int dist(int[] p) {
        return p[0] * p[0] + p[1] * p[1];
    }

    // ---------------------------------------------------------------------
    // Solution: max-heap of size k.  O(n log k) time, O(k) space.
    //
    // Same idea as Kth Largest Element, flipped: keep the k CLOSEST points
    // seen so far. The heap's top is the FARTHEST of them, so whenever the
    // heap grows past k, removing the top throws away the point that can't
    // be in the answer.
    // ---------------------------------------------------------------------
    public static int[][] kClosest(int[][] points, int k) {
        PriorityQueue<int[]> heap = new PriorityQueue<>((a, b) -> Integer.compare(dist(b), dist(a)));
        for (int[] p : points) {
            heap.add(p);
            if (heap.size() > k) heap.poll();     // drop the farthest
        }
        return heap.toArray(new int[0][]);
    }

    // ---------------------------------------------------------------------
    // Follow-up: quickselect.  O(n) average time, O(1) extra space.
    //
    // Partition the array around a random pivot distance, like one step of
    // quicksort, but then continue into only the side that contains position
    // k-1. When done, the first k positions hold the k closest points.
    //
    // A three-way partition (< pivot | == pivot | > pivot) keeps it fast even
    // when many points have the same distance. Note: this reorders 'points'.
    // ---------------------------------------------------------------------
    public static int[][] kClosestQuickselect(int[][] points, int k) {
        Random random = new Random();
        int lo = 0, hi = points.length - 1;

        while (lo < hi) {
            int pivot = dist(points[lo + random.nextInt(hi - lo + 1)]);
            int lt = lo, i = lo, gt = hi;
            while (i <= gt) {
                int d = dist(points[i]);
                if (d < pivot)      swap(points, lt++, i++);
                else if (d > pivot) swap(points, i, gt--);
                else                i++;
            }
            // Now: [lo, lt) < pivot,  [lt, gt] == pivot,  (gt, hi] > pivot
            if (k - 1 < lt)      hi = lt - 1;   // position k-1 is in the "closer" part
            else if (k - 1 > gt) lo = gt + 1;   // position k-1 is in the "farther" part
            else                 break;         // position k-1 is among the ties: done
        }
        return Arrays.copyOf(points, k);
    }

    private static void swap(int[][] a, int i, int j) {
        int[] tmp = a[i];
        a[i] = a[j];
        a[j] = tmp;
    }

    // ---------------------------------------------------------------------
    // Test harness: since any order (and any choice among ties) is allowed,
    // a result is accepted if it has exactly k points, every point comes from
    // the input (no point used more times than it appears), and its distances
    // are exactly the k smallest distances in the input.
    // Runs every test against both versions.
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        Random rnd = new Random(11);
        int[][] big = new int[10_000][];
        for (int i = 0; i < big.length; i++)
            big[i] = new int[]{rnd.nextInt(20_001) - 10_000, rnd.nextInt(20_001) - 10_000};
        int[][] allSameDistance = new int[10_000][];
        for (int i = 0; i < allSameDistance.length; i++)
            allSameDistance[i] = (i % 2 == 0) ? new int[]{3, 4} : new int[]{-5, 0};   // all distance 5

        Object[][] tests = {
            // { points, k }
            { new int[][]{{1, 3}, {-2, 2}}, 1 },
            { new int[][]{{3, 3}, {5, -1}, {-2, 4}}, 2 },
            { new int[][]{{0, 1}, {1, 0}}, 2 },
            { new int[][]{{1, 1}}, 1 },                                    // single point
            { new int[][]{{0, 0}, {5, 5}, {-1, -1}}, 1 },                  // the origin itself
            { new int[][]{{1, 0}, {0, 1}, {-1, 0}, {0, -1}, {2, 2}}, 2 },  // ties: any 2 of the 4
            { new int[][]{{1, 1}, {1, 1}, {2, 2}}, 2 },                    // duplicate points
            { new int[][]{{-5, -5}, {4, 4}, {-3, 0}, {0, 7}}, 4 },         // k = n
            { new int[][]{{-10000, -10000}, {10000, 10000}, {1, -1}}, 2 }, // extreme coordinates
            { new int[][]{{2, 2}, {-2, -2}, {2, -2}, {1, 3}, {3, 0}}, 3 },
            { big, 1 },
            { big, 100 },
            { big, 10_000 },
            { allSameDistance, 5_000 },                                    // every point tied
        };

        int passed = 0;
        passed += runAll("kClosest (max-heap of size k)", KClosestPoints::kClosest, tests);
        passed += runAll("kClosestQuickselect (follow-up, O(n) average)", KClosestPoints::kClosestQuickselect, tests);
        System.out.printf("%n%d / %d passed%n", passed, tests.length * 2);
    }

    private static int runAll(String name, BiFunction<int[][], Integer, int[][]> f, Object[][] tests) {
        System.out.println("=== " + name + " ===");
        int passed = 0;
        for (Object[] t : tests) {
            int[][] points = (int[][]) t[0];
            int k = (Integer) t[1];
            String err;
            String actual = "";
            long start = System.nanoTime();
            try {
                int[][] result = f.apply(deepCopy(points), k);
                err = check(points, k, result);
                actual = show(result);
            } catch (Exception e) {
                err = "threw " + e;
            }
            long ms = (System.nanoTime() - start) / 1_000_000;
            if (err == null) passed++;
            System.out.printf("%s  points=%s  k=%d  actual=%s  (%d ms)%s%n",
                    err == null ? "PASS" : "FAIL", show(points), k, actual, ms,
                    err == null ? "" : "\n      -> " + err);
        }
        return passed;
    }

    private static String check(int[][] points, int k, int[][] result) {
        if (result == null) return "returned null";
        if (result.length != k) return "expected " + k + " points, got " + result.length;

        Map<String, Integer> available = new HashMap<>();
        for (int[] p : points) available.merge(p[0] + "," + p[1], 1, Integer::sum);
        for (int[] p : result) {
            if (p == null || p.length != 2) return "a point is not of the form [x, y]";
            String key = p[0] + "," + p[1];
            int left = available.getOrDefault(key, 0);
            if (left == 0) return "point [" + key + "] is not in the input (or used too many times)";
            available.put(key, left - 1);
        }

        long[] all = new long[points.length];
        for (int i = 0; i < points.length; i++) all[i] = longDist(points[i]);
        Arrays.sort(all);
        long[] got = new long[k];
        for (int i = 0; i < k; i++) got[i] = longDist(result[i]);
        Arrays.sort(got);
        for (int i = 0; i < k; i++)
            if (got[i] != all[i]) return "these are not the k closest points";
        return null;
    }

    private static long longDist(int[] p) {
        return (long) p[0] * p[0] + (long) p[1] * p[1];
    }

    private static String show(int[][] a) {
        return a == null ? "null" : a.length <= 6 ? Arrays.deepToString(a) : "[" + a.length + " points]";
    }

    private static int[][] deepCopy(int[][] a) {
        int[][] c = new int[a.length][];
        for (int i = 0; i < a.length; i++) c[i] = a[i].clone();
        return c;
    }
}
