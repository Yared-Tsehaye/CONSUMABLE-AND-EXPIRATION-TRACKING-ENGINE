package com.expiryengine.service;

import com.expiryengine.domain.Alert;
import com.expiryengine.domain.Batch;
import com.expiryengine.domain.ExpiryListener;
import com.expiryengine.domain.ExpiryStatus;
import com.expiryengine.domain.Item;
import com.expiryengine.domain.PerishableItem;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


public class Inventory implements Serializable {

    private List<Item> items = new ArrayList<Item>();
    private List<Batch> batches = new ArrayList<Batch>();
    private int thresholdDefault = 30;
    private Map<String, Integer> categoryThreshold = new HashMap<String, Integer>();

    private transient List<ExpiryListener> listeners = new ArrayList<ExpiryListener>();

    public void addListener(ExpiryListener l) {
        if (listeners == null) listeners = new ArrayList<ExpiryListener>();
        if (l != null) listeners.add(l);
    }


    public void setThresholdDefault(int d) {
        if (d < 0) throw new IllegalArgumentException("Threshold cannot be negative");
        if (d > 365) throw new IllegalArgumentException("Threshold cannot exceed 365 days");
        thresholdDefault = d;
    }

    public int getThresholdDefault() { return thresholdDefault; }

    public void setCategoryThreshold(String cat, int d) {
        if (cat == null || cat.isBlank()) throw new IllegalArgumentException("Category required");
        if (d < 0) throw new IllegalArgumentException("Threshold cannot be negative");
        categoryThreshold.put(cat.trim().toLowerCase(), d);
    }

    public Map<String, Integer> getCategoryThresholds() {
        return Collections.unmodifiableMap(categoryThreshold);
    }

    public int thresholdFor(Item it) {
        if (it instanceof PerishableItem) return ((PerishableItem) it).getThresholdDays();
        if (it != null) {
            Integer c = categoryThreshold.get(it.getCategory().toLowerCase());
            if (c != null) return c;
        }
        return thresholdDefault;
    }

  
    public void addItem(Item it) {
        if (it == null) throw new IllegalArgumentException("Item required");
        for (Item x : items) {
            if (x.getBarcode().equals(it.getBarcode()))
                throw new IllegalArgumentException("Duplicate barcode: " + it.getBarcode());
        }
        items.add(it);
    }

    public void updateItem(String itemId, String name, String category,
                           double price, double minStock, String supplierId) {
        Item it = findItem(itemId).orElseThrow(() -> new IllegalArgumentException("Unknown item"));
        if (name != null) it.setName(name);
        if (category != null) it.setCategory(category);
        it.setUnitPrice(price);
        it.setMinStockLevel(minStock);
        if (supplierId != null) it.setSupplierId(supplierId);
    }

    public void removeItem(String itemId) {
        items.removeIf(i -> i.getItemId().equals(itemId));
        batches.removeIf(b -> b.getItemId().equals(itemId));
    }

    public void addBatch(Batch b) {
        if (b == null) throw new IllegalArgumentException("Batch required");
        findItem(b.getItemId()).orElseThrow(() -> new IllegalArgumentException("Unknown item for batch"));
        for (Batch x : batches) {
            if (x.getBatchNo().equals(b.getBatchNo()) && x.getItemId().equals(b.getItemId()))
                throw new IllegalArgumentException("Duplicate batch no for item");
        }
        batches.add(b);
    }

    public boolean removeBatch(String batchNo) {
        return batches.removeIf(b -> b.getBatchNo().equals(batchNo));
    }

    public Optional<Item> findItem(String id) {
        for (Item i : items) if (i.getItemId().equals(id)) return Optional.of(i);
        return Optional.empty();
    }

    public Optional<Item> findByBarcode(String code) {
        if (code == null) return Optional.empty();
        String c = code.trim();
        for (Item i : items) if (i.getBarcode().equals(c)) return Optional.of(i);
        return Optional.empty();
    }

    public Optional<Batch> findBatch(String batchNo) {
        if (batchNo == null) return Optional.empty();
        for (Batch b : batches) if (b.getBatchNo().equals(batchNo.trim())) return Optional.of(b);
        return Optional.empty();
    }

    public List<Item> searchByName(String q) {
        String s = (q == null) ? "" : q.toLowerCase().trim();
        List<Item> r = new ArrayList<Item>();
        for (Item i : items) {
            if (s.isEmpty() || i.getName().toLowerCase().contains(s)
                    || i.getBarcode().contains(s)
                    || i.getCategory().toLowerCase().contains(s)) r.add(i);
        }
        return r;
    }

    public List<Batch> filterBatches(String text, ExpiryStatus status, LocalDate today) {
        String s = (text == null) ? "" : text.toLowerCase().trim();
        List<Batch> r = new ArrayList<Batch>();
        for (Batch b : batches) {
            Item it = findItem(b.getItemId()).orElse(null);
            String iname = (it == null) ? "?" : it.getName().toLowerCase();
            if (!s.isEmpty() && !b.getBatchNo().toLowerCase().contains(s)
                    && !iname.contains(s) && !b.getLocation().toLowerCase().contains(s)) continue;
            if (status != null && checkExpiry(b, today) != status) continue;
            r.add(b);
        }
        r.sort(Comparator.comparing(Batch::getExpDate).thenComparing(Batch::getMfgDate));
        return r;
    }

    public List<Batch> getBatchesForItem(String itemId) {
        List<Batch> r = new ArrayList<Batch>();
        for (Batch b : batches) if (b.getItemId().equals(itemId)) r.add(b);
        return r;
    }

 
    public List<Batch> fefoSort(String itemId) {
        List<Batch> r = getBatchesForItem(itemId);
        r.sort(Comparator.comparing(Batch::getExpDate).thenComparing(Batch::getMfgDate));
        return Collections.unmodifiableList(r);
    }

    public List<Batch> fefoSortAll() {
        List<Batch> r = new ArrayList<Batch>(batches);
        r.sort(Comparator.comparing(Batch::getExpDate).thenComparing(Batch::getMfgDate));
        return r;
    }


    public Map<String, Double> fefoPlan(String itemId, double qty, LocalDate today) {
        if (qty <= 0) throw new IllegalArgumentException("Quantity must be > 0");
        Map<String, Double> plan = new java.util.LinkedHashMap<String, Double>();
        double need = qty;
        for (Batch b : fefoSort(itemId)) {
            if (checkExpiry(b, today) == ExpiryStatus.EXPIRED) continue;
            if (b.getQty() <= 0) continue;
            double take = Math.min(need, b.getQty());
            plan.put(b.getBatchNo(), take);
            need -= take;
            if (need <= 0.000001) break;
        }
        if (need > 0.000001) throw new IllegalArgumentException("Not enough sellable stock (FEFO). Short by " + need);
        return plan;
    }

    public ExpiryStatus checkExpiry(Batch b, LocalDate today) {
        if (today == null) today = LocalDate.now();
        Item it = findItem(b.getItemId()).orElse(null);
        int th = (it == null) ? thresholdDefault : thresholdFor(it);
        return b.status(today, th);
    }

    public double totalQty(String itemId) {
        double s = 0;
        for (Batch b : getBatchesForItem(itemId)) s += b.getQty();
        return Math.round(s * 1000.0) / 1000.0;
    }

    public double stockValue() {
        double s = 0;
        for (Item i : items) s += totalQty(i.getItemId()) * i.getUnitPrice();
        return Math.round(s * 100.0) / 100.0;
    }

    public List<Item> lowStock() {
        List<Item> r = new ArrayList<Item>();
        for (Item i : items) if (totalQty(i.getItemId()) <= i.getMinStockLevel()) r.add(i);
        return r;
    }

    public List<Batch> expiredBatches(LocalDate t) {
        List<Batch> r = new ArrayList<Batch>();
        for (Batch b : batches) if (checkExpiry(b, t) == ExpiryStatus.EXPIRED) r.add(b);
        return r;
    }

    public List<Batch> nearExpiryBatches(LocalDate t) {
        List<Batch> r = new ArrayList<Batch>();
        for (Batch b : batches) if (checkExpiry(b, t) == ExpiryStatus.NEAR_EXPIRY) r.add(b);
        return r;
    }

    public List<Batch> expiringWithin(LocalDate t, int days) {
        List<Batch> r = new ArrayList<Batch>();
        for (Batch b : batches) {
            long d = b.daysToExpiry(t);
            if (d > 0 && d <= days) r.add(b);
        }
        r.sort(Comparator.comparing(Batch::getExpDate));
        return r;
    }

    public List<Item> getItems() { return Collections.unmodifiableList(items); }
    public List<Batch> getBatches() { return Collections.unmodifiableList(batches); }


    public void fireAlert(Alert a) {
        if (listeners == null) return;
        for (ExpiryListener l : new ArrayList<ExpiryListener>(listeners)) {
            try { l.onAlert(a); } catch (Exception ignored) { }
        }
    }
}
