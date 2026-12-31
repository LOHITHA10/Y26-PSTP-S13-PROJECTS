package sort;

/** Elementary sort used as the brute-force baseline. O(n^2). */
public final class BubbleSort {
    private BubbleSort() { }

    public static void sort(int[] a) {
        int n = a.length;
        for (int pass = 0; pass < n - 1; pass++) {
            boolean swapped = false;
            for (int i = 0; i < n - 1 - pass; i++) {
                if (a[i] > a[i + 1]) {
                    int t = a[i]; a[i] = a[i + 1]; a[i + 1] = t;
                    swapped = true;
                }
            }
            if (!swapped) return;           // already sorted
        }
    }
}
