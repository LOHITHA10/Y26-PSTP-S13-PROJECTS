package search;

/** Searching. Module 4. Binary search needs a SORTED array. */
public final class BinarySearch {
    private BinarySearch() { }

    /** Linear search (brute force): O(n). */
    public static int linear(int[] a, int target) {
        for (int i = 0; i < a.length; i++) if (a[i] == target) return i;
        return -1;
    }

    /** Classic binary search: O(log n). Returns an index of target or -1. */
    public static int binary(int[] sorted, int target) {
        int lo = 0, hi = sorted.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (sorted[mid] == target) return mid;
            if (sorted[mid] < target) lo = mid + 1;
            else hi = mid - 1;
        }
        return -1;
    }

    /** Index of the first element >= target (sorted.length if none). */
    public static int lowerBound(int[] sorted, int target) {
        int lo = 0, hi = sorted.length;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (sorted[mid] < target) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }

    /** Index of the first element > target (sorted.length if none). */
    public static int upperBound(int[] sorted, int target) {
        int lo = 0, hi = sorted.length;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (sorted[mid] <= target) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }

    public static int firstOccurrence(int[] sorted, int target) {
        int i = lowerBound(sorted, target);
        return (i < sorted.length && sorted[i] == target) ? i : -1;
    }

    public static int lastOccurrence(int[] sorted, int target) {
        int i = upperBound(sorted, target) - 1;
        return (i >= 0 && sorted[i] == target) ? i : -1;
    }

    /** Index of the first reading strictly above the threshold, e.g. "first AQI above 200". */
    public static int firstAbove(int[] sorted, int threshold) {
        return upperBound(sorted, threshold);
    }

    // ---------- Binary search on the answer ----------

    /** Hours needed if every hour we can clear up to `rate` readings of one station's backlog. */
    public static long hoursNeeded(int[] backlog, int rate) {
        long hours = 0;
        for (int b : backlog) hours += ((long) b + rate - 1) / rate;
        return hours;
    }

    /**
     * Smallest processing rate (readings per hour) that clears every station's backlog
     * within `deadlineHours`. Binary search on the answer: O(n log max). Returns -1 if impossible.
     */
    public static int minRate(int[] backlog, int deadlineHours) {
        if (backlog.length == 0) return 0;
        if (deadlineHours < backlog.length) return -1;      // at least 1 hour per station
        int lo = 1, hi = 1;
        for (int b : backlog) hi = Math.max(hi, b);
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (hoursNeeded(backlog, mid) <= deadlineHours) hi = mid;
            else lo = mid + 1;
        }
        return lo;
    }

    /** Brute force: try rate 1, 2, 3, ... until it fits. */
    public static int minRateBrute(int[] backlog, int deadlineHours) {
        if (backlog.length == 0) return 0;
        if (deadlineHours < backlog.length) return -1;
        int max = 1;
        for (int b : backlog) max = Math.max(max, b);
        for (int rate = 1; rate <= max; rate++)
            if (hoursNeeded(backlog, rate) <= deadlineHours) return rate;
        return -1;
    }
}
