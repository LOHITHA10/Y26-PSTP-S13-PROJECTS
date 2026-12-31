package sort;

import java.util.Comparator;

/** Merge sort: always O(n log n), stable. Works on ints and on any objects with a Comparator. */
public final class MergeSort {
    private MergeSort() { }

    // ---------- int version ----------
    public static void sort(int[] a) {
        if (a.length < 2) return;
        sort(a, new int[a.length], 0, a.length - 1);
    }

    private static void sort(int[] a, int[] tmp, int lo, int hi) {
        if (lo >= hi) return;
        int mid = lo + (hi - lo) / 2;
        sort(a, tmp, lo, mid);
        sort(a, tmp, mid + 1, hi);
        int i = lo, j = mid + 1, k = lo;
        while (i <= mid && j <= hi) tmp[k++] = (a[i] <= a[j]) ? a[i++] : a[j++];
        while (i <= mid) tmp[k++] = a[i++];
        while (j <= hi) tmp[k++] = a[j++];
        for (k = lo; k <= hi; k++) a[k] = tmp[k];
    }

    // ---------- generic version with a Comparator ----------
    @SuppressWarnings("unchecked")
    public static <T> void sort(T[] a, Comparator<? super T> cmp) {
        if (a.length < 2) return;
        T[] tmp = (T[]) new Object[a.length];
        sort(a, tmp, 0, a.length - 1, cmp);
    }

    private static <T> void sort(T[] a, T[] tmp, int lo, int hi, Comparator<? super T> cmp) {
        if (lo >= hi) return;
        int mid = lo + (hi - lo) / 2;
        sort(a, tmp, lo, mid, cmp);
        sort(a, tmp, mid + 1, hi, cmp);
        int i = lo, j = mid + 1, k = lo;
        while (i <= mid && j <= hi) tmp[k++] = (cmp.compare(a[i], a[j]) <= 0) ? a[i++] : a[j++];
        while (i <= mid) tmp[k++] = a[i++];
        while (j <= hi) tmp[k++] = a[j++];
        for (k = lo; k <= hi; k++) a[k] = tmp[k];
    }
}
