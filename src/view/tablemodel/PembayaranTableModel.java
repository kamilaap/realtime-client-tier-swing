package view.tablemodel;

import api.BoogorApiClient;
import model.Pembayaran;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class PembayaranTableModel extends AbstractTableModel {
    public static final int COL_STATUS = 7;
    private static final String[] COLUMNS = { "ID", "Booking", "Pelanggan", "Jenis", "Metode", "Jumlah",
            "Total booking", "Status" };

    private final List<Pembayaran> rows = new ArrayList<>();

    public void setRows(List<Pembayaran> items) {
        rows.clear();
        rows.addAll(items);
        fireTableDataChanged();
    }

    public Pembayaran getRow(int index) {
        return index >= 0 && index < rows.size() ? rows.get(index) : null;
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Object getValueAt(int row, int column) {
        Pembayaran p = rows.get(row);
        switch (column) {
            case 0:
                return p.getId();
            case 1:
                return p.getKodeBooking();
            case 2:
                return p.getNamaPelanggan();
            case 3:
                return p.getJenisPembayaran();
            case 4:
                return p.getNamaMetode();
            case 5:
                return p.getJumlahBayar() == null ? "-" : BoogorApiClient.rupiah(p.getJumlahBayar());
            case 6:
                return BoogorApiClient.rupiah(p.getTotalHarga());
            default:
                return p.getNamaStatusBayar();
        }
    }
}