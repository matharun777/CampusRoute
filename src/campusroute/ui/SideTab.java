package campusroute.ui;

import campusroute.model.CampusMap;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/** A page in the left column. The open tab also decides what is highlighted on the map. */
abstract class SideTab extends JPanel {

    protected final MapPanel mapPanel;
    protected CampusMap map;
    private int row;

    SideTab(MapPanel mapPanel) {
        super(new GridBagLayout());
        this.mapPanel = mapPanel;
        setBackground(Theme.PANEL);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 14, 14));
    }

    abstract String getTitle();

    /** Another map was opened: fill the lists again. */
    void setMap(CampusMap map) {
        this.map = map;
    }

    /** Calculate again and show the result. Called when the tab is opened or a path is closed. */
    abstract void refresh();

    /** Adds a component below the others, as wide as the tab. */
    protected void addRow(Component component, int gapAbove) {
        add(component, gapAbove, 0);
    }

    /** Same, but the component also gets all the height that is left. */
    protected void addFillingRow(Component component, int gapAbove) {
        add(component, gapAbove, 1);
    }

    private void add(Component component, int gapAbove, double weight) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row++;
        c.weightx = 1;
        c.weighty = weight;
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(gapAbove, 0, 0, 0);
        add(component, c);
    }
}
