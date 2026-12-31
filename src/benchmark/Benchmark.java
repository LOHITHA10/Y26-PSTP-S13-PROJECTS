package benchmark;

import analysis.*;
import search.BinarySearch;
import sort.*;

import java.util.Arrays;
import java.util.Random;

/** Module 1: times the brute-force and the optimized version of each feature. */
public final class Benchmark {
    private static long sink;      // stops the JVM from throwing away work whose result is unused

    private Benchmark() { }

    private static double timeMs(Runnable task) {
        task.run();                                  // warm-up run
        double best = Double.MAX_VALUE;
        for (int i = 0; i < 3; i++) {                // best of 3 runs
            long t0 = System.nanoTime();
            task.run();
            best = Math.min(best, (System.nanoTime() - t0) / 1e6);
        }
        return best;
    }

    private static void row(String feature, int n, Runnable brute, Runnable optimized) {
        double b = timeMs(brute);
        double o = timeMs(optimized);
        System.out.printf("%-30s %9d %13.3f %13.3f %9.1fx%n", feature, n, b, o, b / Math.max(o, 0.001));
    }

    private static int[] randomAqi(int n, long seed) {
        Random r = new Random(seed);
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = r.nextInt(501);
        return a;
    }

    /** AQI that only ever falls: no worse reading ever appears, so brute force scans to the end every time. */
    private static int[] fallingAqi(int n) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = 500 - (int) ((long) i * 500 / n);
        return a;
    }

    public static void runAll() {
        System.out.println();
        System.out.printf("%-30s %9s %13s %13s %10s%n", "Feature", "n", "Brute (ms)", "Optimized (ms)", "Speed-up");
        System.out.println("-".repeat(80));

        int k = 500;
        for (int n : new int[]{1_000, 10_000, 100_000}) {
            int[] a = randomAqi(n, 1);
            row("Moving average (k=500)", n,
                    () -> sink += (long) MovingAverage.brute(a, k)[0],
                    () -> sink += (long) MovingAverage.slidingWindow(a, k)[0]);

            Random r = new Random(2);
            int q = 2000;
            int[][] ranges = new int[q][2];
            for (int i = 0; i < q; i++) {
                int x = r.nextInt(n), y = r.nextInt(n);
                ranges[i][0] = Math.min(x, y);
                ranges[i][1] = Math.max(x, y);
            }
            row("Range average (2000 queries)", n,
                    () -> { double s = 0; for (int[] rg : ranges) s += PrefixSum.averageBrute(a, rg[0], rg[1]); sink += (long) s; },
                    () -> { PrefixSum ps = new PrefixSum(a); double s = 0; for (int[] rg : ranges) s += ps.average(rg[0], rg[1]); sink += (long) s; });

            row("Window maximum (k=500)", n,
                    () -> sink += SlidingWindowMax.brute(a, k)[0],
                    () -> sink += SlidingWindowMax.deque(a, k)[0]);

            int[] falling = fallingAqi(Math.min(n, 20_000));     // worst case for brute force
            row("Days until worse (falling)", falling.length,
                    () -> sink += NextWorseAqi.brute(falling)[0],
                    () -> sink += NextWorseAqi.stack(falling)[0]);

            int[] sorted = a.clone();
            CountingSort.sort(sorted, 500);
            int[] targets = randomAqi(5000, 3);
            row("Search (5000 lookups)", n,
                    () -> { long s = 0; for (int t : targets) s += BinarySearch.linear(sorted, t); sink += s; },
                    () -> { long s = 0; for (int t : targets) s += BinarySearch.binary(sorted, t); sink += s; });
        }

        System.out.println("-".repeat(80));
        for (int n : new int[]{1_000, 5_000, 20_000}) {
            int[] a = randomAqi(n, 4);
            row("Sort: bubble vs merge", n,
                    () -> { int[] c = a.clone(); BubbleSort.sort(c); sink += c[0]; },
                    () -> { int[] c = a.clone(); MergeSort.sort(c); sink += c[0]; });
            row("Sort: bubble vs quick", n,
                    () -> { int[] c = a.clone(); BubbleSort.sort(c); sink += c[0]; },
                    () -> { int[] c = a.clone(); QuickSort.sort(c); sink += c[0]; });
            row("Sort: bubble vs counting", n,
                    () -> { int[] c = a.clone(); BubbleSort.sort(c); sink += c[0]; },
                    () -> { int[] c = a.clone(); CountingSort.sort(c, 500); sink += c[0]; });
        }
        System.out.println("-".repeat(80));
        System.out.println("(Days-until-worse uses falling AQI = worst case for brute force, limited to 20,000 readings because it is O(n^2).)");
        System.out.println("(checksum: " + sink + ")");
    }
}
