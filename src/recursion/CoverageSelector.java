package recursion;

/**
 * Backtracking: choose the FEWEST stations so that every city zone is covered.
 * For each station we try "include it", then undo that choice and try "skip it".
 */
public class CoverageSelector {
    private final int[] masks;
    private final int full;
    private final boolean[] current;
    private boolean[] bestChoice;
    private int best;

    private CoverageSelector(int[] masks, int zones) {
        this.masks = masks;
        this.full = (1 << zones) - 1;
        this.current = new boolean[masks.length];
        this.best = masks.length + 1;
    }

    /** Returns the chosen station indexes, or null if the zones cannot all be covered. */
    public static int[] minimumCover(int[] masks, int zones) {
        CoverageSelector s = new CoverageSelector(masks, zones);
        s.solve(0, 0, 0);
        if (s.bestChoice == null) return null;
        int[] out = new int[s.best];
        int k = 0;
        for (int i = 0; i < s.bestChoice.length; i++) if (s.bestChoice[i]) out[k++] = i;
        return out;
    }

    private void solve(int idx, int covered, int count) {
        if (count >= best) return;                  // cannot beat the best answer: stop (pruning)
        if (covered == full) {                      // all zones covered
            best = count;
            bestChoice = current.clone();
            return;
        }
        if (idx == masks.length) return;            // no stations left

        current[idx] = true;                        // choice 1: include this station
        solve(idx + 1, covered | masks[idx], count + 1);
        current[idx] = false;                       // backtrack (undo)

        solve(idx + 1, covered, count);             // choice 2: skip this station
    }
}
