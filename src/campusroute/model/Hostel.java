package campusroute.model;

public class Hostel extends Place {

    public static final String TYPE = "Hostel";

    public Hostel(String id, String name, double x, double y) {
        super(id, name, x, y);
    }

    @Override
    public String getTypeName() {
        return TYPE;
    }
}
