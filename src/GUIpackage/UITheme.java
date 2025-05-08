package GUIpackage;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.Locale;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.JToggleButton;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.SwingConstants;
import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.border.Border;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.InsetsUIResource;
import javax.swing.plaf.UIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicProgressBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.text.JTextComponent;

/**
 * Look and feel of the whole app. Call {@link #install()} once before creating any window, and
 * {@link #styleFrame} in each frame after initComponents(), so the NetBeans forms stay untouched.
 */
public final class UITheme {

    static final Color PAGE = new Color(241, 245, 249);
    static final Color SURFACE = Color.WHITE;
    static final Color BORDER = new Color(203, 213, 225);
    static final Color TEXT = new Color(30, 41, 59);
    static final Color MUTED = new Color(71, 85, 105);
    static final Color NAVY = new Color(30, 41, 59);
    static final Color EMERALD = new Color(4, 120, 87);

    private static final Color FOCUS = new Color(16, 185, 129);
    private static final Color STRIPE = new Color(248, 250, 252);
    private static final Color SELECTION = new Color(209, 250, 229);
    private static final Color DISABLED = new Color(148, 163, 184);

    // A missing font silently becomes "Dialog", so compare the family that was actually resolved
    private static final String FONT_FAMILY =
            "Segoe UI".equals(new Font("Segoe UI", Font.PLAIN, 12).getFamily(Locale.ROOT))
            ? "Segoe UI" : Font.SANS_SERIF;

    private static final int INPUT_HEIGHT = 28;
    private static final int MAX_BUTTON_FONT = 14; // the forms' 18pt does not fit their fixed widths in Segoe UI

    private UITheme() {
    }

    // --- look and feel ---

    /** Installs Nimbus with the app's palette, or the system look and feel if Nimbus is unavailable. */
    public static void install() {
        // Nimbus derives its other colors from these, so they must be set first
        putColor("control", PAGE);
        putColor("info", SURFACE);
        putColor("text", TEXT);
        putColor("nimbusBase", new Color(30, 58, 95));
        putColor("nimbusBlueGrey", new Color(148, 163, 184));
        putColor("nimbusLightBackground", SURFACE);
        putColor("nimbusFocus", FOCUS);
        putColor("nimbusSelectionBackground", new Color(51, 65, 85));
        putColor("nimbusSelectedText", Color.WHITE);

        FontUIResource font = new FontUIResource(font(Font.PLAIN, 12));
        if (installNimbus()) {
            UIDefaults defaults = UIManager.getLookAndFeelDefaults();
            defaults.put("defaultFont", font);
            defaults.put("TextField.contentMargins", new InsetsUIResource(6, 8, 6, 8));
            defaults.put("PasswordField.contentMargins", new InsetsUIResource(6, 8, 6, 8));
        } else {
            for (Object key : new ArrayList<>(UIManager.getLookAndFeelDefaults().keySet())) {
                if (key instanceof String name && name.endsWith(".font")) {
                    UIManager.put(name, font);
                }
            }
        }
    }

