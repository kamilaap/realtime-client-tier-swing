package view;

import api.AuthApiClient;
import api.BoogorApiClient;
import api.LapanganApiClient;
import api.MaintenanceApiClient;
import api.WebSocketClientHandler;
import controller.AuthController;
import controller.LapanganController;
import controller.MaintenanceController;
import model.User;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import java.awt.*;
import java.awt.event.*;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;

public class BoogorFrame extends JFrame {

    public static final String CARD_DASHBOARD = "dashboard";
    public static final String CARD_MASTER_DATA = "master-data";
    public static final String CARD_PELANGGAN = "pelanggan";
    public static final String CARD_BOOKING = "booking";
    public static final String CARD_PEMBAYARAN = "pembayaran";
    public static final String CARD_MAINTENANCE = "maintenance";
    public static final String CARD_LAPORAN = "laporan";

    private static final String APP_TITLE = "BOOGOR - Sports Venue Booking System";

    private static final Color NAVY = new Color(5, 15, 40);
    private static final Color BLUE = new Color(37, 99, 235);
    private static final Color HOVER = new Color(25, 48, 88);
    private static final Color TEXT = new Color(229, 238, 252);
    private static final Color MUTED = new Color(139, 163, 197);

    // Layout utama: LOGIN dan APLIKASI.
    private final CardLayout rootCardLayout = new CardLayout();
    private final JPanel rootPanel = new JPanel(rootCardLayout);

    private final LoginPanel loginPanel = new LoginPanel();
    private final AuthApiClient authApiClient = new AuthApiClient();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private final URI wsUri;
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final BoogorApiClient apiClient;

    private final DashboardPanel dashboardPanel;
    private final MasterDataPanel masterDataPanel;
    private final PelangganPanel pelangganPanel;
    private final BookingPanel bookingPanel;
    private final PembayaranPanel pembayaranPanel;
    private final MaintenancePanel maintenancePanel;
    private final LaporanPanel laporanPanel;

    private WebSocketClientHandler operationalWs;
    private final Gson realtimeGson = new Gson();

    private static final java.lang.reflect.Type REALTIME_MAP_TYPE =
            new TypeToken<Map<String, Object>>() {}.getType();

    private String currentCard = CARD_DASHBOARD;

    public BoogorFrame(String apiBaseUrl, URI wsUri) {
        super(APP_TITLE);

        String rootUrl = normalizeRootUrl(apiBaseUrl);
        String apiUrl = rootUrl + "/api";

        this.wsUri = wsUri;
        apiClient = new BoogorApiClient(rootUrl);

        dashboardPanel = new DashboardPanel(apiClient);
        masterDataPanel = new MasterDataPanel(
                new LapanganController(new LapanganApiClient(apiUrl)));
        pelangganPanel = new PelangganPanel(apiClient);
        bookingPanel = new BookingPanel(apiClient);
        pembayaranPanel = new PembayaranPanel(apiClient);
        maintenancePanel = new MaintenancePanel(
                new MaintenanceController(new MaintenanceApiClient(apiUrl)));
        laporanPanel = new LaporanPanel(apiClient);

        // Controller login akan menampilkan aplikasi setelah login berhasil.
        new AuthController(loginPanel, authApiClient, this::handleLoginSuccess);

        initFrame();
        initLayout();
    }

