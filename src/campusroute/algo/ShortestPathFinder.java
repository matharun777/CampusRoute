package campusroute.algo;

import campusroute.ds.MinHeap;
import campusroute.model.CampusMap;
import campusroute.model.Path;
import campusroute.model.Place;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Common part of Dijkstra's algorithm and A*. Both always continue from the place
 * with the smallest (distance so far + estimate of the distance left). The only
 * difference is the estimate, so that is the method the subclasses fill in.
 *
 * Time: O((V + E) log V) with the binary heap.
 */
abstract class ShortestPathFinder implements RouteFinder {

    private static class Entry {
        final Place place;
        final double priority;

        Entry(Place place, double priority) {
            this.place = place;
            this.priority = priority;
        }
    }

    /** Must never be more than the real distance, otherwise the route may not be the shortest. */
    protected abstract double estimate(Place from, Place to);

    @Override
    public Route find(CampusMap map, Place from, Place to, RouteOptions options)
            throws NoRouteException {
        Map<Place, Double> distance = new HashMap<>();
        Map<Place, Path> cameBy = new HashMap<>();
        Set<Place> done = new HashSet<>();
        MinHeap<Entry> heap = new MinHeap<>(Comparator.comparingDouble(e -> e.priority));

        distance.put(from, 0.0);
        heap.add(new Entry(from, estimate(from, to)));

        while (!heap.isEmpty()) {
            Place current = heap.removeMin().place;
            if (!done.add(current)) {
                continue;       // older and longer entry of a finished place
            }
            if (current.equals(to)) {
                return Route.trace(from, to, cameBy, done.size());
            }
            for (Path path : map.pathsFrom(current)) {
                if (!options.allows(path)) {
                    continue;
                }
                Place next = path.otherEnd(current);
                double length = distance.get(current) + path.getLength();
                if (length < distance.getOrDefault(next, Double.MAX_VALUE)) {
                    distance.put(next, length);
                    cameBy.put(next, path);
                    heap.add(new Entry(next, length + estimate(next, to)));
                }
            }
        }
        throw new NoRouteException(from, to);
    }
}
