package worker.laporan;

import javax.swing.SwingWorker;

import api.BoogorApiClient;
import view.LaporanPanel;

public class LoadLaporanWorker extends SwingWorker<String, Void> {
    private final BoogorApiClient apiClient;
    private final LaporanPanel laporanPanel;
    private final String startDate;
    private final String endDate;

    public LoadLaporanWorker(BoogorApiClient apiClient, LaporanPanel laporanPanel, String startDate, String endDate) {
        this.apiClient = apiClient;
        this.laporanPanel = laporanPanel;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    @Override
    protected String doInBackground() throws Exception {
        return apiClient.getLaporanRaw(startDate, endDate);
    }

    @Override
    protected void done() {
        try {
            String rawJson = get();
            laporanPanel.renderLaporanJson(rawJson);
        } catch (Exception ex) {
            String msg = (ex.getCause() != null && ex.getCause().getMessage() != null)
                    ? ex.getCause().getMessage()
                    : ex.getMessage();
            laporanPanel.showError("Gagal memuat laporan: " + msg);
        }
    }
}