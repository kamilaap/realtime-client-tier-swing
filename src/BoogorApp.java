import view.BoogorFrame;
import javax.swing.SwingUtilities;

public class BoogorApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BoogorFrame frame = new BoogorFrame();
            frame.setVisible(true);
        });
    }
}
