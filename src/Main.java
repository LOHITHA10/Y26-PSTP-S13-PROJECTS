import analysis.*;
import benchmark.Benchmark;
import benchmark.SelfTest;
import data.DataGenerator;
import model.Reading;
import model.Station;
import recursion.CoverageSelector;
import recursion.Recursion;
import search.BinarySearch;
import sort.*;
import structures.*;

import java.util.*;

/** AirWatch: City AQI Monitor. Console menu that ties every module together. */
public class Main {
    private static final int ZONES = 8;
    private static final Scanner IN = new Scanner(System.in);

    private static Station[] stations;
    private static Reading[] readings;
    private static int[] aqi;

    public static void main(String[] args) {
        generate(10_000);
        System.out.println("=== AirWatch: City AQI Monitor ===");
        System.out.println("Loaded " + readings.length + " readings from " + stations.length + " stations.");

        while (true) {
            printMenu();
            int choice = askInt("Choose an option", 0);
            System.out.println();
            switch (choice) {
                case 0 -> { System.out.println("Goodbye!"); return; }
                case 1 -> generate(askInt("How many readings", 10_000));
                case 2 -> showSample();
                case 3 -> movingAverage();
                case 4 -> rangeAverage();
                case 5 -> pairWithDifference();
                case 6 -> readingsAboveThreshold();
                case 7 -> rankStations();
                case 8 -> windowMaximum();
                case 9 -> daysUntilWorse();
                case 10 -> stationCoverage();
                case 11 -> parseLog();
                case 12 -> processingRate();
                case 13 -> stationHistory();
                case 14 -> alertDispatch();
                case 15 -> recentBuffer();
                case 16 -> mergeAlertPeriods();
                case 17 -> Benchmark.runAll();
                case 18 -> SelfTest.runAll();
                case 19 -> recursionDemo();
                default -> System.out.println("Please choose a number from the menu.");
            }
        }
    }

    // ------------------------------------------------------------------ menu and input helpers

    private static void printMenu() {
        System.out.println();
        System.out.println("--------------------------- MENU ---------------------------");
        System.out.println(" 1  Generate new data                  (data layer)");
        System.out.println(" 2  Show sample readings and category counts   (HashMap)");
        System.out.println(" 3  Moving average of last k readings          (sliding window)");
        System.out.println(" 4  Average AQI between two readings           (prefix sums)");
        System.out.println(" 5  Find two readings with a given AQI gap     (two pointers)");
        System.out.println(" 6  Readings above an AQI threshold            (binary search)");
        System.out.println(" 7  Rank stations by pollution                 (merge sort + comparator)");
        System.out.println(" 8  Highest AQI in every window of k           (monotonic deque)");
        System.out.println(" 9  Readings until a worse AQI appears         (monotonic stack)");
        System.out.println("10  Fewest stations covering all zones         (backtracking)");
        System.out.println("11  Parse a log line                           (strings)");
        System.out.println("12  Minimum processing rate for a deadline     (binary search on answer)");
        System.out.println("13  Reading history of a station               (linked list)");
        System.out.println("14  Dispatch severe-AQI alerts                 (queue)");
        System.out.println("15  Last 5 readings buffer                     (circular queue)");
        System.out.println("16  Merge overlapping alert periods            (sort + intervals)");
        System.out.println("17  Benchmark: brute force vs optimized        (complexity)");
        System.out.println("18  Self-test (checks all algorithms)");
        System.out.println("19  Recursion demo                             (recursion, memoization)");
        System.out.println(" 0  Exit");
    }

    private static String askLine(String prompt, String def) {
        System.out.print(prompt + " [" + def + "]: ");
        if (!IN.hasNextLine()) return def;
        String s = IN.nextLine().trim();
        return s.isEmpty() ? def : s;
    }

