package campusroute.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicScrollBarUI;

/** Thin scroll bar without arrow buttons. */
class FlatScrollBarUI extends BasicScrollBarUI {

    private static final int WIDTH = 10;

    @Override
    public Dimension getPreferredSize(JComponent c) {
        return new Dimension(WIDTH, WIDTH);
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return noButton();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return noButton();
    }

    private static JButton noButton() {
        JButton button = new JButton();
        button.setPreferredSize(new Dimension(0, 0));
        return button;
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle area) {
        g.setColor(Theme.PANEL);
        g.fillRect(area.x, area.y, area.width, area.height);
    }

    @Override
    protected void paintThumb(Graphics graphics, JComponent c, Rectangle area) {
        Graphics2D g = (Graphics2D) graphics.create();
        Theme.smooth(g);
        g.setColor(isDragging ? Theme.BORDER : new Color(0xC2CDC7));
        g.fillRoundRect(area.x + 2, area.y, area.width - 4, area.height, 6, 6);
        g.dispose();
    }
}
