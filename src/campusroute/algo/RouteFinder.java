package campusroute.algo;

import campusroute.model.CampusMap;
import campusroute.model.Place;

/** One way of finding a route. The window only knows this interface, not the algorithms. */
public interface RouteFinder {

    String getName();

    Route find(CampusMap map, Place from, Place to, RouteOptions options) throws NoRouteException;
}
