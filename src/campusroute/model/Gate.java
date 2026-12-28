package campusroute.model;

public class Gate extends Place {

    public static final String TYPE = "Gate";

    public Gate(String id, String name, double x, double y) {
        super(id, name, x, y);
    }

    @Override
    public String getTypeName() {
        return TYPE;
    }
}
