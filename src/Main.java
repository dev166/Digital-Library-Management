import javax.swing.SwingUtilities;

import library.gui.LoginFrame;
import library.gui.MainFrame;

public class Main {
    public static void main(String[] args) {
        MainFrame.applyLookAndFeel();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
