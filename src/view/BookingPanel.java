package view;

import controller.BookingController;
import model.Booking;
import view.dialog.BookingDialog;
import view.tablemodel.BookingTableModel;
import worker.booking.LoadBookingWorker;
import worker.booking.SaveBookingWorker;
import worker.booking.UpdateBookingDataWorker;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;

import java.awt.*;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class BookingPanel extends JPanel {

    private final BookingController controller;
    private final BookingTableModel tableModel;

    private JTable bookingTable;

    private JButton btnTambah;
    private JButton btnRefresh;
    private JButton btnDetail;
    private JButton btnEdit;
    private JButton btnBatalkan;
    private JButton btnReset;

    private JTextField txtSearch;
    private JComboBox<String> cmbStatus;

    private TableRowSorter<BookingTableModel> sorter;

    private static final int STATUS_DIBATALKAN = 4;
    private static final int STATUS_MENUNGGU = 1;

    public BookingPanel(BookingController controller) {
        this.controller = controller;
        this.tableModel = new BookingTableModel();

        initComponents();
        loadBookings();
    }

    // ==========================================
    // INISIALISASI KOMPONEN
    // ==========================================

    private void initComponents() {

        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(new Color(245, 247, 245));

        JLabel title = new JLabel("Manajemen Booking");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));

        JLabel subtitle = new JLabel(
                "Kelola seluruh data pemesanan lapangan."
        );
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(Color.GRAY);

        JPanel titlePanel = new JPanel(new BorderLayout(5, 5));
        titlePanel.setOpaque(false);
        titlePanel.add(title, BorderLayout.NORTH);
        titlePanel.add(subtitle, BorderLayout.CENTER);

        // BUTTONS
        btnTambah = new JButton("+ Tambah Booking");
        btnRefresh = new JButton("Muat Ulang");
        btnDetail = new JButton("Lihat Detail");
        btnEdit = new JButton("Edit Booking");
        btnBatalkan = new JButton("Batalkan Booking");

        btnTambah.setBackground(new Color(31, 94, 67));
        btnTambah.setForeground(Color.WHITE);

        btnTambah.setFocusPainted(false);
        btnRefresh.setFocusPainted(false);
        btnDetail.setFocusPainted(false);
        btnEdit.setFocusPainted(false);
        btnBatalkan.setFocusPainted(false);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );
        buttonPanel.setOpaque(false);

        buttonPanel.add(btnDetail);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnBatalkan);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnTambah);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(buttonPanel, BorderLayout.EAST);

        // TABLE
        bookingTable = new JTable(tableModel);
        bookingTable.setRowHeight(35);
        bookingTable.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        bookingTable.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        bookingTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        sorter = new TableRowSorter<>(tableModel);
        bookingTable.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(bookingTable);
        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(220, 225, 220)
                )
        );

        // SEARCH PANEL
        JPanel searchPanel = createSearchPanel();

        JPanel contentPanel = new JPanel(
                new BorderLayout(0, 12)
        );
        contentPanel.setOpaque(false);
        contentPanel.add(searchPanel, BorderLayout.NORTH);
        contentPanel.add(scrollPane, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);

        // EVENTS
        btnTambah.addActionListener(
                e -> openBookingDialog()
        );

        btnRefresh.addActionListener(
                e -> loadBookings()
        );

        btnDetail.addActionListener(
                e -> showBookingDetail()
        );

        btnEdit.addActionListener(
                e -> editBooking()
        );

        btnBatalkan.addActionListener(
                e -> cancelBooking()
        );
    }

    // ==========================================
    // SEARCH DAN FILTER
    // ==========================================

    private JPanel createSearchPanel() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5)
        );
        panel.setOpaque(false);

        txtSearch = new JTextField(22);
        txtSearch.setPreferredSize(
                new Dimension(220, 32)
        );

        cmbStatus = new JComboBox<>(new String[]{
                "Semua Status",
                "Menunggu",
                "Dikonfirmasi",
                "Selesai",
                "Dibatalkan"
        });

        cmbStatus.setPreferredSize(
                new Dimension(160, 32)
        );

        btnReset = new JButton("Reset");

        panel.add(new JLabel("Cari Booking:"));
        panel.add(txtSearch);
        panel.add(new JLabel("Status:"));
        panel.add(cmbStatus);
        panel.add(btnReset);

        txtSearch.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        applyFilters();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        applyFilters();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        applyFilters();
                    }
                }
        );

        cmbStatus.addActionListener(
                e -> applyFilters()
        );

        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            cmbStatus.setSelectedIndex(0);
            applyFilters();
        });

        return panel;
    }

    private void applyFilters() {

        List<RowFilter<Object, Object>> filters =
                new ArrayList<>();

        String keyword = txtSearch.getText().trim();

        if (!keyword.isEmpty()) {
            filters.add(
                    RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(keyword)
                    )
            );
        }

        String status = (String) cmbStatus.getSelectedItem();

        if (status != null && !status.equals("Semua Status")) {
            filters.add(
                    RowFilter.regexFilter(
                            "(?i)^" + Pattern.quote(status) + "$",
                            6
                    )
            );
        }

        sorter.setRowFilter(
                filters.isEmpty()
                        ? null
                        : RowFilter.andFilter(filters)
        );
    }

    // ==========================================
    // LOAD BOOKING
    // ==========================================

    private void loadBookings() {

        btnRefresh.setEnabled(false);

        new LoadBookingWorker(
                controller,
                this::displayBookings,
                this::showError
        ).execute();
    }

    private void displayBookings(List<Booking> bookings) {

        tableModel.setBookings(bookings);
        applyFilters();

        btnRefresh.setEnabled(true);
    }

    // ==========================================
    // REAL-TIME WEBSOCKET
    // ==========================================

    public void refreshBookings() {

        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::refreshBookings);
            return;
        }

        System.out.println(
                "Real-time: Memuat ulang data booking..."
        );

        loadBookings();
    }

    // ==========================================
    // TAMBAH BOOKING
    // ==========================================

    private void openBookingDialog() {

        Window parent = SwingUtilities.getWindowAncestor(this);

        BookingDialog dialog = new BookingDialog(parent);
        Booking booking = dialog.showDialog();

        if (booking == null) {
            return;
        }

        btnTambah.setEnabled(false);

        new SaveBookingWorker(
                controller,
                booking,

                result -> {
                    btnTambah.setEnabled(true);

                    JOptionPane.showMessageDialog(
                            this,
                            "Booking berhasil disimpan!\nKode: "
                                    + result.getKodeBooking(),
                            "Berhasil",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    loadBookings();
                },

                error -> {
                    btnTambah.setEnabled(true);
                    showError(error);
                }

        ).execute();
    }

    // ==========================================
    // EDIT BOOKING
    // ==========================================

    private void editBooking() {

        int selectedRow = bookingTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih booking yang ingin diedit.",
                    "Informasi",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int modelRow = bookingTable.convertRowIndexToModel(
                selectedRow
        );

        Booking selectedBooking =
                tableModel.getBookingAt(modelRow);

        if (selectedBooking == null) {
            showError("Data booking tidak ditemukan.");
            return;
        }

        // Hanya booking berstatus Menunggu yang dapat diedit.
        if (selectedBooking.getIdStatus() != STATUS_MENUNGGU) {
            JOptionPane.showMessageDialog(
                    this,
                    "Hanya booking dengan status Menunggu yang dapat diedit.",
                    "Booking Tidak Dapat Diedit",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Window parent = SwingUtilities.getWindowAncestor(this);

        BookingDialog dialog = new BookingDialog(
                parent,
                selectedBooking
        );

        Booking updatedBooking = dialog.showDialog();

        if (updatedBooking == null) {
            return;
        }

        btnEdit.setEnabled(false);

        new UpdateBookingDataWorker(
                controller,
                updatedBooking,

                success -> {
                    btnEdit.setEnabled(true);

                    if (Boolean.TRUE.equals(success)) {
                        JOptionPane.showMessageDialog(
                                this,
                                "Booking berhasil diperbarui.",
                                "Berhasil",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        loadBookings();
                    } else {
                        showError("Booking gagal diperbarui.");
                    }
                },

                error -> {
                    btnEdit.setEnabled(true);
                    showError(error);
                }

        ).execute();
    }

    // ==========================================
    // DETAIL BOOKING
    // ==========================================

    private void showBookingDetail() {

        int selectedRow = bookingTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih booking terlebih dahulu.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        int modelRow = bookingTable.convertRowIndexToModel(
                selectedRow
        );

        Booking booking = tableModel.getBookingAt(modelRow);

        if (booking == null) {
            showError("Data booking tidak ditemukan.");
            return;
        }

        NumberFormat currency =
                NumberFormat.getCurrencyInstance(
                        Locale.forLanguageTag("id-ID")
                );

        String detail =
                "Kode Booking : "
                        + booking.getKodeBooking() + "\n"
                + "Pelanggan    : "
                        + booking.getNamaPelanggan() + "\n"
                + "Lapangan     : "
                        + booking.getNamaLapangan() + "\n"
                + "Tanggal Main : "
                        + booking.getTanggalMain() + "\n"
                + "Jam Mulai    : "
                        + booking.getJamMulai() + "\n"
                + "Jam Selesai  : "
                        + booking.getJamSelesai() + "\n"
                + "Durasi       : "
                        + booking.getDurasi() + " jam\n"
                + "Total Harga  : "
                        + currency.format(
                                booking.getTotalHarga()
                        ) + "\n"
                + "Status       : "
                        + booking.getNamaStatus();

        JTextArea textArea = new JTextArea(detail);
        textArea.setEditable(false);
        textArea.setFont(
                new Font("Monospaced", Font.PLAIN, 13)
        );
        textArea.setBorder(
                new EmptyBorder(15, 15, 15, 15)
        );

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(
                new Dimension(450, 300)
        );

        JOptionPane.showMessageDialog(
                this,
                scrollPane,
                "Detail Booking",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ==========================================
    // PEMBATALAN BOOKING
    // ==========================================

    private void cancelBooking() {

        int selectedRow = bookingTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih booking yang ingin dibatalkan.",
                    "Informasi",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int modelRow = bookingTable.convertRowIndexToModel(
                selectedRow
        );

        Booking booking = tableModel.getBookingAt(modelRow);

        if (booking == null) {
            showError("Data booking tidak ditemukan.");
            return;
        }

        if ("Dibatalkan".equalsIgnoreCase(
                booking.getNamaStatus()
        )) {
            JOptionPane.showMessageDialog(
                    this,
                    "Booking ini sudah dibatalkan.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin membatalkan booking ini?\n\n"
                        + "Kode: " + booking.getKodeBooking()
                        + "\nPelanggan: " + booking.getNamaPelanggan(),
                "Konfirmasi Pembatalan",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        btnBatalkan.setEnabled(false);

        new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground() throws Exception {
                return controller.updateBookingStatus(
                        booking.getId(),
                        STATUS_DIBATALKAN
                );
            }

            @Override
            protected void done() {

                btnBatalkan.setEnabled(true);

                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(
                                BookingPanel.this,
                                "Booking berhasil dibatalkan.",
                                "Berhasil",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        loadBookings();

                    } else {
                        JOptionPane.showMessageDialog(
                                BookingPanel.this,
                                "Booking gagal dibatalkan.",
                                "Gagal",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }

                } catch (Exception e) {
                    showError(e.getMessage());
                }
            }

        }.execute();
    }

    // ==========================================
    // ERROR HANDLER
    // ==========================================

    private void showError(String message) {

        btnRefresh.setEnabled(true);
        btnTambah.setEnabled(true);
        btnEdit.setEnabled(true);
        btnBatalkan.setEnabled(true);

        JOptionPane.showMessageDialog(
                this,
                message,
                "Terjadi Kesalahan",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
