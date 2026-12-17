package model;

import java.math.BigDecimal;

public class Maintenance {
    private int id;
    private int idLapangan;
    private int idPrioritas;
    private int idAdmin;
    private String tanggalMaintenance;
    private String deskripsi;
    private BigDecimal biaya;
    private String status;
    private String namaLapangan;
    private String namaPrioritas;
    private String namaAdmin;

    public Maintenance() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdLapangan() {
        return idLapangan;
    }

    public void setIdLapangan(int idLapangan) {
        this.idLapangan = idLapangan;
    }

    public int getIdPrioritas() {
        return idPrioritas;
    }

    public void setIdPrioritas(int idPrioritas) {
        this.idPrioritas = idPrioritas;
    }

    public int getIdAdmin() {
        return idAdmin;
    }

    public void setIdAdmin(int idAdmin) {
        this.idAdmin = idAdmin;
    }

    public String getTanggalMaintenance() {
        return tanggalMaintenance;
    }

    public void setTanggalMaintenance(String tanggalMaintenance) {
        this.tanggalMaintenance = tanggalMaintenance;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public BigDecimal getBiaya() {
        return biaya;
    }

    public void setBiaya(BigDecimal biaya) {
        this.biaya = biaya;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNamaLapangan() {
        return namaLapangan;
    }

    public void setNamaLapangan(String namaLapangan) {
        this.namaLapangan = namaLapangan;
    }

    public String getNamaPrioritas() {
        return namaPrioritas;
    }

    public void setNamaPrioritas(String namaPrioritas) {
        this.namaPrioritas = namaPrioritas;
    }

    public String getNamaAdmin() {
        return namaAdmin;
    }

    public void setNamaAdmin(String namaAdmin) {
        this.namaAdmin = namaAdmin;
    }
}
