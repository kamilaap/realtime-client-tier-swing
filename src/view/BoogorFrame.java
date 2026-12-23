package view;

import api.BoogorApiClient;
import api.AuthApiClient;
import api.AuthSession;
import api.LapanganApiClient;
import api.MaintenanceApiClient;
import api.WebSocketClientHandler;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import controller.AuthController;
import controller.LapanganController;
import controller.MaintenanceController;
import model.User;

import java.awt.*;
import java.awt.event.*;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;

public class BoogorFrame extends JFrame {

        private static final String CARD_LOGIN = "login";
        private static final String CARD_APPLICATION = "application";
    public static final String CARD_DASHBOARD = "dashboard";
    public static final String CARD_MASTER_DATA = "master-data";
    public static final String CARD_PELANGGAN = "pelanggan";
    public static final String CARD_BOOKING = "booking";
    public static final String CARD_PEMBAYARAN = "pembayaran";
    public static final String CARD_MAINTENANCE = "maintenance";
    public static final String CARD_LAPORAN = "laporan";

    private static final Color NAVY = new Color(5, 15, 40);
    private static final Color BLUE = new Color(37, 99, 235);
    private static final Color TEXT = new Color(229, 238, 252);
    private static final Color MUTED = new Color(139, 163, 197);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
        private final CardLayout rootCardLayout = new CardLayout();
        private final JPanel rootPanel = new JPanel(rootCardLayout);
        private final JPanel applicationPanel = new JPanel(new BorderLayout());
        private final LoginPanel loginPanel = new LoginPanel();
        private final JButton logoutButton = new JButton("Logout");

    private final Map<String, JButton> navButtons =
            new LinkedHashMap<>();

    private final BoogorApiClient apiClient;

    private final DashboardPanel dashboardPanel;
    private final MasterDataPanel masterDataPanel;
    private final PelangganPanel pelangganPanel;
    private final BookingPanel bookingPanel;
    private final PembayaranPanel pembayaranPanel;
    private final MaintenancePanel maintenancePanel;
    private final LaporanPanel laporanPanel;

    private WebSocketClientHandler realtimeHandler;

    private String currentCard = CARD_DASHBOARD;
        private User currentUser;
        private final AuthApiClient authApiClient;

    public BoogorFrame(String apiBaseUrl, URI wsUri) {

        super("BOOGOR - Sports Venue Booking System");

        String rootUrl = normalizeRootUrl(apiBaseUrl);
        String apiUrl = rootUrl + "/api";

        apiClient = new BoogorApiClient(rootUrl);

        dashboardPanel = new DashboardPanel(apiClient);

        masterDataPanel = new MasterDataPanel(
                new LapanganController(
                        new LapanganApiClient(apiUrl)
                )
        );

        pelangganPanel = new PelangganPanel(apiClient);
        bookingPanel = new BookingPanel(apiClient);
        pembayaranPanel = new PembayaranPanel(apiClient);

        maintenancePanel = new MaintenancePanel(
                new MaintenanceController(
                        new MaintenanceApiClient(apiUrl)
                )
        );

        laporanPanel = new LaporanPanel(apiClient);
        authApiClient = new AuthApiClient(URI.create(apiUrl + "/login"));

        initFrame();
        initLayout();
        new AuthController(loginPanel, authApiClient,
                user -> onLoginSuccess(user, wsUri));
    }

    private static String normalizeRootUrl(String value) {

        if (value == null || value.isBlank()) {
            return "http://127.0.0.1:8000";
        }

        String result = value.trim().replaceAll("/+$", "");

        if (result.endsWith("/api")) {
            result = result.substring(0, result.length() - 4);
        }

        return result;
    }

