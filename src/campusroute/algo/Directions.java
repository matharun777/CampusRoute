package campusroute.algo;

import campusroute.model.Path;
import campusroute.model.PathType;
import campusroute.model.Place;

import java.util.ArrayList;
import java.util.List;

/** Turns a route into walking instructions such as "Walk 120 m to Library Circle, then turn left." */
public final class Directions {

    private Directions() {
    }

    public static List<String> describe(Route route) {
        List<String> steps = new ArrayList<>();
        List<Place> places = route.getPlaces();
        List<Path> paths = route.getPaths();
        if (paths.isEmpty()) {
            steps.add("You are already there.");
            return steps;
        }

        double walked = 0;      // metres since the last instruction
        for (int i = 0; i < paths.size(); i++) {
            Place next = places.get(i + 1);
            boolean last = i == paths.size() - 1;
            boolean stairs = paths.get(i).getType() == PathType.STAIRS;
            boolean stairsNext = !last && paths.get(i + 1).getType() == PathType.STAIRS;
            String turn = last ? "" : turnWord(places.get(i), next, places.get(i + 2));
            walked += paths.get(i).getLength();

            // straight on along the same kind of path: no new instruction needed
            if (!last && turn.isEmpty() && stairs == stairsNext) {
                continue;
            }
            StringBuilder text = new StringBuilder();
            text.append(stairs ? "Take the stairs for " : "Walk ");
            text.append(Math.round(walked)).append(" m to ").append(next.getName());
            if (!turn.isEmpty()) {
                text.append(", then ").append(turn);
            }
            steps.add(text.append(".").toString());
            walked = 0;
        }
        return steps;
    }

    /** Empty when the way goes (almost) straight on at b. */
    static String turnWord(Place a, Place b, Place c) {
        double angle = turnAngle(a, b, c);
        String side = angle > 0 ? "right" : "left";
        double size = Math.abs(angle);
        if (size < 25) {
            return "";
        }
        if (size < 60) {
            return "bear " + side;
        }
        if (size < 150) {
            return "turn " + side;
        }
        return "turn back";
    }

    /**
     * Angle between the directions a to b and b to c, in degrees. The sign comes from the
     * cross product. y grows downwards on the map, so a positive angle is a right turn.
     */
    static double turnAngle(Place a, Place b, Place c) {
        double x1 = b.getX() - a.getX();
        double y1 = b.getY() - a.getY();
        double x2 = c.getX() - b.getX();
        double y2 = c.getY() - b.getY();
        double cross = x1 * y2 - y1 * x2;
        double dot = x1 * x2 + y1 * y2;
        return Math.toDegrees(Math.atan2(cross, dot));
    }
}
