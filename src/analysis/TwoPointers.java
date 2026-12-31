package analysis;

/** Find two readings whose AQI differ by exactly d. Module 3: two pointers. */
public final class TwoPointers {
    private TwoPointers() { }

    /** Brute force on a sorted array: try every pair. O(n^2). Returns {i, j} or null. */
    public static int[] pairWithDiffBrute(int[] sorted, int d) {
        if (d < 0) throw new IllegalArgumentException("d must be >= 0");
        for (int i = 0; i < sorted.length; i++)
            for (int j = i + 1; j < sorted.length; j++)
                if (sorted[j] - sorted[i] == d) return new int[]{i, j};
        return null;
    }

    /** Two pointers on a sorted array. O(n). Returns {i, j} or null. */
    public static int[] pairWithDiff(int[] sorted, int d) {
        if (d < 0) throw new IllegalArgumentException("d must be >= 0");
        int n = sorted.length;
        int i = 0, j = 1;
        while (j < n) {
            if (i == j) { j++; continue; }
            int diff = sorted[j] - sorted[i];
            if (diff == d) return new int[]{i, j};
            if (diff < d) j++;      // difference too small: move the right pointer forward
            else i++;               // difference too big: move the left pointer forward
        }
        return null;
    }
}
