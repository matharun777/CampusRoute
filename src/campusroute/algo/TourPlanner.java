package campusroute.algo;

import campusroute.model.CampusMap;
import campusroute.model.Place;

import java.util.ArrayList;
import java.util.List;

/**
 * Visits several places and returns to the start (travelling salesman problem).
 *
 * There are (n - 1)! possible orders, so for many stops we use an approximate answer:
 * nearest neighbour first, then 2-opt to remove crossings. For a few stops the best
 * order is also found exactly with backtracking, so that the two can be compared.
 */
public class TourPlanner {

    private static final int EXACT_LIMIT = 10;
    private static final double EPSILON = 1e-9;

    private final List<Place> stops;        // stop 0 is the start
    private final Route[][] routes;         // shortest route between every two stops
    private final double[][] distance;

    private int[] best;
    private double bestLength;

    public TourPlanner(CampusMap map, List<Place> stops, RouteFinder finder, RouteOptions options)
            throws NoRouteException {
        this.stops = new ArrayList<>(stops);
        int n = stops.size();
        routes = new Route[n][n];
        distance = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i != j) {
                    routes[i][j] = finder.find(map, stops.get(i), stops.get(j), options);
                    distance[i][j] = routes[i][j].getLength();
                }
            }
        }
    }

    /** Always walk to the closest place that is not visited yet. O(n^2) */
    public int[] nearestNeighbour() {
        int n = stops.size();
        int[] order = new int[n];
        boolean[] visited = new boolean[n];
        visited[0] = true;
        for (int i = 1; i < n; i++) {
            int nearest = -1;
            for (int j = 1; j < n; j++) {
                if (!visited[j] && (nearest == -1
                        || distance[order[i - 1]][j] < distance[order[i - 1]][nearest])) {
                    nearest = j;
                }
            }
            order[i] = nearest;
            visited[nearest] = true;
        }
        return order;
    }

    /** Reverses a part of the tour whenever that makes it shorter, until nothing helps. */
    public int[] twoOpt(int[] start) {
        int[] order = start.clone();
        int n = order.length;
        boolean improved = true;
        while (improved) {
            improved = false;
            for (int i = 1; i < n - 1; i++) {
                for (int j = i + 1; j < n; j++) {
                    int before = order[i - 1];
                    int after = order[(j + 1) % n];
                    double oldLength = distance[before][order[i]] + distance[order[j]][after];
                    double newLength = distance[before][order[j]] + distance[order[i]][after];
                    if (newLength < oldLength - EPSILON) {
                        reverse(order, i, j);
                        improved = true;
                    }
                }
            }
        }
        return order;
    }

    private static void reverse(int[] order, int i, int j) {
        while (i < j) {
            int temp = order[i];
            order[i++] = order[j];
            order[j--] = temp;
        }
    }

    public boolean canSolveExactly() {
        return stops.size() <= EXACT_LIMIT;
    }

    /** Tries every order, but gives up on a branch once it is longer than the best so far. */
    public int[] exact() {
        best = twoOpt(nearestNeighbour());
        bestLength = length(best);
        boolean[] used = new boolean[stops.size()];
        used[0] = true;
        search(new int[stops.size()], 1, 0, used);
        return best;
    }

    private void search(int[] order, int depth, double soFar, boolean[] used) {
        if (soFar >= bestLength) {
            return;
        }
        int n = order.length;
        if (depth == n) {
            double total = soFar + distance[order[n - 1]][0];
            if (total < bestLength - EPSILON) {
                bestLength = total;
                best = order.clone();
            }
            return;
        }
        for (int next = 1; next < n; next++) {
            if (!used[next]) {
                used[next] = true;
                order[depth] = next;
                search(order, depth + 1, soFar + distance[order[depth - 1]][next], used);
                used[next] = false;
            }
        }
    }

    /** Length of the round trip in metres. */
    public double length(int[] order) {
        double total = 0;
        for (int i = 0; i < order.length; i++) {
            total += distance[order[i]][order[(i + 1) % order.length]];
        }
        return total;
    }

    /** The whole walk, including the way back to the start. */
    public Route toRoute(int[] order) {
        List<Route> legs = new ArrayList<>();
        for (int i = 0; i < order.length; i++) {
            legs.add(routes[order[i]][order[(i + 1) % order.length]]);
        }
        return Route.join(legs);
    }

    public List<Place> toPlaces(int[] order) {
        List<Place> places = new ArrayList<>();
        for (int index : order) {
            places.add(stops.get(index));
        }
        return places;
    }
}
