package analysis;

import structures.IntDeque;

/** Highest AQI in every window of k readings. Module 6: monotonic deque. */
public final class SlidingWindowMax {
    private SlidingWindowMax() { }

    /** Brute force: scan each window. O(n * k). */
    public static int[] brute(int[] a, int k) {
        int n = a.length;
        if (k <= 0 || k > n) return new int[0];
        int[] out = new int[n - k + 1];
        for (int i = 0; i + k <= n; i++) {
            int max = a[i];
            for (int j = 1; j < k; j++) max = Math.max(max, a[i + j]);
            out[i] = max;
        }
        return out;
    }

    /**
     * Monotonic deque: the deque keeps indexes whose values are in decreasing order,
     * so the front is always the maximum of the current window. O(n).
     */
    public static int[] deque(int[] a, int k) {
        int n = a.length;
        if (k <= 0 || k > n) return new int[0];
        int[] out = new int[n - k + 1];
        IntDeque dq = new IntDeque();
        for (int i = 0; i < n; i++) {
            while (!dq.isEmpty() && dq.peekFirst() <= i - k) dq.removeFirst();     // left the window
            while (!dq.isEmpty() && a[dq.peekLast()] <= a[i]) dq.removeLast();     // smaller, useless
            dq.addLast(i);
            if (i >= k - 1) out[i - k + 1] = a[dq.peekFirst()];
        }
        return out;
    }
}