    private static int askInt(String prompt, int def) {
        String s = askLine(prompt, String.valueOf(def));
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            System.out.println("Not a number, using " + def);
            return def;
        }
    }

    private static double ms(Runnable r) {
        r.run();                                   // warm-up run so the timing is fair
        long t0 = System.nanoTime();
        r.run();
        return (System.nanoTime() - t0) / 1e6;
    }

    private static long sink;   // keeps timed work from being optimized away

    private static int[] sortedAqi() {
        int[] copy = aqi.clone();
        CountingSort.sort(copy, 500);          // AQI is always 0..500
        return copy;
    }

    // ------------------------------------------------------------------ features

    private static void generate(int n) {
        if (n < 1) { System.out.println("Need at least 1 reading."); return; }
        stations = DataGenerator.generateStations(20, ZONES, 42);
        readings = DataGenerator.generateReadings(n, stations, 99);
        aqi = DataGenerator.aqiArray(readings);
        System.out.println("Generated " + n + " readings from " + stations.length + " stations.");
    }

    private static void showSample() {
        for (int i = 0; i < Math.min(8, readings.length); i++) System.out.println(readings[i]);
        System.out.println("\nReadings per CPCB category:");
        CategoryCounter.count(readings).forEach((cat, c) -> System.out.printf("  %-13s %d%n", cat, c));
    }

    private static void movingAverage() {
        int k = askInt("Window size k", 5);
        if (k < 1 || k > aqi.length) { System.out.println("k must be between 1 and " + aqi.length); return; }
        double[] avg = MovingAverage.slidingWindow(aqi, k);
        for (int i = 0; i < Math.min(5, avg.length); i++)
            System.out.printf("Readings %d..%d: average AQI = %.2f%n", i, i + k - 1, avg[i]);
        double brute = ms(() -> sink += (long) MovingAverage.brute(aqi, k)[0]);
        double fast = ms(() -> sink += (long) MovingAverage.slidingWindow(aqi, k)[0]);
        System.out.printf("Time: brute force %.3f ms (O(n*k)), sliding window %.3f ms (O(n))%n", brute, fast);
    }

    private static void rangeAverage() {
        int l = askInt("From reading number", 0);
        int r = askInt("To reading number", Math.min(99, aqi.length - 1));
        if (l < 0 || r >= aqi.length || l > r) { System.out.println("Range must be inside 0.." + (aqi.length - 1)); return; }
        PrefixSum ps = new PrefixSum(aqi);
        System.out.printf("Average AQI from %s to %s = %.2f%n", readings[l].timeLabel(), readings[r].timeLabel(), ps.average(l, r));
        System.out.printf("(brute force check: %.2f)%n", PrefixSum.averageBrute(aqi, l, r));
    }

    private static void pairWithDifference() {
        int d = askInt("AQI difference to look for", 25);
        if (d < 0) { System.out.println("Difference must be 0 or more."); return; }
        int[] sorted = sortedAqi();
        int[] p = TwoPointers.pairWithDiff(sorted, d);
        if (p == null) System.out.println("No two readings differ by exactly " + d);
        else System.out.println("Found readings with AQI " + sorted[p[0]] + " and " + sorted[p[1]] + " (difference " + d + ")");
        int small = Math.min(sorted.length, 5000);
        int[] part = Arrays.copyOf(sorted, small);
        double brute = ms(() -> sink += TwoPointers.pairWithDiffBrute(part, 1000) == null ? 1 : 0);   // worst case: no pair
        double fast = ms(() -> sink += TwoPointers.pairWithDiff(part, 1000) == null ? 1 : 0);
        System.out.printf("Worst-case time on %d values: brute force %.3f ms (O(n^2)), two pointers %.3f ms (O(n))%n", small, brute, fast);
    }

    private static void readingsAboveThreshold() {
        int t = askInt("AQI threshold", 200);
        int[] sorted = sortedAqi();
        int idx = BinarySearch.firstAbove(sorted, t);
        System.out.println("Readings with AQI above " + t + ": " + (sorted.length - idx) + " of " + sorted.length);
        if (idx < sorted.length) System.out.println("Lowest AQI above the threshold: " + sorted[idx]);
        int target = askInt("Look for a reading with exactly this AQI", sorted[sorted.length / 2]);
        int first = BinarySearch.firstOccurrence(sorted, target), last = BinarySearch.lastOccurrence(sorted, target);
        if (first == -1) System.out.println("No reading has AQI " + target);
        else System.out.println("AQI " + target + " appears " + (last - first + 1) + " times (positions " + first + " to " + last + " in sorted order)");
    }

    private static void rankStations() {
        StationRanking.StationAqi[] ranked = StationRanking.rank(stations, readings);
        System.out.println("Stations ranked by average AQI (worst first):");
        for (int i = 0; i < Math.min(10, ranked.length); i++)
            System.out.printf("%2d. %-12s average AQI %.1f (%s)%n", i + 1, ranked[i].station().getName(),
                    ranked[i].avgAqi(), model.AqiCalculator.category((int) Math.round(ranked[i].avgAqi())));
        int k = askInt("Show the k-th most polluted station, k", 3);
        if (k < 1 || k > ranked.length) { System.out.println("k must be 1.." + ranked.length); return; }
        StationRanking.StationAqi s = StationRanking.kthMostPolluted(ranked, k);
        System.out.printf("#%d is %s with average AQI %.1f%n", k, s.station().getName(), s.avgAqi());
    }

    private static void windowMaximum() {
        int k = askInt("Window size k", 10);
        if (k < 1 || k > aqi.length) { System.out.println("k must be between 1 and " + aqi.length); return; }
        int[] mx = SlidingWindowMax.deque(aqi, k);
        System.out.print("Highest AQI in the first windows: ");
        for (int i = 0; i < Math.min(10, mx.length); i++) System.out.print(mx[i] + " ");
        System.out.println();
        double brute = ms(() -> sink += SlidingWindowMax.brute(aqi, k)[0]);
        double fast = ms(() -> sink += SlidingWindowMax.deque(aqi, k)[0]);
        System.out.printf("Time: brute force %.3f ms (O(n*k)), monotonic deque %.3f ms (O(n))%n", brute, fast);
    }

    private static void daysUntilWorse() {
        int[] res = NextWorseAqi.stack(aqi);
        System.out.println("For the first 10 readings, how many readings later a worse AQI appears (0 = never):");
        for (int i = 0; i < Math.min(10, res.length); i++)
            System.out.printf("  reading %d: AQI %d -> %d%n", i, aqi[i], res[i]);
    }

    private static void stationCoverage() {
        int[] masks = new int[stations.length];
        for (int i = 0; i < masks.length; i++) masks[i] = stations[i].getCoverMask();
        System.out.println("The city has " + ZONES + " zones (0.." + (ZONES - 1) + "). Each station covers:");
        for (Station s : stations) System.out.println("  " + s + " -> zones " + zonesOf(s.getCoverMask()));
        int[] pick = CoverageSelector.minimumCover(masks, ZONES);
        if (pick == null) { System.out.println("The stations together do not cover every zone."); return; }
        System.out.println("\nFewest stations that cover every zone: " + pick.length);
        for (int i : pick) System.out.println("  " + stations[i] + " -> zones " + zonesOf(masks[i]));
    }

    private static List<Integer> zonesOf(int mask) {
        List<Integer> z = new ArrayList<>();
        for (int i = 0; i < ZONES; i++) if ((mask >> i & 1) == 1) z.add(i);
        return z;
    }

    private static void parseLog() {
        String line = askLine("Log line", "ST12,2026-12-07 10:30,PM2.5=142");
        LogParser.ParsedLog p = LogParser.parse(line);
        if (p == null) System.out.println("Invalid log line. Expected: ST12,2026-12-07 10:30,PM2.5=142");
        else System.out.println("Station=" + p.stationId() + ", time=" + p.timestamp() + ", pollutant=" + p.pollutant() + ", value=" + p.value());
    }

    private static void processingRate() {
        Map<String, Integer> index = new HashMap<>();
        for (int i = 0; i < stations.length; i++) index.put(stations[i].getId(), i);
        int[] backlog = new int[stations.length];
        for (Reading r : readings) backlog[index.get(r.getStationId())]++;
        int hours = askInt("Deadline in hours (at least " + stations.length + ")", stations.length * 2);
        int rate = BinarySearch.minRate(backlog, hours);
        if (rate == -1) System.out.println("Impossible: each station needs at least 1 hour.");
        else {
            System.out.println("Each station has about " + readings.length / stations.length + " unprocessed readings.");
            System.out.println("Minimum rate to finish within " + hours + " hours: " + rate + " readings per hour per station");
            System.out.println("(brute force check: " + BinarySearch.minRateBrute(backlog, hours) + ")");
        }
    }

    private static void stationHistory() {
        String id = askLine("Station id", "ST01").toUpperCase();
        SinglyLinkedList<Reading> history = new SinglyLinkedList<>();
        for (Reading r : readings) if (r.getStationId().equals(id)) history.addLast(r);
        if (history.isEmpty()) { System.out.println("No readings for " + id); return; }
        System.out.println(id + " has " + history.size() + " readings. The latest 5:");
        for (Reading r : history.lastN(5)) System.out.println("  " + r);
    }

    private static void alertDispatch() {
        LinkedQueue<String> alerts = new LinkedQueue<>();
        for (Reading r : readings)
            if (r.getAqi() > 300) alerts.enqueue("ALERT " + r.getStationId() + " at " + r.timeLabel() + ": AQI " + r.getAqi() + " (" + r.getCategory() + ")");
        System.out.println(alerts.size() + " severe alerts are waiting. Dispatching the first 5 in order:");
        for (int i = 0; i < 5 && !alerts.isEmpty(); i++) System.out.println("  " + alerts.dequeue());
        System.out.println(alerts.size() + " alerts remain in the queue.");
    }

    private static void recentBuffer() {
        CircularQueue buffer = new CircularQueue(5);
        for (int i = 0; i < readings.length; i++) buffer.offerOverwrite(i);
        System.out.println("The buffer only keeps the 5 newest readings:");
        for (int i : buffer.snapshot()) System.out.println("  " + readings[i]);
    }

    private static void mergeAlertPeriods() {
        int[][] periods = {{8, 10}, {1, 3}, {2, 6}, {15, 18}, {9, 12}};
        System.out.println("Alert periods (hour ranges): " + Arrays.deepToString(periods));
        System.out.println("After merging overlaps:      " + Arrays.deepToString(IntervalMerger.merge(periods)));
    }

    private static void recursionDemo() {
        int n = Math.min(aqi.length, 1000);       // keep recursion depth safe
        System.out.println("Recursive sum of the first " + n + " AQI values: " + Recursion.sum(aqi, n));
        System.out.println("Recursive maximum of the first " + n + " AQI values: " + Recursion.max(aqi, n));
        int[] sorted = Arrays.copyOf(sortedAqi(), aqi.length);
        System.out.println("Recursive binary search for AQI 100 in sorted data: index " + Recursion.binarySearch(sorted, 100, 0, sorted.length - 1));
        System.out.println("Ways to place sensors on 30 positions with no two side by side (memoized): "
                + Recursion.waysNoNeighbours(30, new long[31]));
    }
}
