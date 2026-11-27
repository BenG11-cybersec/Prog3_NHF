import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import frames.MainFrame;

public class Main {
    public static void main(String[] args) {
        //The systems OS designs are better than the deafult java swing one
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }    
}
