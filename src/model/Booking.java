package model;

import api.BoogorApiClient;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;

public class Booking {
    public static final int MENUNGGU = 1;
    public static final int DIKONFIRMASI = 2;
    public static final int SELESAI = 3;
    public static final int DIBATALKAN = 4;

    private Integer id;
    private String kodeBooking = "";
    private int idPelanggan;
    private String namaPelanggan = "";
    private int idLapangan;
    private String namaLapangan = "";
    private String tanggalMain = "";
    private String jamMulai = "";
    private String jamSelesai = "";
    private int durasi = 1;
    private double hargaPerJam;
    private double totalHarga;
    private double totalTerbayar;
    private int idStatus = MENUNGGU;
    private String namaStatus = "";
    private String catatan = "";

    public static Booking fromMap(Map<String, Object> m) {
        Booking b = new Booking();
        b.id = m.get("id") == null ? null : BoogorApiClient.integer(m.get("id"));
        b.kodeBooking = BoogorApiClient.text(m.get("kode_booking"));
        b.idPelanggan = BoogorApiClient.integer(m.get("id_pelanggan"));
        b.namaPelanggan = BoogorApiClient.text(m.get("nama_pelanggan"));
        b.idLapangan = BoogorApiClient.integer(m.get("id_lapangan"));
        b.namaLapangan = BoogorApiClient.text(m.get("nama_lapangan"));
        b.tanggalMain = BoogorApiClient.text(m.get("tanggal_main"));
        b.jamMulai = BoogorApiClient.text(m.get("jam_mulai"));
        b.jamSelesai = BoogorApiClient.text(m.get("jam_selesai"));
        b.durasi = BoogorApiClient.integer(m.get("durasi"));
        b.hargaPerJam = BoogorApiClient.decimal(m.get("harga_per_jam"));
        b.totalHarga = BoogorApiClient.decimal(m.get("total_harga"));
        b.totalTerbayar = BoogorApiClient.decimal(m.get("total_terbayar"));
        b.idStatus = BoogorApiClient.integer(m.get("id_status"));
        b.namaStatus = BoogorApiClient.text(m.get("nama_status"));
        b.catatan = BoogorApiClient.text(m.get("catatan"));
        return b;
    }

    public Integer getId() {
        return id;
    }

    public String getKodeBooking() {
        return kodeBooking;
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(int v) {
        this.idPelanggan = v;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public int getIdLapangan() {
        return idLapangan;
    }

    public void setIdLapangan(int v) {
        this.idLapangan = v;
    }

    public String getNamaLapangan() {
        return namaLapangan;
    }

    public String getTanggalMain() {
        return tanggalMain;
    }

    public void setTanggalMain(String v) {
        this.tanggalMain = v == null ? "" : v.trim();
    }

    public String getJamMulai() {
        return jamMulai;
    }

    public void setJamMulai(String v) {
        this.jamMulai = v == null ? "" : v.trim();
    }

    public String getJamSelesai() {
        return jamSelesai;
    }

    public int getDurasi() {
        return durasi;
    }

    public void setDurasi(int v) {
        this.durasi = v;
    }

    public double getHargaPerJam() {
        return hargaPerJam;
    }

    public double getTotalHarga() {
        return totalHarga;
    }

    public double getTotalTerbayar() {
        return totalTerbayar;
    }

    public int getIdStatus() {
        return idStatus;
    }

    public String getNamaStatus() {
        return namaStatus;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String v) {
        this.catatan = v == null ? "" : v.trim();
    }

    public boolean isEditable() {
        return idStatus == MENUNGGU || idStatus == DIKONFIRMASI;
    }

    public Map<String, Object> toRequest() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id_pelanggan", idPelanggan);
        m.put("id_lapangan", idLapangan);
        m.put("tanggal_main", tanggalMain);
        m.put("jam_mulai", jamMulai);
        m.put("durasi", durasi);
        m.put("catatan", catatan);
        return m;
    }

    public String validateJadwal() {
        if (idLapangan <= 0) {
            return "Pilih lapangan";
        }
        try {
            LocalDate.parse(tanggalMain);
        } catch (DateTimeParseException e) {
            return "Tanggal harus berformat yyyy-MM-dd";
        }
        if (!jamMulai.matches("([01]\\d|2[0-3]):[0-5]\\d(:[0-5]\\d)?")) {
            return "Jam mulai harus berformat HH:mm";
        }
        if (durasi < 1 || durasi > 8) {
            return "Durasi harus 1 sampai 8 jam";
        }
        return null;
    }

    public String validate() {
        if (idPelanggan <= 0) {
            return "Pilih pelanggan";
        }
        return validateJadwal();
    }
}