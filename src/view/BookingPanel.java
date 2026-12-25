package view;

import api.BoogorApiClient;
import controller.BookingController;
import model.Booking;
import model.Pelanggan;
import view.dialog.BookingDialog;
import view.tablemodel.BookingTableModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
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
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.util.List;
import java.util.Map;

public class BookingPanel extends JPanel {
    private static final Color PAGE_BG = new Color(8, 22, 55);
    private static final Color CARD_BG = new Color(15, 32, 65);
    private static final Color TABLE_BG = new Color(9, 27, 61);
    private static final Color TABLE_ALT = new Color(12, 35, 75);
    private static final Color HEADER_BG = new Color(20, 48, 91);
    private static final Color INPUT_BG = new Color(10, 29, 64);
    private static final Color BLUE = new Color(47, 112, 245);
    private static final Color TEXT = new Color(238, 244, 255);
    private static final Color MUTED = new Color(166, 190, 224);
    private static final Color GREEN = new Color(65, 190, 145);
    private static final Color RED = new Color(235, 91, 91);
    private static final Color AMBER = new Color(238, 177, 75);
    private static final Color BORDER = new Color(49, 78, 125);

    private final BookingTableModel model = new BookingTableModel();
    private final JTable table = new JTable(model);

    private final JTextField searchField = new JTextField(14);
    private final JTextField dateField = new JTextField(9);
    private final JComboBox<String> statusBox = new JComboBox<>(
            new String[]{"Semua status", "Menunggu", "Dikonfirmasi", "Selesai", "Dibatalkan"});
    private final JLabel liveLabel = new JLabel("Realtime: menghubungkan...");
    private final JLabel infoLabel = new JLabel(" ");
    private final JLabel pageLabel = new JLabel(" ");

    private final JButton btnNew = new JButton("Booking baru");
    private final JButton btnEdit = new JButton("Ubah");
    private final JButton btnConfirm = new JButton("Konfirmasi");
    private final JButton btnDone = new JButton("Selesai");
    private final JButton btnCancel = new JButton("Batalkan");
    private final JButton btnDelete = new JButton("Hapus");
    private final JButton btnPrev = new JButton("Sebelumnya");
    private final JButton btnNext = new JButton("Berikutnya");

    private final BookingController controller;
    private final Timer refreshTimer;

    private BookingDialog dialog;

    private List<Map<String, Object>> lapanganCache = List.of();
    private List<Pelanggan> pelangganCache = List.of();

    private boolean lapanganLoaded;

    public BookingPanel(BoogorApiClient api) {

        controller = new BookingController(this, api);

        refreshTimer = new Timer(400, e -> controller.reload());
        refreshTimer.setRepeats(false);

        buildUi();
        wire();
    }

    public void initialize() {
        lapanganLoaded = false;
        btnNew.setEnabled(false);

        controller.initialize();
    }

