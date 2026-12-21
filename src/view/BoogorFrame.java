package view;

import api.BoogorApiClient;
import api.WebSocketClientHandler;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Jendela utama: sidebar menu di kiri, konten di kanan. Juga meneruskan event WebSocket ke panel. */
public class BoogorFrame extends JFrame {
    private static final Color SIDEBAR = new Color(0x13302A);
    private static final Color ACTIVE = new Color(0x1F5446);

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JPanel menu = new JPanel();
    private final List<JButton> buttons = new ArrayList<>();
    private final BookingPanel bookingPanel;
    private final PembayaranPanel pembayaranPanel;
    private final PelangganPanel pelangganPanel;
    private volatile WebSocketClientHandler socket;

    public BoogorFrame(BoogorApiClient api) {
        super("BOOGOR - Manajemen GOR");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel brand = new JLabel("BOOGOR");
        brand.setFont(brand.getFont().deriveFont(Font.BOLD, 22f));
        brand.setForeground(Color.WHITE);
        JLabel tagline = new JLabel("MANAJEMEN GOR");
        tagline.setFont(tagline.getFont().deriveFont(10f));
        tagline.setForeground(new Color(0x8FB5A8));
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        top.setBorder(BorderFactory.createEmptyBorder(20, 18, 20, 18));
        top.add(brand);
        top.add(tagline);

        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);
        menu.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        JLabel version = new JLabel("<html>Versi 1.0<br>GOR Arena Utama</html>");
        version.setForeground(new Color(0x8FB5A8));
        version.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(SIDEBAR);
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.add(top, BorderLayout.NORTH);
        sidebar.add(menu, BorderLayout.CENTER);
        sidebar.add(version, BorderLayout.SOUTH);

        bookingPanel = new BookingPanel(api);
        pembayaranPanel = new PembayaranPanel(api);
        pelangganPanel = new PelangganPanel(api);

        // Menu Dashboard, Master Data, Maintenance, dan Laporan milik anggota lain
        // ditambahkan dengan addMenu("Judul", new PanelMereka(...)) di sini.
        addMenu("Booking", bookingPanel);
        addMenu("Pembayaran", pembayaranPanel);
        addMenu("Pelanggan", pelangganPanel);

        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        // Status koneksi WebSocket diperiksa berkala
        Timer statusTimer = new Timer(2000, e -> {
            WebSocketClientHandler s = socket;
            boolean open = s != null && s.isOpen();
            bookingPanel.setRealtimeStatus(open);
            pembayaranPanel.setRealtimeStatus(open);
            pelangganPanel.setRealtimeStatus(open);
        });
        statusTimer.setInitialDelay(500);
        statusTimer.start();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                WebSocketClientHandler s = socket;
                if (s != null) {
                    s.disconnectManually();
                }
            }
        });

        setSize(1280, 760);
        setMinimumSize(new Dimension(960, 560));
        setLocationRelativeTo(null);
    }

    public void setSocket(WebSocketClientHandler socket) {
        this.socket = socket;
    }

    /** Dipanggil WebSocketClientHandler (thread WebSocket) untuk setiap pesan masuk. */
    public void onRealtimeMessage(String message) {
        final String name;
        final Map<String, Object> data;
        try {
            JsonObject root = JsonParser.parseString(message).getAsJsonObject();
            JsonElement ev = root.has("event") ? root.get("event") : root.get("type");
            if (ev == null || ev.isJsonNull()) {
                return;
            }
            name = ev.getAsString();
            JsonElement d = root.get("data");
            JsonObject source = d != null && d.isJsonObject() ? d.getAsJsonObject() : root;
            data = new com.google.gson.Gson().fromJson(source,
                    new TypeToken<LinkedHashMap<String, Object>>() { }.getType());
        } catch (Exception e) {
            return;   // bukan JSON event, abaikan
        }
        SwingUtilities.invokeLater(() -> {
            bookingPanel.onRealtime(name, data);
            pembayaranPanel.onRealtime(name, data);
            pelangganPanel.onRealtime(name, data);
        });
    }

    private void addMenu(String title, JComponent panel) {
        content.add(panel, title);

        JButton b = new JButton(title);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setForeground(Color.WHITE);
        b.setBackground(SIDEBAR);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 14f));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 14));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        b.addActionListener(e -> select(b, title));

        menu.add(b);
        menu.add(Box.createVerticalStrut(4));
        buttons.add(b);
        if (buttons.size() == 1) {
            select(b, title);
        }
    }

    private void select(JButton active, String key) {
        cards.show(content, key);
        for (JButton b : buttons) {
            b.setBackground(b == active ? ACTIVE : SIDEBAR);
        }
    }
}