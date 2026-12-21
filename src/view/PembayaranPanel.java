    package view;

    import api.BoogorApiClient;
    import controller.PembayaranController;
    import model.Pembayaran;
    import view.dialog.PembayaranDialog;
    import view.tablemodel.BookingTableModel;
    import view.tablemodel.PembayaranTableModel;

    import javax.swing.BorderFactory;
    import javax.swing.JButton;
    import javax.swing.JComboBox;
    import javax.swing.JLabel;
    import javax.swing.JOptionPane;
    import javax.swing.JPanel;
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
    import java.awt.BorderLayout;
    import java.awt.Color;
    import java.awt.Cursor;
    import java.awt.Dimension;
    import java.awt.FlowLayout;
    import java.awt.Font;
    import java.awt.GridLayout;
    import java.util.List;
    import java.util.Map;

    public class PembayaranPanel extends JPanel {
        private static final Color BG = new Color(0xF3F6F4);
        private static final Color GREEN = new Color(0x0F7A62);
        private static final Color RED = new Color(0xC0392B);
        private static final Color MUTED = new Color(0x6B7C75);

        private final PembayaranTableModel model = new PembayaranTableModel();
        private final JTable table = new JTable(model);
        private final JTextField searchField = new JTextField(18);
        private final JComboBox<String> statusBox =
                new JComboBox<>(new String[]{"Semua status", "Belum Bayar", "Menunggu Verifikasi", "Lunas", "Ditolak"});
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
            controller.initialize();
        }

        private void buildUi() {
            setLayout(new BorderLayout(0, 12));
            setBackground(BG);
            setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

            JLabel title = new JLabel("Pembayaran");
            title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
            JLabel subtitle = new JLabel("Pantau transaksi dan konfirmasi pembayaran.");
            subtitle.setForeground(MUTED);
            JPanel titles = new JPanel(new GridLayout(0, 1));
            titles.setOpaque(false);
            titles.add(title);
            titles.add(subtitle);
            JPanel header = new JPanel(new BorderLayout());
            header.setOpaque(false);
            header.add(titles, BorderLayout.WEST);
            header.add(liveLabel, BorderLayout.EAST);

            searchField.setToolTipText("Kode booking atau nama pelanggan");
            JButton btnSearch = new JButton("Cari");
            JButton btnRefresh = new JButton("Muat ulang");
            JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            toolbar.setOpaque(false);
            toolbar.add(searchField);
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
            table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            table.getColumnModel().getColumn(PembayaranTableModel.COL_STATUS)
                    .setCellRenderer(new BookingTableModel.StatusRenderer());
            DefaultTableCellRenderer right = new DefaultTableCellRenderer();
            right.setHorizontalAlignment(SwingConstants.RIGHT);
            table.getColumnModel().getColumn(5).setCellRenderer(right);
            table.getColumnModel().getColumn(6).setCellRenderer(right);
            table.getColumnModel().getColumn(0).setPreferredWidth(60);
            table.getColumnModel().getColumn(1).setPreferredWidth(170);
            table.getColumnModel().getColumn(2).setPreferredWidth(140);

            JPanel pager = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            pager.setOpaque(false);
            pager.add(pageLabel);
            pager.add(btnPrev);
            pager.add(btnNext);
            JPanel listCard = new JPanel(new BorderLayout(0, 10));
            listCard.setBackground(Color.WHITE);
            listCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0xDDE5E0)), BorderFactory.createEmptyBorder(12, 12, 12, 12)));
            listCard.add(new JScrollPane(table), BorderLayout.CENTER);
            listCard.add(pager, BorderLayout.SOUTH);

            JLabel detailTitle = new JLabel("Detail pembayaran");
            detailTitle.setFont(detailTitle.getFont().deriveFont(Font.BOLD, 16f));
            detailArea.setEditable(false);
            detailArea.setLineWrap(true);
            detailArea.setWrapStyleWord(true);
            detailArea.setOpaque(false);
            JPanel buttons = new JPanel(new GridLayout(0, 2, 6, 6));
            buttons.setOpaque(false);
            buttons.add(btnVerify);
            buttons.add(btnReject);
            buttons.add(btnEdit);
            buttons.add(btnDelete);
            JPanel detail = new JPanel(new BorderLayout(0, 10));
            detail.setBackground(Color.WHITE);
            detail.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0xDDE5E0)), BorderFactory.createEmptyBorder(14, 14, 14, 14)));
            detail.add(detailTitle, BorderLayout.NORTH);
            detail.add(detailArea, BorderLayout.CENTER);
            detail.add(buttons, BorderLayout.SOUTH);
            detail.setPreferredSize(new Dimension(320, 460));
            detail.setMinimumSize(new Dimension(280, 200));

            JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listCard, detail);
            split.setResizeWeight(1.0);
            split.setBorder(null);
            split.setDividerSize(10);
            split.setOpaque(false);
            add(split, BorderLayout.CENTER);
            add(infoLabel, BorderLayout.SOUTH);

            btnSearch.addActionListener(e -> search());
            searchField.addActionListener(e -> search());
            btnRefresh.addActionListener(e -> controller.reload());
            btnPrev.addActionListener(e -> controller.previous());
            btnNext.addActionListener(e -> controller.next());
            table.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    showDetail(selected());
                }
            });
            showDetail(null);
            btnPrev.setEnabled(false);
            btnNext.setEnabled(false);
        }

        private void wire() {
            btnNew.addActionListener(e -> openDialog(null));
            btnEdit.addActionListener(e -> {
                Pembayaran p = selected();
                if (p != null) {
                    openDialog(p);
                }
            });
            btnVerify.addActionListener(e -> {
                Pembayaran p = selected();
                if (p == null) {
                    return;
                }
                String catatan = JOptionPane.showInputDialog(this, "Catatan verifikasi (opsional):",
                        "Verifikasi " + p.getKodeBooking(), JOptionPane.QUESTION_MESSAGE);
                if (catatan != null) {
                    controller.verifikasi(p.getId(), catatan);
                }
            });
            btnReject.addActionListener(e -> {
                Pembayaran p = selected();
                if (p == null) {
                    return;
                }
                String alasan = JOptionPane.showInputDialog(this, "Alasan penolakan:",
                        "Tolak " + p.getKodeBooking(), JOptionPane.QUESTION_MESSAGE);
                if (alasan != null) {
                    controller.tolak(p.getId(), alasan);
                }
            });
            btnDelete.addActionListener(e -> {
                Pembayaran p = selected();
                if (p != null && JOptionPane.showConfirmDialog(this, "Hapus pembayaran ini?", "Konfirmasi",
                        JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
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
            return model.getRow(table.getSelectedRow());
        }

        private void showDetail(Pembayaran p) {
            if (p == null) {
                detailArea.setText("Pilih pembayaran pada tabel.");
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
            btnEdit.setEnabled(p != null && p.isEditable());
            btnVerify.setEnabled(p != null && p.isMenungguVerifikasi());
            btnReject.setEnabled(p != null && p.isMenungguVerifikasi());
            btnDelete.setEnabled(p != null && !p.isLunas());
        }

        // ---------- dipanggil BoogorFrame (WebSocket) ----------

        public void setRealtimeStatus(boolean connected) {
            liveLabel.setForeground(connected ? GREEN : new Color(0xA66A00));
            liveLabel.setText(connected ? "Realtime: terhubung" : "Realtime: terputus, mencoba menyambung ulang");
        }

        public void onRealtime(String name, Map<String, Object> data) {
            if (name.startsWith("payment.")) {
                infoLabel.setForeground(MUTED);
                infoLabel.setText("Realtime: " + name + " " + BoogorApiClient.text(data.get("kode_booking")));
                refreshTimer.restart();
            }
        }

        // ---------- dipanggil controller ----------

        public void showPembayaran(List<Pembayaran> items, boolean hasMore, int offset) {
            model.setRows(items);
            pageLabel.setText(items.isEmpty() ? "Tidak ada data" : "Menampilkan " + (offset + 1) + "-" + (offset + items.size()));
            btnPrev.setEnabled(offset > 0);
            btnNext.setEnabled(hasMore);
            showDetail(selected());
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
            JOptionPane.showMessageDialog(dialog != null ? dialog : this, message, "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }