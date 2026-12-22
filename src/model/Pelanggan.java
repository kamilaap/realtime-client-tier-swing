package model;

import api.BoogorApiClient;

import java.util.LinkedHashMap;
import java.util.Map;

public class Pelanggan {
    private Integer id;
    private String nama = "";
    private String noHp = "";
    private String email = "";
    private String alamat = "";

    public static Pelanggan fromMap(Map<String, Object> m) {
        Pelanggan p = new Pelanggan();
        p.id = m.get("id") == null ? null : BoogorApiClient.integer(m.get("id"));
        p.nama = BoogorApiClient.text(m.get("nama"));
        p.noHp = BoogorApiClient.text(m.get("no_hp"));
        p.email = BoogorApiClient.text(m.get("email"));
        p.alamat = BoogorApiClient.text(m.get("alamat"));
        return p;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String v) {
        this.nama = v == null ? "" : v.trim();
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String v) {
        this.noHp = v == null ? "" : v.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String v) {
        this.email = v == null ? "" : v.trim();
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String v) {
        this.alamat = v == null ? "" : v.trim();
    }

    public Map<String, Object> toRequest() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("nama", nama);
        m.put("no_hp", noHp);
        m.put("email", email);
        m.put("alamat", alamat);
        return m;
    }

    /** @return pesan kesalahan, atau null jika data valid. */
    public String validate() {
        if (nama.isEmpty()) {
            return "Nama wajib diisi";
        }
        if (nama.length() > 100) {
            return "Nama maksimal 100 karakter";
        }
        if (!noHp.replaceAll("[\\s\\-]", "").matches("\\+?[0-9]{8,15}")) {
            return "Nomor HP harus 8-15 digit angka";
        }
        if (!email.isEmpty() && !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            return "Format email tidak valid";
        }
        return null;
    }

    @Override
    public String toString() {
        return noHp.isEmpty() ? nama : nama + " (" + noHp + ")";
    }
}