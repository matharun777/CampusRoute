package campusroute.io;

/** A mistake in a map file. The line number helps to find it. */
public class MapFormatException extends Exception {

    private static final long serialVersionUID = 1L;

    public MapFormatException(int line, String problem) {
        super("Line " + line + ": " + problem);
    }
}
