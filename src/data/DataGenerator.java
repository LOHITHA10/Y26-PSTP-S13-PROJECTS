package data;

import model.Reading;
import model.Station;

import java.util.Random;

/** Creates sample stations and pollution readings (a fixed seed gives repeatable data). */
public final class DataGenerator {

    private DataGenerator() { }

    public static Station[] generateStations(int count, int zones, long seed) {
        Random r = new Random(seed);
        Station[] stations = new Station[count];
        for (int i = 0; i < count; i++) {
            int mask = 0;
            int zonesCovered = 1 + r.nextInt(3);          // each station covers 1 to 3 zones
            for (int z = 0; z < zonesCovered; z++) mask |= 1 << r.nextInt(zones);
            stations[i] = new Station(String.format("ST%02d", i + 1),
                    String.format("Station %02d", i + 1), mask);
        }
        return stations;
    }

    /** Readings in time order (one every 5 minutes) from randomly chosen stations. */
    public static Reading[] generateReadings(int n, Station[] stations, long seed) {
        Random r = new Random(seed);
        double[] base = new double[stations.length];       // typical PM2.5 level of each station
        for (int i = 0; i < base.length; i++) base[i] = 15 + r.nextDouble() * 100;

        Reading[] readings = new Reading[n];
        for (int i = 0; i < n; i++) {
            int s = r.nextInt(stations.length);
            double pm25 = Math.max(1, base[s] + r.nextGaussian() * 12);
            if (r.nextDouble() < 0.03) pm25 *= 2 + 2 * r.nextDouble();   // occasional pollution spike
            double pm10 = pm25 * (1.3 + 0.5 * r.nextDouble());
            readings[i] = new Reading(stations[s].getId(), i * 5, pm25, pm10);
        }
        return readings;
    }

    /** Copies the AQI of every reading into an int array (most algorithms work on this). */
    public static int[] aqiArray(Reading[] readings) {
        int[] a = new int[readings.length];
        for (int i = 0; i < a.length; i++) a[i] = readings[i].getAqi();
        return a;
    }
}
