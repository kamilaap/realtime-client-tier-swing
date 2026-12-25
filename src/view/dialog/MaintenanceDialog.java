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

import model.Maintenance;

public class MaintenanceDialog extends JDialog {
    private final Maintenance maintenance;
    private final JTextField lapanganField = new JTextField(20);
    private final JComboBox<String> prioritasField = new JComboBox<>(
            new String[]{"1 - Rendah", "2 - Sedang", "3 - Tinggi"});
    private final JTextField adminField = new JTextField(20);
    private final JTextField tanggalField = new JTextField(20);
    private final JTextArea deskripsiField = new JTextArea(4, 20);
    private final JTextField biayaField = new JTextField(20);
    private final JComboBox<String> statusField = new JComboBox<>(
            new String[]{"Dijadwalkan", "Proses", "Selesai"});
    private final JButton saveButton = new JButton("Simpan");

    public MaintenanceDialog(JFrame owner) {
        this(owner, new Maintenance());
    }

    public MaintenanceDialog(JFrame owner, Maintenance maintenance) {
        super(owner, maintenance.getId() == 0 ? "Tambah Maintenance" : "Edit Maintenance", true);
        this.maintenance = maintenance;

        setLayout(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(5, 5, 5, 5);
        constraints.fill = GridBagConstraints.HORIZONTAL;

        addRow(constraints, 0, "ID Lapangan", lapanganField);
        addRow(constraints, 1, "Prioritas", prioritasField);
        addRow(constraints, 2, "ID Admin", adminField);
        addRow(constraints, 3, "Tanggal (YYYY-MM-DD)", tanggalField);

        constraints.gridx = 0;
        constraints.gridy = 4;
        add(constraints, new JLabel("Deskripsi"));
        constraints.gridx = 1;
        deskripsiField.setLineWrap(true);
        deskripsiField.setWrapStyleWord(true);
        add(constraints, new JScrollPane(deskripsiField));

        addRow(constraints, 5, "Biaya", biayaField);
        addRow(constraints, 6, "Status", statusField);

        constraints.gridx = 1;
        constraints.gridy = 7;
        add(constraints, saveButton);

        if (maintenance.getId() != 0) {
            lapanganField.setText(String.valueOf(maintenance.getIdLapangan()));
            prioritasField.setSelectedIndex(Math.max(0, maintenance.getIdPrioritas() - 1));
            adminField.setText(String.valueOf(maintenance.getIdAdmin()));
            tanggalField.setText(maintenance.getTanggalMaintenance());
            deskripsiField.setText(maintenance.getDeskripsi());
            biayaField.setText(maintenance.getBiaya() == null
                    ? "0" : maintenance.getBiaya().toPlainString());
            statusField.setSelectedItem(maintenance.getStatus());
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

    public Maintenance getMaintenance() {
        maintenance.setIdLapangan(Integer.parseInt(lapanganField.getText().trim()));
        maintenance.setIdPrioritas(prioritasField.getSelectedIndex() + 1);
        maintenance.setIdAdmin(Integer.parseInt(adminField.getText().trim()));
        maintenance.setTanggalMaintenance(tanggalField.getText().trim());
        maintenance.setDeskripsi(deskripsiField.getText().trim());
        maintenance.setBiaya(new BigDecimal(biayaField.getText().trim()));
        maintenance.setStatus(statusField.getSelectedItem().toString());
        return maintenance;
    }

    public JButton getSaveButton() {
        return saveButton;
    }
}
