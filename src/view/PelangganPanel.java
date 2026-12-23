package view;

import api.BoogorApiClient;
import controller.PelangganController;
import model.Pelanggan;
import view.dialog.PelangganDialog;
import view.tablemodel.PelangganTableModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Map;

public class PelangganPanel extends JPanel {
    private static final Color PAGE_BG = new Color(8, 22, 55);
    private static final Color CARD_BG = new Color(15, 32, 65);
    private static final Color TABLE_BG = new Color(9, 27, 61);
    private static final Color TABLE_ALT = new Color(12, 35, 75);
    private static final Color HEADER_BG = new Color(20, 48, 91);
    private static final Color INPUT_BG = new Color(10, 29, 64);
    private static final Color BLUE = new Color(47, 112, 245);
    private static final Color BLUE_HOVER = new Color(61, 128, 255);
    private static final Color TEXT = new Color(238, 244, 255);
    private static final Color MUTED = new Color(166, 190, 224);
    private static final Color GREEN = new Color(65, 190, 145);
    private static final Color RED = new Color(235, 91, 91);
    private static final Color BORDER = new Color(49, 78, 125);

    private final PelangganTableModel model = new PelangganTableModel();
    private final JTable table = new JTable(model);
    private final PlaceholderTextField searchField = new PlaceholderTextField("Cari nama, nomor HP, atau email...");
    private final JLabel liveLabel = new JLabel("Realtime: menghubungkan...");
    private final JLabel infoLabel = new JLabel(" ");
    private final JLabel pageLabel = new JLabel(" ");
    private final JButton btnNew = new JButton("Tambah pelanggan");
    private final JButton btnEdit = new JButton("Ubah");
    private final JButton btnDelete = new JButton("Hapus");
    private final JButton btnPrev = new JButton("Sebelumnya");
    private final JButton btnNext = new JButton("Berikutnya");
    private final PelangganController controller;
    private final Timer refreshTimer;
    private PelangganDialog dialog;

    public PelangganPanel(BoogorApiClient api) {
        controller = new PelangganController(this, api);
        refreshTimer = new Timer(400, e -> controller.reload());
        refreshTimer.setRepeats(false);
        buildUi();
        wire();
    }

    public void initialize() {
        controller.initialize();
    }

