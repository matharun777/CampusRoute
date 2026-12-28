package campusroute.ui;

import campusroute.algo.Route;
import campusroute.model.AcademicBlock;
import campusroute.model.Area;
import campusroute.model.CampusMap;
import campusroute.model.Facility;
import campusroute.model.Gate;
import campusroute.model.Hostel;
import campusroute.model.Path;
import campusroute.model.PathType;
import campusroute.model.Place;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Collections;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.ToolTipManager;

/** Draws the campus and what the open tab wants to highlight. */
class MapPanel extends JPanel {

    interface Listener {
        void placeClicked(Place place, Point at);

        void pathClicked(Path path, Point at);
    }

    private static final Color OUTSIDE = new Color(0xDDE6DF);
    private static final Color GROUND = new Color(0xEDF3E8);
    private static final Color LAWN = new Color(0xCDE3BE);
    private static final Color SPORTS = new Color(0xE9DBB9);
    private static final Color WATER = new Color(0xBBDCEB);
    private static final Color ROAD_EDGE = new Color(0xB9C3BD);
    private static final Color WALKWAY = new Color(0xFBF6E6);
    private static final Color STAIRS = new Color(0x7E8A84);
    private static final Color NETWORK = new Color(0x1F8A5F);

    private static final int MARGIN = 22;
    private static final int FOOTER = 30;                // room below the map for the legend
    private static final double BUILDING_WIDTH = 36;     // metres
    private static final double BUILDING_HEIGHT = 25;

    private final Listener listener;
    private CampusMap map;

    // what is highlighted
    private Route route;
    private Place start;
    private Place end;
    private List<Place> stops = Collections.emptyList();
    private List<Path> network = Collections.emptyList();

    private boolean showDistances;
    private Place hoverPlace;
    private Path hoverPath;

    // metres to pixels, worked out again for every size of the window
    private double scale = 1;
    private double left;
    private double top;

