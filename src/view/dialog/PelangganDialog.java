package view.dialog;

import model.Pelanggan;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.util.function.Consumer;

public class PelangganDialog extends JDialog {
    private final JTextField namaField = new JTextField(24);
    private final JTextField hpField = new JTextField(24);
    private final JTextField emailField = new JTextField(24);
    private final JTextField alamatField = new JTextField(24);
    private final JButton btnSave = new JButton("Simpan");
    private Consumer<Pelanggan> onSubmit = p -> {
    };

    public PelangganDialog(Window owner, Pelanggan existing) {
        super(owner, existing == null ? "Tambah pelanggan" : "Ubah pelanggan", ModalityType.APPLICATION_MODAL);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        addRow(form, 0, "Nama", namaField);
        addRow(form, 1, "No HP", hpField);
        addRow(form, 2, "Email (opsional)", emailField);
        addRow(form, 3, "Alamat (opsional)", alamatField);

        JButton btnCancel = new JButton("Batal");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttons.add(btnCancel);
        buttons.add(btnSave);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        if (existing != null) {
            namaField.setText(existing.getNama());
            hpField.setText(existing.getNoHp());
            emailField.setText(existing.getEmail());
            alamatField.setText(existing.getAlamat());
        }

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> {
            Pelanggan p = new Pelanggan();
            p.setNama(namaField.getText());
            p.setNoHp(hpField.getText());
            p.setEmail(emailField.getText());
            p.setAlamat(alamatField.getText());
            onSubmit.accept(p);
        });

        pack();
        setMinimumSize(new Dimension(400, getHeight()));
        setLocationRelativeTo(owner);
    }

    public void setOnSubmit(Consumer<Pelanggan> c) {
        this.onSubmit = c;
    }

    public void setSubmitting(boolean submitting) {
        btnSave.setEnabled(!submitting);
    }

    private static void addRow(JPanel p, int row, String label, JComponent c) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = row * 2;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(row == 0 ? 0 : 10, 0, 3, 0);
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