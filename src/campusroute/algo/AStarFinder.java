package campusroute.algo;

import campusroute.model.Place;

/** Same answer as Dijkstra, but it looks towards the destination first. */
public class AStarFinder extends ShortestPathFinder {

    @Override
    public String getName() {
        return "A*";
    }

    /** A straight line is never longer than walking, so this estimate is safe. */
    @Override
    protected double estimate(Place from, Place to) {
        return from.distanceTo(to);
    }
}
