package benchmark;

import analysis.*;
import recursion.CoverageSelector;
import recursion.Recursion;
import search.BinarySearch;
import sort.*;
import structures.*;

import java.util.Arrays;
import java.util.Random;

/** Checks that every optimized version gives the same answer as the brute-force one (edge cases included). */
public final class SelfTest {
    private static int passed, failed;

    private SelfTest() { }

    private static void check(String name, boolean ok) {
        if (ok) passed++;
        else { failed++; System.out.println("  FAIL: " + name); }
    }

    private static boolean same(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Math.abs(x[i] - y[i]) > 1e-9) return false;
        return true;
    }

    public static boolean runAll() {
        passed = failed = 0;
        Random r = new Random(123);

        for (int trial = 0; trial < 300; trial++) {
            int n = r.nextInt(31);                                   // 0..30, includes empty arrays
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = r.nextInt(21);        // small range => many duplicates
            int k = 1 + r.nextInt(8);

            check("moving average", same(MovingAverage.brute(a, k), MovingAverage.slidingWindow(a, k)));
            check("window max", Arrays.equals(SlidingWindowMax.brute(a, k), SlidingWindowMax.deque(a, k)));
            check("next worse", Arrays.equals(NextWorseAqi.brute(a), NextWorseAqi.stack(a)));

            if (n > 0) {
                PrefixSum ps = new PrefixSum(a);
                int l = r.nextInt(n), rr = l + r.nextInt(n - l);
                check("range average", Math.abs(ps.average(l, rr) - PrefixSum.averageBrute(a, l, rr)) < 1e-9);
                check("recursive sum", Recursion.sum(a, n) == Arrays.stream(a).asLongStream().sum());
                check("recursive max", Recursion.max(a, n) == Arrays.stream(a).max().getAsInt());
            }

            int[] expected = a.clone();
            Arrays.sort(expected);
            int[] m = a.clone(); MergeSort.sort(m);
            int[] q = a.clone(); QuickSort.sort(q);
            int[] c = a.clone(); CountingSort.sort(c, 20);
            int[] b = a.clone(); BubbleSort.sort(b);
            check("merge sort", Arrays.equals(m, expected));
            check("quick sort", Arrays.equals(q, expected));
            check("counting sort", Arrays.equals(c, expected));
            check("bubble sort", Arrays.equals(b, expected));

            int d = r.nextInt(10);
            int[] p1 = TwoPointers.pairWithDiffBrute(expected, d);
            int[] p2 = TwoPointers.pairWithDiff(expected, d);
            check("two pointers (exists)", (p1 == null) == (p2 == null));
            if (p2 != null) check("two pointers (valid)", p2[0] < p2[1] && expected[p2[1]] - expected[p2[0]] == d);

            int target = r.nextInt(23) - 1;
            int idx = BinarySearch.binary(expected, target);
            check("binary search", (idx == -1) == (BinarySearch.linear(expected, target) == -1)
                    && (idx == -1 || expected[idx] == target));
            int lb = 0; while (lb < n && expected[lb] < target) lb++;
            int ub = 0; while (ub < n && expected[ub] <= target) ub++;
            check("lower bound", BinarySearch.lowerBound(expected, target) == lb);
            check("upper bound", BinarySearch.upperBound(expected, target) == ub);
            check("recursive binary search", (Recursion.binarySearch(expected, target, 0, n - 1) == -1) == (idx == -1));

            int stations = 1 + r.nextInt(8);
            int[] backlog = new int[stations];
            for (int i = 0; i < stations; i++) backlog[i] = r.nextInt(40);
            int hours = r.nextInt(30);
            check("min rate", BinarySearch.minRate(backlog, hours) == BinarySearch.minRateBrute(backlog, hours));
        }

        // coverage by backtracking vs trying every subset
        for (int trial = 0; trial < 100; trial++) {
            int zones = 1 + r.nextInt(5), s = 1 + r.nextInt(8);
            int[] masks = new int[s];
            for (int i = 0; i < s; i++) masks[i] = r.nextInt(1 << zones);
            int full = (1 << zones) - 1, bestCount = -1;
            for (int sub = 0; sub < (1 << s); sub++) {
                int cov = 0;
                for (int i = 0; i < s; i++) if ((sub >> i & 1) == 1) cov |= masks[i];
                if (cov == full && (bestCount == -1 || Integer.bitCount(sub) < bestCount)) bestCount = Integer.bitCount(sub);
            }
            int[] got = CoverageSelector.minimumCover(masks, zones);
            check("coverage", (got == null) ? bestCount == -1 : got.length == bestCount);
        }

        // data structures
        IntStack st = new IntStack();
        for (int i = 0; i < 100; i++) st.push(i);
        boolean ok = true;
        for (int i = 99; i >= 0; i--) ok &= st.pop() == i;
        check("stack LIFO + growth", ok && st.isEmpty());

        IntDeque dq = new IntDeque();
        for (int i = 0; i < 50; i++) { dq.addLast(i); dq.addFirst(-i - 1); }
        check("deque ends", dq.peekFirst() == -50 && dq.peekLast() == 49 && dq.size() == 100);

        CircularQueue cq = new CircularQueue(3);
        for (int i = 1; i <= 5; i++) cq.offerOverwrite(i);
        check("circular queue keeps last 3", Arrays.equals(cq.snapshot(), new int[]{3, 4, 5}));

        SinglyLinkedList<Integer> ll = new SinglyLinkedList<>();
        for (int i = 1; i <= 5; i++) ll.addLast(i);
        ll.addFirst(0);
        ll.reverse();
        check("linked list reverse", ll.toList().equals(Arrays.asList(5, 4, 3, 2, 1, 0)) && ll.size() == 6);

        LinkedQueue<String> lq = new LinkedQueue<>();
        lq.enqueue("a"); lq.enqueue("b");
        check("linked queue FIFO", lq.dequeue().equals("a") && lq.dequeue().equals("b") && lq.isEmpty());

        // intervals, parser, memoization
        int[][] merged = IntervalMerger.merge(new int[][]{{8, 10}, {1, 3}, {2, 6}, {9, 12}});
        check("interval merge", Arrays.deepEquals(merged, new int[][]{{1, 6}, {8, 12}}));
        check("log parser valid", LogParser.parse("ST12,2026-12-07 10:30,PM2.5=142") != null);
        check("log parser invalid", LogParser.parse("ST12,bad,PM2.5=142") == null
                && LogParser.parse("ST12,2026-12-07 10:30,PM2.5=abc") == null
                && LogParser.parse("") == null && LogParser.parse(null) == null);
        check("memoized recursion", Recursion.waysNoNeighbours(10, new long[11]) == 144);

        System.out.println("Self-test finished: " + passed + " checks passed, " + failed + " failed.");
        return failed == 0;
    }
}
