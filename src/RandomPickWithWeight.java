/*
 * Random Pick with Weight
 *
 * You are given an array w of positive weights, where w[i] is the weight of
 * index i. Implement pickIndex(), which randomly returns an index in
 * [0, w.length - 1] such that index i is picked with probability
 *
 *        w[i] / sum(w)
 *
 * Example:  w = [1, 3]
 *   pickIndex() returns 0 with probability 1/4 (25%)
 *                   and 1 with probability 3/4 (75%)
 *
 * Example:  w = [1, 2, 3, 4]   (sum = 10)
 *   index:        0    1    2    3
 *   probability: 10%  20%  30%  40%
 *
 * Constraints:
 *   1 <= w.length <= 10^4
 *   1 <= w[i] <= 10^5
 *   pickIndex will be called at most 10^4 times per object
 *
 * The constructor runs once; pickIndex runs many times. Do the heavy work in
 * the constructor so that each pick is fast.
 *
 * Interview follow-ups:
 *   - Why binary search on prefix sums? O(n) build, O(log n) per pick.
 *   - Weights get UPDATED: Fenwick tree / segment tree for O(log n) update+pick.
 *   - O(1) per pick: Alias method (Vose), O(n) build.
 *   - Off-by-one: random in [1, total] vs [0, total) and which bound to search.
 *   - Prefix sum overflow with large weights -> long.
 *   - How would you TEST randomness? (run many picks, compare frequencies).
 *   - Random Pick Index (LC 398) / pick from a stream: reservoir sampling.
 *
 * Run:  java src/RandomPickWithWeight.java
 */
import java.util.*;

public class RandomPickWithWeight {
    private final Random random = new Random();
    int[] prefix;

    // TODO: add any fields you need

    public RandomPickWithWeight(int[] w) {
        prefix = new int[w.length];
        prefix[0] = w[0];
        for(int i=1;i< w.length;i++){
            prefix[i] = prefix[i-1] +w[i];
        }
    }

    public int pickIndex() {
        int target = random.nextInt(prefix[prefix.length-1])+1;
        int lo=0, hi= prefix.length-1;
        while(lo<hi){
            int mid = lo+ (hi-lo)/2;
            if(prefix[mid]<target) {
                lo=mid+1;
            } else{
                hi=mid;
            }
        }
        return lo;

    }

    // ---------------------------------------------------------------------
    // Test harness: the answer is random, so each test calls pickIndex many
    // times and checks that every index is picked about as often as its
    // weight says it should be.
    // ---------------------------------------------------------------------
    private static final int PICKS = 200_000;
    private static final double TOLERANCE = 0.01;   // allowed error per index (1 percentage point)

    public static void main(String[] args) {
        int[][] tests = {
            { 1 },                       // only one index: always 0
            { 1, 3 },                    // 25% / 75%
            { 1, 2, 3, 4 },              // 10% / 20% / 30% / 40%
            { 5, 5, 5, 5 },              // equal weights -> uniform
            { 3, 14, 1, 7 },
            { 1, 1000 },                 // FIRST index is rare but must still appear
            { 1000, 1 },                 // LAST index is rare but must still appear
            { 2, 1, 1, 1, 1, 1, 1, 1, 1, 1 },
        };

        int passed = 0, total = 0;
        for (int[] w : tests) {
            total++;
            String err = checkDistribution(w);
            if (err == null) passed++;
            System.out.printf("%s  w=%s%s%n", err == null ? "PASS" : "FAIL",
                    Arrays.toString(w), err == null ? "" : "\n      -> " + err);
        }

        // Performance: largest allowed input, max number of picks.
        total++;
        String err = checkLarge();
        if (err == null) passed++;
        System.out.printf("%s  large input (10^4 weights, 10^4 picks)%s%n",
                err == null ? "PASS" : "FAIL", err == null ? "" : "\n      -> " + err);

        System.out.printf("%n%d / %d passed%n", passed, total);
    }

    private static String checkDistribution(int[] w) {
        long sum = 0;
        for (int x : w) sum += x;
        int[] counts = new int[w.length];
        RandomPickWithWeight picker;
        try {
            picker = new RandomPickWithWeight(w.clone());
            for (int i = 0; i < PICKS; i++) {
                int idx = picker.pickIndex();
                if (idx < 0 || idx >= w.length) return "returned out-of-range index " + idx;
                counts[idx]++;
            }
        } catch (Exception e) {
            return "threw " + e;
        }

        StringBuilder report = new StringBuilder();
        boolean ok = true;
        for (int i = 0; i < w.length; i++) {
            double expected = (double) w[i] / sum;
            double actual = (double) counts[i] / PICKS;
            boolean bad = Math.abs(actual - expected) > TOLERANCE
                    || (expected * PICKS >= 50 && counts[i] == 0);   // never picked
            if (bad) ok = false;
            report.append(String.format("%n         index %d: expected %5.1f%%, got %5.1f%%%s",
                    i, expected * 100, actual * 100, bad ? "   <-- wrong" : ""));
        }
        return ok ? null : "frequencies are off:" + report;
    }

    private static String checkLarge() {
        Random rnd = new Random(42);
        int[] w = new int[10_000];
        for (int i = 0; i < w.length; i++) w[i] = 1 + rnd.nextInt(100_000);
        long start = System.nanoTime();
        try {
            RandomPickWithWeight picker = new RandomPickWithWeight(w);
            for (int i = 0; i < 10_000; i++) {
                int idx = picker.pickIndex();
                if (idx < 0 || idx >= w.length) return "returned out-of-range index " + idx;
            }
        } catch (Exception e) {
            return "threw " + e;
        }
        long ms = (System.nanoTime() - start) / 1_000_000;
        return ms > 2000 ? "too slow: " + ms + " ms" : null;
    }
}
