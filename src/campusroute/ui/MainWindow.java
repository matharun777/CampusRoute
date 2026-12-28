package campusroute.ui;

import campusroute.io.History;
import campusroute.io.MapFile;
import campusroute.io.MapFormatException;
import campusroute.model.CampusMap;
import campusroute.model.Path;
import campusroute.model.Place;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;

/** The main window: menu, tabs on the left and the map. */
public class MainWindow extends JFrame implements MapPanel.Listener {

    private static final File HISTORY_FILE =
            new File(System.getProperty("user.home"), ".campusroute-history");

    private final MapPanel mapPanel = new MapPanel(this);
    private final RouteTab routeTab = new RouteTab(mapPanel);
    private final TourTab tourTab = new TourTab(mapPanel);
    private final SideTab[] tabs = {routeTab, tourTab, new NetworkTab(mapPanel)};
    private final JToggleButton[] tabButtons = new JToggleButton[tabs.length];
    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);
    private final JLabel mapTitle = Theme.label("", Font.PLAIN, 14f, new Color(0xCFE2D9));
    private final JLabel status = Theme.label("", Font.PLAIN, 13f, Theme.MUTED);
    private final JMenu recentMenu = new JMenu("Recent");

    private final History history = History.load(HISTORY_FILE);
    private CampusMap map;
    private SideTab current = routeTab;

    public MainWindow() {
        super("CampusRoute");
        setJMenuBar(createMenu());
        setLayout(new BorderLayout());
        add(createHeader(), BorderLayout.NORTH);
        add(createSide(), BorderLayout.WEST);
        add(mapPanel, BorderLayout.CENTER);
        add(createStatusBar(), BorderLayout.SOUTH);

        routeTab.setFoundListener((from, to) -> {
            history.add(from, to);
            updateRecentMenu();
        });
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveHistory();
            }
        });
        setMinimumSize(new Dimension(1000, 680));
        setSize(1240, 800);
        setLocationRelativeTo(null);
    }

    // ---------- parts of the window ----------

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setBackground(Theme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(11, 20, 11, 20));
        header.add(Theme.label("CampusRoute", Font.BOLD, 19f, Color.WHITE), BorderLayout.WEST);
        header.add(mapTitle, BorderLayout.CENTER);
        return header;
    }

    private JPanel createSide() {
        JPanel buttons = new JPanel(new GridLayout(1, tabs.length));
        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < tabs.length; i++) {
            SideTab tab = tabs[i];
            tabButtons[i] = new TabButton(tab.getTitle());
            tabButtons[i].addActionListener(e -> openTab(tab));
            group.add(tabButtons[i]);
            buttons.add(tabButtons[i]);
            cardPanel.add(tab, tab.getTitle());
        }
        tabButtons[0].setSelected(true);

        JPanel side = new JPanel(new BorderLayout());
        side.setPreferredSize(new Dimension(340, 0));
        side.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.LINE));
        side.add(buttons, BorderLayout.NORTH);
        side.add(cardPanel, BorderLayout.CENTER);
        return side;
    }

    private JPanel createStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.PANEL);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.LINE),
                BorderFactory.createEmptyBorder(6, 20, 7, 20)));
        bar.add(status, BorderLayout.WEST);
        return bar;
    }

    /** Flat tab with a line under the open one. */
    private static class TabButton extends JToggleButton {
        TabButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));
        }

        @Override
        protected void paintComponent(Graphics g) {
            boolean open = isSelected();
            g.setColor(getModel().isRollover() || isFocusOwner() ? Theme.HOVER : Theme.PANEL);
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(open ? Theme.PRIMARY : Theme.LINE);
            int height = open ? 3 : 1;
            g.fillRect(0, getHeight() - height, getWidth(), height);
            setFont(Theme.font(open ? Font.BOLD : Font.PLAIN, 14f));
            setForeground(open ? Theme.PRIMARY : Theme.INK);
            super.paintComponent(g);
        }
    }

    private JMenuBar createMenu() {
        JMenu file = new JMenu("File");
        file.setMnemonic(KeyEvent.VK_F);
        file.add(menuItem("Open map...", KeyEvent.VK_O, e -> chooseMap()));
        file.add(menuItem("Save map as...", KeyEvent.VK_S, e -> saveMap()));
        file.add(menuItem("Save directions...", KeyEvent.VK_D, e -> saveDirections()));
        file.addSeparator();
        file.add(menuItem("Exit", KeyEvent.VK_Q, e -> {
            saveHistory();
            System.exit(0);
        }));

        JCheckBoxMenuItem distances = new JCheckBoxMenuItem("Show distances");
        distances.addActionListener(e -> mapPanel.setShowDistances(distances.isSelected()));
        JMenu view = new JMenu("View");
        view.setMnemonic(KeyEvent.VK_V);
        view.add(distances);
        view.add(menuItem("Open all closed paths", KeyEvent.VK_R, e -> openAllPaths()));

        recentMenu.setMnemonic(KeyEvent.VK_R);

        JMenu help = new JMenu("Help");
        help.setMnemonic(KeyEvent.VK_H);
        help.add(menuItem("How to use", KeyEvent.VK_F1, e -> showHelp()));

        JMenuBar bar = new JMenuBar();
        bar.setBorder(BorderFactory.createEmptyBorder(2, 12, 2, 12));
        bar.add(file);
        bar.add(view);
        bar.add(recentMenu);
        bar.add(help);
        return bar;
    }

    private static JMenuItem menuItem(String text, int key, ActionListener action) {
        JMenuItem item = new JMenuItem(text);
        int modifier = key == KeyEvent.VK_F1 ? 0 : KeyEvent.CTRL_DOWN_MASK;
        item.setAccelerator(KeyStroke.getKeyStroke(key, modifier));
        item.addActionListener(action);
        return item;
    }

    // ---------- tabs ----------

    private void openTab(SideTab tab) {
        current = tab;
        cards.show(cardPanel, tab.getTitle());
        for (int i = 0; i < tabs.length; i++) {
            tabButtons[i].setSelected(tabs[i] == tab);
        }
        refresh();
    }

    private void refresh() {
        if (map == null) {
            return;
        }
        current.refresh();
        int closed = 0;
        for (Path path : map.getPaths()) {
            if (path.isClosed()) {
                closed++;
            }
        }
        String text = "Click a building to start or end there. Click a path to close it.";
        if (closed > 0) {
            text += "   Closed paths: " + closed;
        }
        status.setText(text);
    }

    // ---------- clicks on the map ----------

    @Override
    public void placeClicked(Place place, Point at) {
        JPopupMenu menu = new JPopupMenu();
        menu.add(new JMenuItem("Start from here")).addActionListener(e -> {
            routeTab.choose(place, routeTab.getTo());
            openTab(routeTab);
        });
        menu.add(new JMenuItem("Go here")).addActionListener(e -> {
            routeTab.choose(routeTab.getFrom(), place);
            openTab(routeTab);
        });
        menu.add(new JMenuItem("Add to tour")).addActionListener(e -> {
            tourTab.addStop(place);
            openTab(tourTab);
        });
        menu.show(mapPanel, at.x, at.y);
    }

    @Override
    public void pathClicked(Path path, Point at) {
        JPopupMenu menu = new JPopupMenu();
        String text = path.isClosed() ? "Open this path" : "Close this path";
        menu.add(new JMenuItem(text)).addActionListener(e -> {
            path.setClosed(!path.isClosed());
            refresh();
        });
        menu.show(mapPanel, at.x, at.y);
    }

    private void openAllPaths() {
        if (map != null) {
            for (Path path : map.getPaths()) {
                path.setClosed(false);
            }
            refresh();
        }
    }

    // ---------- files ----------

    public void openMap(File file) {
        try {
            CampusMap opened = MapFile.load(file);
            if (opened.getVisitablePlaces().size() < 2) {
                showError("The map needs at least two places.");
                return;
            }
            map = opened;
            mapPanel.setMap(map);
            for (SideTab tab : tabs) {
                tab.setMap(map);
            }
            mapTitle.setText(map.getTitle());
            updateRecentMenu();
            openTab(routeTab);
            routeTab.focusFirstField();
        } catch (IOException e) {
            showError("Could not read " + file.getName() + ".\n" + e.getMessage());
        } catch (MapFormatException e) {
            showError(file.getName() + " has a mistake.\n" + e.getMessage());
        }
    }

    private void chooseMap() {
        JFileChooser chooser = new JFileChooser("data");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            openMap(chooser.getSelectedFile());
        }
    }

    private void saveMap() {
        File file = map == null ? null : chooseNewFile("my_campus.txt");
        if (file == null) {
            return;
        }
        try {
            MapFile.save(map, file);
        } catch (IOException e) {
            showError("Could not save the map.\n" + e.getMessage());
        }
    }

    private void saveDirections() {
        File file = map == null ? null : chooseNewFile("directions.txt");
        if (file == null) {
            return;
        }
        try (PrintWriter out = new PrintWriter(file, StandardCharsets.UTF_8.name())) {
            out.println(routeTab.getFrom() + " to " + routeTab.getTo());
            int number = 1;
            for (String step : routeTab.getDirections()) {
                out.println(number++ + ". " + step);
            }
        } catch (IOException e) {
            showError("Could not save the directions.\n" + e.getMessage());
        }
    }

    /** Asks for a file name, and asks again before an old file is replaced. */
    private File chooseNewFile(String name) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(name));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File file = chooser.getSelectedFile();
        if (file.exists() && JOptionPane.showConfirmDialog(this,
                file.getName() + " already exists. Replace it?", "Save",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return null;
        }
        return file;
    }

    // ---------- recent routes ----------

    private void updateRecentMenu() {
        recentMenu.removeAll();
        for (History.Entry entry : history.getEntries()) {
            Place from = map.getPlace(entry.getFromId());
            Place to = map.getPlace(entry.getToId());
            if (from != null && to != null) {       // it may be from another map
                recentMenu.add(new JMenuItem(entry.toString())).addActionListener(e -> {
                    routeTab.choose(from, to);
                    openTab(routeTab);
                });
            }
        }
        recentMenu.setEnabled(recentMenu.getItemCount() > 0);
    }

    private void saveHistory() {
        try {
            history.save(HISTORY_FILE);
        } catch (IOException e) {
            System.err.println("Could not save the history: " + e.getMessage());
        }
    }

    // ---------- messages ----------

    private void showError(String text) {
        JOptionPane.showMessageDialog(this, text, "CampusRoute", JOptionPane.ERROR_MESSAGE);
    }

    private void showHelp() {
        JOptionPane.showMessageDialog(this,
                "Route: choose two places in the lists, or click the buildings on the map.\n"
                        + "Tour: tick the places you want to visit. The program finds a short order.\n"
                        + "Network: shows the shortest set of paths that connects everything.\n\n"
                        + "Click a path to close it, for example during repair work.\n"
                        + "Your own campus can be opened with File > Open map. The README explains the file.",
                "How to use", JOptionPane.PLAIN_MESSAGE);
    }
}
