package campusroute.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The campus as a weighted undirected graph, stored as an adjacency list. */
public class CampusMap {

    private final String title;
    private final double width;
    private final double height;
    private final Map<String, Place> places = new LinkedHashMap<>();
    private final Map<Place, List<Path>> adjacency = new HashMap<>();
    private final List<Path> paths = new ArrayList<>();
    private final List<Area> areas = new ArrayList<>();

    public CampusMap(String title, double width, double height) {
        this.title = title;
        this.width = width;
        this.height = height;
    }

    public void addPlace(Place place) {
        if (places.containsKey(place.getId())) {
            throw new IllegalArgumentException("Place id used twice: " + place.getId());
        }
        places.put(place.getId(), place);
        adjacency.put(place, new ArrayList<>());
    }

    public Path addPath(Place a, Place b, PathType type) {
        if (!adjacency.containsKey(a) || !adjacency.containsKey(b)) {
            throw new IllegalArgumentException("Add both places before joining them");
        }
        Path path = new Path(a, b, type);
        paths.add(path);
        adjacency.get(a).add(path);
        adjacency.get(b).add(path);
        return path;
    }

    public void addArea(Area area) {
        areas.add(area);
    }

    public List<Area> getAreas() {
        return Collections.unmodifiableList(areas);
    }

    public Place getPlace(String id) {
        return places.get(id);
    }

    public Collection<Place> getPlaces() {
        return Collections.unmodifiableCollection(places.values());
    }

    public List<Path> getPaths() {
        return Collections.unmodifiableList(paths);
    }

    public List<Path> pathsFrom(Place place) {
        return Collections.unmodifiableList(adjacency.get(place));
    }

    /** Places the user can choose, in alphabetical order. */
    public List<Place> getVisitablePlaces() {
        List<Place> result = new ArrayList<>();
        for (Place place : places.values()) {
            if (place.canVisit()) {
                result.add(place);
            }
        }
        result.sort(Comparator.comparing(Place::getName));
        return result;
    }

    public String getTitle() {
        return title;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }
}
