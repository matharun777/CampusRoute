package campusroute.model;

/** A bend or crossing. Routes pass through it but nobody starts or ends there. */
public class Junction extends Place {

    public static final String TYPE = "Junction";

    public Junction(String id, String name, double x, double y) {
        super(id, name, x, y);
    }

    @Override
    public String getTypeName() {
        return TYPE;
    }

    @Override
    public boolean canVisit() {
        return false;
    }
}