    MapPanel(Listener listener) {
        this.listener = listener;
        setBackground(OUTSIDE);
        setPreferredSize(new Dimension(860, 640));
        ToolTipManager.sharedInstance().registerComponent(this);
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                hover(e.getPoint());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover(new Point(-1000, -1000));
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                hover(e.getPoint());
                if (hoverPlace != null) {
                    MapPanel.this.listener.placeClicked(hoverPlace, e.getPoint());
                } else if (hoverPath != null) {
                    MapPanel.this.listener.pathClicked(hoverPath, e.getPoint());
                }
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    // ---------- what to show ----------

    void setMap(CampusMap map) {
        this.map = map;
        clear();
    }

    private void clear() {
        route = null;
        start = null;
        end = null;
        stops = Collections.emptyList();
        network = Collections.emptyList();
        repaint();
    }

    void showRoute(Route route, Place from, Place to) {
        clear();
        this.route = route;
        start = from;
        end = to;
    }

    void showTour(Route route, List<Place> stops) {
        clear();
        this.route = route;
        this.stops = stops;
    }

    void showNetwork(List<Path> network) {
        clear();
        this.network = network;
    }

    void setShowDistances(boolean show) {
        showDistances = show;
        repaint();
    }

    // ---------- mouse ----------

    private void hover(Point p) {
        if (map == null) {
            return;
        }
        Place place = null;
        for (Place candidate : map.getPlaces()) {
            if (candidate.canVisit() && buildingShape(candidate, 5).contains(p)) {
                place = candidate;
            }
        }
        Path path = null;
        double closest = 8;         // pixels
        for (Path candidate : map.getPaths()) {
            double distance = line(candidate).ptSegDist(p);
            if (place == null && distance < closest) {
                closest = distance;
                path = candidate;
            }
        }
        if (place != hoverPlace || path != hoverPath) {
            hoverPlace = place;
            hoverPath = path;
            setCursor(Cursor.getPredefinedCursor(place != null || path != null
                    ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            repaint();
        }
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        if (hoverPlace != null) {
            return hoverPlace.getName() + " (" + hoverPlace.getTypeName() + ")";
        }
        if (hoverPath != null) {
            return hoverPath.getType().getLabel() + ", " + Theme.metres(hoverPath.getLength())
                    + (hoverPath.isClosed() ? ", closed" : "");
        }
        return null;
    }

    // ---------- drawing ----------

    private double x(double metres) {
        return left + metres * scale;
    }

    private double y(double metres) {
        return top + metres * scale;
    }

    private Line2D line(Path path) {
        return new Line2D.Double(x(path.getA().getX()), y(path.getA().getY()),
                x(path.getB().getX()), y(path.getB().getY()));
    }

    /** Outline of the building, made bigger by `extra` pixels on every side. */
    private Shape buildingShape(Place place, double extra) {
        double w = BUILDING_WIDTH * scale + 2 * extra;
        double h = BUILDING_HEIGHT * scale + 2 * extra;
        return new RoundRectangle2D.Double(x(place.getX()) - w / 2, y(place.getY()) - h / 2,
                w, h, 8, 8);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (map == null) {
            return;
        }
        scale = Math.min((getWidth() - 2.0 * MARGIN) / map.getWidth(),
                (getHeight() - 2.0 * MARGIN - FOOTER) / map.getHeight());
        left = (getWidth() - map.getWidth() * scale) / 2;
        top = (getHeight() - FOOTER - map.getHeight() * scale) / 2;

        Graphics2D g = (Graphics2D) graphics.create();
        Theme.smooth(g);
        drawGround(g);
        drawPaths(g);
        drawHighlight(g);
        if (showDistances) {
            drawDistances(g);
        }
        drawPlaces(g);
        drawMarkers(g);
        drawLegend(g);
        drawScaleBar(g);
        g.dispose();
    }

    private void drawGround(Graphics2D g) {
        g.setColor(GROUND);
        g.fill(new RoundRectangle2D.Double(left, top, map.getWidth() * scale,
                map.getHeight() * scale, 14, 14));
        g.setFont(Theme.font(Font.ITALIC, 11.5f));
        for (Area area : map.getAreas()) {
            Color colour = area.getKind() == Area.Kind.LAWN ? LAWN
                    : area.getKind() == Area.Kind.WATER ? WATER : SPORTS;
            double corner = (area.getKind() == Area.Kind.WATER ? 40 : 14) * scale;
            g.setColor(colour);
            g.fill(new RoundRectangle2D.Double(x(area.getX()), y(area.getY()),
                    area.getWidth() * scale, area.getHeight() * scale, corner, corner));
            g.setColor(colour.darker().darker());
            drawCentred(g, area.getName(), x(area.getX() + area.getWidth() / 2),
                    y(area.getY() + area.getHeight() / 2) + 4);
        }
    }

    private void drawPaths(Graphics2D g) {
        // all edges first and then all surfaces, so that the crossings look clean
        for (Path path : map.getPaths()) {
            if (path.getType() != PathType.STAIRS) {
                g.setColor(ROAD_EDGE);
                g.setStroke(round(widthOf(path) + 2));
                g.draw(line(path));
            }
        }
        for (Path path : map.getPaths()) {
            if (path.getType() == PathType.STAIRS) {
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(widthOf(path)));
                g.draw(line(path));
                g.setColor(STAIRS);
                g.setStroke(new BasicStroke(widthOf(path), BasicStroke.CAP_BUTT,
                        BasicStroke.JOIN_BEVEL, 1f, new float[] {2f, 3f}, 0f));
            } else {
                g.setColor(path.getType() == PathType.ROAD ? Color.WHITE : WALKWAY);
                g.setStroke(round(widthOf(path)));
            }
            g.draw(line(path));
        }
        for (Path path : map.getPaths()) {
            if (path == hoverPath) {
                g.setColor(new Color(0x501E5B49, true));
                g.setStroke(round(widthOf(path) + 4));
                g.draw(line(path));
            }
            if (path.isClosed()) {
                drawClosed(g, line(path));
            }
        }
    }

    private float widthOf(Path path) {
        double metres = path.getType() == PathType.ROAD ? 11 : 6;
        return (float) Math.max(4, metres * scale);
    }

    private static BasicStroke round(float width) {
        return new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    }

    private static void drawClosed(Graphics2D g, Line2D line) {
        g.setColor(Theme.ROUTE);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1f,
                new float[] {6f, 5f}, 0f));
        g.draw(line);
        double x = (line.getX1() + line.getX2()) / 2;
        double y = (line.getY1() + line.getY2()) / 2;
        g.setStroke(round(3f));
        g.draw(new Line2D.Double(x - 6, y - 6, x + 6, y + 6));
        g.draw(new Line2D.Double(x - 6, y + 6, x + 6, y - 6));
    }

    private void drawHighlight(Graphics2D g) {
        g.setColor(NETWORK);
        g.setStroke(round(5f));
        for (Path path : network) {
            g.draw(line(path));
        }
        if (route == null || route.getPlaces().size() < 2) {
            return;
        }
        Path2D way = new Path2D.Double();
        for (Place place : route.getPlaces()) {
            if (way.getCurrentPoint() == null) {
                way.moveTo(x(place.getX()), y(place.getY()));
            } else {
                way.lineTo(x(place.getX()), y(place.getY()));
            }
        }
        g.setColor(Color.WHITE);
        g.setStroke(round(9f));
        g.draw(way);
        g.setColor(Theme.ROUTE);
        g.setStroke(round(5f));
        g.draw(way);
    }

    private void drawPlaces(Graphics2D g) {
        g.setFont(Theme.font(Font.PLAIN, 12.5f));
        for (Place place : map.getPlaces()) {
            if (!place.canVisit()) {
                continue;
            }
            Color colour = Theme.colourOf(place);
            if (place == hoverPlace) {
                g.setColor(Color.WHITE);
                g.fill(buildingShape(place, 4));
            }
            g.setColor(colour);
            g.fill(buildingShape(place, 0));
            g.setColor(new Color(0x66FFFFFF, true));
            g.setStroke(new BasicStroke(1.4f));
            g.draw(buildingShape(place, -4));
            drawLabel(g, place.getName(), x(place.getX()),
                    y(place.getY()) + BUILDING_HEIGHT * scale / 2 + 14);
        }
    }