    private void initFrame() {

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Sesuaikan dengan area layar (tanpa taskbar) agar tombol Logout tidak terpotong.
        Rectangle layar = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();

        setMinimumSize(new Dimension(
                Math.min(1100, layar.width),
                Math.min(640, layar.height)));
        setSize(
                Math.min(1440, layar.width),
                Math.min(900, layar.height));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        getContentPane().setBackground(NAVY);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closeRealtime();
                dashboardPanel.closeRealtime();
                laporanPanel.closeRealtime();
            }
        });
    }

    private void initLayout() {

        contentPanel.setOpaque(false);
        contentPanel.setBorder(new EmptyBorder(0, 0, 0, 0));

        contentPanel.add(dashboardPanel, CARD_DASHBOARD);
        contentPanel.add(masterDataPanel, CARD_MASTER_DATA);
        contentPanel.add(pelangganPanel, CARD_PELANGGAN);
        contentPanel.add(bookingPanel, CARD_BOOKING);
        contentPanel.add(pembayaranPanel, CARD_PEMBAYARAN);
        contentPanel.add(maintenancePanel, CARD_MAINTENANCE);
        contentPanel.add(laporanPanel, CARD_LAPORAN);

                applicationPanel.add(buildSidebar(), BorderLayout.WEST);
                applicationPanel.add(contentPanel, BorderLayout.CENTER);

                rootPanel.add(loginPanel, CARD_LOGIN);
                rootPanel.add(applicationPanel, CARD_APPLICATION);
                setContentPane(rootPanel);
                rootCardLayout.show(rootPanel, CARD_LOGIN);
        }

        private void initRealtime(URI serverUri) {
                closeRealtime();

                realtimeHandler = new WebSocketClientHandler(
                        serverUri,
                        message -> {
                                try {
                                        JsonObject root = JsonParser.parseString(message).getAsJsonObject();
                                        String event = root.has("event")
                                                ? root.get("event").getAsString()
                                                : "";
                                        Map<String, Object> data = root.has("data")
                                                && root.get("data").isJsonObject()
                                                ? apiClient.parseJsonToMap(root.get("data").toString())
                                                : new LinkedHashMap<>();

                                        SwingUtilities.invokeLater(() -> {
                                                pelangganPanel.onRealtime(event, data);
                                                bookingPanel.onRealtime(event, data);
                                                pembayaranPanel.onRealtime(event, data);
                                        });
                                } catch (RuntimeException ignored) {
                                }
                        },
                        connected -> SwingUtilities.invokeLater(() -> {
                                pelangganPanel.setRealtimeStatus(connected);
                                bookingPanel.setRealtimeStatus(connected);
                                pembayaranPanel.setRealtimeStatus(connected);
                        })
                );
                realtimeHandler.connect();
        }

        private void closeRealtime() {
                if (realtimeHandler != null) {
                        realtimeHandler.disconnectManually();
                        realtimeHandler = null;
                }
        }

        private void onLoginSuccess(User user, URI wsUri) {
                currentUser = user;
                dashboardPanel.setAdminName(user.getNama());
                rootCardLayout.show(rootPanel, CARD_APPLICATION);
                pelangganPanel.initialize();
                bookingPanel.initialize();
                pembayaranPanel.initialize();
                maintenancePanel.initialize();
                showPage(CARD_DASHBOARD);
                if (wsUri != null) {
                        dashboardPanel.initRealtime(wsUri);
                        laporanPanel.initRealtime(wsUri);
                        initRealtime(wsUri);
                }
                setTitle("BOOGOR - Sports Venue Booking System - " + user.getNama());
                rootPanel.revalidate();
                rootPanel.repaint();
        }

        private void logout() {
                if (currentUser == null) {
                        return;
                }

                int choice = JOptionPane.showConfirmDialog(
                                this,
                                "Yakin ingin logout dari akun " + currentUser.getNama() + "?",
                                "Konfirmasi Logout",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.QUESTION_MESSAGE);
                if (choice != JOptionPane.YES_OPTION) {
                        return;
                }

                logoutButton.setEnabled(false);
                closeRealtime();
                dashboardPanel.closeRealtime();
                laporanPanel.closeRealtime();
                rootCardLayout.show(rootPanel, CARD_LOGIN);
                loginPanel.setSubmitting(true);
                loginPanel.showMessage("Mengakhiri sesi...", false);

                new SwingWorker<Boolean, Void>() {
                        @Override
                        protected Boolean doInBackground() {
                                try {
                                        authApiClient.logout();
                                        return true;
                                } catch (Exception exception) {
                                        return false;
                                } finally {
                                        AuthSession.clear();
                                }
                        }

                        @Override
                        protected void done() {
                                currentUser = null;
                                dashboardPanel.setAdminName(null);
                                loginPanel.clearCredentials();
                                loginPanel.setSubmitting(false);
                                logoutButton.setEnabled(true);
                                setTitle("BOOGOR - Sports Venue Booking System");

                                boolean loggedOut = false;
                                try {
                                        loggedOut = get();
                                } catch (InterruptedException exception) {
                                        Thread.currentThread().interrupt();
                                } catch (ExecutionException exception) {
                                        loggedOut = false;
                                }
                                loginPanel.showMessage(
                                                loggedOut
                                                                ? "Anda berhasil logout."
                                                                : "Sesi lokal dihapus, tetapi server tidak dapat dihubungi.",
                                                !loggedOut);
                                rootPanel.revalidate();
                                rootPanel.repaint();
                        }
                }.execute();
    }

    private JPanel buildSidebar() {

        GradientSidebar sidebar = new GradientSidebar();

        sidebar.setLayout(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(255, 0));
        sidebar.setBorder(new EmptyBorder(27, 17, 18, 17));

        JPanel brandPanel = new JPanel();

        brandPanel.setOpaque(false);

        brandPanel.setLayout(
                new BoxLayout(
                        brandPanel,
                        BoxLayout.Y_AXIS
                )
        );

        JLabel brand = new JLabel("BOOGOR");

        brand.setForeground(Color.WHITE);
        brand.setFont(
                new Font("SansSerif", Font.BOLD, 29)
        );

        JLabel subtitle = new JLabel(
                "SPORTS VENUE MANAGEMENT"
        );

        subtitle.setForeground(MUTED);
        subtitle.setFont(
                new Font("SansSerif", Font.BOLD, 9)
        );

        subtitle.setBorder(
                new EmptyBorder(7, 1, 0, 0)
        );

        JPanel accent = new JPanel();

        accent.setBackground(
                new Color(37, 145, 255)
        );

        accent.setPreferredSize(
                new Dimension(38, 4)
        );

        accent.setMaximumSize(
                new Dimension(38, 4)
        );

        brandPanel.add(brand);
        brandPanel.add(subtitle);
        brandPanel.add(Box.createVerticalStrut(17));
        brandPanel.add(accent);

        brandPanel.setBorder(
                new EmptyBorder(0, 4, 27, 0)
        );

        sidebar.add(
                brandPanel,
                BorderLayout.NORTH
        );

        JPanel menu = new JPanel();

        menu.setOpaque(false);

        menu.setLayout(
                new BoxLayout(
                        menu,
                        BoxLayout.Y_AXIS
                )
        );

        addSectionLabel(menu, "MENU UTAMA");

        addNav(
                menu,
                CARD_DASHBOARD,
                "01",
                "Dashboard"
        );

        addSectionLabel(menu, "OPERASIONAL");

        addNav(
                menu,
                CARD_MASTER_DATA,
                "02",
                "Master Data Lapangan"
        );

        addNav(
                menu,
                CARD_PELANGGAN,
                "03",
                "Pelanggan"
        );

        addNav(
                menu,
                CARD_BOOKING,
                "04",
                "Booking Lapangan"
        );

        addNav(
                menu,
                CARD_PEMBAYARAN,
                "05",
                "Pembayaran"
        );

        addNav(
                menu,
                CARD_MAINTENANCE,
                "06",
                "Maintenance"
        );

        addSectionLabel(menu, "ANALISIS");

        addNav(
                menu,
                CARD_LAPORAN,
                "07",
                "Laporan"
        );

        JScrollPane scroll = new JScrollPane(menu);

        scroll.setBorder(null);
        scroll.setOpaque(false);

        scroll.getViewport().setOpaque(false);

        scroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scroll.getVerticalScrollBar().setUnitIncrement(14);

        scroll.getVerticalScrollBar().setPreferredSize(
                new Dimension(4, 0)
        );

        sidebar.add(
                scroll,
                BorderLayout.CENTER
        );

        JLabel footer = new JLabel(
                "BOOGOR  •  ADMINISTRATOR"
        );

        footer.setForeground(MUTED);
        footer.setFont(
                new Font("SansSerif", Font.PLAIN, 9)
        );

        logoutButton.setUI(new BasicButtonUI());
        logoutButton.setBackground(new Color(18, 40, 76));
        logoutButton.setForeground(TEXT);
        logoutButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        logoutButton.setOpaque(true);
        logoutButton.setContentAreaFilled(true);
        logoutButton.setBorderPainted(false);
        logoutButton.setFocusPainted(false);
        logoutButton.setBorder(new EmptyBorder(10, 12, 10, 12));
        logoutButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                logoutButton.setToolTipText("Keluar dari akun admin");
                logoutButton.addActionListener(event -> logout());

                footer.setBorder(new EmptyBorder(0, 4, 4, 0));
        JPanel footerPanel = new JPanel(new BorderLayout(0, 8));
        footerPanel.setOpaque(false);
        footerPanel.add(footer, BorderLayout.NORTH);
        footerPanel.add(logoutButton, BorderLayout.SOUTH);
        sidebar.add(footerPanel, BorderLayout.SOUTH);

        return sidebar;
    }

    private void addSectionLabel(
            JPanel menu,
            String text) {

        JLabel label = new JLabel(text);

        label.setForeground(
                new Color(113, 145, 190)
        );

        label.setFont(
                new Font("SansSerif", Font.BOLD, 9)
        );

        label.setBorder(
                new EmptyBorder(19, 12, 10, 0)
        );

        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        menu.add(label);
    }

    private void addNav(
            JPanel menu,
            String card,
            String number,
            String title) {

        JButton button = new JButton();

        button.setLayout(
                new BorderLayout(8, 0)
        );

        button.setHorizontalAlignment(
                SwingConstants.LEFT
        );

        button.setBackground(NAVY);
        button.setForeground(TEXT);

        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setUI(new BasicButtonUI());

        button.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        button.setBorder(
                new EmptyBorder(0, 12, 0, 12)
        );

        button.setPreferredSize(
                new Dimension(218, 48)
        );

        button.setMinimumSize(
                new Dimension(218, 48)
        );

        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 48)
        );

        button.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        JLabel numberLabel = new JLabel(number);

        numberLabel.setForeground(
                new Color(135, 159, 194)
        );

        numberLabel.setFont(
                new Font("SansSerif", Font.BOLD, 10)
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setForeground(TEXT);

        titleLabel.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        JPanel labels = new JPanel(
                new BorderLayout(9, 0)
        );

        labels.setOpaque(false);

        labels.add(
                numberLabel,
                BorderLayout.WEST
        );

        labels.add(
                titleLabel,
                BorderLayout.CENTER
        );

        JLabel arrow = new JLabel("›");

        arrow.setForeground(MUTED);

        arrow.setFont(
                new Font("SansSerif", Font.BOLD, 20)
        );

        button.add(
                labels,
                BorderLayout.CENTER
        );

        button.add(
                arrow,
                BorderLayout.EAST
        );

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {

                if (!card.equals(currentCard)) {
                    button.setOpaque(true);
                    button.setBackground(
                            new Color(25, 48, 88)
                    );
                    button.repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {

                button.setOpaque(
                        card.equals(currentCard)
                );

                button.setBackground(
                        card.equals(currentCard)
                                ? BLUE
                                : NAVY
                );

                button.repaint();
            }
        });

        button.addActionListener(
                e -> showPage(card)
        );

        navButtons.put(card, button);

        menu.add(button);

        menu.add(
                Box.createVerticalStrut(5)
        );
    }

    private void updateNavSelection() {

        for (Map.Entry<String, JButton> entry
                : navButtons.entrySet()) {

            JButton button = entry.getValue();

            boolean active =
                    entry.getKey().equals(currentCard);

            button.setOpaque(active);

            button.setBackground(
                    active ? BLUE : NAVY
            );

            button.repaint();
        }
    }

    private void showPage(String card) {

        currentCard = card;

        cardLayout.show(
                contentPanel,
                card
        );

        updateNavSelection();

        switch (card) {

            case CARD_DASHBOARD:
                dashboardPanel.loadData();
                break;

            case CARD_MASTER_DATA:
                masterDataPanel.refreshLapangan();
                break;

            case CARD_PELANGGAN:
            case CARD_BOOKING:
            case CARD_PEMBAYARAN:
            case CARD_MAINTENANCE:
                break;

            case CARD_LAPORAN:
                laporanPanel.loadLaporan();
                break;

            default:
                throw new IllegalArgumentException(
                        "Halaman tidak dikenal: " + card
                );
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private static class GradientSidebar extends JPanel {

        @Override
        protected void paintComponent(Graphics graphics) {

            Graphics2D g =
                    (Graphics2D) graphics.create();

            g.setRenderingHint(
                    RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY
            );

            g.setPaint(
                    new GradientPaint(
                            0, 0,
                            new Color(5, 13, 34),
                            getWidth(),
                            getHeight(),
                            new Color(12, 37, 83)
                    )
            );

            g.fillRect(
                    0, 0,
                    getWidth(),
                    getHeight()
            );

            g.dispose();

            super.paintComponent(graphics);
        }

        @Override
        public boolean isOpaque() {
            return false;
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName()
                );

            } catch (Exception e) {

                System.err.println(
                        "Gagal mengatur tampilan: "
                        + e.getMessage()
                );
            }

            String baseUrl = System.getProperty(
                    "boogor.api",
                    "http://127.0.0.1:8000"
            );

            URI wsUri = URI.create(
                    System.getProperty(
                            "boogor.ws",
                            "ws://localhost:3000"
                    )
            );

            BoogorFrame frame =
                    new BoogorFrame(baseUrl, wsUri);

            frame.setVisible(true);
        });
    }
}