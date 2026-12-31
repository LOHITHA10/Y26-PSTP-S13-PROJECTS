package analysis;

/** Parses log lines such as "ST12,2026-12-07 10:30,PM2.5=142". Module 3: strings. */
public final class LogParser {
    private LogParser() { }

    public record ParsedLog(String stationId, String timestamp, String pollutant, double value) { }

    /** Returns the parsed line, or null if the line is not valid. */
    public static ParsedLog parse(String line) {
        if (line == null) return null;
        String[] parts = line.trim().split(",");
        if (parts.length != 3) return null;

        String station = parts[0].trim();
        String time = parts[1].trim();
        if (!station.matches("ST\\d+")) return null;
        if (!time.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}")) return null;

        String[] reading = parts[2].trim().split("=");
        if (reading.length != 2) return null;
        String pollutant = reading[0].trim();
        if (!pollutant.matches("[A-Za-z0-9.]+")) return null;

        double value;
        try {
            value = Double.parseDouble(reading[1].trim());
        } catch (NumberFormatException e) {
            return null;
        }
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0) return null;
        return new ParsedLog(station, time, pollutant, value);
    }
}
