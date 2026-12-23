package view;

import api.BoogorApiClient;
import api.WebSocketClientHandler;
import worker.dashboard.LoadDashboardWorker;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URI;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.plaf.basic.BasicButtonUI;

public class DashboardPanel extends JPanel {

    private static final String FONT_NAME = "Inter";

    private static final Color PANEL = new Color(12, 32, 70);
    private static final Color PANEL_BORDER = new Color(65, 113, 180, 110);
    private static final Color TABLE_HEADER = new Color(24, 59, 112);
    private static final Color TABLE_BACKGROUND = new Color(9, 27, 61);
    private static final Color TEXT_PRIMARY = new Color(235, 243, 255);
    private static final Color TEXT_SECONDARY = new Color(167, 190, 222);
    private static final Color BACKGROUND_START = new Color(8, 22, 55);
    private static final Color BACKGROUND_END = new Color(12, 83, 160);

    private static final Font FONT_TITLE =
            new Font(FONT_NAME, Font.BOLD, 17);

    private static final Font FONT_BODY =
            new Font(FONT_NAME, Font.PLAIN, 13);

    private static final Font FONT_SMALL =
            new Font(FONT_NAME, Font.PLAIN, 12);

    private final BoogorApiClient apiClient;

    private WebSocketClientHandler wsHandler;

    private JLabel lblBookingVal;
    private JLabel lblBookingSub;

    private JLabel lblPendapatanVal;
    private JLabel lblPendapatanSub;

    private JLabel lblLapanganVal;
    private JLabel lblLapanganSub;

    private JLabel lblOkupansiVal;
    private JLabel lblStatusInfo;
        private JLabel lblAdminName;

    private DefaultTableModel tableModel;
    private JTable tblBooking;

    private JPanel attentionList;

    private JButton btnRefresh;

    public DashboardPanel(BoogorApiClient apiClient) {
        this.apiClient = apiClient;
        initComponents();
    }

