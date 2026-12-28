package campusroute.ui;

import campusroute.algo.AStarFinder;
import campusroute.algo.DijkstraFinder;
import campusroute.algo.Directions;
import campusroute.algo.FewestJunctionsFinder;
import campusroute.algo.NoRouteException;
import campusroute.algo.Route;
import campusroute.algo.RouteFinder;
import campusroute.algo.RouteOptions;
import campusroute.model.CampusMap;
import campusroute.model.Place;

import java.awt.BorderLayout;
import java.awt.Font;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** First tab: the shortest way between two places, with directions. */
class RouteTab extends SideTab {

    private final PlaceBox fromBox = new PlaceBox();
    private final PlaceBox toBox = new PlaceBox();
    private final JCheckBox avoidStairs = Theme.checkBox("Avoid stairs");
    private final JLabel summary = Theme.label(" ", Font.BOLD, 22f, Theme.INK);
    private final StepList directions = new StepList();
    private final ResultTable comparison =
            new ResultTable("Algorithm", "Distance", "Places checked");

    /** The first one gives the route on the map, the others are only compared. */
    private final RouteFinder[] finders = {
        new DijkstraFinder(), new AStarFinder(), new FewestJunctionsFinder()
    };

    private BiConsumer<Place, Place> foundListener = (from, to) -> { };
    private boolean loading;

    RouteTab(MapPanel mapPanel) {
        super(mapPanel);
        FlatButton swap = new FlatButton("Swap");
        swap.addActionListener(e -> choose(toBox.getPlace(), fromBox.getPlace()));
        JPanel options = new JPanel(new BorderLayout());
        options.setOpaque(false);
        options.add(avoidStairs, BorderLayout.WEST);
        options.add(swap, BorderLayout.EAST);

        addRow(Theme.fieldLabel("From (A)", fromBox), 0);
        addRow(fromBox, 5);
        addRow(Theme.fieldLabel("To (B)", toBox), 12);
        addRow(toBox, 5);
        addRow(options, 12);
        addRow(summary, 16);
        addFillingRow(Theme.scroll(directions), 6);
        addRow(Theme.heading("Compare algorithms"), 14);
        addRow(comparison, 4);

        fromBox.addActionListener(e -> refresh());
        toBox.addActionListener(e -> refresh());
        avoidStairs.addActionListener(e -> refresh());
    }

    @Override
    String getTitle() {
        return "Route";
    }

    /** Told about every route that was found, so that the window can remember it. */
    void setFoundListener(BiConsumer<Place, Place> listener) {
        foundListener = listener;
    }

    @Override
    void setMap(CampusMap map) {
        super.setMap(map);
        List<Place> places = map.getVisitablePlaces();
        loading = true;
        fromBox.setPlaces(places);
        toBox.setPlaces(places);
        toBox.setSelectedIndex(places.size() - 1);
        loading = false;
    }

    void choose(Place from, Place to) {
        loading = true;                 // so that the route is calculated once, not twice
        fromBox.setSelectedItem(from);
        toBox.setSelectedItem(to);
        loading = false;
        refresh();
    }

    void focusFirstField() {
        fromBox.requestFocusInWindow();
    }

    Place getFrom() {
        return fromBox.getPlace();
    }

    Place getTo() {
        return toBox.getPlace();
    }

    void setAvoidStairs(boolean avoid) {
        avoidStairs.setSelected(avoid);
        refresh();
    }

    List<String> getDirections() {
        return directions.getSteps();
    }

    @Override
    void refresh() {
        Place from = fromBox.getPlace();
        Place to = toBox.getPlace();
        if (loading || from == null || to == null) {
            return;
        }
        comparison.clear();
        try {
            RouteOptions options = new RouteOptions(avoidStairs.isSelected());
            Route shortest = finders[0].find(map, from, to, options);
            summary.setText(Theme.metres(shortest.getLength()) + ", about "
                    + Theme.minutes(shortest.getMinutes()));
            directions.setSteps(Directions.describe(shortest));
            for (RouteFinder finder : finders) {
                Route route = finder.find(map, from, to, options);
                comparison.addRow(finder.getName(), Theme.metres(route.getLength()),
                        String.valueOf(route.getPlacesChecked()));
            }
            mapPanel.showRoute(shortest, from, to);
            if (!from.equals(to)) {
                foundListener.accept(from, to);
            }
        } catch (NoRouteException e) {
            summary.setText("No route");
            directions.setSteps(Collections.singletonList(e.getMessage()));
            mapPanel.showRoute(null, from, to);
        }
    }
}
