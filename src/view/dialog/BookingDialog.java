package view.dialog;

import api.BoogorApiClient;
import model.Booking;
import model.Pelanggan;
import view.Theme;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class BookingDialog extends JDialog {

    public record LapanganItem(
            int id,
            String nama,
            double harga
    ) {
        @Override
        public String toString() {
            return nama + " ("
                    + BoogorApiClient.rupiah(harga)
                    + "/jam)";
        }
    }

    private final JTextField pelangganSearch = new JTextField(10);
    private final JButton btnSearch = new JButton("Cari");

    private final JComboBox<Pelanggan> pelangganBox =
            new JComboBox<>();

    private final JComboBox<LapanganItem> lapanganBox =
            new JComboBox<>();

    private final JTextField tanggalField = new JTextField(10);
    private final JTextField jamField = new JTextField(6);

    private final JSpinner durasiSpinner =
            new JSpinner(new SpinnerNumberModel(1, 1, 8, 1));

    private final JTextArea catatanArea = new JTextArea(3, 22);

    private final JLabel estimasiLabel = new JLabel(" ");
    private final JLabel availLabel = new JLabel(" ");

    private final JButton btnCheck = new JButton("Cek jadwal");
    private final JButton btnSave = new JButton("Simpan");

    private final Booking existing;

    private Consumer<Booking> onSave = b -> {};
    private Consumer<Booking> onCheck = b -> {};
    private Consumer<String> onSearchPelanggan = q -> {};

    public BookingDialog(
            Window owner,
            Booking existing,
            List<Map<String, Object>> lapangan,
            List<Pelanggan> pelanggan
    ) {

        super(
                owner,
                existing == null
                        ? "Booking baru"
                        : "Ubah booking " + existing.getKodeBooking(),
                ModalityType.APPLICATION_MODAL
        );

        this.existing = existing;

        catatanArea.setLineWrap(true);
        catatanArea.setWrapStyleWord(true);

        JPanel cari = new JPanel(new BorderLayout(6, 0));

        cari.add(pelangganSearch, BorderLayout.CENTER);
        cari.add(btnSearch, BorderLayout.EAST);

        JPanel jadwal = new JPanel(new GridLayout(1, 2, 8, 0));

        jadwal.add(jamField);
        jadwal.add(durasiSpinner);

        JPanel form = new JPanel(new GridBagLayout());

        form.setBorder(
                BorderFactory.createEmptyBorder(16, 16, 8, 16)
        );

        addRow(form, 0, "Cari pelanggan (nama / no HP)", cari);
        addRow(form, 1, "Pelanggan", pelangganBox);
        addRow(form, 2, "Lapangan", lapanganBox);
        addRow(form, 3, "Tanggal main (yyyy-MM-dd)", tanggalField);
        addRow(form, 4, "Jam mulai (HH:mm) dan durasi (jam)", jadwal);
        addRow(form, 5, "Catatan", new JScrollPane(catatanArea));
        addRow(form, 6, "Estimasi", estimasiLabel);
        addRow(form, 7, "Ketersediaan", availLabel);

        JButton btnCancel = new JButton("Batal");

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 8)
        );

        buttons.add(btnCancel);
        buttons.add(btnCheck);
        buttons.add(btnSave);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        setLapangan(lapangan);

        if (existing == null) {

            setPelanggan(pelanggan);

            tanggalField.setText(
                    LocalDate.now().plusDays(1).toString()
            );

            jamField.setText("10:00");

        } else {

            Pelanggan stub = new Pelanggan();

            stub.setId(existing.getIdPelanggan());
            stub.setNama(existing.getNamaPelanggan());

            pelangganBox.setModel(
                    new DefaultComboBoxModel<>(
                            new Pelanggan[]{stub}
                    )
            );

            pelangganBox.setEnabled(false);
            pelangganSearch.setEnabled(false);
            btnSearch.setEnabled(false);

            selectLapangan(existing.getIdLapangan());

            tanggalField.setText(existing.getTanggalMain());

            jamField.setText(
                    BoogorApiClient.jam(existing.getJamMulai())
            );

            durasiSpinner.setValue(
                    Math.max(1, Math.min(8, existing.getDurasi()))
            );

            catatanArea.setText(existing.getCatatan());
        }

        updateEstimate();

        pelangganSearch.addActionListener(
                e -> onSearchPelanggan.accept(
                        pelangganSearch.getText()
                )
        );

        btnSearch.addActionListener(
                e -> onSearchPelanggan.accept(
                        pelangganSearch.getText()
                )
        );

        btnCheck.addActionListener(
                e -> onCheck.accept(readBooking())
        );

        btnSave.addActionListener(
                e -> onSave.accept(readBooking())
        );

        btnCancel.addActionListener(e -> dispose());

        lapanganBox.addActionListener(e -> updateEstimate());

        durasiSpinner.addChangeListener(e -> updateEstimate());
        Theme.dialog(this);
        pack();

        setMinimumSize(new Dimension(460, getHeight()));

        setLocationRelativeTo(owner);
    }

    public void setOnSave(Consumer<Booking> c) {
        this.onSave = c;
    }

    public void setOnCheck(Consumer<Booking> c) {
        this.onCheck = c;
    }

    public void setOnSearchPelanggan(Consumer<String> c) {
        this.onSearchPelanggan = c;
    }

    public void setSubmitting(boolean submitting) {

        btnSave.setEnabled(
                !submitting && lapanganBox.getSelectedItem() != null
        );

        btnCheck.setEnabled(
                !submitting && lapanganBox.getSelectedItem() != null
        );
    }

    public void setPelanggan(List<Pelanggan> options) {

        if (existing == null) {

            pelangganBox.setModel(
                    new DefaultComboBoxModel<>(
                            options.toArray(new Pelanggan[0])
                    )
            );
        }
    }

    public void setLapangan(List<Map<String, Object>> rows) {

        LapanganItem[] items = new LapanganItem[rows.size()];

        for (int i = 0; i < rows.size(); i++) {

            Map<String, Object> m = rows.get(i);

            items[i] = new LapanganItem(
                    BoogorApiClient.integer(m.get("id")),
                    BoogorApiClient.text(m.get("nama_lapangan")),
                    BoogorApiClient.decimal(m.get("harga_per_jam"))
            );
        }

        lapanganBox.setModel(
                new DefaultComboBoxModel<>(items)
        );

        if (existing != null) {
            selectLapangan(existing.getIdLapangan());
        }

        lapanganBox.setEnabled(items.length > 0);

        btnSave.setEnabled(items.length > 0);
        btnCheck.setEnabled(items.length > 0);

        updateEstimate();
    }

    public void showAvailability(Map<String, Object> a) {

        if (BoogorApiClient.flag(a.get("tersedia"))) {

            availLabel.setForeground(new Color(0x0F7A62));

            availLabel.setText(
                    "Slot tersedia, selesai "
                    + BoogorApiClient.jam(
                            BoogorApiClient.text(a.get("jam_selesai"))
                    )
            );

        } else {

            availLabel.setForeground(new Color(0xC0392B));

            availLabel.setText("Jadwal sudah dipesan");
        }

        estimasiLabel.setText(
                durasi()
                + " jam x "
                + BoogorApiClient.rupiah(
                        BoogorApiClient.decimal(
                                a.get("harga_per_jam")
                        )
                )
                + " = "
                + BoogorApiClient.rupiah(
                        BoogorApiClient.decimal(
                                a.get("total_harga")
                        )
                )
        );
    }

    private int durasi() {
        return (Integer) durasiSpinner.getValue();
    }

    private void selectLapangan(int id) {

        for (int i = 0; i < lapanganBox.getItemCount(); i++) {

            if (lapanganBox.getItemAt(i).id() == id) {

                lapanganBox.setSelectedIndex(i);
                return;
            }
        }
    }

    private void updateEstimate() {

        LapanganItem l =
                (LapanganItem) lapanganBox.getSelectedItem();

        estimasiLabel.setText(
                l == null
                        ? " "
                        : durasi()
                        + " jam x "
                        + BoogorApiClient.rupiah(l.harga())
                        + " = "
                        + BoogorApiClient.rupiah(
                                l.harga() * durasi()
                        )
        );
    }

    private Booking readBooking() {

        Booking b = new Booking();

        Pelanggan p =
                (Pelanggan) pelangganBox.getSelectedItem();

        b.setIdPelanggan(
                p == null || p.getId() == null
                        ? 0
                        : p.getId()
        );

        LapanganItem l =
                (LapanganItem) lapanganBox.getSelectedItem();

        b.setIdLapangan(
                l == null ? 0 : l.id()
        );

        b.setTanggalMain(tanggalField.getText());
        b.setJamMulai(jamField.getText());
        b.setDurasi(durasi());
        b.setCatatan(catatanArea.getText());

        return b;
    }

    private static void addRow(
            JPanel p,
            int row,
            String label,
            JComponent c
    ) {

        GridBagConstraints g = new GridBagConstraints();

        g.gridx = 0;
        g.gridy = row * 2;
        g.anchor = GridBagConstraints.WEST;

        g.insets = new Insets(
                row == 0 ? 0 : 10,
                0,
                3,
                0
        );

        JLabel l = new JLabel(label);
        l.setForeground(new Color(0x6B7C75));

        p.add(l, g);

        GridBagConstraints g2 = new GridBagConstraints();

        g2.gridx = 0;
        g2.gridy = row * 2 + 1;
        g2.weightx = 1;
        g2.fill = GridBagConstraints.HORIZONTAL;

        p.add(c, g2);
    }
}
