package app;

import com.expiryengine.domain.Admin;
import com.expiryengine.domain.Cashier;
import com.expiryengine.domain.NonPerishableItem;
import com.expiryengine.domain.PerishableItem;
import com.expiryengine.domain.PricingMode;
import com.expiryengine.domain.Supplier;
import com.expiryengine.persistence.AuthService;
import com.expiryengine.persistence.DataStore;
import com.expiryengine.service.Inventory;
import com.expiryengine.domain.Batch;
import ui.LoginFrame;
import ui.UiTheme;

import javax.swing.SwingUtilities;
import java.io.File;
import java.time.LocalDate;

/**
 * Member 5 (Tilahun Berga) - v2 entry point.
 * Applies Nimbus theme and seeds richer demo data for first-run presentation.
 */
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

        seedDemoDataIfEmpty(authService, inventory, dataStore, dbFile);

        UiTheme.applyNimbusTweaks();
        SwingUtilities.invokeLater(() -> {
            LoginFrame frame = new LoginFrame(authService, inventory, dataStore, dbFile);
            frame.setVisible(true);
        });
    }

    private static void seedDemoDataIfEmpty(AuthService authService, Inventory inventory, DataStore dataStore, File dbFile) {
        boolean seeded = false;

        if (authService.allUsers().isEmpty()) {
            authService.addUser(new Admin("admin", "admin", "admin123"));
            authService.addUser(new Cashier("cashier", "cashier", "cashier123"));
            seeded = true;
        }

        if (inventory.getItems().isEmpty()) {
            Supplier freshFoods = new Supplier("Fresh Foods Ltd", "0911-000-111", 2);
            Supplier medSupply = new Supplier("MedSupply Co", "0911-000-222", 5);
            Supplier homeCare = new Supplier("HomeCare Distributors", "0911-000-333", 3);
            dataStore.getSuppliers().add(freshFoods);
            dataStore.getSuppliers().add(medSupply);
            dataStore.getSuppliers().add(homeCare);

            PerishableItem milk = new PerishableItem(
                    "Milk 1L", "Dairy", "1001001001", PricingMode.UNIT, 65.00,
                    freshFoods.getSupplierId(), 10, "Fridge 2-6C", 7);
            PerishableItem yogurt = new PerishableItem(
                    "Yogurt Cup", "Dairy", "1001001002", PricingMode.UNIT, 35.00,
                    freshFoods.getSupplierId(), 12, "Fridge 2-6C", 10);
            PerishableItem cheese = new PerishableItem(
                    "Cheddar Cheese", "Dairy", "1001001003", PricingMode.WEIGHT, 420.00,
                    freshFoods.getSupplierId(), 3, "Fridge 2-6C", 14);
            NonPerishableItem sanitizer = new NonPerishableItem(
                    "Hand Sanitizer 250ml", "Hygiene", "2002002001", PricingMode.UNIT, 120.00,
                    homeCare.getSupplierId(), 8);
            NonPerishableItem painkiller = new NonPerishableItem(
                    "Pain Relief Tablets", "Pharmacy", "3003003001", PricingMode.UNIT, 90.00,
                    medSupply.getSupplierId(), 15);

            inventory.addItem(milk);
            inventory.addItem(yogurt);
            inventory.addItem(cheese);
            inventory.addItem(sanitizer);
            inventory.addItem(painkiller);

            LocalDate today = LocalDate.now();
            // Mix of SAFE / NEAR_EXPIRY / EXPIRED batches for demo visibility
            inventory.addBatch(new Batch("B-MILK-001", milk.getItemId(), today.minusDays(10), today.plusDays(5), 12, "Fridge-A"));
            inventory.addBatch(new Batch("B-MILK-002", milk.getItemId(), today.minusDays(2), today.plusDays(20), 18, "Fridge-A"));
            inventory.addBatch(new Batch("B-YOG-001", yogurt.getItemId(), today.minusDays(15), today.minusDays(1), 6, "Fridge-B")); // expired
            inventory.addBatch(new Batch("B-YOG-002", yogurt.getItemId(), today.minusDays(3), today.plusDays(9), 20, "Fridge-B"));
            inventory.addBatch(new Batch("B-CHS-001", cheese.getItemId(), today.minusDays(5), today.plusDays(30), 5.5, "Fridge-C"));
            inventory.addBatch(new Batch("B-SAN-001", sanitizer.getItemId(), today.minusDays(30), today.plusMonths(10), 25, "Shelf-H1"));
            inventory.addBatch(new Batch("B-PAIN-001", painkiller.getItemId(), today.minusDays(20), today.plusDays(3), 9, "Shelf-P1")); // near expiry

            dataStore.refreshAlerts();
            seeded = true;
        }

        if (seeded) {
            try {
                dataStore.save(dbFile);
            } catch (Exception ignored) {
                // Seed save is best-effort; app can still run in memory.
            }
        }
    }
}