    /** Dark text with a light edge, so that it can be read on top of paths. */
    private void drawLabel(Graphics2D g, String text, double centreX, double baseline) {
        double half = g.getFontMetrics().stringWidth(text) / 2.0;
        double min = left + half + 6;
        double max = left + map.getWidth() * scale - half - 6;
        double textX = Math.max(min, Math.min(max, centreX)) - half;
        Shape outline = g.getFont().createGlyphVector(g.getFontRenderContext(), text)
                .getOutline((float) textX, (float) baseline);
        g.setColor(new Color(0xE6FFFFFF, true));
        g.setStroke(round(3.5f));
        g.draw(outline);
        g.setColor(Theme.INK);
        g.fill(outline);
    }

    private void drawDistances(Graphics2D g) {
        g.setFont(Theme.font(Font.PLAIN, 11f));
        FontMetrics metrics = g.getFontMetrics();
        for (Path path : map.getPaths()) {
            String text = String.valueOf(Math.round(path.getLength()));
            Line2D line = line(path);
            double x = (line.getX1() + line.getX2()) / 2;
            double y = (line.getY1() + line.getY2()) / 2;
            int w = metrics.stringWidth(text) + 8;
            g.setColor(new Color(0xE8FFFFFF, true));
            g.fill(new RoundRectangle2D.Double(x - w / 2.0, y - 8, w, 16, 8, 8));
            g.setColor(Theme.MUTED);
            drawCentred(g, text, x, y + 4);
        }
    }

    private void drawMarkers(Graphics2D g) {
        if (start != null) {
            drawPin(g, start, "A", Theme.PRIMARY);
        }
        if (end != null && !end.equals(start)) {
            drawPin(g, end, "B", Theme.ROUTE);
        }
        for (int i = 0; i < stops.size(); i++) {
            drawPin(g, stops.get(i), String.valueOf(i + 1), i == 0 ? Theme.PRIMARY : Theme.ROUTE);
        }
    }

    /** Round marker with a point that touches the top of the building. */
    private void drawPin(Graphics2D g, Place place, String text, Color colour) {
        double x = x(place.getX());
        double y = y(place.getY()) - BUILDING_HEIGHT * scale / 2 + 5;
        double r = 13;
        Path2D pin = new Path2D.Double();
        pin.moveTo(x, y);
        pin.curveTo(x - 5, y - 9, x - r, y - 14, x - r, y - 24);
        pin.curveTo(x - r, y - 41, x + r, y - 41, x + r, y - 24);
        pin.curveTo(x + r, y - 14, x + 5, y - 9, x, y);
        pin.closePath();
        g.setColor(Color.WHITE);
        g.setStroke(round(4f));
        g.draw(pin);
        g.setColor(colour);
        g.fill(pin);
        g.setColor(Color.WHITE);
        g.setFont(Theme.font(Font.BOLD, 13f));
        drawCentred(g, text, x, y - 19);
    }

    private static void drawCentred(Graphics2D g, String text, double x, double baseline) {
        double width = g.getFontMetrics().stringWidth(text);
        g.drawString(text, (float) (x - width / 2), (float) baseline);
    }

    /** Below the map on the left, so that it never covers a building. */
    private void drawLegend(Graphics2D g) {
        Place[] samples = {
            new AcademicBlock("", "", 0, 0), new Hostel("", "", 0, 0),
            new Facility("", "", 0, 0), new Gate("", "", 0, 0)
        };
        g.setFont(Theme.font(Font.PLAIN, 12.5f));
        double x = left + 4;
        double y = top + map.getHeight() * scale + 24;
        for (Place sample : samples) {
            g.setColor(Theme.colourOf(sample));
            g.fill(new RoundRectangle2D.Double(x, y - 10, 11, 11, 4, 4));
            g.setColor(Theme.INK);
            g.drawString(sample.getTypeName(), (float) (x + 17), (float) y);
            x += 17 + g.getFontMetrics().stringWidth(sample.getTypeName()) + 18;
        }
        g.setColor(STAIRS);
        g.setStroke(new BasicStroke(8, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 1f,
                new float[] {2f, 3f}, 0f));
        g.draw(new Line2D.Double(x, y - 4.5, x + 20, y - 4.5));
        g.setColor(Theme.INK);
        g.drawString("Stairs", (float) (x + 27), (float) y);
    }

    /** Below the map on the right. */
    private void drawScaleBar(Graphics2D g) {
        double length = 100 * scale;
        double x = left + map.getWidth() * scale - length - 4;
        double y = top + map.getHeight() * scale + 20;
        g.setColor(Theme.MUTED);
        g.setStroke(new BasicStroke(1.6f));
        g.draw(new Line2D.Double(x, y, x + length, y));
        g.draw(new Line2D.Double(x, y - 4, x, y + 4));
        g.draw(new Line2D.Double(x + length, y - 4, x + length, y + 4));
        g.setFont(Theme.font(Font.PLAIN, 12f));
        String text = "100 m";
        g.drawString(text, (float) (x - g.getFontMetrics().stringWidth(text) - 10), (float) (y + 4));
    }
}
