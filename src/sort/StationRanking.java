package sort;

import model.Reading;
import model.Station;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Ranks stations from most to least polluted. Module 5: merge sort with a Comparator. */
public final class StationRanking {
    private StationRanking() { }

    public record StationAqi(Station station, double avgAqi) { }

    /** Highest average AQI first; if equal, alphabetical by station name. */
    public static final Comparator<StationAqi> BY_AQI_THEN_NAME =
            Comparator.comparingDouble(StationAqi::avgAqi).reversed()
                    .thenComparing(s -> s.station().getName());

    public static StationAqi[] rank(Station[] stations, Reading[] readings) {
        Map<String, double[]> acc = new HashMap<>();           // id -> {sum, count}
        for (Reading r : readings) {
            double[] v = acc.computeIfAbsent(r.getStationId(), k -> new double[2]);
            v[0] += r.getAqi();
            v[1]++;
        }
        List<StationAqi> list = new ArrayList<>();
        for (Station s : stations) {
            double[] v = acc.get(s.getId());
            if (v != null && v[1] > 0) list.add(new StationAqi(s, v[0] / v[1]));
        }
        StationAqi[] arr = list.toArray(new StationAqi[0]);
        MergeSort.sort(arr, BY_AQI_THEN_NAME);
        return arr;
    }

    /** k-th most polluted station (k = 1 is the worst). */
    public static StationAqi kthMostPolluted(StationAqi[] ranked, int k) {
        if (k < 1 || k > ranked.length) throw new IllegalArgumentException("k must be 1.." + ranked.length);
        return ranked[k - 1];
    }
}
