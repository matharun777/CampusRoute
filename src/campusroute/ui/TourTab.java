package campusroute.ui;

import campusroute.algo.DijkstraFinder;
import campusroute.algo.NoRouteException;
import campusroute.algo.Route;
import campusroute.algo.RouteOptions;
import campusroute.algo.TourPlanner;
import campusroute.model.CampusMap;
import campusroute.model.Place;

import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Second tab: a round trip through several places in a good order. */
class TourTab extends SideTab {

    private final PlaceBox startBox = new PlaceBox();
    private final JPanel choices = new JPanel(new GridLayout(0, 1));
    private final Map<Place, JCheckBox> boxes = new LinkedHashMap<>();
    private final JLabel summary = Theme.label(" ", Font.BOLD, 19f, Theme.INK);
    private final StepList order = new StepList();
    private final ResultTable methods = new ResultTable("Method", "Round trip");
    private boolean loading;

    TourTab(MapPanel mapPanel) {
        super(mapPanel);
        choices.setBackground(Theme.PANEL);

        addRow(Theme.fieldLabel("Start and end at", startBox), 0);
        addRow(startBox, 5);
        addRow(Theme.fieldLabel("Places to visit", choices), 12);
        addFillingRow(Theme.scroll(choices), 5);
        addRow(summary, 18);
        addFillingRow(Theme.scroll(order), 6);
        addRow(Theme.heading("Compare methods"), 12);
        addRow(methods, 4);

        startBox.addActionListener(e -> refresh());
    }

    @Override
    String getTitle() {
        return "Tour";
    }

    @Override
    void setMap(CampusMap map) {
        super.setMap(map);
        loading = true;
        startBox.setPlaces(map.getVisitablePlaces());
        loading = false;
        boxes.clear();
        choices.removeAll();
        for (Place place : map.getVisitablePlaces()) {
            JCheckBox box = Theme.checkBox(place.getName());
            box.addActionListener(e -> refresh());
            boxes.put(place, box);
            choices.add(box);
        }
    }

    void setStart(Place place) {
        startBox.setSelectedItem(place);
    }

    void addStop(Place place) {
        boxes.get(place).setSelected(true);
        refresh();
    }

    @Override
    void refresh() {
        if (loading || map == null) {
            return;
        }
        List<Place> stops = new ArrayList<>();
        stops.add(startBox.getPlace());
        for (Map.Entry<Place, JCheckBox> entry : boxes.entrySet()) {
            boolean isStart = entry.getKey().equals(startBox.getPlace());
            entry.getValue().setEnabled(!isStart);
            if (entry.getValue().isSelected() && !isStart) {
                stops.add(entry.getKey());
            }
        }
        methods.clear();
        if (stops.size() < 3) {
            summary.setText("Choose two or more places");
            order.setSteps(Collections.emptyList());
            mapPanel.showTour(null, stops);
            return;
        }
        try {
            plan(new TourPlanner(map, stops, new DijkstraFinder(), new RouteOptions(false)));
        } catch (NoRouteException e) {
            summary.setText("No round trip");
            order.setSteps(Collections.singletonList(e.getMessage()));
            mapPanel.showTour(null, stops);
        }
    }

    private void plan(TourPlanner planner) {
        int[] nearest = planner.nearestNeighbour();
        int[] best = planner.twoOpt(nearest);
        methods.addRow("Nearest neighbour", Theme.metres(planner.length(nearest)));
        methods.addRow("Improved with 2-opt", Theme.metres(planner.length(best)));
        if (planner.canSolveExactly()) {
            best = planner.exact();
            methods.addRow("Best possible", Theme.metres(planner.length(best)));
        }

        Route walk = planner.toRoute(best);
        List<Place> places = planner.toPlaces(best);
        List<String> names = new ArrayList<>();
        for (Place place : places) {
            names.add(place.getName());
        }
        summary.setText(Theme.metres(walk.getLength()) + ", about "
                + Theme.minutes(walk.getMinutes()));
        order.setSteps(names);
        mapPanel.showTour(walk, places);
    }
}
