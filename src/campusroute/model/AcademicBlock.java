package campusroute.model;

/** Building with classrooms and labs. */
public class AcademicBlock extends Place {

    public static final String TYPE = "Academic";

    public AcademicBlock(String id, String name, double x, double y) {
        super(id, name, x, y);
    }

    @Override
    public String getTypeName() {
        return TYPE;
    }
}
