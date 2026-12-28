package campusroute.model;

/** An edge of the campus graph: a straight piece of road, walkway or stairs. */
public class Path {

    private final Place a;
    private final Place b;
    private final PathType type;
    private boolean closed;

    Path(Place a, Place b, PathType type) {
        this.a = a;
        this.b = b;
        this.type = type;
    }

    /** Given one end, returns the other one. */
    public Place otherEnd(Place end) {
        if (end.equals(a)) {
            return b;
        }
        if (end.equals(b)) {
            return a;
        }
        throw new IllegalArgumentException(end + " is not on this path");
    }

    /** Length in metres. */
    public double getLength() {
        return a.distanceTo(b);
    }

    /** Walking time in minutes. */
    public double getMinutes() {
        return getLength() / type.getMetresPerMinute();
    }

    public Place getA() {
        return a;
    }

    public Place getB() {
        return b;
    }

    public PathType getType() {
        return type;
    }

    public boolean isClosed() {
        return closed;
    }

    public void setClosed(boolean closed) {
        this.closed = closed;
    }
}
