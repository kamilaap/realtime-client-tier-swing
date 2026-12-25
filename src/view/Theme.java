package view;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;

/** Warna dan gaya bersama untuk semua halaman BOOGOR. */
public final class Theme {
    public static final Color NAVY = new Color(0x0B1A3A);
    public static final Color BLUE = new Color(0x2563EB);
    public static final Color TEXT = new Color(0x111827);
    public static final Color MUTED = new Color(0x64748B);
    public static final Color BORDER = new Color(0xD7DEE8);
    public static final Color SURFACE = Color.WHITE;
    public static final Color SOFT = new Color(0xF1F5F9);
    public static final Color SELECT = new Color(0xDBEAFE);

    private Theme() {
    }

    private static Border box(Color line, int v, int h) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(line, 1, true),
                BorderFactory.createEmptyBorder(v, h, v, h));
    }

    public static void field(JTextField f) {
        f.setForeground(TEXT);
        f.setBackground(SURFACE);
        f.setFont(f.getFont().deriveFont(13f));
        f.setBorder(box(BORDER, 8, 10));
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { f.setBorder(box(BLUE, 8, 10)); }
            @Override public void focusLost(FocusEvent e) { f.setBorder(box(BORDER, 8, 10)); }
        });
    }

    public static void button(JButton b, boolean primary) {
        b.setUI(new BasicButtonUI());
        b.setFont(b.getFont().deriveFont(Font.BOLD, 12f));
        b.setForeground(primary ? Color.WHITE : TEXT);
        b.setBackground(primary ? BLUE : SURFACE);
        b.setOpaque(true);
        b.setBorder(box(primary ? BLUE : BORDER, 8, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void table(JTable t) {
        t.setRowHeight(36);
        t.setShowVerticalLines(false);
        t.setGridColor(BORDER);
        t.setForeground(TEXT);
        t.setSelectionBackground(SELECT);
        t.setSelectionForeground(TEXT);
        t.setFillsViewportHeight(true);
        t.getTableHeader().setReorderingAllowed(false);

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v,
                    boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(tb, v, sel, false, row, col);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                setBackground(sel ? SELECT : row % 2 == 0 ? SURFACE : SOFT);
                return this;
            }
        });

        t.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v,
                    boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(tb, v, false, false, row, col);
                setBackground(SOFT);
                setForeground(MUTED);
                setFont(getFont().deriveFont(Font.BOLD, 12f));
                setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                return this;
            }
        });
    }

    /** Panggil tepat sebelum pack(): header navy + gaya untuk semua komponen dialog. */
    public static void dialog(JDialog d) {
        JPanel body = (JPanel) d.getContentPane();
        style(body);
        body.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JLabel title = new JLabel(d.getTitle());
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        title.setForeground(Color.WHITE);
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        header.add(title);

        JPanel root = new JPanel(new BorderLayout());
        root.add(header, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        d.setContentPane(root);
        d.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }

    private static void style(Component c) {
        if (c instanceof JButton b) {
            button(b, "Simpan".equals(b.getText()));
        } else if (c instanceof JTextField f) {
            field(f);
        } else if (c instanceof JComboBox<?> || c instanceof JSpinner) {
            c.setBackground(SURFACE);
            c.setPreferredSize(new Dimension(c.getPreferredSize().width, 34));
        } else if (c instanceof JScrollPane s) {
            s.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        } else if (c instanceof JLabel l) {
            l.setForeground(MUTED);
        } else if (c instanceof JPanel p) {
            p.setBackground(SURFACE);
            for (Component child : p.getComponents()) {
                style(child);
            }
        }
    }
}