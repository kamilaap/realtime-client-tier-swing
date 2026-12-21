package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import api.BoogorApiClient;
import api.WebSocketClientHandler;
import worker.laporan.LoadLaporanWorker;

public class LaporanPanel extends JPanel {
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
        this.apiClient = apiClient;
        initComponents();
        loadLaporan();
    }

    private void initComponents() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(16, 16, 16, 16));
        setBackground(new Color(245, 247, 250));

        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        topPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("Laporan");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        topPanel.add(lblTitle, BorderLayout.WEST);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterPanel.setOpaque(false);

        LocalDate now = LocalDate.now();
        txtStartDate = new JTextField(now.withDayOfMonth(1).toString(), 10);
        txtEndDate = new JTextField(now.toString(), 10);
        btnTampilkan = new JButton("Tampilkan");
        btnTampilkan.addActionListener(e -> loadLaporan());

        lblStatus = new JLabel("Siap");
        lblStatus.setFont(new Font("SansSerif", Font.PLAIN, 12));

        filterPanel.add(new JLabel("Dari:"));
        filterPanel.add(txtStartDate);
        filterPanel.add(new JLabel("Sampai:"));
        filterPanel.add(txtEndDate);
        filterPanel.add(btnTampilkan);
        filterPanel.add(lblStatus);

        topPanel.add(filterPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(12, 12));
        centerPanel.setOpaque(false);

        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 12, 12));
        cardsPanel.setOpaque(false);

        lblTotalBooking = new JLabel("0");
        cardsPanel.add(createCard("Total Booking", lblTotalBooking, new JLabel("Booking aktif pada periode")));

        lblPendapatanLunas = new JLabel("Rp 0");
        cardsPanel.add(createCard("Pendapatan Diterima", lblPendapatanLunas, new JLabel("Dari pembayaran Lunas")));

        lblBelumDibayar = new JLabel("0 booking");
        lblSubBelumDibayar = new JLabel("Total tagihan Rp 0");
        cardsPanel.add(createCard("Belum Dibayar", lblBelumDibayar, lblSubBelumDibayar));

        centerPanel.add(cardsPanel, BorderLayout.NORTH);

        JPanel tablesPanel = new JPanel(new GridLayout(2, 1, 12, 12));
        tablesPanel.setOpaque(false);

        lapanganModel = new DefaultTableModel(
                new Object[]{"Lapangan", "Jumlah Booking", "Lunas", "Pendapatan"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tblLapangan = new JTable(lapanganModel);
        JScrollPane scrollLapangan = new JScrollPane(tblLapangan);
        scrollLapangan.setBorder(BorderFactory.createTitledBorder("Rekap per Lapangan"));

        detailModel = new DefaultTableModel(
                new Object[]{"Kode", "Tanggal", "Pelanggan", "Lapangan", "Jam", "Status Bayar", "Total"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tblDetail = new JTable(detailModel);
        JScrollPane scrollDetail = new JScrollPane(tblDetail);
        scrollDetail.setBorder(BorderFactory.createTitledBorder("Detail Transaksi"));

        tablesPanel.add(scrollLapangan);
        tablesPanel.add(scrollDetail);

        centerPanel.add(tablesPanel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel createCard(String title, JLabel mainVal, JLabel subVal) {
        JPanel card = new JPanel(new GridLayout(3, 1, 2, 2));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 232)),
                new EmptyBorder(12, 14, 12, 14)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblTitle.setForeground(new Color(90, 100, 110));

        mainVal.setFont(new Font("SansSerif", Font.BOLD, 20));
        mainVal.setForeground(new Color(25, 35, 45));

        subVal.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subVal.setForeground(new Color(110, 120, 130));

        card.add(lblTitle);
        card.add(mainVal);
        card.add(subVal);
        return card;
    }

    public void loadLaporan() {
        String startDate = txtStartDate.getText().trim();
        String endDate = txtEndDate.getText().trim();
        btnTampilkan.setEnabled(false);
        lblStatus.setText("Memuat...");
        new LoadLaporanWorker(apiClient, this, startDate, endDate).execute();
    }

    public void initRealtime(URI serverUri) {
        closeRealtime();
        wsHandler = new WebSocketClientHandler(serverUri, msg -> {
            String lower = msg != null ? msg.toLowerCase() : "";
            if (lower.contains("booking") || lower.contains("pembayaran") || lower.contains("laporan")) {
                SwingUtilities.invokeLater(this::loadLaporan);
            }
        });
        wsHandler.connect();
    }

    public void closeRealtime() {
        if (wsHandler != null) {
            wsHandler.closeGracefully();
            wsHandler = null;
        }
    }

    public void renderLaporanJson(String rawJson) {
        try {
            Map<String, Object> root = apiClient.parseJsonToMap(rawJson);
            Object dataObj = root != null ? root.get("data") : null;
            if (!(dataObj instanceof Map<?, ?> data)) {
                showError("Format data laporan tidak sesuai.");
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
            lblStatus.setText("Periode: " + safeStr(periode.get("start_date")) + " s/d " + safeStr(periode.get("end_date")));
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

    private String safeStr(Object val) {
        return val != null ? val.toString() : "-";
    }

    private Map<?, ?> asMap(Object obj) {
        return obj instanceof Map<?, ?> m ? m : Map.of();
    }

    private int toInt(Object val) {
        if (val instanceof Number n) return n.intValue();
        try {
            return val != null ? (int) Double.parseDouble(val.toString()) : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private double toDouble(Object val) {
        if (val instanceof Number n) return n.doubleValue();
        try {
            return val != null ? Double.parseDouble(val.toString()) : 0.0;
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}