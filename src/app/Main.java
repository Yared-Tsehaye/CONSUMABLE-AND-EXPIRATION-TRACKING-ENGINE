package app;

import com.expiryengine.domain.Admin;
import com.expiryengine.domain.Cashier;
import com.expiryengine.persistence.AuthService;
import com.expiryengine.persistence.DataStore;
import com.expiryengine.service.Inventory;
import ui.LoginFrame;

import javax.swing.SwingUtilities;
import java.io.File;

public class Main {
    public static void main(String[] args) {
        File dbFile = new File("expiry.db");
        DataStore loadedStore;
        try {
            loadedStore = DataStore.load(dbFile);
        } catch (Exception e) {
            loadedStore = new DataStore();
        }

        final DataStore dataStore = loadedStore;
        final AuthService authService = dataStore.getAuth();
        final Inventory inventory = dataStore.getInventory();

        if (authService.allUsers().isEmpty()) {
            authService.addUser(new Admin("admin", "admin", "admin123"));
            authService.addUser(new Cashier("cashier", "cashier", "cashier123"));
            try {
                dataStore.save(dbFile);
            } catch (Exception ignored) {
            }
        }

        SwingUtilities.invokeLater(() -> {
            LoginFrame frame = new LoginFrame(authService, inventory, dataStore, dbFile);
            frame.setVisible(true);
        });
    }
}