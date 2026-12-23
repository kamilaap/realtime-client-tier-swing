package view;

import api.BoogorApiClient;
import controller.PembayaranController;
import model.Pembayaran;
import view.dialog.PembayaranDialog;
import view.tablemodel.PembayaranTableModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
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
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.util.List;
import java.util.Map;

public class PembayaranPanel extends JPanel {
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

    private final PembayaranTableModel model = new PembayaranTableModel();
    private final JTable table = new JTable(model);
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> statusBox = new JComboBox<>(
            new String[]{"Semua status", "Belum Bayar", "Menunggu Verifikasi", "Lunas", "Ditolak"});
    private final JLabel liveLabel = new JLabel("Realtime: menghubungkan...");
    private final JLabel infoLabel = new JLabel(" ");
    private final JLabel pageLabel = new JLabel(" ");
    private final JTextArea detailArea = new JTextArea();
    private final JButton btnNew = new JButton("Catat pembayaran");
    private final JButton btnEdit = new JButton("Ubah");
    private final JButton btnVerify = new JButton("Verifikasi");
    private final JButton btnReject = new JButton("Tolak");
    private final JButton btnDelete = new JButton("Hapus");
    private final JButton btnPrev = new JButton("Sebelumnya");
    private final JButton btnNext = new JButton("Berikutnya");
    private final PembayaranController controller;
    private final Timer refreshTimer;
    private PembayaranDialog dialog;

    public PembayaranPanel(BoogorApiClient api) {
        controller = new PembayaranController(this, api);
        refreshTimer = new Timer(400, e -> controller.reload());
        refreshTimer.setRepeats(false);
        buildUi();
        wire();
    }

    public void initialize() {
        controller.initialize();
    }

