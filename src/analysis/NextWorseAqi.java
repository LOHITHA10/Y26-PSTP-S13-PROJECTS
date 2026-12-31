package analysis;

import structures.IntStack;

/** For each reading: how many readings later does a WORSE (higher) AQI appear? Module 6: monotonic stack. */
public final class NextWorseAqi {
    private NextWorseAqi() { }

    /** Brute force: look ahead from every reading. O(n^2). 0 means no worse reading later. */
    public static int[] brute(int[] a) {
        int n = a.length;
        int[] out = new int[n];
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++)
                if (a[j] > a[i]) { out[i] = j - i; break; }
        return out;
    }

    /** Monotonic stack of indexes still waiting for a worse reading. O(n). */
    public static int[] stack(int[] a) {
        int n = a.length;
        int[] out = new int[n];
        IntStack st = new IntStack();
        for (int i = 0; i < n; i++) {
            while (!st.isEmpty() && a[st.peek()] < a[i]) {
                int idx = st.pop();
                out[idx] = i - idx;
            }
            st.push(i);
        }
        return out;
    }
}
