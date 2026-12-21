package view.tablemodel;

import model.Pelanggan;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class PelangganTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = { "ID", "Nama", "No HP", "Email", "Alamat" };

    private final List<Pelanggan> rows = new ArrayList<>();

    public void setRows(List<Pelanggan> items) {
        rows.clear();
        rows.addAll(items);
        fireTableDataChanged();
    }

    public Pelanggan getRow(int index) {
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
        Pelanggan p = rows.get(row);
        switch (column) {
            case 0:
                return p.getId();
            case 1:
                return p.getNama();
            case 2:
                return p.getNoHp();
            case 3:
                return p.getEmail();
            default:
                return p.getAlamat();
        }
    }
}