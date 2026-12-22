package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.URI;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import api.BoogorApiClient;

public class BoogorFrame extends JFrame {

    public static final String CARD_DASHBOARD = "dashboard";
    public static final String CARD_LAPORAN = "laporan";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private final BoogorApiClient apiClient;
    private final DashboardPanel dashboardPanel;
    private final LaporanPanel laporanPanel;

    public BoogorFrame(String apiBaseUrl, URI wsUri) {
        super("BOOGOR - Sports Venue Booking System");

        this.apiClient = new BoogorApiClient(apiBaseUrl);
        this.dashboardPanel = new DashboardPanel(this.apiClient);
        this.laporanPanel = new LaporanPanel(this.apiClient);

        initFrame();
        initLayout();

        if (wsUri != null) {
            dashboardPanel.initRealtime(wsUri);
            laporanPanel.initRealtime(wsUri);
        }
    }

    private void initFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 740);
        setMinimumSize(new Dimension(920, 620));
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                dashboardPanel.closeRealtime();
                laporanPanel.closeRealtime();
            }
        });
    }

    private void initLayout() {
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(new Color(24, 52, 46));
        sidebar.setBorder(new EmptyBorder(16, 12, 16, 12));

        JLabel lblBrand = new JLabel("BOOGOR");
        lblBrand.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblBrand.setForeground(Color.WHITE);
        sidebar.add(lblBrand, BorderLayout.NORTH);

        JPanel menuList = new JPanel(new GridLayout(6, 1, 0, 8));
        menuList.setOpaque(false);
        menuList.setBorder(new EmptyBorder(20, 0, 0, 0));

        JButton btnDashboard = createNavButton("01  Dashboard");
        btnDashboard.addActionListener(e -> {
            cardLayout.show(contentPanel, CARD_DASHBOARD);
            dashboardPanel.loadData();
        });
        menuList.add(btnDashboard);

        menuList.add(createDisabledNavButton("02  Master Data"));
        menuList.add(createDisabledNavButton("03  Booking"));
        menuList.add(createDisabledNavButton("04  Pembayaran"));
        menuList.add(createDisabledNavButton("05  Maintenance"));

        JButton btnLaporan = createNavButton("06  Laporan");
        btnLaporan.addActionListener(e -> {
            cardLayout.show(contentPanel, CARD_LAPORAN);
            laporanPanel.loadLaporan();
        });
        menuList.add(btnLaporan);

        sidebar.add(menuList, BorderLayout.CENTER);
        add(sidebar, BorderLayout.WEST);

        contentPanel.add(dashboardPanel, CARD_DASHBOARD);
        contentPanel.add(laporanPanel, CARD_LAPORAN);

        cardLayout.show(contentPanel, CARD_DASHBOARD);
        add(contentPanel, BorderLayout.CENTER);
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setHorizontalAlignment(JButton.LEFT);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setBackground(new Color(38, 78, 69));
        btn.setForeground(Color.WHITE);
        btn.setBorder(new EmptyBorder(10, 12, 10, 12));
        return btn;
    }

    private JButton createDisabledNavButton(String text) {
        JButton btn = createNavButton(text);
        btn.setEnabled(false);
        btn.setBackground(new Color(30, 62, 55));
        btn.setForeground(new Color(160, 180, 175));
        return btn;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String baseUrl =
                    "http://localhost/realtime-application-tier-php/public";

            URI wsUri = URI.create("ws://localhost:3000");

            new BoogorFrame(baseUrl, wsUri).setVisible(true);
        });
    }
}
