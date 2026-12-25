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
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.table.DefaultTableCellRenderer;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import java.util.List;
import java.util.Map;

public class BookingPanel extends JPanel {

    private static final Color BG = new Color(0xF3F6F4);
    private static final Color GREEN = new Color(0x0F7A62);
    private static final Color RED = new Color(0xC0392B);
    private static final Color MUTED = new Color(0x6B7C75);

    private final BookingTableModel model = new BookingTableModel();
    private final JTable table = new JTable(model);

    private final JTextField searchField = new JTextField(14);
    private final JTextField dateField = new JTextField(9);

    private final JComboBox<String> statusBox =
            new JComboBox<>(new String[]{
                    "Semua status",
                    "Menunggu",
                    "Dikonfirmasi",
                    "Selesai",
                    "Dibatalkan"
            });

    private final JLabel liveLabel =
            new JLabel("Realtime: menghubungkan...");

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
        setBackground(BG);
        setBorder(
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        );

        JLabel title = new JLabel("Booking");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));

        JLabel subtitle = new JLabel(
                "Atur jadwal dan kelola pemesanan lapangan."
        );
        subtitle.setForeground(MUTED);

        JPanel titles = new JPanel(new GridLayout(0, 1));
        titles.setOpaque(false);
        titles.add(title);
        titles.add(subtitle);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(titles, BorderLayout.WEST);
        header.add(liveLabel, BorderLayout.EAST);

        searchField.setToolTipText(
                "Kode booking atau nama pelanggan"
        );

        dateField.setToolTipText(
                "yyyy-MM-dd (kosong = semua tanggal)"
        );

        JButton btnSearch = new JButton("Cari");
        JButton btnRefresh = new JButton("Muat ulang");

        JPanel toolbar = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

        toolbar.setOpaque(false);
        toolbar.add(searchField);
        toolbar.add(new JLabel("Tanggal"));
        toolbar.add(dateField);
        toolbar.add(statusBox);
        toolbar.add(btnSearch);
        toolbar.add(btnRefresh);
        toolbar.add(btnNew);

        JPanel north = new JPanel(new BorderLayout(0, 12));
        north.setOpaque(false);
        north.add(header, BorderLayout.NORTH);
        north.add(toolbar, BorderLayout.CENTER);

        add(north, BorderLayout.NORTH);

        table.setRowHeight(30);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        table.getColumnModel()
                .getColumn(BookingTableModel.COL_STATUS)
                .setCellRenderer(
                        new BookingTableModel.StatusRenderer()
                );

        DefaultTableCellRenderer right =
                new DefaultTableCellRenderer();

        right.setHorizontalAlignment(SwingConstants.RIGHT);

        table.getColumnModel().getColumn(6).setCellRenderer(right);
        table.getColumnModel().getColumn(7).setCellRenderer(right);

        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(170);
        table.getColumnModel().getColumn(2).setPreferredWidth(140);
        table.getColumnModel().getColumn(3).setPreferredWidth(140);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 6, 0)
        );

        actions.setOpaque(false);
        actions.add(btnEdit);
        actions.add(btnConfirm);
        actions.add(btnDone);
        actions.add(btnCancel);
        actions.add(btnDelete);

        JPanel pager = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 6, 0)
        );

        pager.setOpaque(false);
        pager.add(pageLabel);
        pager.add(btnPrev);
        pager.add(btnNext);

        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setOpaque(false);
        south.add(actions, BorderLayout.WEST);
        south.add(pager, BorderLayout.EAST);

        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(0xDDE5E0)
                        ),
                        BorderFactory.createEmptyBorder(
                                12, 12, 12, 12
                        )
                )
        );

        card.add(new JScrollPane(table), BorderLayout.CENTER);
        card.add(south, BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);
        add(infoLabel, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> search());
        searchField.addActionListener(e -> search());
        dateField.addActionListener(e -> search());

        btnRefresh.addActionListener(e -> controller.reload());

        btnPrev.addActionListener(e -> controller.previous());
        btnNext.addActionListener(e -> controller.next());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateButtons();
            }
        });

        updateButtons();

        btnNew.setEnabled(false);
        btnPrev.setEnabled(false);
        btnNext.setEnabled(false);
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

            String alasan = JOptionPane.showInputDialog(
                    this,
                    "Alasan pembatalan " + b.getKodeBooking() + ":",
                    "Batalkan booking",
                    JOptionPane.QUESTION_MESSAGE
            );

            if (alasan != null) {
                controller.cancel(b.getId(), alasan);
            }
        });

        btnDelete.addActionListener(e -> {

            Booking b = selected();

            if (b != null &&
                    JOptionPane.showConfirmDialog(
                            this,
                            "Hapus booking " + b.getKodeBooking() + "?",
                            "Konfirmasi",
                            JOptionPane.YES_NO_OPTION
                    ) == JOptionPane.YES_OPTION) {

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
        return model.getRow(table.getSelectedRow());
    }

    private void updateButtons() {

        Booking b = selected();

        btnEdit.setEnabled(b != null && b.isEditable());

        btnConfirm.setEnabled(
                b != null && b.getIdStatus() == Booking.MENUNGGU
        );

        btnDone.setEnabled(
                b != null && b.getIdStatus() == Booking.DIKONFIRMASI
        );

        btnCancel.setEnabled(b != null && b.isEditable());

        btnDelete.setEnabled(
                b != null && b.getIdStatus() == Booking.MENUNGGU
        );
    }

    public void setRealtimeStatus(boolean connected) {

        liveLabel.setForeground(
                connected ? GREEN : new Color(0xA66A00)
        );

        liveLabel.setText(
                connected
                        ? "Realtime: terhubung"
                        : "Realtime: terputus, mencoba menyambung ulang"
        );
    }

    public void onRealtime(
            String name,
            Map<String, Object> data
    ) {

        if (name.startsWith("booking.")
                || name.startsWith("payment.")) {

            infoLabel.setForeground(MUTED);

            infoLabel.setText(
                    "Realtime: " + name + " "
                    + BoogorApiClient.text(data.get("kode_booking"))
            );

            refreshTimer.restart();
        }
    }

    public void showBookings(
            List<Booking> items,
            boolean hasMore,
            int offset
    ) {

        model.setRows(items);

        pageLabel.setText(
                items.isEmpty()
                        ? "Tidak ada data"
                        : "Menampilkan "
                        + (offset + 1)
                        + "-"
                        + (offset + items.size())
        );

        btnPrev.setEnabled(offset > 0);
        btnNext.setEnabled(hasMore);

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
                message,
                "Gagal",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
