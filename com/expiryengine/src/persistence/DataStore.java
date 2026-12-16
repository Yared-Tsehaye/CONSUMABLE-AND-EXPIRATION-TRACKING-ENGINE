package com.expiryengine.persistence;

import com.expiryengine.domain.Alert;
import com.expiryengine.domain.Batch;
import com.expiryengine.domain.ExpiryStatus;
import com.expiryengine.domain.Item;
import com.expiryengine.domain.PurchaseOrder;
import com.expiryengine.domain.Sale;
import com.expiryengine.domain.StockMovement;
import com.expiryengine.domain.Supplier;
import com.expiryengine.domain.WastageRecord;
import com.expiryengine.service.DiscountService;
import com.expiryengine.service.Inventory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Member 3 - Sagni: local persistence (atomic save, audit, backup). FR-11.
 * Single expiry.db file, saved atomically via tmp+move. No external DB needed.
 */
public class DataStore implements Serializable {

    private Inventory inventory = new Inventory();
    private AuthService auth = new AuthService();
    private List<Supplier> suppliers = new ArrayList<Supplier>();
    private List<Sale> sales = new ArrayList<Sale>();
    private List<Alert> alerts = new ArrayList<Alert>();
    private List<StockMovement> movements = new ArrayList<StockMovement>();
    private List<PurchaseOrder> orders = new ArrayList<PurchaseOrder>();
    private List<WastageRecord> wastage = new ArrayList<WastageRecord>();
    private DiscountService discounts = new DiscountService();

    public Inventory getInventory() { return inventory; }
    public AuthService getAuth() { return auth; }
    public List<Supplier> getSuppliers() { return suppliers; }
    public List<Sale> getSales() { return sales; }
    public List<Alert> getAlerts() { return alerts; }
    public List<StockMovement> getMovements() { return movements; }
    public List<PurchaseOrder> getOrders() { return orders; }
    public List<WastageRecord> getWastage() { return wastage; }
    public DiscountService getDiscounts() { return discounts; }

    public Supplier findSupplier(String id) {
        if (id == null) return null;
        for (Supplier s : suppliers) if (s.getSupplierId().equals(id)) return s;
        return null;
    }

    /** Rebuild alert list from current stock (call after every mutation). */
    public void refreshAlerts() {
        alerts.clear();
        LocalDate t = LocalDate.now();
        for (Batch b : inventory.getBatches()) {
            ExpiryStatus st = inventory.checkExpiry(b, t);
            String iname = inventory.findItem(b.getItemId()).map(Item::getName).orElse("?");
            Alert a = null;
            if (st == ExpiryStatus.EXPIRED)
                a = new Alert(b.getBatchNo(), iname, Alert.Level.EXPIRED,
                        "EXPIRED - quarantine " + b.getBatchNo() + " (" + iname + ")");
            else if (st == ExpiryStatus.NEAR_EXPIRY)
                a = new Alert(b.getBatchNo(), iname, Alert.Level.NEAR_EXPIRY,
                        "Near-expiry (" + b.daysToExpiry(t) + " days) " + b.getBatchNo() + " (" + iname + ")");
            if (a != null) { alerts.add(a); inventory.fireAlert(a); }
        }
        for (Item i : inventory.lowStock()) {
            alerts.add(new Alert("-", i.getName(), Alert.Level.LOW_STOCK,
                    "Low stock: " + i.getName() + " qty=" + String.format("%.2f", inventory.totalQty(i.getItemId()))
                    + " (min " + i.getMinStockLevel() + ")"));
        }
    }

    public void logMovement(StockMovement m) {
        if (m != null) movements.add(m);
    }

    /** Dispose an expired batch: zero its qty, log wastage + movement. */
    public WastageRecord disposeBatch(String batchNo, String reason, String by) {
        Batch b = inventory.findBatch(batchNo)
                .orElseThrow(() -> new IllegalArgumentException("Unknown batch " + batchNo));
        double q = b.getQty();
        if (q > 0) b.adjustQty(-q);
        String iname = inventory.findItem(b.getItemId()).map(Item::getName).orElse("?");
        WastageRecord w = new WastageRecord(batchNo, iname, q, (reason == null ? "expired" : reason), by);
        wastage.add(w);
        movements.add(new StockMovement(StockMovement.Type.WASTE, batchNo, iname, q, w.getReason(), by));
        refreshAlerts();
        return w;
    }

    /** Timestamped backup copy of the db file. */
    public File backup(File db) throws Exception {
        if (db == null || !db.exists()) throw new IllegalArgumentException("Nothing to back up yet - save first");
        String stamp = java.time.LocalDateTime.now().toString().replace(":", "-").substring(0, 19).replace("T", "_");
        File dest = new File(db.getParentFile() == null ? new File(".") : db.getParentFile(),
                "expiry-backup-" + stamp + ".db");
        java.nio.file.Files.copy(db.toPath(), dest.toPath());
        auth.audit("BACKUP " + dest.getName());
        return dest;
    }

    // ---------- atomic persistence ----------
    public void save(File f) throws Exception {
        File tmp = new File(f.getAbsolutePath() + ".tmp");
        ObjectOutputStream o = new ObjectOutputStream(new FileOutputStream(tmp));
        try { o.writeObject(this); } finally { o.close(); }
        try {
            if (!tmp.renameTo(f)) {
                java.nio.file.Files.move(tmp.toPath(), f.toPath(),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception e) {
            java.nio.file.Files.move(tmp.toPath(), f.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public static DataStore load(File f) throws Exception {
        if (f == null || !f.exists()) return new DataStore();
        ObjectInputStream o = new ObjectInputStream(new FileInputStream(f));
        try {
            Object obj = o.readObject();
            DataStore ds = (DataStore) obj;
            if (ds.movements == null) ds.movements = new ArrayList<StockMovement>();
            if (ds.orders == null) ds.orders = new ArrayList<PurchaseOrder>();
            if (ds.wastage == null) ds.wastage = new ArrayList<WastageRecord>();
            if (ds.discounts == null) ds.discounts = new DiscountService();
            return ds;
        } finally { o.close(); }
    }
}
