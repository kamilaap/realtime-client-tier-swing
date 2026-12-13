package model;

import java.math.BigDecimal;

public class Booking {

    // Atribut utama booking
    private int id;
    private String kodeBooking;

    private int idPelanggan;
    private int idLapangan;
    private int idAdmin;
    private int idStatus;

    private String tanggalMain;
    private String jamMulai;
    private String jamSelesai;

    private int durasi;

    private BigDecimal hargaPerJam;
    private BigDecimal totalHarga;

    private String catatan;

    // Atribut tambahan dari JOIN database
    private String namaPelanggan;
    private String namaLapangan;
    private String namaStatus;

    // Constructor kosong
    public Booking() {
    }

    // Constructor lengkap
    public Booking(
            int id,
            String kodeBooking,
            int idPelanggan,
            int idLapangan,
            int idAdmin,
            int idStatus,
            String tanggalMain,
            String jamMulai,
            String jamSelesai,
            int durasi,
            BigDecimal hargaPerJam,
            BigDecimal totalHarga,
            String catatan
    ) {
        this.id = id;
        this.kodeBooking = kodeBooking;
        this.idPelanggan = idPelanggan;
        this.idLapangan = idLapangan;
        this.idAdmin = idAdmin;
        this.idStatus = idStatus;
        this.tanggalMain = tanggalMain;
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
        this.durasi = durasi;
        this.hargaPerJam = hargaPerJam;
        this.totalHarga = totalHarga;
        this.catatan = catatan;
    }

    // Getter dan Setter
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKodeBooking() {
        return kodeBooking;
    }

    public void setKodeBooking(String kodeBooking) {
        this.kodeBooking = kodeBooking;
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(int idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public int getIdLapangan() {
        return idLapangan;
    }

    public void setIdLapangan(int idLapangan) {
        this.idLapangan = idLapangan;
    }

    public int getIdAdmin() {
        return idAdmin;
    }

    public void setIdAdmin(int idAdmin) {
        this.idAdmin = idAdmin;
    }

    public int getIdStatus() {
        return idStatus;
    }

    public void setIdStatus(int idStatus) {
        this.idStatus = idStatus;
    }

    public String getTanggalMain() {
        return tanggalMain;
    }

    public void setTanggalMain(String tanggalMain) {
        this.tanggalMain = tanggalMain;
    }

    public String getJamMulai() {
        return jamMulai;
    }

    public void setJamMulai(String jamMulai) {
        this.jamMulai = jamMulai;
    }

    public String getJamSelesai() {
        return jamSelesai;
    }

    public void setJamSelesai(String jamSelesai) {
        this.jamSelesai = jamSelesai;
    }

    public int getDurasi() {
        return durasi;
    }

    public void setDurasi(int durasi) {
        this.durasi = durasi;
    }

    public BigDecimal getHargaPerJam() {
        return hargaPerJam;
    }

    public void setHargaPerJam(BigDecimal hargaPerJam) {
        this.hargaPerJam = hargaPerJam;
    }

    public BigDecimal getTotalHarga() {
        return totalHarga;
    }

    public void setTotalHarga(BigDecimal totalHarga) {
        this.totalHarga = totalHarga;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public String getNamaLapangan() {
        return namaLapangan;
    }

    public void setNamaLapangan(String namaLapangan) {
        this.namaLapangan = namaLapangan;
    }

    public String getNamaStatus() {
        return namaStatus;
    }

    public void setNamaStatus(String namaStatus) {
        this.namaStatus = namaStatus;
    }
}
