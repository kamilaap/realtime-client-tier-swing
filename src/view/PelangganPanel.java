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
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;

public class PelangganPanel extends JPanel {
    private static final Color BG = new Color(0xF3F6F4);
    private static final Color GREEN = new Color(0x0F7A62);
    private static final Color RED = new Color(0xC0392B);
    private static final Color MUTED = new Color(0x6B7C75);

    private final PelangganTableModel model = new PelangganTableModel();
    private final JTable table = new JTable(model);
    private final JTextField searchField = new JTextField(20);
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
        setLayout(new BorderLayout(0, 12));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel("Pelanggan");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        JLabel subtitle = new JLabel("Kelola data pelanggan.");
        subtitle.setForeground(MUTED);
        JPanel titles = new JPanel(new GridLayout(0, 1));
        titles.setOpaque(false);
        titles.add(title);
        titles.add(subtitle);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(titles, BorderLayout.WEST);
        header.add(liveLabel, BorderLayout.EAST);

        searchField.setToolTipText("Nama, no HP, atau email");
        JButton btnSearch = new JButton("Cari");
        JButton btnRefresh = new JButton("Muat ulang");
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);
        toolbar.add(searchField);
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
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(180);
        table.getColumnModel().getColumn(4).setPreferredWidth(280);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        actions.setOpaque(false);
        actions.add(btnEdit);
        actions.add(btnDelete);
        JPanel pager = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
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
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xDDE5E0)), BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        card.add(south, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);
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
        btnPrev.setEnabled(false);
        btnNext.setEnabled(false);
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
            if (p != null && JOptionPane.showConfirmDialog(this, "Hapus pelanggan " + p.getNama() + "?",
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
        return model.getRow(table.getSelectedRow());
    }

    private void updateButtons() {
        boolean has = selected() != null;
        btnEdit.setEnabled(has);
        btnDelete.setEnabled(has);
    }

    // ---------- dipanggil BoogorFrame (WebSocket) ----------

    public void setRealtimeStatus(boolean connected) {
        liveLabel.setForeground(connected ? GREEN : new Color(0xA66A00));
        liveLabel.setText(connected ? "Realtime: terhubung" : "Realtime: terputus, mencoba menyambung ulang");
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
        pageLabel.setText(
                items.isEmpty() ? "Tidak ada data" : "Menampilkan " + (offset + 1) + "-" + (offset + items.size()));
        btnPrev.setEnabled(offset > 0);
        btnNext.setEnabled(hasMore);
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
        JOptionPane.showMessageDialog(dialog != null ? dialog : this, message, "Gagal", JOptionPane.ERROR_MESSAGE);
    }
}