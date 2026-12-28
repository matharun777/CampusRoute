package campusroute.algo;

import campusroute.model.Place;

/** Shortest route without any guess about the direction. */
public class DijkstraFinder extends ShortestPathFinder {

    @Override
    public String getName() {
        return "Dijkstra";
    }

    @Override
    protected double estimate(Place from, Place to) {
        return 0;
    }
}
