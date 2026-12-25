package view.dialog;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import view.Theme;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import model.Lapangan;

public class LapanganDialog extends JDialog {
    private final Lapangan lapangan;
    private final JComboBox<String> jenisField = new JComboBox<>(
            new String[]{"1 - Futsal", "2 - Badminton", "3 - Voli"});
    private final JTextField namaField = new JTextField(20);
    private final JTextField hargaField = new JTextField(20);
    private final JTextField lokasiField = new JTextField(20);
    private final JTextArea deskripsiField = new JTextArea(4, 20);
    private final JComboBox<String> statusField = new JComboBox<>(
            new String[]{"Tersedia", "Tidak Tersedia", "Maintenance"});
    private final JButton saveButton = new JButton("Simpan");

    public LapanganDialog(JFrame owner) {
        this(owner, new Lapangan());
    }

    public LapanganDialog(JFrame owner, Lapangan lapangan) {
        super(owner, lapangan.getId() == 0 ? "Tambah Lapangan" : "Edit Lapangan", true);
        this.lapangan = lapangan;

        setLayout(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(5, 5, 5, 5);
        constraints.fill = GridBagConstraints.HORIZONTAL;

        addRow(constraints, 0, "Jenis Olahraga", jenisField);
        addRow(constraints, 1, "Nama Lapangan", namaField);
        addRow(constraints, 2, "Harga per Jam", hargaField);
        addRow(constraints, 3, "Lokasi", lokasiField);

        constraints.gridx = 0;
        constraints.gridy = 4;
        add(constraints, new JLabel("Deskripsi"));
        constraints.gridx = 1;
        deskripsiField.setLineWrap(true);
        deskripsiField.setWrapStyleWord(true);
        add(constraints, new JScrollPane(deskripsiField));

        addRow(constraints, 5, "Status", statusField);
        constraints.gridx = 1;
        constraints.gridy = 6;
        add(constraints, saveButton);

        if (lapangan.getId() != 0) {
            jenisField.setSelectedIndex(Math.max(0, lapangan.getIdJenis() - 1));
            namaField.setText(lapangan.getNamaLapangan());
            hargaField.setText(lapangan.getHargaPerJam() == null
                    ? "" : lapangan.getHargaPerJam().toPlainString());
            lokasiField.setText(lapangan.getLokasi());
            deskripsiField.setText(lapangan.getDeskripsi());
            statusField.setSelectedItem(lapangan.getStatus());
        }
        Theme.dialog(this);
        pack();
        setLocationRelativeTo(owner);
    }

    private void addRow(GridBagConstraints constraints, int row, String label, java.awt.Component field) {
        constraints.gridx = 0;
        constraints.gridy = row;
        add(constraints, new JLabel(label));
        constraints.gridx = 1;
        add(constraints, field);
    }

    private void add(GridBagConstraints constraints, java.awt.Component component) {
        add(component, constraints);
    }

    public Lapangan getLapangan() {
        lapangan.setIdJenis(jenisField.getSelectedIndex() + 1);
        lapangan.setNamaLapangan(namaField.getText().trim());
        lapangan.setHargaPerJam(new BigDecimal(hargaField.getText().trim()));
        lapangan.setLokasi(lokasiField.getText().trim());
        lapangan.setDeskripsi(deskripsiField.getText().trim());
        lapangan.setStatus(statusField.getSelectedItem().toString());
        return lapangan;
    }

    public JButton getSaveButton() {
        return saveButton;
    }
}
