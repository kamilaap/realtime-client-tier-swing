package view.dialog;

import model.Pelanggan;
import view.Theme;

import javax.swing.*;
import java.awt.*;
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
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel title = new JLabel(getTitle());
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        title.setForeground(Color.WHITE);
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        header.add(title);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.SURFACE);
        form.setBorder(BorderFactory.createEmptyBorder(16, 20, 12, 20));
        addRow(form, 0, "Nama", namaField);
        addRow(form, 1, "No HP", hpField);
        addRow(form, 2, "Email (opsional)", emailField);
        addRow(form, 3, "Alamat (opsional)", alamatField);

        JButton btnCancel = new JButton("Batal");
        Theme.button(btnCancel, false);
        Theme.button(btnSave, true);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        buttons.setBackground(Theme.SURFACE);
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        buttons.add(btnCancel);
        buttons.add(btnSave);

        add(header, BorderLayout.NORTH);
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
        getRootPane().setDefaultButton(btnSave);

        pack();
        setMinimumSize(new Dimension(420, getHeight()));
        setLocationRelativeTo(owner);
    }

    public void setOnSubmit(Consumer<Pelanggan> c) {
        this.onSubmit = c;
    }

    public void setSubmitting(boolean submitting) {
        btnSave.setEnabled(!submitting);
        btnSave.setText(submitting ? "Menyimpan..." : "Simpan");
    }

    private static void addRow(JPanel p, int row, String label, JTextField field) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = row * 2;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(row == 0 ? 0 : 12, 0, 5, 0);
        JLabel l = new JLabel(label);
        l.setForeground(Theme.MUTED);
        p.add(l, g);

        Theme.field(field);
        g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = row * 2 + 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        p.add(field, g);
    }
}