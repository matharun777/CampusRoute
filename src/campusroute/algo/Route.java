package campusroute.algo;

import campusroute.model.Path;
import campusroute.model.Place;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/** Result of a search: the places in walking order and the paths between them. */
public class Route {

    private final List<Place> places;
    private final List<Path> paths;
    private final int placesChecked;

    Route(List<Place> places, List<Path> paths, int placesChecked) {
        this.places = places;
        this.paths = paths;
        this.placesChecked = placesChecked;
    }

    /** Follows the "came by" links back from the destination to the start. */
    static Route trace(Place from, Place to, Map<Place, Path> cameBy, int placesChecked) {
        LinkedList<Place> places = new LinkedList<>();
        LinkedList<Path> paths = new LinkedList<>();
        Place current = to;
        places.addFirst(current);
        while (!current.equals(from)) {
            Path path = cameBy.get(current);
            paths.addFirst(path);
            current = path.otherEnd(current);
            places.addFirst(current);
        }
        return new Route(places, paths, placesChecked);
    }

    /** Joins routes that follow each other. Used for tours. */
    static Route join(List<Route> legs) {
        List<Place> places = new ArrayList<>();
        List<Path> paths = new ArrayList<>();
        int checked = 0;
        for (Route leg : legs) {
            int first = places.isEmpty() ? 0 : 1;    // the last leg already added this place
            places.addAll(leg.places.subList(first, leg.places.size()));
            paths.addAll(leg.paths);
            checked += leg.placesChecked;
        }
        return new Route(places, paths, checked);
    }

    /** Total length in metres. */
    public double getLength() {
        double total = 0;
        for (Path path : paths) {
            total += path.getLength();
        }
        return total;
    }

    public double getMinutes() {
        double total = 0;
        for (Path path : paths) {
            total += path.getMinutes();
        }
        return total;
    }

    public List<Place> getPlaces() {
        return Collections.unmodifiableList(places);
    }

    public List<Path> getPaths() {
        return Collections.unmodifiableList(paths);
    }

    /** How many places the algorithm had to look at. Lower means less work. */
    public int getPlacesChecked() {
        return placesChecked;
    }
}