    private void buildUi() {
        setLayout(new BorderLayout(0, 11));
        setBackground(PAGE_BG);
        setBorder(BorderFactory.createEmptyBorder(12, 16, 8, 16));

        JLabel title = new JLabel("Pelanggan");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 25f));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel("Kelola data pelanggan.");
        subtitle.setFont(subtitle.getFont().deriveFont(Font.PLAIN, 13f));
        subtitle.setForeground(MUTED);

        JPanel titles = new JPanel(new GridLayout(0, 1, 0, 4));
        titles.setOpaque(false);
        titles.add(title);
        titles.add(subtitle);

        liveLabel.setFont(liveLabel.getFont().deriveFont(Font.BOLD, 12f));
        liveLabel.setForeground(GREEN);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 2, 2, 2));
        header.add(titles, BorderLayout.WEST);
        header.add(liveLabel, BorderLayout.EAST);

        searchField.setToolTipText("Nama, no HP, atau email");
        searchField.setPreferredSize(new Dimension(310, 42));
        searchField.setMinimumSize(new Dimension(220, 42));
        searchField.setBackground(INPUT_BG);
        searchField.setForeground(TEXT);
        searchField.setCaretColor(TEXT);
        searchField.setSelectionColor(BLUE);
        searchField.setSelectedTextColor(Color.WHITE);
        searchField.setFont(searchField.getFont().deriveFont(13f));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(0, 12, 0, 12)));

        JButton btnSearch = createButton("Cari", false);
        JButton btnRefresh = createButton("Muat ulang", false);
        styleButton(btnNew, true);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);
        toolbar.add(searchField);
        toolbar.add(btnSearch);
        toolbar.add(btnRefresh);
        toolbar.add(btnNew);

        JPanel north = new JPanel(new BorderLayout(0, 15));
        north.setOpaque(false);
        north.add(header, BorderLayout.NORTH);
        north.add(toolbar, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        configureTable();

        styleButton(btnEdit, false);
        styleButton(btnDelete, false);
        styleButton(btnPrev, false);
        styleButton(btnNext, false);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        actions.setOpaque(false);
        actions.add(btnEdit);
        actions.add(btnDelete);

        JPanel pager = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        pager.setOpaque(false);
        pageLabel.setForeground(MUTED);
        pageLabel.setFont(pageLabel.getFont().deriveFont(12f));
        pager.add(pageLabel);
        pager.add(btnPrev);
        pager.add(btnNext);

        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));
        south.add(actions, BorderLayout.WEST);
        south.add(pager, BorderLayout.EAST);

        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(7, 7, 6, 7)));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        scrollPane.setBackground(TABLE_BG);
        scrollPane.getViewport().setBackground(TABLE_BG);
        scrollPane.setViewportBorder(null);
        styleScrollBar(scrollPane.getVerticalScrollBar());
        styleScrollBar(scrollPane.getHorizontalScrollBar());

        card.add(scrollPane, BorderLayout.CENTER);
        card.add(south, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);

        infoLabel.setForeground(MUTED);
        infoLabel.setFont(infoLabel.getFont().deriveFont(12f));
        infoLabel.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));
        add(infoLabel, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> controller.search(searchField.getText()));
        searchField.addActionListener(e -> controller.search(searchField.getText()));
        btnRefresh.addActionListener(e -> controller.reload());
        btnPrev.addActionListener(e -> controller.previous());
        btnNext.addActionListener(e -> controller.next());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateButtons();
            }
        });

        updateButtons();
        setButtonAvailable(btnPrev, false);
        setButtonAvailable(btnNext, false);
    }

    private void configureTable() {
        table.setRowHeight(34);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setBackground(TABLE_BG);
        table.setForeground(TEXT);
        table.setSelectionBackground(new Color(34, 76, 139));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(25, 49, 87));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setAutoCreateRowSorter(false);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setFont(table.getFont().deriveFont(13f));
        table.setFocusable(false);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
        header.setBackground(HEADER_BG);
        header.setForeground(MUTED);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 11f));
        header.setReorderingAllowed(false);
        header.setResizingAllowed(true);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable source, Object value, boolean selected,
                    boolean focus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        source, value, selected, focus, row, column);
                label.setOpaque(true);
                label.setBackground(HEADER_BG);
                label.setForeground(MUTED);
                label.setFont(header.getFont());
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setVerticalAlignment(SwingConstants.CENTER);
                label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return label;
            }
        });

        for (int column = 0; column < table.getColumnModel().getColumnCount(); column++) {
            final int columnIndex = column;
            DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(
                        JTable source, Object value, boolean selected,
                        boolean focus, int row, int viewColumn) {
                    JLabel label = (JLabel) super.getTableCellRendererComponent(
                            source, value, selected, focus, row, viewColumn);
                    label.setOpaque(true);
                    label.setBackground(selected
                            ? source.getSelectionBackground()
                            : (row % 2 == 0 ? TABLE_BG : TABLE_ALT));
                    label.setForeground(selected ? Color.WHITE : TEXT);
                    label.setFont(source.getFont());
                    label.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

                    // ID dan nomor HP rata tengah; teks identitas tetap rata kiri.
                    if (columnIndex == 0 || columnIndex == 2) {
                        label.setHorizontalAlignment(SwingConstants.CENTER);
                    } else {
                        label.setHorizontalAlignment(SwingConstants.LEFT);
                    }
                    return label;
                }
            };
            table.getColumnModel().getColumn(column).setCellRenderer(cellRenderer);
        }

        // Semua kolom memakai lebar yang sama agar jarak visual benar-benar rata.
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        for (int column = 0; column < table.getColumnModel().getColumnCount(); column++) {
            table.getColumnModel().getColumn(column).setMinWidth(150);
            table.getColumnModel().getColumn(column).setPreferredWidth(240);
        }
    }

    private JButton createButton(String text, boolean primary) {
        JButton button = new JButton(text);
        styleButton(button, primary);
        return button;
    }

    private void styleButton(JButton button, boolean primary) {
        button.setUI(new BasicButtonUI() {
            @Override
            protected void paintText(Graphics g, javax.swing.JComponent c,
                                     java.awt.Rectangle textRect, String text) {
                JButton target = (JButton) c;
                Color old = g.getColor();
                g.setColor(target.isEnabled() ? target.getForeground()
                        : new Color(190, 207, 232));
                javax.swing.plaf.basic.BasicGraphicsUtils.drawStringUnderlineCharAt(
                        g, text, -1, textRect.x,
                        textRect.y + g.getFontMetrics().getAscent());
                g.setColor(old);
            }
        });
        button.setFont(button.getFont().deriveFont(Font.BOLD, 12f));
        button.setForeground(TEXT);
        button.setBackground(primary ? BLUE : new Color(24, 52, 94));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setEnabled(true);
        button.setRolloverEnabled(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? BLUE : BORDER, 1, true),
                BorderFactory.createEmptyBorder(7, 13, 7, 13)));
        button.setPreferredSize(new Dimension(
                Math.max(button.getPreferredSize().width, primary ? 150 : 88), 36));
        button.setMargin(new Insets(0, 8, 0, 8));
    }

    private void setButtonAvailable(JButton button, boolean enabled) {
        button.setEnabled(enabled);
        button.setForeground(enabled ? TEXT : new Color(190, 207, 232));
        button.setBackground(enabled
                ? new Color(24, 52, 94)
                : new Color(39, 65, 103));
        button.setOpaque(true);
    }

    private void styleScrollBar(JScrollBar bar) {
        bar.setPreferredSize(new Dimension(10, 10));
        bar.setUnitIncrement(16);
        bar.setBackground(TABLE_BG);
        bar.setForeground(new Color(49, 91, 151));
        bar.setBorder(null);
        bar.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = new Color(49, 91, 151);
                trackColor = TABLE_BG;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return zeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return zeroButton();
            }

            private JButton zeroButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));
                return button;
            }

            @Override
            protected void paintThumb(java.awt.Graphics g, javax.swing.JComponent c,
                                      java.awt.Rectangle bounds) {
                if (bounds.isEmpty() || !scrollbar.isEnabled()) {
                    return;
                }
                g.setColor(thumbColor);
                g.fillRoundRect(bounds.x + 2, bounds.y + 2,
                        Math.max(3, bounds.width - 4), Math.max(3, bounds.height - 4), 8, 8);
            }

            @Override
            protected void paintTrack(java.awt.Graphics g, javax.swing.JComponent c,
                                      java.awt.Rectangle bounds) {
                g.setColor(trackColor);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
        });
    }

    private void wire() {
        btnNew.addActionListener(e -> openDialog(null));
        btnEdit.addActionListener(e -> {
            Pelanggan p = selected();
            if (p != null) {
                openDialog(p);
            }
        });
        btnDelete.addActionListener(e -> {
            Pelanggan p = selected();
            if (p != null && JOptionPane.showConfirmDialog(this,
                    "Hapus pelanggan " + p.getNama() + "?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                controller.delete(p.getId());
            }
        });
    }

    private void openDialog(Pelanggan existing) {
        PelangganDialog dlg = new PelangganDialog(SwingUtilities.getWindowAncestor(this), existing);
        dialog = dlg;
        Integer editingId = existing == null ? null : existing.getId();
        dlg.setOnSubmit(p -> controller.save(p, editingId));
        dlg.setVisible(true);
        dialog = null;
    }

    private Pelanggan selected() {
        int row = table.getSelectedRow();
        return row < 0 ? null : model.getRow(table.convertRowIndexToModel(row));
    }

    private void updateButtons() {
        boolean has = selected() != null;
        setButtonAvailable(btnEdit, has);
        setButtonAvailable(btnDelete, has);
    }

    // ---------- dipanggil BoogorFrame (WebSocket) ----------

    public void setRealtimeStatus(boolean connected) {
        liveLabel.setForeground(connected ? GREEN : new Color(238, 177, 75));
        liveLabel.setText(connected
                ? "Realtime: terhubung"
                : "Realtime: terputus, mencoba menyambung ulang");
    }

    public void onRealtime(String name, Map<String, Object> data) {
        if (name.startsWith("pelanggan.")) {
            infoLabel.setForeground(MUTED);
            infoLabel.setText("Realtime: " + name + " " + BoogorApiClient.text(data.get("nama")));
            refreshTimer.restart();
        }
    }

    public void showPelanggan(List<Pelanggan> items, boolean hasMore, int offset) {
        model.setRows(items);
        pageLabel.setText(items.isEmpty()
                ? "Tidak ada data"
                : "Menampilkan " + (offset + 1) + "-" + (offset + items.size()));
        setButtonAvailable(btnPrev, offset > 0);
        setButtonAvailable(btnNext, hasMore);
        updateButtons();
    }

    public void closeDialog() {
        if (dialog != null) {
            dialog.dispose();
        }
    }

    public void setBusy(boolean busy) {
        setCursor(Cursor.getPredefinedCursor(busy ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
        if (dialog != null) {
            dialog.setSubmitting(busy);
        }
        if (busy) {
            infoLabel.setForeground(MUTED);
            infoLabel.setText("Memproses...");
        }
    }

    public void showInfo(String message) {
        infoLabel.setForeground(GREEN);
        infoLabel.setText(message);
    }

    public void showError(String message) {
        infoLabel.setForeground(RED);
        infoLabel.setText(message);
        JOptionPane.showMessageDialog(
                dialog != null ? dialog : this,
                message, "Gagal", JOptionPane.ERROR_MESSAGE);
    }

    private static final class PlaceholderTextField extends JTextField {
        private final String placeholder;

        private PlaceholderTextField(String placeholder) {
            super(20);
            this.placeholder = placeholder;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (getText().isEmpty() && !isFocusOwner()) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(new Color(139, 163, 198));
                g2.setFont(getFont().deriveFont(Font.PLAIN, 12f));
                Insets insets = getInsets();
                g2.drawString(placeholder, insets.left + 2,
                        getHeight() / 2 + g2.getFontMetrics().getAscent() / 2 - 2);
                g2.dispose();
            }
        }
    }

}