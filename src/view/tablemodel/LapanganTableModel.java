package view.tablemodel;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import model.Lapangan;

public class LapanganTableModel extends AbstractTableModel {
    private List<Lapangan> lapanganList = new ArrayList<>();
    private final String[] columnNames = {
            "ID", "Jenis Olahraga", "Nama Lapangan", "Harga/Jam", "Lokasi", "Status", "Deskripsi"
    };

    public void setLapanganList(List<Lapangan> lapanganList) {
        this.lapanganList = lapanganList;
        fireTableDataChanged();
    }

    public Lapangan getLapanganAt(int rowIndex) {
        return lapanganList.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return lapanganList.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Lapangan lapangan = lapanganList.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> lapangan.getId();
            case 1 -> lapangan.getNamaJenis() != null
                    ? lapangan.getNamaJenis()
                    : lapangan.getIdJenis();
            case 2 -> lapangan.getNamaLapangan();
            case 3 -> lapangan.getHargaPerJam();
            case 4 -> lapangan.getLokasi();
            case 5 -> lapangan.getStatus();
            case 6 -> lapangan.getDeskripsi();
            default -> null;
        };
    }
}
