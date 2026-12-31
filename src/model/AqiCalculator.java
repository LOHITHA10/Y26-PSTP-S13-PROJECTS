package model;

/**
 * Computes the Air Quality Index (AQI) from pollutant concentrations.
 *
 * Uses a simplified version of the CPCB (Central Pollution Control Board) method:
 * each pollutant gets a "sub-index" by linear interpolation between breakpoints,
 * and the station AQI is the MAXIMUM of the sub-indices.
 */
public final class AqiCalculator {

    public static final String[] CATEGORIES =
            {"Good", "Satisfactory", "Moderate", "Poor", "Very Poor", "Severe"};

    // Each row: {concentration low, concentration high, index low, index high}
    private static final double[][] PM25 = {
            {0, 30, 0, 50}, {30, 60, 50, 100}, {60, 90, 100, 200},
            {90, 120, 200, 300}, {120, 250, 300, 400}, {250, 380, 400, 500}};

    private static final double[][] PM10 = {
            {0, 50, 0, 50}, {50, 100, 50, 100}, {100, 250, 100, 200},
            {250, 350, 200, 300}, {350, 430, 300, 400}, {430, 510, 400, 500}};

    private AqiCalculator() { }

    private static double subIndex(double c, double[][] table) {
        if (c <= 0) return 0;
        for (double[] row : table) {
            if (c <= row[1]) {
                return row[2] + (row[3] - row[2]) * (c - row[0]) / (row[1] - row[0]);
            }
        }
        return 500; // above the last breakpoint: cap at 500
    }

    public static int aqi(double pm25, double pm10) {
        double s = Math.max(subIndex(pm25, PM25), subIndex(pm10, PM10));
        return (int) Math.round(s);
    }

    public static String category(int aqi) {
        if (aqi <= 50) return CATEGORIES[0];
        if (aqi <= 100) return CATEGORIES[1];
        if (aqi <= 200) return CATEGORIES[2];
        if (aqi <= 300) return CATEGORIES[3];
        if (aqi <= 400) return CATEGORIES[4];
        return CATEGORIES[5];
    }
}
