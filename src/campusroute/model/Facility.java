package campusroute.model;

/** Library, canteen, health centre and other common places. */
public class Facility extends Place {

    public static final String TYPE = "Facility";

    public Facility(String id, String name, double x, double y) {
        super(id, name, x, y);
    }

    @Override
    public String getTypeName() {
        return TYPE;
    }
}
