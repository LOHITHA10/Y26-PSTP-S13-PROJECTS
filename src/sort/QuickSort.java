package sort;

import java.util.Random;

/** Quick sort with a random pivot and 3-way partitioning (handles many equal values well). */
public final class QuickSort {
    private static final Random RND = new Random(7);

    private QuickSort() { }

    public static void sort(int[] a) {
        quick(a, 0, a.length - 1);
    }

    private static void quick(int[] a, int lo, int hi) {
        while (lo < hi) {
            int pivot = a[lo + RND.nextInt(hi - lo + 1)];
            int lt = lo, i = lo, gt = hi;
            // after the loop: a[lo..lt-1] < pivot, a[lt..gt] == pivot, a[gt+1..hi] > pivot
            while (i <= gt) {
                if (a[i] < pivot) swap(a, lt++, i++);
                else if (a[i] > pivot) swap(a, i, gt--);
                else i++;
            }
            // recurse on the smaller part, loop on the bigger one (keeps the stack small)
            if (lt - lo < hi - gt) { quick(a, lo, lt - 1); lo = gt + 1; }
            else { quick(a, gt + 1, hi); hi = lt - 1; }
        }
    }

    private static void swap(int[] a, int i, int j) {
        int t = a[i]; a[i] = a[j]; a[j] = t;
    }
}
