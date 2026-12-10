package restaurant.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Colors, fonts and small helper methods for the Dark Green + White theme. */
public class Theme {
    public static final Color DARK_GREEN = new Color(27, 94, 32);
    public static final Color GREEN = new Color(46, 125, 50);
    public static final Color LIGHT_GREEN = new Color(232, 245, 233);
    public static final Color WHITE = Color.WHITE;

    public static final Font NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font TITLE = new Font("Segoe UI", Font.BOLD, 24);

    public static JButton button(String text) {
        JButton b = new JButton(text);
        b.setBackground(GREEN);
        b.setForeground(WHITE);
        b.setFont(BOLD);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(TITLE);
        l.setForeground(DARK_GREEN);
        return l;
    }

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BOLD);
        l.setForeground(DARK_GREEN);
        return l;
    }

    public static JTextField field() {
        JTextField f = new JTextField();
        f.setFont(NORMAL);
        f.setPreferredSize(new Dimension(220, 32));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(GREEN), new EmptyBorder(2, 6, 2, 6)));
        return f;
    }

    /** A table model whose cells cannot be edited. */
    public static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /** Makes a JTable green and white, and returns it inside a scroll pane. */
    public static JScrollPane scroll(JTable table) {
        table.setRowHeight(28);
        table.setFont(NORMAL);
        table.setGridColor(LIGHT_GREEN);
        table.setSelectionBackground(GREEN);
        table.setSelectionForeground(WHITE);
        table.getTableHeader().setBackground(DARK_GREEN);
        table.getTableHeader().setForeground(WHITE);
        table.getTableHeader().setFont(BOLD);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(LIGHT_GREEN));
        sp.getViewport().setBackground(WHITE);
        return sp;
    }

    /** Adds "label + input" as one row of a GridBagLayout form. */
    public static void addFormRow(JPanel form, int row, String labelText, JComponent input) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 15);
        c.gridy = row;
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        form.add(label(labelText), c);
        c.gridx = 1;
        form.add(input, c);
    }

    /** A green and white tabbed pane. */
    public static JTabbedPane tabs() {
        UIManager.put("TabbedPane.selected", LIGHT_GREEN);
        UIManager.put("TabbedPane.contentAreaColor", WHITE);
        JTabbedPane t = new JTabbedPane();
        t.setFont(new Font("Segoe UI", Font.BOLD, 15));
        t.setForeground(DARK_GREEN);
        t.setBackground(WHITE);
        return t;
    }

    /** A white panel with padding, used as the base of every page. */
    public static JPanel page() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(WHITE);
        p.setBorder(new EmptyBorder(20, 25, 20, 25));
        return p;
    }
}
