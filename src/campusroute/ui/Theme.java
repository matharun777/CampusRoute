package campusroute.ui;

import campusroute.model.AcademicBlock;
import campusroute.model.Facility;
import campusroute.model.Hostel;
import campusroute.model.Place;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.text.DefaultCaret;

/** Colours, fonts and small ready-made parts, so that the whole window looks the same. */
public final class Theme {

    static final Color INK = new Color(0x1F2C27);
    static final Color MUTED = new Color(0x586660);
    static final Color LINE = new Color(0xD3DCD7);
    static final Color BORDER = new Color(0x9DABA4);
    static final Color PANEL = Color.WHITE;
    static final Color HOVER = new Color(0xEEF4F0);
    static final Color PRIMARY = new Color(0x1E5B49);
    static final Color PRIMARY_DARK = new Color(0x164438);
    static final Color SELECTION = new Color(0xD8EAE1);
    static final Color ROUTE = new Color(0xD8361F);

    private static final Color ACADEMIC = new Color(0x2C68AE);
    private static final Color HOSTEL = new Color(0x84499E);
    private static final Color FACILITY = new Color(0xB9661A);
    private static final Color GATE = new Color(0x3A4742);

    private static final String FONT = chooseFont();

    private Theme() {
    }

    /** Takes the first of these fonts that is installed. */
    private static String chooseFont() {
        List<String> installed = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames());
        for (String name : new String[] {"Segoe UI", "Helvetica Neue", "Inter", "Noto Sans"}) {
            if (installed.contains(name)) {
                return name;
            }
        }
        return Font.SANS_SERIF;
    }

    static Font font(int style, float size) {
        return new Font(FONT, style, 1).deriveFont(size);
    }

    /** Call once before the first window is made. */
    public static void install() {
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        MetalLookAndFeel.setCurrentTheme(new CampusTheme());
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (UnsupportedLookAndFeelException e) {
            throw new IllegalStateException("Metal is part of every JDK", e);
        }
    }

    /** The normal Metal look with our own colours and font. */
    private static class CampusTheme extends DefaultMetalTheme {
        private final FontUIResource plain = new FontUIResource(font(Font.PLAIN, 13.5f));

        @Override
        protected ColorUIResource getPrimary1() {
            return new ColorUIResource(PRIMARY);
        }

        @Override
        protected ColorUIResource getPrimary2() {
            return new ColorUIResource(SELECTION);
        }

        @Override
        protected ColorUIResource getPrimary3() {
            return new ColorUIResource(SELECTION);
        }

        @Override
        protected ColorUIResource getSecondary1() {
            return new ColorUIResource(BORDER);
        }

        @Override
        protected ColorUIResource getSecondary2() {
            return new ColorUIResource(LINE);
        }

        @Override
        protected ColorUIResource getSecondary3() {
            return new ColorUIResource(PANEL);
        }

        @Override
        protected ColorUIResource getBlack() {
            return new ColorUIResource(INK);
        }

        @Override
        public FontUIResource getControlTextFont() {
            return plain;
        }

        @Override
        public FontUIResource getSystemTextFont() {
            return plain;
        }

        @Override
        public FontUIResource getUserTextFont() {
            return plain;
        }

        @Override
        public FontUIResource getMenuTextFont() {
            return plain;
        }
    }

    // ---------- parts ----------

    static Color colourOf(Place place) {
        switch (place.getTypeName()) {
            case AcademicBlock.TYPE:
                return ACADEMIC;
            case Hostel.TYPE:
                return HOSTEL;
            case Facility.TYPE:
                return FACILITY;
            default:
                return GATE;
        }
    }

    static JLabel label(String text, int style, float size, Color colour) {
        JLabel label = new JLabel(text);
        label.setFont(font(style, size));
        label.setForeground(colour);
        return label;
    }

    static JLabel fieldLabel(String text, JComponent field) {
        JLabel label = label(text, Font.PLAIN, 13f, MUTED);
        label.setLabelFor(field);
        return label;
    }

    static JLabel heading(String text) {
        return label(text, Font.BOLD, 14f, INK);
    }

    /** Text of any length that wraps to the width of the panel. */
    static JTextArea paragraph(String text) {
        JTextArea area = new JTextArea();
        // otherwise a new text scrolls the list to its own position
        ((DefaultCaret) area.getCaret()).setUpdatePolicy(DefaultCaret.NEVER_UPDATE);
        area.setText(text);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setFont(font(Font.PLAIN, 13f));
        area.setForeground(MUTED);
        return area;
    }

    static JCheckBox checkBox(String text) {
        JCheckBox box = new JCheckBox(text);
        box.setOpaque(false);
        box.setIcon(new CheckIcon());
        box.setIconTextGap(9);
        box.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
        return box;
    }

    static JScrollPane scroll(JComponent content) {
        JScrollPane pane = new JScrollPane(content);
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.getViewport().setBackground(PANEL);
        pane.getVerticalScrollBar().setUI(new FlatScrollBarUI());
        pane.getVerticalScrollBar().setUnitIncrement(16);
        pane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return pane;
    }

    static String metres(double length) {
        return String.format("%,d m", Math.round(length));
    }

    static String minutes(double minutes) {
        long rounded = Math.max(1, Math.round(minutes));
        return rounded + " min";
    }

    static void smooth(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    /** Square with a tick, drawn by us because the Metal one looks old. */
    private static class CheckIcon implements Icon {
        private static final int SIZE = 17;

        @Override
        public void paintIcon(Component c, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            smooth(g);
            AbstractButton box = (AbstractButton) c;
            boolean selected = box.getModel().isSelected();
            g.setColor(selected ? PRIMARY : PANEL);
            g.fillRoundRect(x, y, SIZE - 1, SIZE - 1, 5, 5);
            g.setColor(selected || box.isFocusOwner() ? PRIMARY : BORDER);
            g.setStroke(new BasicStroke(box.isFocusOwner() ? 2f : 1f));
            g.drawRoundRect(x, y, SIZE - 1, SIZE - 1, 5, 5);
            if (selected) {
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawPolyline(new int[] {x + 4, x + 7, x + 12}, new int[] {y + 8, y + 11, y + 5}, 3);
            }
            g.dispose();
        }

        @Override
        public int getIconWidth() {
            return SIZE;
        }

        @Override
        public int getIconHeight() {
            return SIZE;
        }
    }
}
