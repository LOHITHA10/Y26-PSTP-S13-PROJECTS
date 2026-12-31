package model;

/** A monitoring station. coverMask says which city zones its sensors cover (bit i = zone i). */
public class Station {
    private final String id;
    private final String name;
    private final int coverMask;

    public Station(String id, String name, int coverMask) {
        this.id = id;
        this.name = name;
        this.coverMask = coverMask;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getCoverMask() { return coverMask; }

    @Override
    public String toString() { return id + " (" + name + ")"; }
}
