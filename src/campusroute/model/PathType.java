package campusroute.model;

/** Kind of path, with the walking speed we assume on it. */
public enum PathType {
    ROAD("Road", 75),
    WALKWAY("Walkway", 75),
    STAIRS("Stairs", 40);

    private final String label;
    private final double metresPerMinute;

    PathType(String label, double metresPerMinute) {
        this.label = label;
        this.metresPerMinute = metresPerMinute;
    }

    public String getLabel() {
        return label;
    }

    public double getMetresPerMinute() {
        return metresPerMinute;
    }
}
