package model;

import api.BoogorApiClient;

import java.util.LinkedHashMap;
import java.util.Map;

public class Pembayaran {
    public static final int MENUNGGU_VERIFIKASI = 2;
    public static final int LUNAS = 3;
    public static final int DITOLAK = 4;

    public static final String[] METODE = { "Tunai", "Transfer", "QRIS" };

    private Integer id;
    private int idBooking;
    private String kodeBooking = "";
    private String namaPelanggan = "";
    private String jenisPembayaran = "DP";
    private int idMetode = 2;
    private String namaMetode = "";
    private Double jumlahBayar;
    private double totalHarga;
    private int idStatusBayar = MENUNGGU_VERIFIKASI;
    private String namaStatusBayar = "";
    private String buktiPembayaran = "";
    private String catatan = "";

    public static Pembayaran fromMap(Map<String, Object> m) {
        Pembayaran p = new Pembayaran();
        p.id = m.get("id") == null ? null : BoogorApiClient.integer(m.get("id"));
        p.idBooking = BoogorApiClient.integer(m.get("id_booking"));
        p.kodeBooking = BoogorApiClient.text(m.get("kode_booking"));
        p.namaPelanggan = BoogorApiClient.text(m.get("nama_pelanggan"));
        p.jenisPembayaran = BoogorApiClient.text(m.get("jenis_pembayaran"));
        p.idMetode = BoogorApiClient.integer(m.get("id_metode"));
        p.namaMetode = BoogorApiClient.text(m.get("nama_metode"));
        p.jumlahBayar = m.get("jumlah_bayar") == null ? null : BoogorApiClient.decimal(m.get("jumlah_bayar"));
        p.totalHarga = BoogorApiClient.decimal(m.get("total_harga"));
        p.idStatusBayar = BoogorApiClient.integer(m.get("id_status_bayar"));
        p.namaStatusBayar = BoogorApiClient.text(m.get("nama_status_bayar"));
        p.buktiPembayaran = BoogorApiClient.text(m.get("bukti_pembayaran"));
        p.catatan = BoogorApiClient.text(m.get("catatan"));
        return p;
    }

    public Integer getId() {
        return id;
    }

    public int getIdBooking() {
        return idBooking;
    }

    public void setIdBooking(int v) {
        this.idBooking = v;
    }

    public String getKodeBooking() {
        return kodeBooking;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public String getJenisPembayaran() {
        return jenisPembayaran;
    }

    public void setJenisPembayaran(String v) {
        this.jenisPembayaran = v;
    }

    public int getIdMetode() {
        return idMetode;
    }

    public void setIdMetode(int v) {
        this.idMetode = v;
    }

    public String getNamaMetode() {
        return namaMetode;
    }

    public Double getJumlahBayar() {
        return jumlahBayar;
    }

    public void setJumlahBayar(Double v) {
        this.jumlahBayar = v;
    }

    public double getTotalHarga() {
        return totalHarga;
    }

    public int getIdStatusBayar() {
        return idStatusBayar;
    }

    public String getNamaStatusBayar() {
        return namaStatusBayar;
    }

    public String getBuktiPembayaran() {
        return buktiPembayaran;
    }

    public void setBuktiPembayaran(String v) {
        this.buktiPembayaran = v == null ? "" : v.trim();
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String v) {
        this.catatan = v == null ? "" : v.trim();
    }

    public boolean isMenungguVerifikasi() {
        return idStatusBayar == MENUNGGU_VERIFIKASI;
    }

    public boolean isLunas() {
        return idStatusBayar == LUNAS;
    }

    public boolean isEditable() {
        return idStatusBayar == MENUNGGU_VERIFIKASI || idStatusBayar == DITOLAK;
    }

    public Map<String, Object> toRequest() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id_booking", idBooking);
        m.put("jenis_pembayaran", jenisPembayaran);
        m.put("id_metode", idMetode);
        if (jumlahBayar != null) {
            m.put("jumlah_bayar", jumlahBayar);
        }
        m.put("bukti_pembayaran", buktiPembayaran);
        m.put("catatan", catatan);
        return m;
    }

    /** @return pesan kesalahan, atau null jika data valid. */
    public String validate() {
        if (idBooking <= 0) {
            return "ID booking wajib diisi";
        }
        if (!"DP".equals(jenisPembayaran) && !"Pelunasan".equals(jenisPembayaran)) {
            return "Jenis pembayaran harus DP atau Pelunasan";
        }
        if (idMetode < 1 || idMetode > METODE.length) {
            return "Pilih metode pembayaran";
        }
        if ("DP".equals(jenisPembayaran) && (jumlahBayar == null || jumlahBayar <= 0)) {
            return "Jumlah DP wajib diisi";
        }
        if (jumlahBayar != null && jumlahBayar <= 0) {
            return "Jumlah bayar harus lebih dari 0";
        }
        if (idMetode != 1 && buktiPembayaran.isEmpty()) {
            return "Bukti pembayaran wajib untuk metode " + METODE[idMetode - 1];
        }
        return null;
    }
}