package sort;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Merges overlapping alert periods, e.g. [1,3] and [2,6] become [1,6]. Sort first, then sweep. */
public final class IntervalMerger {
    private IntervalMerger() { }

    public static int[][] merge(int[][] intervals) {
        if (intervals.length == 0) return new int[0][];
        int[][] sorted = intervals.clone();
        MergeSort.sort(sorted, Comparator.comparingInt((int[] x) -> x[0]));

        List<int[]> out = new ArrayList<>();
        int[] cur = sorted[0].clone();
        for (int i = 1; i < sorted.length; i++) {
            if (sorted[i][0] <= cur[1]) cur[1] = Math.max(cur[1], sorted[i][1]);   // overlap
            else { out.add(cur); cur = sorted[i].clone(); }
        }
        out.add(cur);
        return out.toArray(new int[0][]);
    }
}
