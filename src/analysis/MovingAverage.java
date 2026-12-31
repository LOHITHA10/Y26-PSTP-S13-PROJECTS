package analysis;

/** Moving average of the last k readings. Module 3: sliding window. */
public final class MovingAverage {
    private MovingAverage() { }

    /** Brute force: add up k values for every window. O(n * k). */
    public static double[] brute(int[] a, int k) {
        int n = a.length;
        if (k <= 0 || k > n) return new double[0];
        double[] out = new double[n - k + 1];
        for (int i = 0; i + k <= n; i++) {
            long sum = 0;
            for (int j = 0; j < k; j++) sum += a[i + j];
            out[i] = (double) sum / k;
        }
        return out;
    }

    /** Sliding window: add the new value, remove the old one. O(n). */
    public static double[] slidingWindow(int[] a, int k) {
        int n = a.length;
        if (k <= 0 || k > n) return new double[0];
        double[] out = new double[n - k + 1];
        long sum = 0;
        for (int i = 0; i < k; i++) sum += a[i];
        out[0] = (double) sum / k;
        for (int i = 1; i + k <= n; i++) {
            sum += a[i + k - 1] - a[i - 1];
            out[i] = (double) sum / k;
        }
        return out;
    }
}
