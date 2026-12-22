package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.net.URI;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import api.BoogorApiClient;
import api.WebSocketClientHandler;
import worker.dashboard.LoadDashboardWorker;

public class DashboardPanel extends JPanel {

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

    private DefaultTableModel tableModel;
    private JTable tblBooking;
    private JTextArea txtPerhatian;
    private JButton btnRefresh;

    public DashboardPanel(BoogorApiClient apiClient) {
        this.apiClient = apiClient;
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(16, 16, 16, 16));
        setBackground(new Color(245, 247, 250));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout(8, 4));
        headerPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("Dashboard");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));

        JLabel lblSubtitle = new JLabel(
                "Ringkasan aktivitas penyewaan GOR hari ini"
        );
        lblSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSubtitle.setForeground(new Color(100, 110, 120));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setOpaque(false);
        titleBox.add(lblTitle);
        titleBox.add(lblSubtitle);

        JPanel rightHeader = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );
        rightHeader.setOpaque(false);

        lblStatusInfo = new JLabel("Siap");
        lblStatusInfo.setFont(new Font("SansSerif", Font.PLAIN, 12));

        btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> loadData());

        rightHeader.add(lblStatusInfo);
        rightHeader.add(btnRefresh);

        headerPanel.add(titleBox, BorderLayout.WEST);
        headerPanel.add(rightHeader, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Konten utama
        JPanel centerContainer = new JPanel(
                new BorderLayout(12, 12)
        );
        centerContainer.setOpaque(false);

        // Kartu ringkasan
        JPanel cardsPanel = new JPanel(
                new GridLayout(1, 4, 12, 12)
        );
        cardsPanel.setOpaque(false);

        lblBookingVal = new JLabel("0");
        lblBookingSub = new JLabel("0 lunas · 0 menunggu");
        cardsPanel.add(createMetricCard(
                "Booking Hari Ini",
                lblBookingVal,
                lblBookingSub
        ));

        lblPendapatanVal = new JLabel("Rp 0");
        lblPendapatanSub = new JLabel("Dari 0 transaksi lunas");
        cardsPanel.add(createMetricCard(
                "Pendapatan Hari Ini",
                lblPendapatanVal,
                lblPendapatanSub
        ));

        lblLapanganVal = new JLabel("0 / 0");
        lblLapanganSub = new JLabel("0 maintenance");
        cardsPanel.add(createMetricCard(
                "Lapangan Tersedia",
                lblLapanganVal,
                lblLapanganSub
        ));

        lblOkupansiVal = new JLabel("0%");
        cardsPanel.add(createMetricCard(
                "Okupansi Hari Ini",
                lblOkupansiVal,
                new JLabel("Kapasitas jam operasional")
        ));

        centerContainer.add(cardsPanel, BorderLayout.NORTH);

        // Tabel dan informasi
        JPanel bottomSplit = new JPanel(
                new GridLayout(1, 2, 12, 12)
        );
        bottomSplit.setOpaque(false);

        tableModel = new DefaultTableModel(
                new Object[]{
                    "Kode",
                    "Pelanggan",
                    "Lapangan",
                    "Jam",
                    "Status Bayar"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblBooking = new JTable(tableModel);
        tblBooking.setFillsViewportHeight(true);

        JScrollPane tableScroll = new JScrollPane(tblBooking);
        tableScroll.setBorder(
                BorderFactory.createTitledBorder("Booking Hari Ini")
        );

        txtPerhatian = new JTextArea();
        txtPerhatian.setEditable(false);
        txtPerhatian.setLineWrap(true);
        txtPerhatian.setWrapStyleWord(true);
        txtPerhatian.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        JScrollPane infoScroll = new JScrollPane(txtPerhatian);
        infoScroll.setBorder(
                BorderFactory.createTitledBorder("Perlu Diperhatikan")
        );

        bottomSplit.add(tableScroll);
        bottomSplit.add(infoScroll);

        centerContainer.add(bottomSplit, BorderLayout.CENTER);
        add(centerContainer, BorderLayout.CENTER);
    }

    private JPanel createMetricCard(
            String title,
            JLabel mainValue,
            JLabel subText
    ) {
        JPanel card = new JPanel(new GridLayout(3, 1, 2, 2));

        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(220, 225, 232)
                ),
                new EmptyBorder(12, 14, 12, 14)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );
        lblTitle.setForeground(new Color(90, 100, 110));

        mainValue.setFont(
                new Font("SansSerif", Font.BOLD, 20)
        );
        mainValue.setForeground(new Color(25, 35, 45));

        subText.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );
        subText.setForeground(new Color(110, 120, 130));

        card.add(lblTitle);
        card.add(mainValue);
        card.add(subText);

        return card;
    }

    // Memuat data dashboard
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

    // Mengaktifkan realtime WebSocket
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

    // Menutup koneksi WebSocket
public void closeRealtime() {
    if (wsHandler != null) {
        wsHandler.disconnectManually();
        wsHandler = null;
    }
}

    // Menampilkan hasil JSON dashboard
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

            // Ringkasan booking
            int totalBooking = toInt(booking.get("total"));
            int bookingLunas = toInt(booking.get("lunas"));
            int bookingMenunggu = toInt(booking.get("menunggu"));

            lblBookingVal.setText(
                    String.valueOf(totalBooking)
            );

            lblBookingSub.setText(
                    bookingLunas + " lunas · "
                    + bookingMenunggu + " menunggu"
            );

            // Ringkasan pendapatan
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

            // Ringkasan lapangan
            int lapTersedia = toInt(lapangan.get("tersedia"));
            int lapTotal = toInt(lapangan.get("total"));
            int lapMaint = toInt(lapangan.get("maintenance"));

            lblLapanganVal.setText(
                    lapTersedia + " / " + lapTotal
            );

            lblLapanganSub.setText(
                    lapMaint + " maintenance"
            );

            // Okupansi
            double okupansi = toDouble(
                    data.get("okupansi_persen")
            );

            lblOkupansiVal.setText(
                    String.format(
                            Locale.US,
                            "%.1f%%",
                            okupansi
                    )
            );

            // Tabel booking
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

            // Informasi yang perlu diperhatikan
            StringBuilder sbPerhatian = new StringBuilder();

            Object perhatianObj = data.get("perlu_diperhatikan");

            if (perhatianObj instanceof List<?> listPerhatian
                    && !listPerhatian.isEmpty()) {

                for (Object item : listPerhatian) {
                    if (item instanceof Map<?, ?> row) {

                        sbPerhatian
                                .append("• [")
                                .append(safeStr(row.get("status")))
                                .append("] ")
                                .append(safeStr(row.get("nama_lapangan")))
                                .append(": ")
                                .append(safeStr(row.get("deskripsi")))
                                .append("\n");
                    }
                }

            } else {
                sbPerhatian.append(
                        "Tidak ada catatan maintenance aktif."
                );
            }

            txtPerhatian.setText(
                    sbPerhatian.toString().trim()
            );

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

    // Menampilkan pesan error
    public void showError(String message) {
        lblStatusInfo.setText("Error");
        txtPerhatian.setText(message);
        btnRefresh.setEnabled(true);
    }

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
        return value != null ? value.toString() : "-";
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
}
