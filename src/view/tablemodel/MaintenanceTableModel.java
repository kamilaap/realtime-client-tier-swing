package view.tablemodel;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import model.Maintenance;

public class MaintenanceTableModel extends AbstractTableModel {
    private List<Maintenance> maintenanceList = new ArrayList<>();
    private final String[] columnNames = {
            "ID", "Lapangan", "Prioritas", "Admin", "Tanggal", "Biaya", "Status", "Deskripsi"
    };

    public void setMaintenanceList(List<Maintenance> maintenanceList) {
        this.maintenanceList = maintenanceList;
        fireTableDataChanged();
    }

    public Maintenance getMaintenanceAt(int rowIndex) {
        return maintenanceList.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return maintenanceList.size();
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
        Maintenance maintenance = maintenanceList.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> maintenance.getId();
            case 1 -> maintenance.getNamaLapangan() != null
                    ? maintenance.getNamaLapangan()
                    : maintenance.getIdLapangan();
            case 2 -> maintenance.getNamaPrioritas() != null
                    ? maintenance.getNamaPrioritas()
                    : maintenance.getIdPrioritas();
            case 3 -> maintenance.getNamaAdmin() != null
                    ? maintenance.getNamaAdmin()
                    : maintenance.getIdAdmin();
            case 4 -> maintenance.getTanggalMaintenance();
            case 5 -> maintenance.getBiaya();
            case 6 -> maintenance.getStatus();
            case 7 -> maintenance.getDeskripsi();
            default -> null;
        };
    }
}
