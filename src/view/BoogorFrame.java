package view;

import api.BoogorApiClient;
import api.WebSocketClientHandler;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import controller.BookingController;
import repository.BookingApiRepository;
import repository.BookingRepository;

import javax.swing.*;
import java.awt.*;
import java.net.URI;

public class BoogorFrame extends JFrame {

    private JPanel contentPanel;
    private CardLayout cardLayout;

    private final Color DARK_GREEN =
            new Color(25, 65, 48);

    private final Color LIGHT_GREEN =
            new Color(44, 112, 78);

    private BookingController bookingController;
    private BookingPanel bookingPanel;

    private WebSocketClientHandler webSocketClient;

    public BoogorFrame() {
        initComponents();
        connectWebSocket();

        addWindowListener(
                new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(
                            java.awt.event.WindowEvent e
                    ) {
                        if (webSocketClient != null) {
                            webSocketClient.disconnectManually();
                        }
                    }
                }
        );
    }

    private void initComponents() {

        setTitle("BOOGOR - Booking Gor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 750);
        setMinimumSize(new Dimension(950, 600));
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        // API dan Repository
        BoogorApiClient api = new BoogorApiClient();

        BookingRepository repository =
                new BookingApiRepository(api);

        bookingController =
                new BookingController(repository);

        // Sidebar
        add(createSidebar(), BorderLayout.WEST);

        // CardLayout
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        // Dashboard
        DashboardPanel dashboardPanel =
                new DashboardPanel(bookingController);

        contentPanel.add(
                dashboardPanel,
                "dashboard"
        );

        // Booking
        bookingPanel =
                new BookingPanel(bookingController);

        contentPanel.add(
                bookingPanel,
                "booking"
        );

        add(contentPanel, BorderLayout.CENTER);

        cardLayout.show(contentPanel, "dashboard");
    }

    // ==========================================
    // WEBSOCKET CONNECTION
    // ==========================================

    private void connectWebSocket() {

        try {
            URI serverUri =
                    new URI("ws://127.0.0.1:3000");

            webSocketClient =
                    new WebSocketClientHandler(
                            serverUri,
                            message -> SwingUtilities.invokeLater(
                                    () -> handleWebSocketMessage(message)
                            )
                    );

            webSocketClient.connect();

            System.out.println(
                    "Connecting to BOOGOR WebSocket..."
            );

        } catch (Exception e) {

            System.err.println(
                    "Gagal menginisialisasi WebSocket: "
                    + e.getMessage()
            );
        }
    }

    // ==========================================
    // HANDLE WEBSOCKET MESSAGE
    // ==========================================

    private void handleWebSocketMessage(String message) {

        try {
            JsonObject json =
                    JsonParser.parseString(message)
                            .getAsJsonObject();

            if (!json.has("event")) {
                return;
            }

            String event =
                    json.get("event").getAsString();

            System.out.println(
                    "Event diterima Java: " + event
            );

            switch (event) {

                case "connection.success":
                    System.out.println(
                            "Java berhasil terhubung ke WebSocket BOOGOR."
                    );
                    break;

                case "booking.created":
                    refreshBookingAndNotify(
                            "Booking Baru",
                            "Ada booking baru yang ditambahkan."
                    );
                    break;

                case "booking.updated":
                    refreshBookingAndNotify(
                            "Booking Diperbarui",
                            "Data booking berhasil diperbarui."
                    );
                    break;

                case "booking.status_updated":
                    refreshBookingAndNotify(
                            "Status Booking Berubah",
                            "Status booking telah diperbarui."
                    );
                    break;

                case "booking.cancelled":
                    refreshBookingAndNotify(
                            "Booking Dibatalkan",
                            "Ada booking yang dibatalkan."
                    );
                    break;

                default:
                    System.out.println(
                            "Event belum ditangani: " + event
                    );
                    break;
            }

        } catch (Exception e) {

            System.err.println(
                    "Gagal membaca pesan WebSocket: "
                    + e.getMessage()
            );

            System.err.println(
                    "Pesan: " + message
            );
        }
    }

    // ==========================================
    // REFRESH DAN NOTIFIKASI
    // ==========================================

    private void refreshBookingAndNotify(
            String title,
            String message
    ) {

        // Ambil data terbaru dari API
        bookingPanel.refreshBookings();

        // Tampilkan notifikasi
        JOptionPane.showMessageDialog(
                this,
                message,
                title,
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ==========================================
    // SIDEBAR
    // ==========================================

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();

        sidebar.setPreferredSize(
                new Dimension(220, 0)
        );

        sidebar.setBackground(DARK_GREEN);

        sidebar.setLayout(
                new BoxLayout(
                        sidebar,
                        BoxLayout.Y_AXIS
                )
        );

        sidebar.setBorder(
                BorderFactory.createEmptyBorder(
                        25, 15, 20, 15
                )
        );

        JLabel logo = new JLabel("BOOGOR");

        logo.setFont(
                new Font("SansSerif", Font.BOLD, 25)
        );

        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle =
                new JLabel("Booking Gor System");

        subtitle.setForeground(
                new Color(200, 220, 205)
        );

        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(40));

        addMenuButton(
                sidebar,
                "Dashboard",
                "dashboard"
        );

        addMenuButton(
                sidebar,
                "Booking",
                "booking"
        );

        return sidebar;
    }

    private void addMenuButton(
            JPanel sidebar,
            String text,
            String page
    ) {

        JButton button = new JButton(text);

        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 45)
        );

        button.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        button.setHorizontalAlignment(
                SwingConstants.LEFT
        );

        button.setForeground(Color.WHITE);
        button.setBackground(DARK_GREEN);

        button.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 15, 10, 10
                )
        );

        button.setFocusPainted(false);

        button.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );

        button.addActionListener(e ->
                cardLayout.show(contentPanel, page)
        );

        button.addMouseListener(
                new java.awt.event.MouseAdapter() {

                    @Override
                    public void mouseEntered(
                            java.awt.event.MouseEvent e
                    ) {
                        button.setBackground(LIGHT_GREEN);
                    }

                    @Override
                    public void mouseExited(
                            java.awt.event.MouseEvent e
                    ) {
                        button.setBackground(DARK_GREEN);
                    }
                }
        );

        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(8));
    }
}
