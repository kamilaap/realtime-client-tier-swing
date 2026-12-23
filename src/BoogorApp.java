
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import java.net.URI;

import view.BoogorFrame;

public class BoogorApp {

    public static void main(String[] args) {

        String apiBaseUrl = System.getProperty(
            "boogor.api",
            "http://127.0.0.1:8000"
        );

        URI wsUri = URI.create(
                System.getProperty(
                        "boogor.ws",
                        "ws://localhost:3000"
                )
        );

        SwingUtilities.invokeLater(() -> {

            try {
                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName()
                );
            } catch (Exception e) {
                System.err.println(
                        "Gagal mengatur tampilan: " + e.getMessage()
                );
            }

            try {
                BoogorFrame frame = new BoogorFrame(
                        apiBaseUrl,
                        wsUri
                );

                frame.setLocationRelativeTo(null);
                frame.setVisible(true);

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}
