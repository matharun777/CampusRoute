package campusroute.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;

/** Simple button with rounded corners. */
class FlatButton extends JButton {

    private static final int CORNER = 7;

    FlatButton(String text) {
        super(text);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        setForeground(Theme.INK);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        Theme.smooth(g);
        Color fill = Theme.PANEL;
        if (getModel().isPressed()) {
            fill = Theme.SELECTION;
        } else if (getModel().isRollover()) {
            fill = Theme.HOVER;
        }
        g.setColor(fill);
        g.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, CORNER, CORNER);
        g.setColor(isFocusOwner() ? Theme.PRIMARY : Theme.BORDER);
        g.setStroke(new BasicStroke(isFocusOwner() ? 2f : 1f));
        g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, CORNER, CORNER);
        g.dispose();
        super.paintComponent(graphics);
    }
}