    private void handleLoginSuccess(User user) {
        if (user == null) {
            JOptionPane.showMessageDialog(this, "Data pengguna tidak ditemukan.",
                    "Login gagal", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Simpan ID admin agar request API memakai akun yang sedang login.
        BoogorApiClient.setAdminId(user.getId());

        rootCardLayout.show(rootPanel, "APP");
        setTitle("BOOGOR - " + user.getNama());

        // WebSocket baru dijalankan setelah autentikasi berhasil.
        if (wsUri != null) {
            initRealtime(wsUri);
        }

        showPage(CARD_DASHBOARD);
    }

    private void logout(JButton button) {
        int jawab = JOptionPane.showConfirmDialog(this, "Keluar dari akun ini?",
                "Keluar", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        button.setEnabled(false);

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                authApiClient.logout();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(BoogorFrame.this,
                            "Logout di server gagal, sesi di aplikasi tetap dihapus.");
                }
                closeAllRealtime();
                button.setEnabled(true);
                setTitle(APP_TITLE);
                rootCardLayout.show(rootPanel, "LOGIN");
            }
        }.execute();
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
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1440, 900);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
        getContentPane().setBackground(NAVY);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closeAllRealtime();
                dispose();
            }
        });
    }

    private void initRealtime(URI wsUri) {
        // Dashboard dan Laporan menggunakan koneksi masing-masing.
        dashboardPanel.initRealtime(wsUri);
        laporanPanel.initRealtime(wsUri);

        // Satu koneksi untuk Pelanggan, Booking, dan Pembayaran.
        operationalWs = new WebSocketClientHandler(wsUri, this::handleOperationalMessage);
        operationalWs.connect();
    }

    private void handleOperationalMessage(String message) {
        try {
            JsonObject root = JsonParser.parseString(message).getAsJsonObject();

            if (!root.has("event") || root.get("event").isJsonNull()) {
                return;
            }

            String event = root.get("event").getAsString();

            if ("connection.success".equals(event)) {
                updateOperationalConnection(true);
                return;
            }

            Map<String, Object> data = new LinkedHashMap<>();
            JsonElement dataElement = root.get("data");

            if (dataElement != null && dataElement.isJsonObject()) {
                data = realtimeGson.fromJson(dataElement, REALTIME_MAP_TYPE);
            }

            Map<String, Object> eventData = data;

            SwingUtilities.invokeLater(() -> {
                if (event.startsWith("pelanggan.")) {
                    pelangganPanel.onRealtime(event, eventData);
                }
                if (event.startsWith("booking.")) {
                    bookingPanel.onRealtime(event, eventData);
                }
                // Perubahan pembayaran juga memengaruhi data booking.
                if (event.startsWith("payment.")) {
                    pembayaranPanel.onRealtime(event, eventData);
                    bookingPanel.onRealtime(event, eventData);
                }
                if (event.startsWith("maintenance.")) {
                    maintenancePanel.initialize();
                }
            });

        } catch (Exception e) {
            System.err.println("Gagal memproses pesan WebSocket: " + e.getMessage());
        }
    }

    private void updateOperationalConnection(boolean connected) {
        SwingUtilities.invokeLater(() -> {
            pelangganPanel.setRealtimeStatus(connected);
            bookingPanel.setRealtimeStatus(connected);
            pembayaranPanel.setRealtimeStatus(connected);
        });
    }

    private void closeAllRealtime() {
        dashboardPanel.closeRealtime();
        laporanPanel.closeRealtime();

        if (operationalWs != null) {
            operationalWs.disconnectManually();
            operationalWs = null;
        }
    }

    private void initLayout() {
        JPanel appPanel = new JPanel(new BorderLayout());
        appPanel.setBackground(NAVY);
        appPanel.add(buildSidebar(), BorderLayout.WEST);

        contentPanel.setOpaque(false);
        contentPanel.setBorder(new EmptyBorder(0, 0, 0, 0));

        contentPanel.add(dashboardPanel, CARD_DASHBOARD);
        contentPanel.add(masterDataPanel, CARD_MASTER_DATA);
        contentPanel.add(pelangganPanel, CARD_PELANGGAN);
        contentPanel.add(bookingPanel, CARD_BOOKING);
        contentPanel.add(pembayaranPanel, CARD_PEMBAYARAN);
        contentPanel.add(maintenancePanel, CARD_MAINTENANCE);
        contentPanel.add(laporanPanel, CARD_LAPORAN);

        appPanel.add(contentPanel, BorderLayout.CENTER);

        rootPanel.add(loginPanel, "LOGIN");
        rootPanel.add(appPanel, "APP");

        setContentPane(rootPanel);
        rootCardLayout.show(rootPanel, "LOGIN");
    }

    private JPanel buildSidebar() {
        GradientSidebar sidebar = new GradientSidebar();
        sidebar.setLayout(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(255, 0));
        sidebar.setBorder(new EmptyBorder(27, 17, 18, 17));

        JPanel brandPanel = new JPanel();
        brandPanel.setOpaque(false);
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("BOOGOR");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 29));

        JLabel subtitle = new JLabel("SPORTS VENUE MANAGEMENT");
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("SansSerif", Font.BOLD, 9));
        subtitle.setBorder(new EmptyBorder(7, 1, 0, 0));

        JPanel accent = new JPanel();
        accent.setBackground(new Color(37, 145, 255));
        accent.setPreferredSize(new Dimension(38, 4));
        accent.setMaximumSize(new Dimension(38, 4));

        brandPanel.add(brand);
        brandPanel.add(subtitle);
        brandPanel.add(Box.createVerticalStrut(17));
        brandPanel.add(accent);
        brandPanel.setBorder(new EmptyBorder(0, 4, 27, 0));

        sidebar.add(brandPanel, BorderLayout.NORTH);

        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));

        addSectionLabel(menu, "MENU UTAMA");
        addNav(menu, CARD_DASHBOARD, "01", "Dashboard");

        addSectionLabel(menu, "OPERASIONAL");
        addNav(menu, CARD_MASTER_DATA, "02", "Master Data Lapangan");
        addNav(menu, CARD_PELANGGAN, "03", "Pelanggan");
        addNav(menu, CARD_BOOKING, "04", "Booking Lapangan");
        addNav(menu, CARD_PEMBAYARAN, "05", "Pembayaran");
        addNav(menu, CARD_MAINTENANCE, "06", "Maintenance");

        addSectionLabel(menu, "ANALISIS");
        addNav(menu, CARD_LAPORAN, "07", "Laporan");

        JScrollPane scroll = new JScrollPane(menu);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(4, 0));

        sidebar.add(scroll, BorderLayout.CENTER);

        JButton btnLogout = new JButton("Keluar");
        btnLogout.setUI(new BasicButtonUI());
        btnLogout.setBackground(HOVER);
        btnLogout.setForeground(TEXT);
        btnLogout.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnLogout.setFocusPainted(false);
        btnLogout.setBorder(new EmptyBorder(11, 12, 11, 12));
        btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> logout(btnLogout));

        JLabel footer = new JLabel("BOOGOR  •  ADMINISTRATOR");
        footer.setForeground(MUTED);
        footer.setFont(new Font("SansSerif", Font.PLAIN, 9));
        footer.setBorder(new EmptyBorder(12, 4, 0, 0));

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        bawah.setBorder(new EmptyBorder(10, 0, 0, 0));
        bawah.add(btnLogout, BorderLayout.NORTH);
        bawah.add(footer, BorderLayout.SOUTH);

        sidebar.add(bawah, BorderLayout.SOUTH);

        return sidebar;
    }

    private void addSectionLabel(JPanel menu, String text) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(113, 145, 190));
        label.setFont(new Font("SansSerif", Font.BOLD, 9));
        label.setBorder(new EmptyBorder(19, 12, 10, 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.add(label);
    }

    private void addNav(JPanel menu, String card, String number, String title) {
        JButton button = new JButton();
        button.setLayout(new BorderLayout(8, 0));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBackground(NAVY);
        button.setForeground(TEXT);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setUI(new BasicButtonUI());
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(0, 12, 0, 12));
        button.setPreferredSize(new Dimension(218, 48));
        button.setMinimumSize(new Dimension(218, 48));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel numberLabel = new JLabel(number);
        numberLabel.setForeground(new Color(135, 159, 194));
        numberLabel.setFont(new Font("SansSerif", Font.BOLD, 10));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(TEXT);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 12));

        JPanel labels = new JPanel(new BorderLayout(9, 0));
        labels.setOpaque(false);
        labels.add(numberLabel, BorderLayout.WEST);
        labels.add(titleLabel, BorderLayout.CENTER);

        JLabel arrow = new JLabel("›");
        arrow.setForeground(MUTED);
        arrow.setFont(new Font("SansSerif", Font.BOLD, 20));

        button.add(labels, BorderLayout.CENTER);
        button.add(arrow, BorderLayout.EAST);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!card.equals(currentCard)) {
                    button.setOpaque(true);
                    button.setBackground(HOVER);
                    button.repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setOpaque(card.equals(currentCard));
                button.setBackground(card.equals(currentCard) ? BLUE : NAVY);
                button.repaint();
            }
        });

        button.addActionListener(e -> showPage(card));

        navButtons.put(card, button);
        menu.add(button);
        menu.add(Box.createVerticalStrut(5));
    }

    private void updateNavSelection() {
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JButton button = entry.getValue();
            boolean active = entry.getKey().equals(currentCard);
            button.setOpaque(active);
            button.setBackground(active ? BLUE : NAVY);
            button.repaint();
        }
    }

    private void showPage(String card) {
        currentCard = card;
        cardLayout.show(contentPanel, card);
        updateNavSelection();

        switch (card) {
            case CARD_DASHBOARD:
                dashboardPanel.loadData();
                break;
            case CARD_MASTER_DATA:
                masterDataPanel.refreshLapangan();
                break;
            case CARD_PELANGGAN:
                pelangganPanel.initialize();
                break;
            case CARD_BOOKING:
                bookingPanel.initialize();
                break;
            case CARD_PEMBAYARAN:
                pembayaranPanel.initialize();
                break;
            case CARD_MAINTENANCE:
                maintenancePanel.initialize();
                break;
            case CARD_LAPORAN:
                laporanPanel.loadLaporan();
                break;
            default:
                throw new IllegalArgumentException("Halaman tidak dikenal: " + card);
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private static class GradientSidebar extends JPanel {
        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY);
            g.setPaint(new GradientPaint(0, 0, new Color(5, 13, 34),
                    getWidth(), getHeight(), new Color(12, 37, 83)));
            g.fillRect(0, 0, getWidth(), getHeight());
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
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.err.println("Gagal mengatur tampilan: " + e.getMessage());
            }

            String baseUrl = System.getProperty("boogor.api", "http://127.0.0.1:8000");
            URI wsUri = URI.create(
                    System.getProperty("boogor.ws", "ws://127.0.0.1:3000"));

            BoogorFrame frame = new BoogorFrame(baseUrl, wsUri);
            frame.setVisible(true);
        });
    }
}