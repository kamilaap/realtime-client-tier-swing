package view.tablemodel;

import api.BoogorApiClient;
import model.Booking;

import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;

public class BookingTableModel extends AbstractTableModel {
    public static final int COL_STATUS = 8;
    private static final String[] COLUMNS = { "ID", "Kode", "Pelanggan", "Lapangan", "Tanggal", "Jam", "Total",
            "Terbayar", "Status" };

    private final List<Booking> rows = new ArrayList<>();

    public void setRows(List<Booking> items) {
        rows.clear();
        rows.addAll(items);
        fireTableDataChanged();
    }

    public Booking getRow(int index) {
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
        Booking b = rows.get(row);
        switch (column) {
            case 0:
                return b.getId();
            case 1:
                return b.getKodeBooking();
            case 2:
                return b.getNamaPelanggan();
            case 3:
                return b.getNamaLapangan();
            case 4:
                return b.getTanggalMain();
            case 5:
                return BoogorApiClient.jam(b.getJamMulai()) + "-" + BoogorApiClient.jam(b.getJamSelesai());
            case 6:
                return BoogorApiClient.rupiah(b.getTotalHarga());
            case 7:
                return BoogorApiClient.rupiah(b.getTotalTerbayar());
            default:
                return b.getNamaStatus();
        }
    }

    public static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus,
                int r, int c) {
            super.getTableCellRendererComponent(t, v, sel, focus, r, c);
            setHorizontalAlignment(CENTER);
            String s = String.valueOf(v);
            Color color = new Color(0x6B7C75);
            if (s.equals("Lunas") || s.equals("Selesai") || s.equals("Dikonfirmasi")) {
                color = new Color(0x0F7A62);
            } else if (s.startsWith("Menunggu")) {
                color = new Color(0xA66A00);
            } else if (s.equals("Dibatalkan") || s.equals("Ditolak")) {
                color = new Color(0xC0392B);
            }
            setForeground(color);
            return this;
        }
    }
}