    private static boolean installNimbus() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return true;
                }
            }
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
            Logger.getLogger(UITheme.class.getName()).log(Level.WARNING, "Using the default look and feel", e);
        }
        return false;
    }

    private static void putColor(String key, Color color) {
        UIManager.put(key, new ColorUIResource(color));
    }

    static Font font(int style, int size) {
        return new Font(FONT_FAMILY, style, size);
    }

    // --- frames ---

    /** Themes everything in the frame, then sizes and centers it. */
    public static void styleFrame(JFrame frame, String title) {
        frame.setTitle(title);
        applyTheme(frame.getContentPane());
        packAndCenter(frame);
    }

    static void packAndCenter(JFrame frame) {
        frame.pack();
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        frame.setSize(Math.min(frame.getWidth(), screen.width), Math.min(frame.getHeight(), screen.height));
        frame.setLocationRelativeTo(null);
    }

    /**
     * Moves a form's message label to a full-width strip below the form. In the generated layouts it sits at
     * a fixed position, where the themed (taller) inputs would cover it. Call before styleFrame.
     */
    static void dockStatus(JFrame frame, JLabel status) {
        JPanel root = new JPanel(new BorderLayout());
        root.add(frame.getContentPane(), BorderLayout.CENTER);
        root.add(status, BorderLayout.SOUTH);
        frame.setContentPane(root);
        status.setText(" "); // reserves the height of one line
        status.setHorizontalAlignment(SwingConstants.CENTER);
        status.setBorder(BorderFactory.createEmptyBorder(4, 12, 12, 12));
    }

    static JPanel card(LayoutManager layout) {
        JPanel card = new JPanel(layout);
        card.setBackground(SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)));
        return card;
    }

    // --- existing components ---

    /**
     * Restyles generated components recursively. Only colors, fonts and borders change; layout managers and
     * their constraints are left alone.
     */
    public static void applyTheme(Container root) {
        theme(root, false);
    }

    private static void theme(Component c, boolean inCard) {
        if (c instanceof JTable table) {
            styleTable(table);
        } else if (c instanceof JButton button) {
            if ("Close".equals(button.getText())) {
                styleSecondaryButton(button);
            } else if (isTile(button.getParent())) {
                styleTileButton(button);
            } else {
                stylePrimaryButton(button);
            }
        } else if (c instanceof JTextComponent text) {
            useThemeFont(text);
            text.setBackground(SURFACE);
            text.setForeground(TEXT);
            Dimension size = text.getPreferredSize();
            if (text.isPreferredSizeSet() && size.height < INPUT_HEIGHT) {
                text.setPreferredSize(new Dimension(size.width, INPUT_HEIGHT));
            }
        } else if (c instanceof JComboBox<?> comboBox) {
            useThemeFont(comboBox);
            if (hasOwnBorder(comboBox)) {
                comboBox.setBorder(null);
                comboBox.updateUI(); // reinstalls the look and feel's border
            }
        } else if (c instanceof JLabel label) {
            useThemeFont(label);
            label.setForeground(TEXT);
        } else if (c instanceof JToggleButton toggle) { // includes radio buttons and check boxes
            useThemeFont(toggle);
            toggle.setForeground(TEXT);
            toggle.setOpaque(false);
        } else if (c instanceof JSeparator separator) {
            separator.setForeground(BORDER);
            separator.setBackground(BORDER);
        } else if (c instanceof JScrollPane scrollPane) {
            Component view = scrollPane.getViewport().getView();
            scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));
            scrollPane.getViewport().setBackground(view instanceof JPanel ? PAGE : SURFACE);
            if (view != null) {
                theme(view, inCard);
            }
        } else if (c instanceof Container container) {
            boolean isCard = container instanceof JPanel panel && themePanel(panel, inCard);
            for (Component child : container.getComponents()) {
                theme(child, inCard || isCard);
            }
        }
    }

    /** The outermost panel with a border becomes a white card, and panels inside it become transparent. */
    private static boolean themePanel(JPanel panel, boolean inCard) {
        boolean bordered = hasOwnBorder(panel);
        if (inCard) {
            panel.setOpaque(false);
            if (bordered) {
                panel.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2)); // same insets as before
            }
            return false;
        }
        if (bordered) {
            panel.setBackground(SURFACE);
            panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                    BorderFactory.createEmptyBorder(1, 1, 1, 1)));
            return true;
        }
        if (isTile(panel)) {
            panel.setBackground(SURFACE);
            panel.setBorder(BorderFactory.createLineBorder(BORDER));
            return true;
        }
        panel.setBackground(PAGE);
        return false;
    }

    /** A dashboard tile: an icon above a button. */
    private static boolean isTile(Container container) {
        boolean icon = false;
        boolean button = false;
        for (Component child : container.getComponents()) {
            icon |= child instanceof JLabel label && label.getIcon() != null;
            button |= child instanceof JButton;
        }
        return icon && button;
    }

    /** False for the borders that the look and feel installs by itself. */
    private static boolean hasOwnBorder(JComponent c) {
        Border border = c.getBorder();
        return border != null && !(border instanceof UIResource);
    }

    /** Keeps the size and style that the form chose. */
    private static void useThemeFont(JComponent c) {
        Font font = c.getFont();
        if (font != null && !(font instanceof UIResource)) {
            c.setFont(font(font.getStyle(), font.getSize()));
        }
    }

    // --- buttons ---

    public static void stylePrimaryButton(JButton button) {
        styleButton(button, Color.WHITE, new FlatButtonUI(EMERALD, new Color(6, 95, 70),
                new Color(6, 78, 59), null, Color.WHITE));
    }

    public static void styleSecondaryButton(JButton button) {
        styleButton(button, TEXT, new FlatButtonUI(SURFACE, new Color(226, 232, 240), BORDER, BORDER, FOCUS));
    }

    public static void styleDangerButton(JButton button) {
        styleButton(button, Color.WHITE, new FlatButtonUI(new Color(185, 28, 28), new Color(153, 27, 27),
                new Color(127, 29, 29), null, Color.WHITE));
    }

    /** Navy, for dashboard navigation: a page full of primary buttons would have no primary action. */
    static void styleTileButton(JButton button) {
        styleButton(button, Color.WHITE, new FlatButtonUI(NAVY, new Color(51, 65, 85),
                new Color(15, 23, 42), null, FOCUS));
    }

    private static void styleButton(JButton button, Color foreground, FlatButtonUI ui) {
        Font old = button.getFont();
        int size = old == null ? 12 : Math.min(old.getSize(), MAX_BUTTON_FONT);
        button.setUI(ui);
        button.setFont(font(Font.BOLD, size));
        button.setForeground(foreground);
        button.setBackground(ui.normal);
        button.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        button.setOpaque(false); // the parent shows behind the rounded corners
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /** Nimbus only tints its gradient with a button's background, so the flat style needs its own painting. */
    private static final class FlatButtonUI extends BasicButtonUI {

        private static final int ARC = 10;

        private final Color normal;
        private final Color hover;
        private final Color pressed;
        private final Color outline; // null for none
        private final Color focus;

        FlatButtonUI(Color normal, Color hover, Color pressed, Color outline, Color focus) {
            this.normal = normal;
            this.hover = hover;
            this.pressed = pressed;
            this.outline = outline;
            this.focus = focus;
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            ButtonModel model = ((AbstractButton) c).getModel();
            int width = c.getWidth();
            int height = c.getHeight();
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (!model.isEnabled()) {
                g2.setColor(DISABLED);
            } else if (model.isArmed() && model.isPressed()) {
                g2.setColor(pressed);
            } else {
                g2.setColor(model.isRollover() ? hover : normal);
            }
            g2.fillRoundRect(0, 0, width, height, ARC, ARC);
            if (outline != null) {
                g2.setColor(outline);
                g2.drawRoundRect(0, 0, width - 1, height - 1, ARC, ARC);
            }
            if (c.hasFocus()) {
                g2.setColor(focus);
                g2.drawRoundRect(2, 2, width - 5, height - 5, ARC - 4, ARC - 4);
            }
            g2.dispose();
            super.paint(g, c);
        }
    }

    // --- tables and progress bars ---

    public static void styleTable(JTable table) {
        table.setFont(font(Font.PLAIN, 12));
        table.setRowHeight(28);
        table.setBackground(SURFACE);
        table.setForeground(TEXT);
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setGridColor(new Color(226, 232, 240));
        table.setFillsViewportHeight(true);

        // JTable registers separate renderers for these, so replacing the one for Object is not enough
        CellRenderer renderer = new CellRenderer(UITheme::format);
        for (Class<?> type : new Class<?>[]{Object.class, Number.class, Float.class, Double.class}) {
            table.setDefaultRenderer(type, renderer);
        }
        table.getTableHeader().setDefaultRenderer(new HeaderRenderer());
        table.getTableHeader().setReorderingAllowed(false);
    }

    private static String format(Object value) {
        if (value instanceof Double) {
            return String.format("%,.2f", value);
        }
        return value == null ? "" : value.toString();
    }

    private static int alignment(JTable table, int column) {
        return Number.class.isAssignableFrom(table.getColumnClass(column))
                ? SwingConstants.RIGHT : SwingConstants.LEFT;
    }

    /** Striped rows, with numeric columns aligned to the right. */
    static final class CellRenderer extends DefaultTableCellRenderer {

        private final transient Function<Object, String> format;

        CellRenderer(Function<Object, String> format) {
            this.format = format;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, format.apply(value), selected, false, row, column);
            if (!selected) {
                setBackground(row % 2 == 0 ? SURFACE : STRIPE);
                setForeground(TEXT);
            }
            setHorizontalAlignment(alignment(table, column));
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            return this;
        }
    }

    private static final class HeaderRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                boolean focused, int row, int column) {
            String text = (value == null ? "" : value.toString()) + sortArrow(table, column);
            super.getTableCellRendererComponent(table, text, false, false, row, column);
            setFont(font(Font.BOLD, 12));
            setBackground(NAVY);
            setForeground(Color.WHITE);
            setHorizontalAlignment(alignment(table, column));
            setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
            return this;
        }

        private static String sortArrow(JTable table, int column) {
            RowSorter<?> sorter = table.getRowSorter();
            if (sorter == null || sorter.getSortKeys().isEmpty()) {
                return "";
            }
            RowSorter.SortKey key = sorter.getSortKeys().get(0);
            if (key.getColumn() != table.convertColumnIndexToModel(column)
                    || key.getSortOrder() == SortOrder.UNSORTED) {
                return "";
            }
            return key.getSortOrder() == SortOrder.ASCENDING ? " \u25B2" : " \u25BC";
        }
    }

    static void styleProgressBar(JProgressBar bar) {
        // Nimbus ignores a progress bar's colors
        bar.setUI(new BasicProgressBarUI() {
            @Override
            protected Color getSelectionForeground() {
                return Color.WHITE; // text over the filled part
            }

            @Override
            protected Color getSelectionBackground() {
                return TEXT; // text over the empty part
            }
        });
        bar.setForeground(EMERALD);
        bar.setBackground(new Color(226, 232, 240));
        bar.setOpaque(true);
        bar.setBorderPainted(false);
        bar.setFont(font(Font.BOLD, 12));
        bar.setPreferredSize(new Dimension(260, 22));
    }

    /** Navy banner strip shared by dashboards and data frames. */
    static JPanel headerBar(String title, String subtitle, Component rightAction) {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, EMERALD),
                BorderFactory.createEmptyBorder(14, 20, 14, 20)));

        JPanel titles = new JPanel(new BorderLayout(0, 2));
        titles.setOpaque(false);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(font(Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        titles.add(titleLabel, BorderLayout.NORTH);

        if (subtitle != null && !subtitle.isEmpty()) {
            JLabel subLabel = new JLabel(subtitle);
            subLabel.setFont(font(Font.PLAIN, 12));
            subLabel.setForeground(new Color(203, 213, 225));
            titles.add(subLabel, BorderLayout.SOUTH);
        }
        header.add(titles, BorderLayout.CENTER);

        if (rightAction != null) {
            JPanel right = new JPanel(new BorderLayout());
            right.setOpaque(false);
            right.add(rightAction, BorderLayout.CENTER);
            header.add(right, BorderLayout.EAST);
        }
        return header;
    }
}
