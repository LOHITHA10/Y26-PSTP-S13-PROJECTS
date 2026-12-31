package analysis;

/** Average AQI between any two positions. Module 3: prefix sums. */
public class PrefixSum {
    private final long[] prefix;   // prefix[i] = sum of the first i values

    /** Build once in O(n). */
    public PrefixSum(int[] a) {
        prefix = new long[a.length + 1];
        for (int i = 0; i < a.length; i++) prefix[i + 1] = prefix[i] + a[i];
    }

    /** Average of values from index l to r (both included). O(1) per query. */
    public double average(int l, int r) {
        check(l, r, prefix.length - 1);
        return (double) (prefix[r + 1] - prefix[l]) / (r - l + 1);
    }

    /** Brute force: loop over the range for every query. O(n) per query. */
    public static double averageBrute(int[] a, int l, int r) {
        check(l, r, a.length);
        long sum = 0;
        for (int i = l; i <= r; i++) sum += a[i];
        return (double) sum / (r - l + 1);
    }

    private static void check(int l, int r, int n) {
        if (l < 0 || r >= n || l > r) throw new IllegalArgumentException("bad range " + l + ".." + r);
    }
}
