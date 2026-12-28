package campusroute.algo;

import campusroute.ds.DisjointSet;
import campusroute.ds.MinHeap;
import campusroute.model.CampusMap;
import campusroute.model.Path;
import campusroute.model.Place;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Minimum spanning tree with Kruskal's algorithm: the shortest set of paths that
 * still connects every place. Greedy: always take the shortest path that does not
 * close a loop. O(E log E)
 */
public class SpanningTree {

    private final List<Path> chosen = new ArrayList<>();
    private final int placeCount;

    public SpanningTree(CampusMap map) {
        placeCount = map.getPlaces().size();

        DisjointSet<Place> groups = new DisjointSet<>();
        for (Place place : map.getPlaces()) {
            groups.add(place);
        }
        MinHeap<Path> heap = new MinHeap<>(Comparator.comparingDouble(Path::getLength));
        for (Path path : map.getPaths()) {
            if (!path.isClosed()) {
                heap.add(path);
            }
        }
        while (!heap.isEmpty()) {
            Path path = heap.removeMin();
            if (groups.union(path.getA(), path.getB())) {
                chosen.add(path);
            }
        }
    }

    public List<Path> getPaths() {
        return Collections.unmodifiableList(chosen);
    }

    public double getLength() {
        double total = 0;
        for (Path path : chosen) {
            total += path.getLength();
        }
        return total;
    }

    /** False when closed paths cut some place off from the rest. */
    public boolean connectsEverything() {
        return chosen.size() == placeCount - 1;
    }
}
