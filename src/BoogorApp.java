import api.BoogorApiClient;
import api.WebSocketClientHandler;
import view.BoogorFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.net.URI;

public class BoogorApp {
    public static void main(String[] args) {
        String wsUrl = System.getProperty("boogor.ws", "ws://localhost:3000");

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // pakai tampilan default
            }
            BoogorApiClient api = new BoogorApiClient();
            BoogorFrame frame = new BoogorFrame(api);

            WebSocketClientHandler socket = new WebSocketClientHandler(URI.create(wsUrl), frame::onRealtimeMessage);
            frame.setSocket(socket);
            socket.connect();

            frame.setVisible(true);
        });
    }
}