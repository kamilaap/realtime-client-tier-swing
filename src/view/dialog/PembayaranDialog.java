package view.dialog;

import api.BoogorApiClient;
import model.Pembayaran;
import view.Theme;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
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
import java.util.Map;
import java.util.function.Consumer;

public class PembayaranDialog extends JDialog {

    private final JTextField bookingField = new JTextField(14);
    private final JButton btnCek = new JButton("Cek tagihan");
    private final JLabel ringkasanLabel = new JLabel("Isi ID booking lalu klik Cek tagihan.");

    private final JComboBox<String> jenisBox = new JComboBox<>(new String[] { "DP", "Pelunasan" });

    private final JComboBox<String> metodeBox = new JComboBox<>(Pembayaran.METODE);

    private final JTextField jumlahField = new JTextField(14);
    private final JTextField buktiField = new JTextField(14);
    private final JTextField catatanField = new JTextField(14);

    private final JButton btnSave = new JButton("Simpan");

    private final Pembayaran existing;

    private Consumer<Pembayaran> onSubmit = p -> {
    };
    private Consumer<Integer> onCheckBooking = id -> {
    };

    public PembayaranDialog(Window owner, Pembayaran existing) {
        super(
                owner,
                existing == null ? "Catat pembayaran" : "Ubah pembayaran",
                JDialog.ModalityType.APPLICATION_MODAL);

        this.existing = existing;

        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel booking = new JPanel(new BorderLayout(6, 0));
        booking.add(bookingField, BorderLayout.CENTER);
        booking.add(btnCek, BorderLayout.EAST);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(
                BorderFactory.createEmptyBorder(16, 16, 8, 16));

        addRow(form, 0, "ID booking", booking);
        addRow(form, 1, "Tagihan", ringkasanLabel);
        addRow(form, 2, "Jenis", jenisBox);
        addRow(form, 3, "Metode", metodeBox);
        addRow(form, 4, "Jumlah", jumlahField);
        addRow(form, 5, "Bukti pembayaran", buktiField);
        addRow(form, 6, "Catatan (opsional)", catatanField);

        JButton btnCancel = new JButton("Batal");

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 8));

        buttons.add(btnCancel);
        buttons.add(btnSave);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        if (existing != null) {
            bookingField.setText(
                    String.valueOf(existing.getIdBooking()));

            bookingField.setEnabled(false);
            btnCek.setEnabled(false);

            jenisBox.setSelectedItem(
                    existing.getJenisPembayaran());

            if (existing.getIdMetode() >= 1
                    && existing.getIdMetode() <= Pembayaran.METODE.length) {
                metodeBox.setSelectedIndex(
                        existing.getIdMetode() - 1);
            }

            if (existing.getJumlahBayar() != null) {
                jumlahField.setText(
                        String.valueOf(
                                existing.getJumlahBayar().longValue()));
            }

            buktiField.setText(
                    existing.getBuktiPembayaran());

            catatanField.setText(
                    existing.getCatatan());
        }

        btnCancel.addActionListener(e -> dispose());

        btnCek.addActionListener(e -> {
            try {
                int id = Integer.parseInt(
                        bookingField.getText().trim());

                onCheckBooking.accept(id);

            } catch (NumberFormatException ex) {
                error("ID booking harus berupa angka");
            }
        });

        btnSave.addActionListener(e -> submit());
        Theme.dialog(this);
        pack();
        setMinimumSize(new Dimension(480, getHeight()));
        setLocationRelativeTo(owner);
    }

    public void setOnSubmit(Consumer<Pembayaran> callback) {
        this.onSubmit = callback != null ? callback : p -> {
        };
    }

    public void setOnCheckBooking(Consumer<Integer> callback) {
        this.onCheckBooking = callback != null ? callback : id -> {
        };

        if (existing != null) {
            this.onCheckBooking.accept(
                    existing.getIdBooking());
        }
    }

    public void setSubmitting(boolean submitting) {
        btnSave.setEnabled(!submitting);
    }

    public void showRingkasan(Map<String, Object> data) {
        if (data == null) {
            return;
        }

        int menunggu = BoogorApiClient.integer(
                data.get("menunggu_verifikasi"));

        ringkasanLabel.setForeground(Color.BLACK);

        ringkasanLabel.setText(
                "<html>Total "
                        + BoogorApiClient.rupiah(
                                BoogorApiClient.decimal(data.get("total_harga")))
                        + " | Terverifikasi "
                        + BoogorApiClient.rupiah(
                                BoogorApiClient.decimal(data.get("terverifikasi")))
                        + " | Sisa "
                        + BoogorApiClient.rupiah(
                                BoogorApiClient.decimal(data.get("sisa")))
                        + "<br>Minimal DP "
                        + BoogorApiClient.rupiah(
                                BoogorApiClient.decimal(data.get("minimal_dp")))
                        + (menunggu > 0
                                ? "<br><b>Ada pembayaran menunggu verifikasi</b>"
                                : "")
                        + (BoogorApiClient.flag(data.get("lunas"))
                                ? "<br><b>Booking sudah lunas</b>"
                                : "")
                        + "</html>");

        pack();
    }

    private void submit() {
        int idBooking;

        try {
            idBooking = Integer.parseInt(
                    bookingField.getText().trim());
        } catch (NumberFormatException e) {
            error("ID booking harus berupa angka");
            return;
        }

        Double jumlah = null;

        String text = jumlahField.getText()
                .trim()
                .replace(",", ".");

        if (!text.isEmpty()) {
            try {
                jumlah = Double.parseDouble(text);

                if (jumlah <= 0) {
                    error("Jumlah pembayaran harus lebih dari 0");
                    return;
                }

            } catch (NumberFormatException e) {
                error("Jumlah harus berupa angka");
                return;
            }
        }

        Pembayaran pembayaran = new Pembayaran();

        pembayaran.setIdBooking(idBooking);
        pembayaran.setJenisPembayaran(
                (String) jenisBox.getSelectedItem());
        pembayaran.setIdMetode(
                metodeBox.getSelectedIndex() + 1);
        pembayaran.setJumlahBayar(jumlah);
        pembayaran.setBuktiPembayaran(
                buktiField.getText().trim());
        pembayaran.setCatatan(
                catatanField.getText().trim());

        onSubmit.accept(pembayaran);
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Gagal",
                JOptionPane.ERROR_MESSAGE);
    }

    private static void addRow(
            JPanel panel,
            int row,
            String label,
            JComponent component) {
        GridBagConstraints g = new GridBagConstraints();

        g.gridx = 0;
        g.gridy = row * 2;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(
                row == 0 ? 0 : 10, 0, 3, 0);

        JLabel lbl = new JLabel(label);
        lbl.setForeground(new Color(0x6B7C75));

        panel.add(lbl, g);

        GridBagConstraints g2 = new GridBagConstraints();

        g2.gridx = 0;
        g2.gridy = row * 2 + 1;
        g2.weightx = 1;
        g2.fill = GridBagConstraints.HORIZONTAL;

        panel.add(component, g2);
    }
}