    private void initComponents() {

        setLayout(new BorderLayout());
        setOpaque(false);

        GradientPanel background = new GradientPanel();
        background.setLayout(new BorderLayout(0, 20));
        background.setBorder(new EmptyBorder(25, 25, 25, 25));

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 5));
        titleBox.setOpaque(false);

        JLabel title = new JLabel("Dashboard");
        title.setForeground(Color.WHITE);
        title.setFont(new Font(FONT_NAME, Font.BOLD, 28));

        JLabel subtitle = new JLabel(
                "Ringkasan aktivitas penyewaan GOR hari ini"
        );
        subtitle.setForeground(TEXT_SECONDARY);
        subtitle.setFont(new Font(FONT_NAME, Font.PLAIN, 14));

        titleBox.add(title);
        titleBox.add(subtitle);

        JPanel right = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 4)
        );
        right.setOpaque(false);

        lblStatusInfo = new JLabel("Siap");
        lblStatusInfo.setForeground(TEXT_SECONDARY);
        lblStatusInfo.setFont(FONT_SMALL);

        lblAdminName = new JLabel();
        lblAdminName.setForeground(TEXT_PRIMARY);
        lblAdminName.setFont(FONT_SMALL);

        btnRefresh = new JButton("↻  Refresh");
        styleButton(btnRefresh);
        btnRefresh.addActionListener(e -> loadData());

        right.add(lblStatusInfo);
        right.add(lblAdminName);
        right.add(btnRefresh);

        header.add(titleBox, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        background.add(header, BorderLayout.NORTH);

        // MAIN CONTENT
        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setOpaque(false);

        // STATISTIC CARDS
        JPanel cards = new JPanel(new GridLayout(1, 4, 14, 0));
        cards.setOpaque(false);

        lblBookingVal = new JLabel("0");
        lblBookingSub = new JLabel("Aktivitas penyewaan tercatat");

        cards.add(createMetricCard(
                "TOTAL BOOKING HARI INI",
                lblBookingVal,
                lblBookingSub,
                new Color(40, 133, 245)
        ));

        lblPendapatanVal = new JLabel("Rp0");
        lblPendapatanSub = new JLabel("Dari 0 transaksi lunas");

        cards.add(createMetricCard(
                "PENDAPATAN HARI INI",
                lblPendapatanVal,
                lblPendapatanSub,
                new Color(30, 180, 196)
        ));

        lblLapanganVal = new JLabel("0 / 0");
        lblLapanganSub = new JLabel("0 maintenance");

        cards.add(createMetricCard(
                "LAPANGAN TERSEDIA",
                lblLapanganVal,
                lblLapanganSub,
                new Color(100, 117, 245)
        ));

        lblOkupansiVal = new JLabel("0.0%");

        cards.add(createMetricCard(
                "OKUPANSI HARI INI",
                lblOkupansiVal,
                new JLabel("Pemakaian jam operasional"),
                new Color(145, 102, 235)
        ));

        content.add(cards, BorderLayout.NORTH);

        // LOWER CONTENT
        JPanel lower = new JPanel(new GridLayout(1, 2, 16, 0));
        lower.setOpaque(false);

        // BOOKING PANEL
        GlassPanel bookingPanel = new GlassPanel();
        bookingPanel.setLayout(new BorderLayout(0, 15));
        bookingPanel.setBorder(new EmptyBorder(19, 19, 19, 19));

        bookingPanel.add(
                sectionTitle("Booking Hari Ini"),
                BorderLayout.NORTH
        );

        tableModel = new DefaultTableModel(
                new Object[]{
                    "Kode",
                    "Pelanggan",
                    "Lapangan",
                    "Jam",
                    "Status Bayar"
                },
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblBooking = new JTable(tableModel);
        styleTable(tblBooking);

        JScrollPane tableScroll = createScroll(tblBooking);
        bookingPanel.add(tableScroll, BorderLayout.CENTER);

        // ATTENTION PANEL - LIST COMPACT
        GlassPanel attentionPanel = new GlassPanel();
        attentionPanel.setLayout(new BorderLayout(0, 12));
        attentionPanel.setBorder(new EmptyBorder(19, 19, 19, 19));

        attentionPanel.add(
                sectionTitle("Perlu Diperhatikan"),
                BorderLayout.NORTH
        );

        attentionList = new JPanel();
        attentionList.setLayout(
                new BoxLayout(attentionList, BoxLayout.Y_AXIS)
        );
        attentionList.setOpaque(false);

        renderAttentionEmpty();

        JScrollPane attentionScroll = createScroll(attentionList);
        attentionPanel.add(attentionScroll, BorderLayout.CENTER);

        lower.add(bookingPanel);
        lower.add(attentionPanel);

        content.add(lower, BorderLayout.CENTER);

        background.add(content, BorderLayout.CENTER);

        add(background, BorderLayout.CENTER);
    }

    // METRIC CARD
    private JPanel createMetricCard(
            String title,
            JLabel value,
            JLabel subtitle,
            Color accent
    ) {

        GlassPanel card = new GlassPanel();
        card.setLayout(new BorderLayout(0, 13));
        card.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel label = new JLabel(title);
        label.setForeground(TEXT_SECONDARY);
        label.setFont(new Font(FONT_NAME, Font.BOLD, 10));

        JPanel marker = new JPanel();
        marker.setBackground(accent);
        marker.setPreferredSize(new Dimension(30, 5));

        top.add(label, BorderLayout.CENTER);
        top.add(marker, BorderLayout.EAST);

        value.setForeground(Color.WHITE);
        value.setFont(new Font(FONT_NAME, Font.BOLD, 29));

        subtitle.setForeground(TEXT_SECONDARY);
        subtitle.setFont(FONT_SMALL);

        JPanel values = new JPanel(new GridLayout(2, 1, 0, 5));
        values.setOpaque(false);

        values.add(value);
        values.add(subtitle);

        card.add(top, BorderLayout.NORTH);
        card.add(values, BorderLayout.CENTER);

        return card;
    }

    // SECTION TITLE
    private JLabel sectionTitle(String text) {

        JLabel label = new JLabel(text);
        label.setForeground(TEXT_PRIMARY);
        label.setFont(FONT_TITLE);

        return label;
    }

    // TABLE STYLE
    private void styleTable(JTable table) {

        table.setFont(FONT_BODY);
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(TABLE_BACKGROUND);

        table.setSelectionBackground(new Color(35, 91, 170));
        table.setSelectionForeground(Color.WHITE);

        table.setGridColor(new Color(75, 112, 163, 70));
        table.setRowHeight(42);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        DefaultTableCellRenderer cellRenderer =
                new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean selected,
                    boolean focused,
                    int row,
                    int column
            ) {

                super.getTableCellRendererComponent(
                        table, value, selected, focused, row, column
                );

                setFont(FONT_BODY);
                setBorder(new EmptyBorder(0, 12, 0, 12));

                setForeground(selected ? Color.WHITE : TEXT_PRIMARY);

                setBackground(
                        selected
                                ? new Color(35, 91, 170)
                                : TABLE_BACKGROUND
                );

                return this;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(cellRenderer);
        }

        JTableHeader header = table.getTableHeader();

        header.setOpaque(true);
        header.setBackground(TABLE_HEADER);
        header.setForeground(Color.WHITE);
        header.setFont(new Font(FONT_NAME, Font.BOLD, 12));
        header.setPreferredSize(new Dimension(0, 43));
        header.setReorderingAllowed(false);

        header.setDefaultRenderer(
                new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean selected,
                    boolean focused,
                    int row,
                    int column
            ) {

                JLabel label = (JLabel)
                        super.getTableCellRendererComponent(
                                table, value, selected,
                                focused, row, column
                        );

                label.setOpaque(true);
                label.setBackground(TABLE_HEADER);
                label.setForeground(new Color(225, 238, 255));
                label.setFont(new Font(FONT_NAME, Font.BOLD, 11));
                label.setHorizontalAlignment(SwingConstants.LEFT);

                label.setBorder(
                        new EmptyBorder(0, 12, 0, 8)
                );

                return label;
            }
        });

        header.setBorder(
                BorderFactory.createMatteBorder(
                        0, 0, 1, 0, PANEL_BORDER
                )
        );
    }

    // SCROLL PANE
    private JScrollPane createScroll(Component component) {

        JScrollPane scroll = new JScrollPane(component);

        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getViewport().setBackground(new Color(0, 0, 0, 0));

        scroll.getVerticalScrollBar().setUnitIncrement(14);
        scroll.getVerticalScrollBar().setPreferredSize(
                new Dimension(5, 0)
        );

        scroll.getHorizontalScrollBar().setPreferredSize(
                new Dimension(0, 5)
        );

        return scroll;
    }

    // REFRESH BUTTON
    private void styleButton(JButton button) {

        button.setUI(new BasicButtonUI());
        button.setFont(new Font(FONT_NAME, Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(37, 99, 235));

        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(85, 155, 255, 120)
                        ),
                        new EmptyBorder(10, 18, 10, 18)
                )
        );

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.setRolloverEnabled(true);
    }

    // LOAD DATA
        public void setAdminName(String name) {
                lblAdminName.setText(name == null || name.isBlank() ? "" : "Admin: " + name);
        }

    public void loadData() {

        btnRefresh.setEnabled(false);
        lblStatusInfo.setText("Memuat data...");

        String today = LocalDate.now().toString();

        new LoadDashboardWorker(
                apiClient,
                this,
                today,
                10
        ).execute();
    }

    // WEBSOCKET
    public void initRealtime(URI serverUri) {

        closeRealtime();

        wsHandler = new WebSocketClientHandler(
                serverUri,
                msg -> {

                    String lower = msg != null
                            ? msg.toLowerCase(Locale.ROOT)
                            : "";

                    if (lower.contains("booking")
                            || lower.contains("pembayaran")
                            || lower.contains("maintenance")
                            || lower.contains("dashboard")) {

                        SwingUtilities.invokeLater(this::loadData);
                    }
                }
        );

        wsHandler.connect();
    }

    public void closeRealtime() {

        if (wsHandler != null) {
            wsHandler.disconnectManually();
            wsHandler = null;
        }
    }

    // RENDER DASHBOARD
    public void renderDashboardJson(String rawJson) {

        try {

            Map<String, Object> root =
                    apiClient.parseJsonToMap(rawJson);

            if (root == null) {
                showError("Respons server kosong.");
                return;
            }

            Object dataObj = root.get("data");

            if (!(dataObj instanceof Map<?, ?> data)) {
                showError("Format data dashboard tidak sesuai.");
                return;
            }

            Map<?, ?> booking = asMap(
                    data.get("ringkasan_booking")
            );

            Map<?, ?> pendapatan = asMap(
                    data.get("ringkasan_pendapatan")
            );

            Map<?, ?> lapangan = asMap(
                    data.get("ringkasan_lapangan")
            );

            // BOOKING
            int totalBooking = toInt(booking.get("total"));

            lblBookingVal.setText(String.valueOf(totalBooking));
            lblBookingSub.setText("Aktivitas penyewaan tercatat");

            // PENDAPATAN
            double totalPendapatan = toDouble(
                    pendapatan.get("total")
            );

            int transaksiLunas = toInt(
                    pendapatan.get("dari_booking_lunas")
            );

            lblPendapatanVal.setText(
                    formatRupiah(totalPendapatan)
            );

            lblPendapatanSub.setText(
                    "Dari " + transaksiLunas + " transaksi lunas"
            );

            // LAPANGAN
            int tersedia = toInt(lapangan.get("tersedia"));
            int total = toInt(lapangan.get("total"));
            int maintenance = toInt(lapangan.get("maintenance"));

            lblLapanganVal.setText(tersedia + " / " + total);
            lblLapanganSub.setText(maintenance + " maintenance");

            // OKUPANSI
            double okupansi = toDouble(
                    data.get("okupansi_persen")
            );

            lblOkupansiVal.setText(
                    String.format(Locale.US, "%.1f%%", okupansi)
            );

            // BOOKING TABLE
            tableModel.setRowCount(0);

            Object bookingsObj = data.get("booking_hari_ini");

            if (bookingsObj instanceof List<?> listBooking) {

                for (Object item : listBooking) {

                    if (item instanceof Map<?, ?> row) {

                        String jam =
                                safeStr(row.get("jam_mulai"))
                                + " - "
                                + safeStr(row.get("jam_selesai"));

                        tableModel.addRow(new Object[]{
                            safeStr(row.get("kode_booking")),
                            safeStr(row.get("nama_pelanggan")),
                            safeStr(row.get("nama_lapangan")),
                            jam,
                            safeStr(row.get("status_pembayaran"))
                        });
                    }
                }
            }

            // PERLU DIPERHATIKAN
            Object attentionObj = data.get("perlu_diperhatikan");

            if (attentionObj instanceof List<?> list
                    && !list.isEmpty()) {

                renderAttention(list);

            } else {
                renderAttentionEmpty();
            }

            // LAST UPDATE
            lblStatusInfo.setText(
                    "Terakhir diperbarui: "
                    + safeStr(data.get("tanggal"))
            );

        } catch (Exception e) {

            showError(
                    "Gagal memproses JSON: " + e.getMessage()
            );

        } finally {
            btnRefresh.setEnabled(true);
        }
    }

    // RENDER ATTENTION - LIST COMPACT
    private void renderAttention(List<?> items) {

        attentionList.removeAll();

        for (Object item : items) {

            if (!(item instanceof Map<?, ?> row)) {
                continue;
            }

            String status = safeStr(row.get("status"));
            String namaLapangan = safeStr(row.get("nama_lapangan"));
            String deskripsi = safeStr(row.get("deskripsi"));

            JPanel itemPanel = createAttentionItem(
                    status,
                    namaLapangan,
                    deskripsi
            );

            attentionList.add(itemPanel);
            attentionList.add(Box.createVerticalStrut(9));
        }

        attentionList.revalidate();
        attentionList.repaint();
    }

    // ATTENTION ITEM
    private JPanel createAttentionItem(
            String status,
            String namaLapangan,
            String deskripsi
    ) {

        JPanel itemPanel = new JPanel(new BorderLayout(12, 0));

        itemPanel.setOpaque(true);
        itemPanel.setBackground(new Color(15, 42, 88));

        itemPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(65, 113, 180, 100)
                        ),
                        new EmptyBorder(11, 12, 11, 12)
                )
        );

        itemPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 76)
        );

        itemPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        itemPanel.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        // ICON
        JLabel icon = new JLabel("▣");
        icon.setHorizontalAlignment(SwingConstants.CENTER);
        icon.setForeground(new Color(145, 170, 255));
        icon.setFont(new Font(FONT_NAME, Font.BOLD, 21));
        icon.setPreferredSize(new Dimension(28, 28));

        // TEXT
        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(
                new BoxLayout(textPanel, BoxLayout.Y_AXIS)
        );

        JLabel title = new JLabel(
                "[" + status + "] " + namaLapangan
        );

        title.setForeground(TEXT_PRIMARY);
        title.setFont(new Font(FONT_NAME, Font.BOLD, 13));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel description = new JLabel(
                "<html><div style='width:230px;'>"
                + escapeHtml(deskripsi)
                + "</div></html>"
        );

        description.setForeground(TEXT_SECONDARY);
        description.setFont(FONT_SMALL);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(description);

        // CHEVRON
        JLabel arrow = new JLabel("›");
        arrow.setForeground(new Color(160, 190, 235));
        arrow.setFont(new Font(FONT_NAME, Font.BOLD, 22));

        itemPanel.add(icon, BorderLayout.WEST);
        itemPanel.add(textPanel, BorderLayout.CENTER);
        itemPanel.add(arrow, BorderLayout.EAST);

        // HOVER EFFECT
        itemPanel.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                itemPanel.setBackground(new Color(25, 59, 112));
                itemPanel.setBorder(
                        BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(
                                        new Color(80, 145, 245)
                                ),
                                new EmptyBorder(11, 12, 11, 12)
                        )
                );
                itemPanel.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                itemPanel.setBackground(new Color(15, 42, 88));
                itemPanel.setBorder(
                        BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(
                                        new Color(65, 113, 180, 100)
                                ),
                                new EmptyBorder(11, 12, 11, 12)
                        )
                );
                itemPanel.repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                showAttentionDetail(
                        status,
                        namaLapangan,
                        deskripsi
                );
            }
        });

        return itemPanel;
    }

    // DETAIL DIALOG
    private void showAttentionDetail(
            String status,
            String namaLapangan,
            String deskripsi
    ) {

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(new Color(12, 32, 70));
        content.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel(namaLapangan);
        title.setForeground(TEXT_PRIMARY);
        title.setFont(new Font(FONT_NAME, Font.BOLD, 17));

        JLabel statusLabel = new JLabel(
                "Status: " + status
        );
        statusLabel.setForeground(new Color(145, 170, 255));
        statusLabel.setFont(FONT_BODY);

        JLabel descriptionLabel = new JLabel(
                "<html><div style='width:300px;'>"
                + escapeHtml(deskripsi)
                + "</div></html>"
        );
        descriptionLabel.setForeground(TEXT_SECONDARY);
        descriptionLabel.setFont(FONT_BODY);

        content.add(title);
        content.add(Box.createVerticalStrut(12));
        content.add(statusLabel);
        content.add(Box.createVerticalStrut(12));
        content.add(descriptionLabel);

        JOptionPane.showMessageDialog(
                this,
                content,
                "Detail Perawatan",
                JOptionPane.PLAIN_MESSAGE
        );
    }

    // EMPTY ATTENTION
    private void renderAttentionEmpty() {

        attentionList.removeAll();

        JLabel emptyLabel = new JLabel(
                "Tidak ada catatan operasional yang perlu diperhatikan."
        );

        emptyLabel.setForeground(TEXT_SECONDARY);
        emptyLabel.setFont(FONT_BODY);
        emptyLabel.setBorder(new EmptyBorder(15, 5, 15, 5));
        emptyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        attentionList.add(emptyLabel);

        attentionList.revalidate();
        attentionList.repaint();
    }

    // ERROR HANDLING
    public void showError(String message) {

        lblStatusInfo.setText("Error");

        attentionList.removeAll();

        JLabel errorLabel = new JLabel(
                "<html><div style='width:250px;'>"
                + escapeHtml(message)
                + "</div></html>"
        );

        errorLabel.setForeground(new Color(255, 150, 150));
        errorLabel.setFont(FONT_BODY);
        errorLabel.setBorder(new EmptyBorder(10, 5, 10, 5));

        attentionList.add(errorLabel);

        attentionList.revalidate();
        attentionList.repaint();

        btnRefresh.setEnabled(true);
    }

    // HELPER METHODS
    private String formatRupiah(double amount) {

        NumberFormat formatter =
                NumberFormat.getCurrencyInstance(
                        Locale.forLanguageTag("id-ID")
                );

        formatter.setMaximumFractionDigits(0);
        formatter.setMinimumFractionDigits(0);

        return formatter.format(amount);
    }

    private String safeStr(Object value) {

        return value != null
                ? value.toString()
                : "-";
    }

    private String escapeHtml(String value) {

        if (value == null) {
            return "-";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private Map<?, ?> asMap(Object obj) {

        return obj instanceof Map<?, ?> map
                ? map
                : Map.of();
    }

    private int toInt(Object value) {

        if (value instanceof Number number) {
            return number.intValue();
        }

        try {
            return value != null
                    ? (int) Double.parseDouble(value.toString())
                    : 0;

        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private double toDouble(Object value) {

        if (value instanceof Number number) {
            return number.doubleValue();
        }

        try {
            return value != null
                    ? Double.parseDouble(value.toString())
                    : 0.0;

        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    // GRADIENT BACKGROUND
    private static class GradientPanel extends JPanel {

        GradientPanel() {
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            super.paintComponent(graphics);

            Graphics2D g = (Graphics2D) graphics.create();

            g.setRenderingHint(
                    RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY
            );

            g.setPaint(
                    new GradientPaint(
                            0, 0,
                            BACKGROUND_START,
                            getWidth(),
                            getHeight(),
                            BACKGROUND_END
                    )
            );

            g.fillRect(0, 0, getWidth(), getHeight());

            g.dispose();
        }
    }

    // GLASS PANEL
    private static class GlassPanel extends JPanel {

        GlassPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            Graphics2D g = (Graphics2D) graphics.create();

            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g.setColor(PANEL);

            g.fillRoundRect(
                    0, 0,
                    getWidth(),
                    getHeight(),
                    18, 18
            );

            g.setColor(PANEL_BORDER);

            g.drawRoundRect(
                    0, 0,
                    getWidth() - 1,
                    getHeight() - 1,
                    18, 18
            );

            g.dispose();

            super.paintComponent(graphics);
        }
    }
}