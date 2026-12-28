package campusroute;

import campusroute.algo.AStarFinder;
import campusroute.algo.DijkstraFinder;
import campusroute.algo.Directions;
import campusroute.algo.FewestJunctionsFinder;
import campusroute.algo.NoRouteException;
import campusroute.algo.Route;
import campusroute.algo.RouteFinder;
import campusroute.algo.RouteOptions;
import campusroute.algo.SpanningTree;
import campusroute.algo.TourPlanner;
import campusroute.ds.DisjointSet;
import campusroute.ds.MinHeap;
import campusroute.io.History;
import campusroute.io.MapFile;
import campusroute.io.MapFormatException;
import campusroute.model.AcademicBlock;
import campusroute.model.CampusMap;
import campusroute.model.Gate;
import campusroute.model.Junction;
import campusroute.model.Path;
import campusroute.model.PathType;
import campusroute.model.Place;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/** Small test program without any library. Run it with test.sh or test.bat. */
public class CampusRouteTests {

    private static final RouteOptions ANY = new RouteOptions(false);
    private static final RouteOptions NO_STAIRS = new RouteOptions(true);

    private static int passed;
    private static int failed;

    public static void main(String[] args) throws Exception {
        CampusMap map = MapFile.load(new File("data/sample_campus.txt"));
        heapGivesItemsInOrder();
        disjointSetJoinsGroups();
        shortestRoutesAreCorrect(map);
        stairsAreAvoided(map);
        closedPathIsNotUsed();
        missingRouteGivesAnError();
        spanningTreeIsSmallest(map);
        toursAreOrdered(map);
        directionsNameTheTurns();
        savedMapIsTheSame(map);
        badMapFileNamesTheLine();
        historyIsKept(map);

        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
        } else {
            failed++;
            System.out.println("FAILED: " + name);
        }
    }

    private static boolean same(double a, double b) {
        return Math.abs(a - b) < 1e-6;
    }

    // ---------- data structures ----------

    private static void heapGivesItemsInOrder() {
        Random random = new Random(7);
        List<Integer> numbers = new ArrayList<>();
        MinHeap<Integer> heap = new MinHeap<>(Comparator.naturalOrder());
        for (int i = 0; i < 500; i++) {
            int n = random.nextInt(100);
            numbers.add(n);
            heap.add(n);
        }
        Collections.sort(numbers);
        boolean ok = true;
        for (int n : numbers) {
            ok &= heap.removeMin() == n;
        }
        check("heap gives items in order", ok && heap.isEmpty());
    }

    private static void disjointSetJoinsGroups() {
        DisjointSet<String> groups = new DisjointSet<>();
        for (String s : new String[] {"a", "b", "c", "d"}) {
            groups.add(s);
        }
        check("first union joins", groups.union("a", "b") && groups.union("c", "d"));
        check("groups are separate", !groups.find("a").equals(groups.find("c")));
        check("second union joins", groups.union("b", "c"));
        check("repeated union is refused", !groups.union("a", "d"));
    }

    // ---------- routes ----------

    /** Compares every pair of places with the Floyd-Warshall algorithm. */
    private static void shortestRoutesAreCorrect(CampusMap map) throws NoRouteException {
        List<Place> places = new ArrayList<>(map.getPlaces());
        int n = places.size();
        double[][] d = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                d[i][j] = i == j ? 0 : Double.MAX_VALUE / 4;
            }
        }
        for (Path path : map.getPaths()) {
            int i = places.indexOf(path.getA());
            int j = places.indexOf(path.getB());
            d[i][j] = Math.min(d[i][j], path.getLength());
            d[j][i] = d[i][j];
        }
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    d[i][j] = Math.min(d[i][j], d[i][k] + d[k][j]);
                }
            }
        }

        RouteFinder dijkstra = new DijkstraFinder();
        RouteFinder aStar = new AStarFinder();
        RouteFinder bfs = new FewestJunctionsFinder();
        boolean dijkstraOk = true;
        boolean aStarOk = true;
        boolean aStarChecksLess = true;
        boolean bfsOk = true;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                Route r1 = dijkstra.find(map, places.get(i), places.get(j), ANY);
                Route r2 = aStar.find(map, places.get(i), places.get(j), ANY);
                Route r3 = bfs.find(map, places.get(i), places.get(j), ANY);
                dijkstraOk &= same(r1.getLength(), d[i][j]);
                aStarOk &= same(r2.getLength(), d[i][j]);
                aStarChecksLess &= r2.getPlacesChecked() <= r1.getPlacesChecked();
                bfsOk &= r3.getPaths().size() <= r1.getPaths().size()
                        && r3.getLength() >= d[i][j] - 1e-6;
            }
        }
        check("Dijkstra is the shortest for every pair", dijkstraOk);
        check("A* is the shortest for every pair", aStarOk);
        check("A* never checks more places than Dijkstra", aStarChecksLess);
        check("BFS uses the fewest paths", bfsOk);
    }

    private static void stairsAreAvoided(CampusMap map) throws NoRouteException {
        Place from = map.getPlace("AB2");
        Place to = map.getPlace("LIB");
        Route direct = new DijkstraFinder().find(map, from, to, ANY);
        Route flat = new DijkstraFinder().find(map, from, to, NO_STAIRS);
        boolean hasStairs = false;
        for (Path path : flat.getPaths()) {
            hasStairs |= path.getType() == PathType.STAIRS;
        }
        check("step-free route has no stairs", !hasStairs);
        check("step-free route is longer here", flat.getLength() > direct.getLength());
    }

    /** a - b - c in a line, and a longer way from a to c over d. */
    private static CampusMap smallMap() {
        CampusMap map = new CampusMap("Small", 200, 200);
        Place a = new Gate("a", "Gate", 0, 100);
        Place b = new Junction("b", "Crossing", 100, 100);
        Place c = new AcademicBlock("c", "Block", 100, 0);
        Place d = new Junction("d", "Corner", 0, 0);
        for (Place place : new Place[] {a, b, c, d}) {
            map.addPlace(place);
        }
        map.addPath(a, b, PathType.ROAD);
        map.addPath(b, c, PathType.ROAD);
        map.addPath(a, d, PathType.STAIRS);
        map.addPath(d, c, PathType.WALKWAY);
        return map;
    }

    private static void closedPathIsNotUsed() throws NoRouteException {
        CampusMap map = smallMap();
        map.getPaths().get(0).setClosed(true);
        Route route = new AStarFinder().find(map, map.getPlace("a"), map.getPlace("c"), ANY);
        check("closed path is not used", route.getPlaces().contains(map.getPlace("d")));
        check("time on stairs is slower", same(route.getMinutes(), 100 / 40.0 + 100 / 75.0));
    }

    private static void missingRouteGivesAnError() {
        CampusMap map = smallMap();
        map.getPaths().get(0).setClosed(true);
        for (RouteFinder finder : new RouteFinder[] {
                new DijkstraFinder(), new AStarFinder(), new FewestJunctionsFinder()}) {
            try {
                finder.find(map, map.getPlace("a"), map.getPlace("c"), NO_STAIRS);
                check(finder.getName() + " reports a missing route", false);
            } catch (NoRouteException e) {
                check(finder.getName() + " reports a missing route", true);
            }
        }
    }

    // ---------- network and tours ----------

    /** Checks the cut property: no unused path can replace a longer one in the tree. */
    private static void spanningTreeIsSmallest(CampusMap map) {
        SpanningTree tree = new SpanningTree(map);
        check("tree connects everything", tree.connectsEverything());
        check("tree has V - 1 paths", tree.getPaths().size() == map.getPlaces().size() - 1);

        boolean smallest = true;
        for (Path unused : map.getPaths()) {
            if (tree.getPaths().contains(unused)) {
                continue;
            }
            for (Path removed : tree.getPaths()) {
                DisjointSet<Place> groups = new DisjointSet<>();
                for (Place place : map.getPlaces()) {
                    groups.add(place);
                }
                int joined = groups.union(unused.getA(), unused.getB()) ? 1 : 0;
                for (Path path : tree.getPaths()) {
                    if (path != removed && groups.union(path.getA(), path.getB())) {
                        joined++;
                    }
                }
                boolean stillConnected = joined == map.getPlaces().size() - 1;
                if (stillConnected && unused.getLength() < removed.getLength() - 1e-9) {
                    smallest = false;
                }
            }
        }
        check("no swap makes the tree shorter", smallest);
    }

    private static void toursAreOrdered(CampusMap map) throws NoRouteException {
        Random random = new Random(3);
        boolean ordered = true;
        boolean complete = true;
        for (int round = 0; round < 30; round++) {
            List<Place> stops = new ArrayList<>(map.getVisitablePlaces());
            Collections.shuffle(stops, random);
            stops = stops.subList(0, 8);
            TourPlanner planner = new TourPlanner(map, stops, new DijkstraFinder(), ANY);
            int[] nearest = planner.nearestNeighbour();
            int[] improved = planner.twoOpt(nearest);
            int[] exact = planner.exact();
            ordered &= planner.length(exact) <= planner.length(improved) + 1e-6;
            ordered &= planner.length(improved) <= planner.length(nearest) + 1e-6;
            Route walk = planner.toRoute(exact);
            complete &= walk.getPlaces().containsAll(stops);
            complete &= same(walk.getLength(), planner.length(exact));
            complete &= walk.getPlaces().get(0).equals(stops.get(0));
        }
        check("exact <= 2-opt <= nearest neighbour", ordered);
        check("tour visits every stop and returns", complete);
    }

    // ---------- directions and files ----------

    private static void directionsNameTheTurns() throws NoRouteException {
        CampusMap map = smallMap();
        Route route = new DijkstraFinder().find(map, map.getPlace("a"), map.getPlace("c"),
                NO_STAIRS);
        List<String> steps = Directions.describe(route);
        check("east then north is a left turn",
                steps.get(0).equals("Walk 100 m to Crossing, then turn left."));
        check("last step names the place", steps.get(1).equals("Walk 100 m to Block."));
    }

    private static void savedMapIsTheSame(CampusMap map) throws Exception {
        File file = File.createTempFile("campus", ".txt");
        map.getPaths().get(2).setClosed(true);
        MapFile.save(map, file);
        CampusMap copy = MapFile.load(file);
        check("places survive saving", new ArrayList<>(copy.getPlaces())
                .equals(new ArrayList<>(map.getPlaces())));
        check("paths survive saving", copy.getPaths().size() == map.getPaths().size());
        check("closed path survives saving", copy.getPaths().get(2).isClosed()
                && !copy.getPaths().get(3).isClosed());
        map.getPaths().get(2).setClosed(false);
        file.delete();
    }

    private static void badMapFileNamesTheLine() throws Exception {
        checkBadFile("MAP | Test | 100 | 100\nPLACE | Gate | G | Gate | ten | 20", "Line 2");
        checkBadFile("MAP | Test | 100 | 100\n\nPATH | A | B | ROAD", "Line 3");
        checkBadFile("PLACE | Gate | G | Gate | 10 | 20", "Line 1");
        checkBadFile("", "empty");
    }

    private static void checkBadFile(String text, String expected) throws Exception {
        try {
            MapFile.load(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
            check("bad file is refused: " + expected, false);
        } catch (MapFormatException e) {
            check("bad file is refused: " + expected, e.getMessage().contains(expected));
        }
    }

    private static void historyIsKept(CampusMap map) throws Exception {
        History history = new History();
        history.add(map.getPlace("GATE"), map.getPlace("LIB"));
        history.add(map.getPlace("LIB"), map.getPlace("CAN"));
        history.add(map.getPlace("GATE"), map.getPlace("LIB"));
        File file = File.createTempFile("history", ".ser");
        history.save(file);
        History copy = History.load(file);
        check("history has no repeats", copy.getEntries().size() == 2);
        check("newest search is first",
                copy.getEntries().get(0).toString().equals("Main Gate to Central Library"));
        file.delete();
        check("missing history file is fine", History.load(file).getEntries().isEmpty());
    }
}
