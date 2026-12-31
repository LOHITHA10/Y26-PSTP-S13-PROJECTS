package model;

/** One pollution reading taken by a monitoring station. */
public class Reading {
    private final String stationId;
    private final int minute;      // minutes since monitoring started
    private final double pm25;
    private final double pm10;
    private final int aqi;
    private final String category;

    public Reading(String stationId, int minute, double pm25, double pm10) {
        this.stationId = stationId;
        this.minute = minute;
        this.pm25 = pm25;
        this.pm10 = pm10;
        this.aqi = AqiCalculator.aqi(pm25, pm10);
        this.category = AqiCalculator.category(aqi);
    }

    public String getStationId() { return stationId; }
    public int getMinute() { return minute; }
    public double getPm25() { return pm25; }
    public double getPm10() { return pm10; }
    public int getAqi() { return aqi; }
    public String getCategory() { return category; }

    /** Human readable time such as "Day 1 10:30". */
    public String timeLabel() {
        int day = minute / 1440 + 1;
        int hh = (minute % 1440) / 60;
        int mm = minute % 60;
        return String.format("Day %d %02d:%02d", day, hh, mm);
    }

    @Override
    public String toString() {
        return String.format("%s | %-11s | PM2.5=%6.1f PM10=%6.1f | AQI=%3d (%s)",
                stationId, timeLabel(), pm25, pm10, aqi, category);
    }
}
