package view.dialog;

import model.Booking;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class BookingDialog extends JDialog {

    private final JTextField txtIdPelanggan = new JTextField();
    private final JTextField txtIdLapangan = new JTextField();
    private final JTextField txtIdAdmin = new JTextField();
    private final JTextField txtTanggal = new JTextField();
    private final JTextField txtJamMulai = new JTextField();
    private final JTextField txtDurasi = new JTextField();
    private final JTextField txtHarga = new JTextField();

    private final JTextArea txtCatatan = new JTextArea(3, 20);

    private final Booking existingBooking;
    private Booking booking;

    private final boolean editMode;

    // Mode tambah
    public BookingDialog(Window parent) {
        this(parent, null);
    }

    // Mode tambah atau edit
    public BookingDialog(Window parent, Booking existingBooking) {

        super(
                parent,
                existingBooking == null
                        ? "Tambah Booking"
                        : "Edit Booking",
                ModalityType.APPLICATION_MODAL
        );

        this.existingBooking = existingBooking;
        this.editMode = existingBooking != null;

        initComponents();

        if (editMode) {
            fillForm(existingBooking);
        }

        setSize(450, 570);
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void initComponents() {

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel title = new JLabel(
                editMode
                        ? "Edit Data Booking"
                        : "Tambah Booking Baru"
        );

        title.setFont(new Font("SansSerif", Font.BOLD, 20));

        JPanel formPanel = new JPanel(
                new GridLayout(0, 2, 10, 12)
        );

        addField(formPanel, "ID Pelanggan", txtIdPelanggan);
        addField(formPanel, "ID Lapangan", txtIdLapangan);
        addField(formPanel, "ID Admin", txtIdAdmin);
        addField(formPanel, "Tanggal (YYYY-MM-DD)", txtTanggal);
        addField(formPanel, "Jam Mulai (HH:mm)", txtJamMulai);
        addField(formPanel, "Durasi (jam)", txtDurasi);
        addField(formPanel, "Harga per Jam", txtHarga);

        // Harga mengikuti harga lapangan.
        txtHarga.setEditable(false);

        txtHarga.setToolTipText(
                "Harga per jam mengikuti harga lapangan."
        );

        JPanel notePanel = new JPanel(
                new BorderLayout(5, 5)
        );

        notePanel.add(
                new JLabel("Catatan"),
                BorderLayout.NORTH
        );

        txtCatatan.setLineWrap(true);
        txtCatatan.setWrapStyleWord(true);

        notePanel.add(
                new JScrollPane(txtCatatan),
                BorderLayout.CENTER
        );

        JButton btnSimpan = new JButton(
                editMode
                        ? "Simpan Perubahan"
                        : "Simpan"
        );

        JButton btnBatal = new JButton("Batal");

        btnSimpan.addActionListener(e -> saveBooking());
        btnBatal.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        buttonPanel.add(btnBatal);
        buttonPanel.add(btnSimpan);

        JPanel centerPanel = new JPanel(
                new BorderLayout(10, 15)
        );

        centerPanel.add(formPanel, BorderLayout.NORTH);
        centerPanel.add(notePanel, BorderLayout.CENTER);

        mainPanel.add(title, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private void addField(
            JPanel panel,
            String label,
            JTextField field
    ) {

        panel.add(new JLabel(label));
        panel.add(field);
    }

    // Mengisi form dengan data booking lama.
    private void fillForm(Booking data) {

        txtIdPelanggan.setText(
                String.valueOf(data.getIdPelanggan())
        );

        txtIdLapangan.setText(
                String.valueOf(data.getIdLapangan())
        );

        txtIdAdmin.setText(
                String.valueOf(data.getIdAdmin())
        );

        txtTanggal.setText(
                data.getTanggalMain() == null
                        ? ""
                        : data.getTanggalMain()
        );

        String jam = data.getJamMulai();

        if (jam != null && jam.length() >= 5) {
            txtJamMulai.setText(jam.substring(0, 5));
        }

        txtDurasi.setText(
                String.valueOf(data.getDurasi())
        );

        if (data.getHargaPerJam() != null) {

            txtHarga.setText(
                    data.getHargaPerJam().toPlainString()
            );
        }

        txtCatatan.setText(
                data.getCatatan() == null
                        ? ""
                        : data.getCatatan()
        );
    }

    // Membuat salinan agar data asli tidak berubah
    // ketika pengguna membatalkan dialog.
    private Booking copyBooking(Booking source) {

        Booking copy = new Booking();

        copy.setId(source.getId());
        copy.setKodeBooking(source.getKodeBooking());

        copy.setIdPelanggan(source.getIdPelanggan());
        copy.setIdLapangan(source.getIdLapangan());
        copy.setIdAdmin(source.getIdAdmin());
        copy.setIdStatus(source.getIdStatus());

        copy.setTanggalMain(source.getTanggalMain());
        copy.setJamMulai(source.getJamMulai());
        copy.setJamSelesai(source.getJamSelesai());

        copy.setDurasi(source.getDurasi());

        copy.setHargaPerJam(source.getHargaPerJam());
        copy.setTotalHarga(source.getTotalHarga());

        copy.setCatatan(source.getCatatan());

        copy.setNamaPelanggan(source.getNamaPelanggan());
        copy.setNamaLapangan(source.getNamaLapangan());
        copy.setNamaStatus(source.getNamaStatus());

        return copy;
    }

    private void saveBooking() {

        try {

            int idPelanggan = Integer.parseInt(
                    txtIdPelanggan.getText().trim()
            );

            int idLapangan = Integer.parseInt(
                    txtIdLapangan.getText().trim()
            );

            int idAdmin = Integer.parseInt(
                    txtIdAdmin.getText().trim()
            );

            LocalDate tanggal = LocalDate.parse(
                    txtTanggal.getText().trim(),
                    DateTimeFormatter.ISO_LOCAL_DATE
            );

            LocalTime jam = LocalTime.parse(
                    txtJamMulai.getText().trim(),
                    DateTimeFormatter.ofPattern("HH:mm")
            );

            int durasi = Integer.parseInt(
                    txtDurasi.getText().trim()
            );

            // Harga pada mode edit mengikuti data lama.
            // Harga pada mode tambah diambil dari input.
            BigDecimal harga;

            if (editMode) {

                harga = existingBooking.getHargaPerJam();

            } else {

                harga = new BigDecimal(
                        txtHarga.getText().trim()
                );
            }

            // Validasi input.
            if (idPelanggan <= 0
                    || idLapangan <= 0
                    || idAdmin <= 0
                    || durasi <= 0) {

                throw new IllegalArgumentException(
                        "ID dan durasi harus bernilai positif."
                );
            }

            if (harga == null
                    || harga.compareTo(BigDecimal.ZERO) <= 0) {

                throw new IllegalArgumentException(
                        "Harga booking tidak valid."
                );
            }

            // Validasi jam operasional.
            if (jam.isBefore(LocalTime.of(8, 0))
                    || jam.plusHours(durasi)
                    .isAfter(LocalTime.of(22, 0))) {

                throw new IllegalArgumentException(
                        "Jam booking harus berada dalam "
                                + "operasional 08:00–22:00."
                );
            }

            // Validasi tanggal.
            if (tanggal.isBefore(LocalDate.now())) {

                throw new IllegalArgumentException(
                        "Tanggal booking tidak boleh di masa lalu."
                );
            }

            // Gunakan salinan objek saat edit.
            booking = editMode
                    ? copyBooking(existingBooking)
                    : new Booking();

            // Mengisi data terbaru.
            booking.setIdPelanggan(idPelanggan);
            booking.setIdLapangan(idLapangan);
            booking.setIdAdmin(idAdmin);

            booking.setTanggalMain(
                    tanggal.toString()
            );

            booking.setJamMulai(
                    jam.format(
                            DateTimeFormatter.ofPattern("HH:mm:ss")
                    )
            );

            booking.setDurasi(durasi);
            booking.setHargaPerJam(harga);

            booking.setCatatan(
                    txtCatatan.getText().trim()
            );

            // Dialog ditutup setelah validasi berhasil.
            dispose();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "ID dan durasi harus diisi dengan angka.",
                    "Input Tidak Valid",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage() != null
                            ? e.getMessage()
                            : "Periksa kembali data booking.",
                    "Input Tidak Valid",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    public Booking showDialog() {

        setVisible(true);

        return booking;
    }
}
