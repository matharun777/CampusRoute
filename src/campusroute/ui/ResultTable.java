package campusroute.ui;

import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Small table for a few results. The first column is on the left, the others on the right. */
class ResultTable extends JPanel {

    private final String[] titles;
    private int rows;

    ResultTable(String... titles) {
        super(new GridBagLayout());
        this.titles = titles;
        setOpaque(false);
        clear();
    }

    /** Removes everything except the titles. */
    void clear() {
        removeAll();
        rows = 0;
        add(titles, Font.PLAIN, true);
        refresh();
    }

    void addRow(String... values) {
        add(values, Font.PLAIN, false);
        refresh();
    }

    private void add(String[] values, int style, boolean title) {
        for (int i = 0; i < values.length; i++) {
            String text = values[i].isEmpty() ? " " : values[i];     // an empty label has no height
            JLabel label = Theme.label(text, style, 13f, title ? Theme.MUTED : Theme.INK);
            label.setHorizontalAlignment(i == 0 ? SwingConstants.LEFT : SwingConstants.RIGHT);
            label.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, title ? Theme.BORDER : Theme.LINE),
                    BorderFactory.createEmptyBorder(5, i == 0 ? 0 : 10, 5, 0)));
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = i;
            c.gridy = rows;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            add(label, c);
        }
        rows++;
    }

    private void refresh() {
        revalidate();
        repaint();
    }
}
