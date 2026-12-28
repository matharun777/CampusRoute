package campusroute.ui;

import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;

/** Numbered list whose lines wrap. Used for directions and for the order of a tour. */
class StepList extends JPanel {

    private final List<String> steps = new ArrayList<>();

    StepList() {
        super(new GridBagLayout());
        setBackground(Theme.PANEL);
    }

    void setSteps(List<String> newSteps) {
        steps.clear();
        steps.addAll(newSteps);
        removeAll();
        for (int i = 0; i < steps.size(); i++) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridy = i;
            c.anchor = GridBagConstraints.FIRST_LINE_START;
            c.insets = new Insets(5, 0, 5, 10);
            JLabel number = Theme.label(String.valueOf(i + 1), Font.BOLD, 13f, Theme.PRIMARY);
            add(number, c);

            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.insets = new Insets(5, 0, 5, 6);
            JTextArea text = Theme.paragraph(steps.get(i));
            text.setForeground(Theme.INK);
            add(text, c);
        }
        // empty row that takes the space left, so the steps stay at the top
        GridBagConstraints rest = new GridBagConstraints();
        rest.gridy = steps.size();
        rest.weighty = 1;
        add(Box.createGlue(), rest);
        revalidate();
        repaint();
    }

    List<String> getSteps() {
        return new ArrayList<>(steps);
    }
}
