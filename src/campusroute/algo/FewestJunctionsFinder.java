package campusroute.algo;

import campusroute.model.CampusMap;
import campusroute.model.Path;
import campusroute.model.Place;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * Breadth-first search. Passes the fewest junctions but ignores the length, so
 * the route is easy to remember and sometimes longer. O(V + E)
 */
public class FewestJunctionsFinder implements RouteFinder {

    @Override
    public String getName() {
        return "BFS";
    }

    @Override
    public Route find(CampusMap map, Place from, Place to, RouteOptions options)
            throws NoRouteException {
        Map<Place, Path> cameBy = new HashMap<>();
        Set<Place> seen = new HashSet<>();
        Queue<Place> queue = new ArrayDeque<>();
        queue.add(from);
        seen.add(from);
        int checked = 0;

        while (!queue.isEmpty()) {
            Place current = queue.remove();
            checked++;
            if (current.equals(to)) {
                return Route.trace(from, to, cameBy, checked);
            }
            for (Path path : map.pathsFrom(current)) {
                Place next = path.otherEnd(current);
                if (options.allows(path) && seen.add(next)) {
                    cameBy.put(next, path);
                    queue.add(next);
                }
            }
        }
        throw new NoRouteException(from, to);
    }
}
