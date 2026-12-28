package campusroute.algo;

import campusroute.model.Path;
import campusroute.model.PathType;

/** What the user allows on the way. */
public class RouteOptions {

    private final boolean avoidStairs;

    public RouteOptions(boolean avoidStairs) {
        this.avoidStairs = avoidStairs;
    }

    public boolean allows(Path path) {
        if (path.isClosed()) {
            return false;
        }
        return !(avoidStairs && path.getType() == PathType.STAIRS);
    }
}
