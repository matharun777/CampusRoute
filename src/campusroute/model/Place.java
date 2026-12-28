package campusroute.model;

/**
 * A point on the campus map. Subclasses say what kind of place it is.
 * x and y are in metres from the top left corner of the map.
 */
public abstract class Place {

    private final String id;
    private final String name;
    private final double x;
    private final double y;

    protected Place(String id, String name, double x, double y) {
        this.id = id;
        this.name = name;
        this.x = x;
        this.y = y;
    }

    /** Shown in the legend and used as the keyword in map files. */
    public abstract String getTypeName();

    /** Junctions override this, because nobody walks "to" a crossing. */
    public boolean canVisit() {
        return true;
    }

    public double distanceTo(Place other) {
        return Math.hypot(x - other.x, y - other.y);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Place && ((Place) other).id.equals(id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return name;
    }
}