    private void buildUi() {

        setLayout(new BorderLayout(0, 12));
        setBackground(PAGE_BG);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 14, 20));

        JLabel title = new JLabel("Booking");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 25f));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel("Atur jadwal dan kelola pemesanan lapangan.");
        subtitle.setFont(subtitle.getFont().deriveFont(13f));
        subtitle.setForeground(MUTED);

        JPanel titles = new JPanel(new GridLayout(0, 1, 0, 4));
        titles.setOpaque(false);
        titles.add(title);
        titles.add(subtitle);

        liveLabel.setFont(liveLabel.getFont().deriveFont(Font.BOLD, 12f));
        liveLabel.setForeground(GREEN);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(titles, BorderLayout.WEST);
        header.add(liveLabel, BorderLayout.EAST);

        styleTextField(searchField, "Kode booking atau nama pelanggan");
        styleTextField(dateField, "yyyy-MM-dd");
        statusBox.setPreferredSize(new Dimension(145, 40));
        statusBox.setBackground(INPUT_BG);
        statusBox.setForeground(TEXT);
        statusBox.setFont(statusBox.getFont().deriveFont(12f));
        statusBox.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        statusBox.setFocusable(false);
        statusBox.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton arrow = new JButton("▾");
                arrow.setFont(arrow.getFont().deriveFont(Font.BOLD, 11f));
                arrow.setForeground(MUTED);
                arrow.setBackground(INPUT_BG);
                arrow.setBorder(BorderFactory.createEmptyBorder());
                arrow.setFocusPainted(false);
                arrow.setContentAreaFilled(true);
                return arrow;
            }
        });
        statusBox.setRenderer((list, value, index, selected, focus) -> {
            JLabel label = new JLabel(value == null ? "" : value.toString());
            label.setOpaque(true);
            label.setFont(label.getFont().deriveFont(12f));
            label.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
            label.setBackground(selected ? new Color(34, 76, 139) : INPUT_BG);
            label.setForeground(TEXT);
            return label;
        });

        JButton btnSearch = new JButton("Cari");
        JButton btnRefresh = new JButton("Muat ulang");
        styleButton(btnSearch, false);
        styleButton(btnRefresh, false);
        styleButton(btnNew, true);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);
        toolbar.add(searchField);
        JLabel dateLabel = new JLabel("Tanggal");
        dateLabel.setForeground(MUTED);
        dateLabel.setFont(dateLabel.getFont().deriveFont(Font.BOLD, 12f));
        toolbar.add(dateLabel);
        toolbar.add(dateField);
        toolbar.add(statusBox);
        toolbar.add(btnSearch);
        toolbar.add(btnRefresh);
        toolbar.add(btnNew);

        JPanel north = new JPanel(new BorderLayout(0, 14));
        north.setOpaque(false);
        north.add(header, BorderLayout.NORTH);
        north.add(toolbar, BorderLayout.CENTER);

        add(north, BorderLayout.NORTH);

        configureTable();

        styleButton(btnEdit, false);
        styleButton(btnConfirm, false);
        styleButton(btnDone, false);
        styleButton(btnCancel, false);
        styleButton(btnDelete, false);
        styleButton(btnPrev, false);
        styleButton(btnNext, false);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        actions.setOpaque(false);
        actions.add(btnEdit);
        actions.add(btnConfirm);
        actions.add(btnDone);
        actions.add(btnCancel);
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

        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(9, 9, 8, 9)));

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

        btnSearch.addActionListener(e -> search());
        searchField.addActionListener(e -> search());
        dateField.addActionListener(e -> search());

        btnRefresh.addActionListener(e -> controller.reload());

        btnPrev.addActionListener(e -> controller.previous());
        btnNext.addActionListener(e -> controller.next());
        statusBox.addActionListener(e -> search());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateButtons();
            }
        });

        setButtonAvailable(btnPrev, false);
        setButtonAvailable(btnNext, false);
        updateButtons();
    }

    private void styleTextField(JTextField field, String tooltip) {
        field.setToolTipText(tooltip);
        field.setPreferredSize(new Dimension(field == dateField ? 125 : 205, 40));
        field.setBackground(INPUT_BG);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setSelectionColor(BLUE);
        field.setSelectedTextColor(Color.WHITE);
        field.setFont(field.getFont().deriveFont(12f));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));
    }

    private void configureTable() {
        table.setRowHeight(36);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setBackground(TABLE_BG);
        table.setForeground(TEXT);
        table.setSelectionBackground(new Color(34, 76, 139));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(25, 49, 87));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFont(table.getFont().deriveFont(12f));
        table.setFocusable(false);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));
        header.setBackground(HEADER_BG);
        header.setForeground(MUTED);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 11f));
        header.setReorderingAllowed(false);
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
                label.setBorder(BorderFactory.createEmptyBorder(0, 7, 0, 7));
                return label;
            }
        });

        for (int column = 0; column < table.getColumnModel().getColumnCount(); column++) {
            final int columnIndex = column;
            if (columnIndex == BookingTableModel.COL_STATUS) {
                table.getColumnModel().getColumn(column).setCellRenderer(
                        new BookingTableModel.StatusRenderer() {
                            @Override
                            public Component getTableCellRendererComponent(
                                    JTable source, Object value, boolean selected,
                                    boolean focus, int row, int viewColumn) {
                                Component component = super.getTableCellRendererComponent(
                                        source, value, selected, focus, row, viewColumn);
                                if (component instanceof JLabel label) {
                                    label.setOpaque(true);
                                    label.setHorizontalAlignment(SwingConstants.CENTER);
                                    label.setBackground(selected ? source.getSelectionBackground()
                                            : (row % 2 == 0 ? TABLE_BG : TABLE_ALT));
                                }
                                return component;
                            }
                        });
                continue;
            }

            table.getColumnModel().getColumn(column).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(
                        JTable source, Object value, boolean selected,
                        boolean focus, int row, int viewColumn) {
                    JLabel label = (JLabel) super.getTableCellRendererComponent(
                            source, value, selected, focus, row, viewColumn);
                    label.setOpaque(true);
                    label.setBackground(selected ? source.getSelectionBackground()
                            : (row % 2 == 0 ? TABLE_BG : TABLE_ALT));
                    label.setForeground(selected ? Color.WHITE : TEXT);
                    label.setFont(source.getFont());
                    label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                    label.setHorizontalAlignment(columnIndex == 6 || columnIndex == 7
                            ? SwingConstants.RIGHT : SwingConstants.LEFT);
                    return label;
                }
            });
        }

        int[] widths = {65, 145, 145, 145, 105, 100, 100, 100, 105};
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        for (int i = 0; i < Math.min(widths.length, table.getColumnModel().getColumnCount()); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            table.getColumnModel().getColumn(i).setMinWidth(65);
        }
    }

    private void styleButton(JButton button, boolean primary) {
        button.setUI(new BasicButtonUI() {
            @Override
            protected void paintText(Graphics g, javax.swing.JComponent c,
                                     Rectangle textRect, String text) {
                JButton target = (JButton) c;
                Color old = g.getColor();
                g.setColor(target.isEnabled() ? target.getForeground() : new Color(190, 207, 232));
                g.setFont(target.getFont());
                java.awt.FontMetrics metrics = g.getFontMetrics();
                int x = textRect.x + Math.max(0, (textRect.width - metrics.stringWidth(text)) / 2);
                int y = textRect.y + (textRect.height - metrics.getHeight()) / 2 + metrics.getAscent();
                g.drawString(text, x, y);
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
        button.setRolloverEnabled(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? BLUE : BORDER, 1, true),
                BorderFactory.createEmptyBorder(7, 13, 7, 13)));
        button.setPreferredSize(new Dimension(
                Math.max(button.getPreferredSize().width, primary ? 135 : 82), 36));
    }

    private void setButtonAvailable(JButton button, boolean enabled) {
        button.setEnabled(enabled);
        button.setForeground(enabled ? TEXT : new Color(190, 207, 232));
        button.setBackground(enabled ? new Color(24, 52, 94) : new Color(39, 65, 103));
        button.setOpaque(true);
    }

    private void styleScrollBar(JScrollBar bar) {
        bar.setPreferredSize(new Dimension(10, 10));
        bar.setUnitIncrement(16);
        bar.setBackground(TABLE_BG);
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
            protected void paintThumb(Graphics g, javax.swing.JComponent c, Rectangle bounds) {
                if (bounds.isEmpty() || !scrollbar.isEnabled()) {
                    return;
                }
                g.setColor(thumbColor);
                g.fillRoundRect(bounds.x + 2, bounds.y + 2,
                        Math.max(3, bounds.width - 4), Math.max(3, bounds.height - 4), 8, 8);
            }

            @Override
            protected void paintTrack(Graphics g, javax.swing.JComponent c, Rectangle bounds) {
                g.setColor(trackColor);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
        });
    }

    private void wire() {

        btnNew.addActionListener(e -> openDialog(null));

        btnEdit.addActionListener(e -> {
            Booking b = selected();

            if (b != null) {
                openDialog(b);
            }
        });

        btnConfirm.addActionListener(e -> {
            Booking b = selected();

            if (b != null) {
                controller.changeStatus(
                        b.getId(),
                        Booking.DIKONFIRMASI
                );
            }
        });

        btnDone.addActionListener(e -> {
            Booking b = selected();

            if (b != null) {
                controller.changeStatus(
                        b.getId(),
                        Booking.SELESAI
                );
            }
        });

        btnCancel.addActionListener(e -> {

            Booking b = selected();

            if (b == null) {
                return;
            }
            String alasan = JOptionPane.showInputDialog(this,
                    "Alasan pembatalan " + b.getKodeBooking() + ":",
                    "Batalkan booking", JOptionPane.QUESTION_MESSAGE);
            if (alasan != null) {
                controller.cancel(b.getId(), alasan);
            }
        });

        btnDelete.addActionListener(e -> {

            Booking b = selected();
            if (b != null && JOptionPane.showConfirmDialog(this,
                    "Hapus booking " + b.getKodeBooking() + "?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                controller.delete(b.getId());
            }
        });
    }

    private void openDialog(Booking existing) {

        if (!lapanganLoaded || lapanganCache.isEmpty()) {

            showError(
                    "Data lapangan belum tersedia. "
                    + "Silakan muat ulang menu Booking."
            );

            return;
        }

        BookingDialog dlg = new BookingDialog(
                SwingUtilities.getWindowAncestor(this),
                existing,
                lapanganCache,
                pelangganCache
        );

        dialog = dlg;

        Integer editingId =
                existing == null ? null : existing.getId();

        dlg.setOnSave(b -> controller.save(b, editingId));

        dlg.setOnCheck(
                b -> controller.checkAvailability(b, editingId)
        );

        dlg.setOnSearchPelanggan(controller::searchPelanggan);

        dlg.setVisible(true);

        dialog = null;
    }

    private void search() {

        int idx = statusBox.getSelectedIndex();

        controller.search(
                searchField.getText(),
                dateField.getText(),
                idx == 0 ? "" : String.valueOf(idx)
        );
    }

    private Booking selected() {
        int row = table.getSelectedRow();
        return row < 0 ? null : model.getRow(table.convertRowIndexToModel(row));
    }

    private void updateButtons() {

        Booking b = selected();
        setButtonAvailable(btnEdit, b != null && b.isEditable());
        setButtonAvailable(btnConfirm, b != null && b.getIdStatus() == Booking.MENUNGGU);
        setButtonAvailable(btnDone, b != null && b.getIdStatus() == Booking.DIKONFIRMASI);
        setButtonAvailable(btnCancel, b != null && b.isEditable());
        setButtonAvailable(btnDelete, b != null && b.getIdStatus() == Booking.MENUNGGU);
    }

    public void setRealtimeStatus(boolean connected) {
        liveLabel.setForeground(connected ? GREEN : AMBER);
        liveLabel.setText(connected
                ? "Realtime: terhubung"
                : "Realtime: terputus, mencoba menyambung ulang");
    }

    public void onRealtime(
            String name,
            Map<String, Object> data
    ) {

        if (name.startsWith("booking.")
                || name.startsWith("payment.")) {

            infoLabel.setForeground(MUTED);
            infoLabel.setText("Realtime: " + name + " "
                    + BoogorApiClient.text(data.get("kode_booking")));
            refreshTimer.restart();
        }
    }

    public void showBookings(
            List<Booking> items,
            boolean hasMore,
            int offset
    ) {

        model.setRows(items);
        pageLabel.setText(items.isEmpty() ? "Tidak ada data"
                : "Menampilkan " + (offset + 1) + "-" + (offset + items.size()));
        setButtonAvailable(btnPrev, offset > 0);
        setButtonAvailable(btnNext, hasMore);
        updateButtons();
    }

    public void showPelanggan(List<Pelanggan> options) {

        pelangganCache = options;

        if (dialog != null) {
            dialog.setPelanggan(options);
        }
    }

    public void showLapangan(List<Map<String, Object>> rows) {
        lapanganCache = rows == null ? List.of() : rows;

        // Tandai bahwa proses pemuatan data lapangan sudah selesai.
        lapanganLoaded = true;

        System.out.println(
                "[BOOKING PANEL] Jumlah lapangan diterima: "
                + lapanganCache.size()
        );
        System.out.println("[BOOKING PANEL] Data lapangan: " + lapanganCache);

        if (dialog != null) {
            dialog.setLapangan(lapanganCache);
        }

        // Tombol aktif hanya jika API mengembalikan minimal satu lapangan.
        btnNew.setEnabled(!lapanganCache.isEmpty());

        if (lapanganCache.isEmpty()) {
            showInfo("Data lapangan kosong. Periksa API lapangan.");
        } else {
            showInfo("Data lapangan berhasil dimuat: "
                    + lapanganCache.size() + " lapangan.");
        }
    }

    public void showAvailability(
            Map<String, Object> availability
    ) {

        if (dialog != null) {
            dialog.showAvailability(availability);
        }
    }

    public void closeDialog() {

        if (dialog != null) {
            dialog.dispose();
        }
    }

    public void setBusy(boolean busy) {

        setCursor(
                Cursor.getPredefinedCursor(
                        busy ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR
                )
        );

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
}