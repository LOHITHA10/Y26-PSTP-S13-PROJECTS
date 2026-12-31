package analysis;

import model.AqiCalculator;
import model.Reading;

import java.util.LinkedHashMap;
import java.util.Map;

/** Counts readings in every AQI category. Module 3: HashMap. */
public final class CategoryCounter {
    private CategoryCounter() { }

    public static Map<String, Integer> count(Reading[] readings) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String c : AqiCalculator.CATEGORIES) counts.put(c, 0);
        for (Reading r : readings) counts.merge(r.getCategory(), 1, Integer::sum);
        return counts;
    }
}
