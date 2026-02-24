import ui.ReservationSystemGUI;
import network.Server;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Server ni avtomatik ishga tushirish
        new Thread(() -> {
            try {
                Server.main(new String[]{});
            } catch (Exception e) {
                System.out.println("Server allaqachon ishlayapti yoki xato: " + e.getMessage());
            }
        }).start();

        SwingUtilities.invokeLater(() -> {
            ReservationSystemGUI app = new ReservationSystemGUI();
            app.setVisible(true);
        });
    }
}