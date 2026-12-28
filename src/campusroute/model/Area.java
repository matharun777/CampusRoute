package campusroute.model;

/** A lawn, sports ground or pond. Only drawn on the map, not used for routes. */
public class Area {

    public enum Kind { LAWN, GROUND, WATER }

    private final Kind kind;
    private final String name;
    private final double x;
    private final double y;
    private final double width;
    private final double height;

    public Area(Kind kind, String name, double x, double y, double width, double height) {
        this.kind = kind;
        this.name = name;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public Kind getKind() {
        return kind;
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

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }
}
