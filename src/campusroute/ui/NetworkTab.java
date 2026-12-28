package campusroute.ui;

import campusroute.algo.SpanningTree;
import campusroute.model.Path;

import java.awt.Font;
import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JTextArea;

/** Third tab: the shortest set of paths that connects the whole campus. */
class NetworkTab extends SideTab {

    private final JLabel summary = Theme.label(" ", Font.BOLD, 22f, Theme.INK);
    private final JTextArea note = Theme.paragraph("");
    private final ResultTable numbers = new ResultTable("", "Paths", "Length");

    NetworkTab(MapPanel mapPanel) {
        super(mapPanel);
        addRow(Theme.heading("Shortest network"), 0);
        addRow(Theme.paragraph("The green paths are the shortest set that still connects every "
                + "place. Use it to plan where cables or street lights are needed first."), 6);
        addRow(summary, 18);
        addRow(note, 4);
        addRow(numbers, 14);
        addRow(Theme.paragraph("This is a minimum spanning tree, found with Kruskal's algorithm. "
                + "Close a path on the map to see how the network changes."), 18);
        addFillingRow(Box.createGlue(), 0);
    }

    @Override
    String getTitle() {
        return "Network";
    }

    @Override
    void refresh() {
        SpanningTree tree = new SpanningTree(map);
        int openPaths = 0;
        double openLength = 0;
        for (Path path : map.getPaths()) {
            if (!path.isClosed()) {
                openPaths++;
                openLength += path.getLength();
            }
        }
        summary.setText(Theme.metres(tree.getLength()));
        if (tree.connectsEverything()) {
            long saved = Math.round(100 * (1 - tree.getLength() / openLength));
            note.setText(saved + "% shorter than all the paths together");
        } else {
            note.setText("Closed paths cut some places off, so they are not connected.");
        }
        numbers.clear();
        numbers.addRow("All open paths", String.valueOf(openPaths), Theme.metres(openLength));
        numbers.addRow("Shortest network", String.valueOf(tree.getPaths().size()),
                Theme.metres(tree.getLength()));
        mapPanel.showNetwork(tree.getPaths());
    }
}
