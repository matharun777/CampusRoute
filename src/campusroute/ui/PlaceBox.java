package campusroute.ui;

import campusroute.model.Place;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.plaf.basic.BasicComboBoxUI;

/** Drop-down list for choosing a place on the map. */
class PlaceBox extends JComboBox<Place> {

    PlaceBox() {
        setUI(new FlatUI());
        setRenderer(new PaddedRenderer());
        setBackground(Theme.PANEL);
        setMaximumRowCount(12);
        showFocus(false);
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                showFocus(true);
            }

            @Override
            public void focusLost(FocusEvent e) {
                showFocus(false);
            }
        });
    }

    private void showFocus(boolean focused) {
        setBorder(BorderFactory.createLineBorder(focused ? Theme.PRIMARY : Theme.BORDER));
    }

    void setPlaces(List<Place> places) {
        setModel(new DefaultComboBoxModel<>(places.toArray(new Place[0])));
    }

    Place getPlace() {
        return (Place) getSelectedItem();
    }

    private static class PaddedRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean selected, boolean focused) {
            JLabel label = (JLabel) super.getListCellRendererComponent(
                    list, value, index, selected, false);
            label.setBorder(BorderFactory.createEmptyBorder(6, 9, 6, 9));
            return label;
        }
    }

    private static class FlatUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton arrow = new JButton() {
                @Override
                protected void paintComponent(Graphics graphics) {
                    Graphics2D g = (Graphics2D) graphics.create();
                    Theme.smooth(g);
                    g.setColor(Theme.PANEL);
                    g.fillRect(0, 0, getWidth(), getHeight());
                    int x = getWidth() / 2;
                    int y = getHeight() / 2;
                    g.setColor(Theme.MUTED);
                    g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.drawPolyline(new int[] {x - 5, x, x + 5}, new int[] {y - 2, y + 3, y - 2}, 3);
                    g.dispose();
                }
            };
            arrow.setBorder(BorderFactory.createEmptyBorder());
            return arrow;
        }

        @Override
        public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
            super.paintCurrentValue(g, bounds, false);
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            g.setColor(Color.WHITE);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }
    }
}
