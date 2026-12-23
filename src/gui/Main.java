package gui;
import controller.DataStorage;
import controller.InsuranceManager;

import javax.swing.SwingUtilities;

public class Main {
    static void main() {
        InsuranceManager manager = new InsuranceManager();
        // Дані за замовчуванням створюються до відкриття вікна
        DataStorage.fillDefaultData(manager);

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(manager);
            frame.setVisible(true);
        });
    }
}
