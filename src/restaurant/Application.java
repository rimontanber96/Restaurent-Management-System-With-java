package restaurant;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import restaurant.db.DBConnection;
import restaurant.ui.LoginFrame;

/** Program starts here. */
public class Application {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // use the default look if this fails
        }
        SwingUtilities.invokeLater(() -> {
            try {
                DBConnection.createTables();   // creates database tables on first run
                new LoginFrame().setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                    "Cannot connect to MySQL.\nCheck that MySQL is running and that the\n"
                    + "username/password in DBConnection.java are correct.\n\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