    private void buildUi() {
        setLayout(new BorderLayout(0, 12));
        setBackground(PAGE_BG);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 14, 20));

        JLabel title = new JLabel("Pembayaran");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 25f));
        title.setForeground(TEXT);
        JLabel subtitle = new JLabel("Pantau transaksi dan konfirmasi pembayaran.");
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

        searchField.setToolTipText("Kode booking atau nama pelanggan");
        searchField.setPreferredSize(new Dimension(220, 40));
        searchField.setBackground(INPUT_BG);
        searchField.setForeground(TEXT);
        searchField.setCaretColor(TEXT);
        searchField.setSelectionColor(BLUE);
        searchField.setSelectedTextColor(Color.WHITE);
        searchField.setFont(searchField.getFont().deriveFont(12f));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));

        statusBox.setPreferredSize(new Dimension(165, 40));
        statusBox.setBackground(INPUT_BG);
        statusBox.setForeground(TEXT);
        statusBox.setFont(statusBox.getFont().deriveFont(12f));
        statusBox.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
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

        pageLabel.setForeground(MUTED);
        pageLabel.setFont(pageLabel.getFont().deriveFont(12f));
        styleButton(btnPrev, false);
        styleButton(btnNext, false);
        JPanel pager = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        pager.setOpaque(false);
        pager.add(pageLabel);
        pager.add(btnPrev);
        pager.add(btnNext);

        JPanel listCard = new JPanel(new BorderLayout(0, 10));
        listCard.setBackground(CARD_BG);
        listCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(9, 9, 8, 9)));
        JScrollPane tableScroll = new JScrollPane(table);
        styleScrollPane(tableScroll);
        listCard.add(tableScroll, BorderLayout.CENTER);
        listCard.add(pager, BorderLayout.SOUTH);

        JLabel detailTitle = new JLabel("Detail pembayaran");
        detailTitle.setForeground(TEXT);
        detailTitle.setFont(detailTitle.getFont().deriveFont(Font.BOLD, 17f));

        detailArea.setEditable(false);
        detailArea.setLineWrap(true);
        detailArea.setWrapStyleWord(true);
        detailArea.setOpaque(false);
        detailArea.setForeground(MUTED);
        detailArea.setCaretColor(TEXT);
        detailArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        detailArea.setBorder(BorderFactory.createEmptyBorder(8, 2, 8, 2));

        styleButton(btnVerify, true);
        styleButton(btnReject, false);
        styleButton(btnEdit, false);
        styleButton(btnDelete, false);
        JPanel buttons = new JPanel(new GridLayout(0, 2, 8, 8));
        buttons.setOpaque(false);
        buttons.add(btnVerify);
        buttons.add(btnReject);
        buttons.add(btnEdit);
        buttons.add(btnDelete);

        JPanel detail = new JPanel(new BorderLayout(0, 12));
        detail.setBackground(CARD_BG);
        detail.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        detail.add(detailTitle, BorderLayout.NORTH);
        detail.add(detailArea, BorderLayout.CENTER);
        detail.add(buttons, BorderLayout.SOUTH);
        detail.setPreferredSize(new Dimension(330, 460));
        detail.setMinimumSize(new Dimension(275, 200));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listCard, detail);
        split.setResizeWeight(0.72);
        split.setBorder(null);
        split.setDividerSize(9);
        split.setBackground(PAGE_BG);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);

        infoLabel.setForeground(MUTED);
        infoLabel.setFont(infoLabel.getFont().deriveFont(12f));
        add(infoLabel, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> search());
        searchField.addActionListener(e -> search());
        statusBox.addActionListener(e -> search());
        btnRefresh.addActionListener(e -> controller.reload());
        btnPrev.addActionListener(e -> controller.previous());
        btnNext.addActionListener(e -> controller.next());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showDetail(selected());
            }
        });
        setButtonAvailable(btnPrev, false);
        setButtonAvailable(btnNext, false);
        showDetail(null);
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
        header.setDefaultRenderer(centerHeaderRenderer());

        for (int col = 0; col < table.getColumnModel().getColumnCount(); col++) {
            final int column = col;
            table.getColumnModel().getColumn(col).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable source, Object value,
                        boolean selected, boolean focus, int row, int viewColumn) {
                    JLabel label = (JLabel) super.getTableCellRendererComponent(
                            source, value, selected, focus, row, viewColumn);
                    label.setOpaque(true);
                    label.setBackground(selected ? source.getSelectionBackground()
                            : (row % 2 == 0 ? TABLE_BG : TABLE_ALT));
                    label.setForeground(selected ? Color.WHITE : TEXT);
                    label.setFont(source.getFont());
                    label.setBorder(BorderFactory.createEmptyBorder(0, 7, 0, 7));
                    if (column == PembayaranTableModel.COL_STATUS) {
                        String status = value == null ? "" : value.toString().toLowerCase();
                        label.setHorizontalAlignment(SwingConstants.CENTER);
                        if (!selected) {
                            if (status.contains("lunas")) label.setForeground(GREEN);
                            else if (status.contains("tolak")) label.setForeground(RED);
                            else label.setForeground(AMBER);
                        }
                    } else if (column == 5 || column == 6) {
                        label.setHorizontalAlignment(SwingConstants.RIGHT);
                    } else {
                        label.setHorizontalAlignment(SwingConstants.LEFT);
                    }
                    return label;
                }
            });
        }

        int[] widths = {65, 135, 135, 105, 100, 105, 110, 115};
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        for (int i = 0; i < Math.min(widths.length, table.getColumnModel().getColumnCount()); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            table.getColumnModel().getColumn(i).setMinWidth(65);
        }
    }

    private DefaultTableCellRenderer centerHeaderRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                    boolean selected, boolean focus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        source, value, selected, focus, row, column);
                label.setOpaque(true);
                label.setBackground(HEADER_BG);
                label.setForeground(MUTED);
                label.setFont(source.getTableHeader().getFont());
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return label;
            }
        };
    }

    private void styleButton(JButton button, boolean primary) {
        button.setUI(new BasicButtonUI() {
            @Override
            protected void paintText(Graphics g, javax.swing.JComponent c,
                    java.awt.Rectangle textRect, String text) {
                JButton target = (JButton) c;
                Color old = g.getColor();
                g.setColor(target.isEnabled() ? target.getForeground() : new Color(190, 207, 232));
                g.setFont(target.getFont());
                java.awt.FontMetrics fm = g.getFontMetrics();
                int x = textRect.x + Math.max(0, (textRect.width - fm.stringWidth(text)) / 2);
                int y = textRect.y + (textRect.height - fm.getHeight()) / 2 + fm.getAscent();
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
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? BLUE : BORDER, 1, true),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)));
        button.setPreferredSize(new Dimension(Math.max(button.getPreferredSize().width,
                primary ? 140 : 85), 36));
    }

    private void setButtonAvailable(JButton button, boolean enabled) {
        button.setEnabled(enabled);
        button.setForeground(enabled ? TEXT : new Color(190, 207, 232));
        button.setBackground(enabled ? new Color(24, 52, 94) : new Color(39, 65, 103));
    }

    private void styleScrollPane(JScrollPane pane) {
        pane.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        pane.setBackground(TABLE_BG);
        pane.getViewport().setBackground(TABLE_BG);
        pane.setViewportBorder(null);
        styleScrollBar(pane.getVerticalScrollBar());
        styleScrollBar(pane.getHorizontalScrollBar());
    }

    private void styleScrollBar(JScrollBar bar) {
        bar.setPreferredSize(new Dimension(10, 10));
        bar.setBackground(TABLE_BG);
        bar.setBorder(null);
        bar.setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = new Color(49, 91, 151);
                trackColor = TABLE_BG;
            }
            @Override protected JButton createDecreaseButton(int orientation) { return zeroButton(); }
            @Override protected JButton createIncreaseButton(int orientation) { return zeroButton(); }
            private JButton zeroButton() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                b.setMinimumSize(new Dimension(0, 0));
                b.setMaximumSize(new Dimension(0, 0));
                return b;
            }
            @Override protected void paintThumb(Graphics g, javax.swing.JComponent c, java.awt.Rectangle r) {
                if (r.isEmpty()) return;
                g.setColor(thumbColor);
                g.fillRoundRect(r.x + 2, r.y + 2, Math.max(3, r.width - 4),
                        Math.max(3, r.height - 4), 8, 8);
            }
            @Override protected void paintTrack(Graphics g, javax.swing.JComponent c, java.awt.Rectangle r) {
                g.setColor(trackColor);
                g.fillRect(r.x, r.y, r.width, r.height);
            }
        });
    }

    private void wire() {
        btnNew.addActionListener(e -> openDialog(null));
        btnEdit.addActionListener(e -> {
            Pembayaran p = selected();
            if (p != null) openDialog(p);
        });
        btnVerify.addActionListener(e -> {
            Pembayaran p = selected();
            if (p == null) return;
            String catatan = JOptionPane.showInputDialog(this, "Catatan verifikasi (opsional):",
                    "Verifikasi " + p.getKodeBooking(), JOptionPane.QUESTION_MESSAGE);
            if (catatan != null) controller.verifikasi(p.getId(), catatan);
        });
        btnReject.addActionListener(e -> {
            Pembayaran p = selected();
            if (p == null) return;
            String alasan = JOptionPane.showInputDialog(this, "Alasan penolakan:",
                    "Tolak " + p.getKodeBooking(), JOptionPane.QUESTION_MESSAGE);
            if (alasan != null) controller.tolak(p.getId(), alasan);
        });
        btnDelete.addActionListener(e -> {
            Pembayaran p = selected();
            if (p != null && JOptionPane.showConfirmDialog(this, "Hapus pembayaran ini?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                controller.delete(p.getId());
            }
        });
    }

    private void openDialog(Pembayaran existing) {
        PembayaranDialog dlg = new PembayaranDialog(SwingUtilities.getWindowAncestor(this), existing);
        dialog = dlg;
        Integer editingId = existing == null ? null : existing.getId();
        dlg.setOnSubmit(p -> controller.save(p, editingId));
        dlg.setOnCheckBooking(id -> controller.loadRingkasan(id, dlg::showRingkasan));
        dlg.setVisible(true);
        dialog = null;
    }

    private void search() {
        int idx = statusBox.getSelectedIndex();
        controller.search(searchField.getText(), idx == 0 ? "" : String.valueOf(idx));
    }

    private Pembayaran selected() {
        int row = table.getSelectedRow();
        return row < 0 ? null : model.getRow(table.convertRowIndexToModel(row));
    }

    private void showDetail(Pembayaran p) {
        if (p == null) {
            detailArea.setText("Pilih pembayaran pada tabel untuk melihat rincian transaksi.");
        } else {
            detailArea.setText("Booking: " + p.getKodeBooking() + " (ID " + p.getIdBooking() + ")"
                    + "\nPelanggan: " + p.getNamaPelanggan()
                    + "\nJenis: " + p.getJenisPembayaran()
                    + "\nMetode: " + p.getNamaMetode()
                    + "\nJumlah: " + (p.getJumlahBayar() == null ? "-" : BoogorApiClient.rupiah(p.getJumlahBayar()))
                    + "\nTotal booking: " + BoogorApiClient.rupiah(p.getTotalHarga())
                    + "\nStatus: " + p.getNamaStatusBayar()
                    + "\nBukti: " + (p.getBuktiPembayaran().isEmpty() ? "-" : p.getBuktiPembayaran())
                    + "\nCatatan: " + (p.getCatatan().isEmpty() ? "-" : p.getCatatan()));
        }
        setButtonAvailable(btnEdit, p != null && p.isEditable());
        setButtonAvailable(btnVerify, p != null && p.isMenungguVerifikasi());
        setButtonAvailable(btnReject, p != null && p.isMenungguVerifikasi());
        setButtonAvailable(btnDelete, p != null && !p.isLunas());
    }

    public void setRealtimeStatus(boolean connected) {
        liveLabel.setForeground(connected ? GREEN : AMBER);
        liveLabel.setText(connected ? "Realtime: terhubung"
                : "Realtime: terputus, mencoba menyambung ulang");
    }

    public void onRealtime(String name, Map<String, Object> data) {
        if (name.startsWith("payment.")) {
            infoLabel.setForeground(MUTED);
            infoLabel.setText("Realtime: " + name + " "
                    + BoogorApiClient.text(data.get("kode_booking")));
            refreshTimer.restart();
        }
    }

    public void showPembayaran(List<Pembayaran> items, boolean hasMore, int offset) {
        model.setRows(items);
        pageLabel.setText(items.isEmpty() ? "Tidak ada data"
                : "Menampilkan " + (offset + 1) + "-" + (offset + items.size()));
        setButtonAvailable(btnPrev, offset > 0);
        setButtonAvailable(btnNext, hasMore);
        showDetail(selected());
    }

    public void closeDialog() {
        if (dialog != null) dialog.dispose();
    }

    public void setBusy(boolean busy) {
        setCursor(Cursor.getPredefinedCursor(busy ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
        if (dialog != null) dialog.setSubmitting(busy);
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
        JOptionPane.showMessageDialog(dialog != null ? dialog : this,
                message, "Gagal", JOptionPane.ERROR_MESSAGE);
    }
}