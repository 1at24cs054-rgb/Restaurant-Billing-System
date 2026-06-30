import database.DBConnection;
import service.BillingService;
import ui.LoginFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DBConnection.initializeDatabase();
            new BillingService().initializeMenu();
            ui.SplashScreen splash = new ui.SplashScreen();
            splash.setVisible(true);
        });
    }
}
