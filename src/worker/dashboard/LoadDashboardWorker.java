package worker.dashboard;

import javax.swing.SwingWorker;

import api.BoogorApiClient;
import view.DashboardPanel;

public class LoadDashboardWorker extends SwingWorker<String, Void> {
    private final BoogorApiClient apiClient;
    private final DashboardPanel dashboardPanel;
    private final String tanggal;
    private final int limit;

    public LoadDashboardWorker(BoogorApiClient apiClient, DashboardPanel dashboardPanel, String tanggal, int limit) {
        this.apiClient = apiClient;
        this.dashboardPanel = dashboardPanel;
        this.tanggal = tanggal;
        this.limit = limit;
    }

    @Override
    protected String doInBackground() throws Exception {
        return apiClient.getDashboardRaw(tanggal, limit);
    }

    @Override
    protected void done() {
        try {
            String rawJson = get();
            dashboardPanel.renderDashboardJson(rawJson);
        } catch (Exception ex) {
            String msg = (ex.getCause() != null && ex.getCause().getMessage() != null)
                    ? ex.getCause().getMessage()
                    : ex.getMessage();
            dashboardPanel.showError("Gagal memuat data dashboard: " + msg);
        }
    }
}