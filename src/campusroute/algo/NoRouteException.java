package campusroute.algo;

import campusroute.model.Place;

public class NoRouteException extends Exception {

    private static final long serialVersionUID = 1L;

    public NoRouteException(Place from, Place to) {
        super("There is no open way from " + from.getName() + " to " + to.getName()
                + ". Allow stairs or open a closed path.");
    }
}
