package recursion;

/** Basic recursion examples. Module 2. Every recursive method has a base case and a recursive case. */
public final class Recursion {
    private Recursion() { }

    /** Sum of the first n values. */
    public static long sum(int[] a, int n) {
        if (n == 0) return 0;                       // base case
        return a[n - 1] + sum(a, n - 1);            // recursive case
    }

    /** Maximum of the first n values (n >= 1). */
    public static int max(int[] a, int n) {
        if (n == 1) return a[0];
        return Math.max(a[n - 1], max(a, n - 1));
    }

    /** Recursive binary search on a sorted array. Returns an index or -1. */
    public static int binarySearch(int[] sorted, int target, int lo, int hi) {
        if (lo > hi) return -1;
        int mid = lo + (hi - lo) / 2;
        if (sorted[mid] == target) return mid;
        if (sorted[mid] < target) return binarySearch(sorted, target, mid + 1, hi);
        return binarySearch(sorted, target, lo, mid - 1);
    }

    /**
     * Number of ways to pick readings from n positions so that no two are neighbours
     * (e.g. sensors that interfere if side by side). Memoization avoids repeating work:
     * plain recursion is O(2^n), with the memo it is O(n).
     */
    public static long waysNoNeighbours(int n, long[] memo) {
        if (n <= 0) return 1;
        if (n == 1) return 2;
        if (memo[n] != 0) return memo[n];
        memo[n] = waysNoNeighbours(n - 1, memo) + waysNoNeighbours(n - 2, memo);
        return memo[n];
    }
}
