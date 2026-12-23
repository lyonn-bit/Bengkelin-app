import com.formdev.flatlaf.FlatLightLaf;
import view.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class App {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ignored) {
            // Jikva jar FlatLaf belum terpasang, tetap jalan dengan Look and Feel default
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}