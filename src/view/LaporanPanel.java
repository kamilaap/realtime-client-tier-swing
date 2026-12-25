package view;

import api.BoogorApiClient;
import api.WebSocketClientHandler;
import worker.laporan.LoadLaporanWorker;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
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
import java.net.URI;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

public class LaporanPanel extends JPanel {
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
    private static final Color BORDER = new Color(49, 78, 125);

    private final BoogorApiClient apiClient;
    private WebSocketClientHandler wsHandler;

    private JTextField txtStartDate;
    private JTextField txtEndDate;
    private JButton btnTampilkan;
    private JLabel lblStatus;

    private JLabel lblTotalBooking;
    private JLabel lblPendapatanLunas;
    private JLabel lblBelumDibayar;
    private JLabel lblSubBelumDibayar;

    private DefaultTableModel lapanganModel;
    private DefaultTableModel detailModel;

    public LaporanPanel(BoogorApiClient apiClient) {
        if (apiClient == null) {
            throw new IllegalArgumentException("BoogorApiClient tidak boleh null.");
        }
        this.apiClient = apiClient;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(18, 20, 14, 20));
        setBackground(PAGE_BG);

        JLabel lblTitle = new JLabel("Laporan");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 25));
        lblTitle.setForeground(TEXT);

        LocalDate now = LocalDate.now();
        txtStartDate = new JTextField(now.withDayOfMonth(1).toString(), 10);
        txtEndDate = new JTextField(now.toString(), 10);
        styleField(txtStartDate);
        styleField(txtEndDate);

        btnTampilkan = new JButton("Tampilkan");
        styleButton(btnTampilkan, true);
        btnTampilkan.addActionListener(e -> loadLaporan());

        lblStatus = new JLabel("Siap");
        lblStatus.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblStatus.setForeground(MUTED);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        filterPanel.setOpaque(false);
        filterPanel.add(makeLabel("Dari:"));
        filterPanel.add(txtStartDate);
        filterPanel.add(makeLabel("Sampai:"));
        filterPanel.add(txtEndDate);
        filterPanel.add(btnTampilkan);
        filterPanel.add(lblStatus);

        JPanel top = new JPanel(new BorderLayout(10, 8));
        top.setOpaque(false);
        top.add(lblTitle, BorderLayout.WEST);
        top.add(filterPanel, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 12, 0));
        cardsPanel.setOpaque(false);

        lblTotalBooking = new JLabel("0");
        cardsPanel.add(createCard("Total Booking", lblTotalBooking,
                new JLabel("Booking aktif pada periode")));

        lblPendapatanLunas = new JLabel("Rp 0");
        cardsPanel.add(createCard("Pendapatan Diterima", lblPendapatanLunas,
                new JLabel("Dari pembayaran Lunas")));

        lblBelumDibayar = new JLabel("0 booking");
        lblSubBelumDibayar = new JLabel("Total tagihan Rp 0");
        cardsPanel.add(createCard("Belum Dibayar", lblBelumDibayar, lblSubBelumDibayar));

        lapanganModel = new DefaultTableModel(
                new Object[]{"Lapangan", "Jumlah Booking", "Lunas", "Pendapatan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tblLapangan = new JTable(lapanganModel);
        configureTable(tblLapangan, new int[]{360, 180, 150, 190});
        JScrollPane scrollLapangan = createTableCard("Rekap per Lapangan", tblLapangan);

        detailModel = new DefaultTableModel(
                new Object[]{"Kode", "Tanggal", "Pelanggan", "Lapangan", "Jam", "Status Bayar", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tblDetail = new JTable(detailModel);
        configureTable(tblDetail, new int[]{150, 130, 190, 190, 130, 150, 140});
        JScrollPane scrollDetail = createTableCard("Detail Transaksi", tblDetail);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.add(cardsPanel, BorderLayout.NORTH);

        JPanel tables = new JPanel(new GridLayout(2, 1, 0, 12));
        tables.setOpaque(false);
        tables.add(scrollLapangan);
        tables.add(scrollDetail);
        content.add(tables, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    private JLabel makeLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 12f));
        return label;
    }

    private void styleField(JTextField field) {
        field.setPreferredSize(new Dimension(112, 38));
        field.setBackground(INPUT_BG);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setSelectionColor(BLUE);
        field.setSelectedTextColor(Color.WHITE);
        field.setFont(field.getFont().deriveFont(12f));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(0, 9, 0, 9)));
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
                BorderFactory.createEmptyBorder(7, 13, 7, 13)));
        button.setPreferredSize(new Dimension(Math.max(button.getPreferredSize().width, 105), 36));
    }

    private JPanel createCard(String title, JLabel mainVal, JLabel subVal) {
        JPanel card = new JPanel(new GridLayout(3, 1, 0, 4));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(13, 16, 13, 16)));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblTitle.setForeground(MUTED);

        mainVal.setFont(new Font("SansSerif", Font.BOLD, 23));
        mainVal.setForeground(TEXT);

        subVal.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subVal.setForeground(new Color(113, 163, 235));

        card.add(lblTitle);
        card.add(mainVal);
        card.add(subVal);
        return card;
    }

    private JScrollPane createTableCard(String title, JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBackground(TABLE_BG);
        scroll.getViewport().setBackground(TABLE_BG);
        scroll.setViewportBorder(null);
        scroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createTitledBorder(
                        BorderFactory.createEmptyBorder(7, 8, 8, 8), title,
                        javax.swing.border.TitledBorder.LEADING,
                        javax.swing.border.TitledBorder.TOP,
                        new Font("SansSerif", Font.BOLD, 13), MUTED)));
        styleScrollBar(scroll.getVerticalScrollBar());
        styleScrollBar(scroll.getHorizontalScrollBar());
        return scroll;
    }

    private void configureTable(JTable table, int[] widths) {
        table.setRowHeight(33);
        table.setFillsViewportHeight(true);
        table.setBackground(TABLE_BG);
        table.setForeground(TEXT);
        table.setSelectionBackground(new Color(34, 76, 139));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(25, 49, 87));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setFocusable(false);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
        header.setBackground(HEADER_BG);
        header.setForeground(MUTED);
        header.setFont(new Font("SansSerif", Font.BOLD, 11));
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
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
                label.setBorder(BorderFactory.createEmptyBorder(0, 7, 0, 7));
                return label;
            }
        });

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
                    label.setBorder(BorderFactory.createEmptyBorder(0, 9, 0, 9));
                    label.setHorizontalAlignment(column == 1 || column == 2 || column == 3
                            ? SwingConstants.CENTER : SwingConstants.LEFT);
                    if (value != null && value.toString().toLowerCase().contains("lunas")) {
                        label.setForeground(selected ? Color.WHITE : GREEN);
                    }
                    return label;
                }
            });

            if (col < widths.length) {
                table.getColumnModel().getColumn(col).setPreferredWidth(widths[col]);
                table.getColumnModel().getColumn(col).setMinWidth(90);
            }
        }
    }

    private void styleScrollBar(JScrollBar bar) {
        bar.setPreferredSize(new Dimension(10, 10));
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
            protected void paintThumb(Graphics g, javax.swing.JComponent c, java.awt.Rectangle r) {
                if (r.isEmpty()) return;
                g.setColor(thumbColor);
                g.fillRoundRect(r.x + 2, r.y + 2, Math.max(3, r.width - 4),
                        Math.max(3, r.height - 4), 8, 8);
            }

            @Override
            protected void paintTrack(Graphics g, javax.swing.JComponent c, java.awt.Rectangle r) {
                g.setColor(trackColor);
                g.fillRect(r.x, r.y, r.width, r.height);
            }
        });
    }

    public void loadLaporan() {
        String startDate = txtStartDate.getText().trim();
        String endDate = txtEndDate.getText().trim();

        final LocalDate start;
        final LocalDate end;

        try {
            start = LocalDate.parse(startDate);
            end = LocalDate.parse(endDate);
        } catch (DateTimeParseException e) {
            showError("Format tanggal harus yyyy-MM-dd. Contoh: 2026-12-25");
            return;
        }

        if (start.isAfter(end)) {
            showError("Tanggal awal tidak boleh melewati tanggal akhir.");
            return;
        }

        btnTampilkan.setEnabled(false);
        lblStatus.setText("Memuat laporan...");
        new LoadLaporanWorker(apiClient, this, start.toString(), end.toString()).execute();
    }

    public void initRealtime(URI serverUri) {
        closeRealtime();
        wsHandler = new WebSocketClientHandler(serverUri, msg -> {
            String lower = msg != null ? msg.toLowerCase() : "";
            if (lower.contains("booking") || lower.contains("pembayaran") || lower.contains("laporan")) {
                javax.swing.SwingUtilities.invokeLater(this::loadLaporan);
            }
        });
        wsHandler.connect();
    }

    public void closeRealtime() {
        if (wsHandler != null) {
            wsHandler.disconnectManually();
            wsHandler = null;
        }
    }

    public void renderLaporanJson(String rawJson) {
        try {
            Map<String, Object> root = apiClient.parseJsonToMap(rawJson);
            Object dataObj = root != null ? root.get("data") : null;

            if (!(dataObj instanceof Map<?, ?> data)) {
                Object message = root != null ? root.get("message") : null;
                showError(message != null
                        ? "Gagal memuat laporan: " + message
                        : "Format data laporan tidak sesuai.");
                return;
            }

            Map<?, ?> ringkasan = asMap(data.get("ringkasan"));
            int totalBooking = toInt(ringkasan.get("total_booking"));
            double pendapatan = toDouble(ringkasan.get("pendapatan_diterima"));
            int belumBayar = toInt(ringkasan.get("booking_belum_dibayar"));
            double tagihanBelumBayar = toDouble(ringkasan.get("total_tagihan_belum_dibayar"));

            lblTotalBooking.setText(String.valueOf(totalBooking));
            lblPendapatanLunas.setText(formatRupiah(pendapatan));
            lblBelumDibayar.setText(belumBayar + " booking");
            lblSubBelumDibayar.setText("Total tagihan " + formatRupiah(tagihanBelumBayar));

            lapanganModel.setRowCount(0);
            Object rekapObj = data.get("rekap_per_lapangan");
            if (rekapObj instanceof List<?> listRekap) {
                for (Object item : listRekap) {
                    if (item instanceof Map<?, ?> row) {
                        lapanganModel.addRow(new Object[]{
                                safeStr(row.get("nama_lapangan")),
                                toInt(row.get("jumlah_booking")),
                                toInt(row.get("jumlah_lunas")),
                                formatRupiah(toDouble(row.get("pendapatan")))
                        });
                    }
                }
            }

            detailModel.setRowCount(0);
            Object detailObj = data.get("detail_transaksi");
            if (detailObj instanceof List<?> listDetail) {
                for (Object item : listDetail) {
                    if (item instanceof Map<?, ?> row) {
                        String jam = safeStr(row.get("jam_mulai")) + " - " + safeStr(row.get("jam_selesai"));
                        detailModel.addRow(new Object[]{
                                safeStr(row.get("kode_booking")),
                                safeStr(row.get("tanggal_main")),
                                safeStr(row.get("nama_pelanggan")),
                                safeStr(row.get("nama_lapangan")),
                                jam,
                                safeStr(row.get("status_pembayaran")),
                                formatRupiah(toDouble(row.get("total_harga")))
                        });
                    }
                }
            }

            Map<?, ?> periode = asMap(data.get("periode"));
            lblStatus.setText("Periode: " + safeStr(periode.get("start_date"))
                    + " s/d " + safeStr(periode.get("end_date")));
        } catch (Exception e) {
            showError("Gagal memproses data laporan: " + e.getMessage());
        } finally {
            btnTampilkan.setEnabled(true);
        }
    }

    public void showError(String message) {
        lblStatus.setText("Error");
        JOptionPane.showMessageDialog(this, message, "Laporan", JOptionPane.ERROR_MESSAGE);
        btnTampilkan.setEnabled(true);
    }

    private String formatRupiah(double amount) {
        return "Rp " + String.format("%,.0f", amount).replace(',', '.');
    }

    private String safeStr(Object value) {
        return value != null ? value.toString() : "-";
    }

    private Map<?, ?> asMap(Object value) {
        return value instanceof Map<?, ?> map ? map : Map.of();
    }

    private int toInt(Object value) {
        if (value instanceof Number number) return number.intValue();
        try {
            return value != null ? (int) Double.parseDouble(value.toString()) : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private double toDouble(Object value) {
        if (value instanceof Number number) return number.doubleValue();
        try {
            return value != null ? Double.parseDouble(value.toString()) : 0.0;
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}
