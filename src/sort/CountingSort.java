package sort;

/** Counting sort: O(n + k) when values are in a small range, e.g. AQI 0..500. */
public final class CountingSort {
    private CountingSort() { }

    public static void sort(int[] a, int maxValue) {
        int[] count = new int[maxValue + 1];
        for (int v : a) {
            if (v < 0 || v > maxValue) throw new IllegalArgumentException("value out of range: " + v);
            count[v]++;
        }
        int idx = 0;
        for (int v = 0; v <= maxValue; v++)
            for (int c = 0; c < count[v]; c++) a[idx++] = v;
    }
}
