package com.expiryengine.service;

import com.expiryengine.domain.*;
import java.time.LocalDate;
import java.util.*;

public class SalesService {
    private final Inventory inventory;
    private final List<Sale> completedSales = new ArrayList<>();

    public SalesService(Inventory inventory) {
        if (inventory == null) {
            throw new IllegalArgumentException("Inventory cannot be null");
        }
        this.inventory = inventory;
    }

    public static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    /**
     * Calculates total for a single item and quantity according to its PricingMode
     * (UNIT or WEIGHT), rounded to 2 decimal places.
     */
    public double calculateLineTotal(Item item, double quantity) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
        if (item.getPricingMode() == PricingMode.UNIT) {
            // Ensure whole units when priced by UNIT
            double roundedQty = Math.round(quantity);
            if (Math.abs(quantity - roundedQty) > 1e-9) {
                throw new IllegalArgumentException("UNIT item requires whole quantity: " + item.getName());
            }
        }
        double raw = item.calculatePrice(quantity);
        return round2(raw);
    }

    /**
     * Validates a batch against the expiry gate on the given date.
     * Blocks the sale if any target batch is EXPIRED.
     */
    public ExpiryStatus enforceExpiryGate(Sale sale, Batch batch, LocalDate today) {
        if (sale == null || batch == null || today == null) {
            throw new IllegalArgumentException("Sale, batch, and date are required");
        }
        ExpiryStatus status = inventory.checkExpiry(batch, today);
        if (status == ExpiryStatus.EXPIRED) {
            String reason = "Expired batch [" + batch.getBatchNo() + "] for item [" + batch.getItemId()
                    + "] (expired " + batch.getExpDate() + ")";
            sale.setBlocked(true, reason);
        }
        return status;
    }

    /**
     * Adds an item line to a Sale using FEFO batch ordering and expiry gate checks.
     * If a batch is EXPIRED, marks the Sale as blocked with a reason.
     */
    public void addItemToSale(Sale sale, String itemId, double quantity, LocalDate today) {
        if (sale == null) {
            throw new IllegalArgumentException("Sale cannot be null");
        }
        Item item = inventory.findItem(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Item not found: " + itemId));

        double lineTotal = calculateLineTotal(item, quantity);
        List<Batch> fefoBatches = inventory.fefoSort(item.getItemId());

        // Find first batch with positive quantity; inspect expiry status
        Batch chosenBatch = null;
        double available = inventory.totalQty(item.getItemId());
        for (Batch b : fefoBatches) {
            if (b.getQty() > 0) {
                chosenBatch = b;
                break;
            }
        }

        if (chosenBatch == null || available < quantity) {
            sale.setBlocked(true, "Insufficient stock for item [" + item.getName() + "]");
            return;
        }

        ExpiryStatus status = enforceExpiryGate(sale, chosenBatch, today);
        if (status == ExpiryStatus.EXPIRED) {
            return;
        }

        sale.addLine(new SaleLine(item.getItemId(), chosenBatch.getBatchNo(), item.getName(), quantity, lineTotal));
    }

    /**
     * Commits a POS sale: verifies not blocked, checks batch expiry & availability
     * again,
     * deducts quantities from batches, calls sale.commit(), and records the
     * completed sale.
     */
    public void commitSale(Sale sale, LocalDate today) {
        if (sale == null) {
            throw new IllegalArgumentException("Sale cannot be null");
        }
        if (sale.isBlocked()) {
            sale.commit(); // throws IllegalStateException with blockReason
        }
        if (sale.getLines().isEmpty()) {
            throw new IllegalStateException("Cannot commit an empty sale");
        }

        // First pass: check expiry gate and stock availability before mutating batches
        Map<String, Batch> batchByKey = new HashMap<>();
        for (SaleLine line : sale.getLines()) {
            List<Batch> itemBatches = inventory.getBatchesForItem(line.getItemId());
            Batch target = null;
            for (Batch b : itemBatches) {
                if (b.getBatchNo().equals(line.getBatchNo())) {
                    target = b;
                    break;
                }
            }
            if (target == null) {
                sale.setBlocked(true, "Batch not found: " + line.getBatchNo());
                sale.commit();
            }

            ExpiryStatus status = enforceExpiryGate(sale, target, today);
            if (status == ExpiryStatus.EXPIRED) {
                sale.commit();
            }

            if (target.getQty() < line.getQty()) {
                sale.setBlocked(true, "Insufficient qty in batch [" + target.getBatchNo() + "]");
                sale.commit();
            }
            batchByKey.put(line.getItemId() + "::" + line.getBatchNo(), target);
        }

        // Second pass: deduct quantities
        for (SaleLine line : sale.getLines()) {
            Batch target = batchByKey.get(line.getItemId() + "::" + line.getBatchNo());
            target.adjustQty(-line.getQty());
        }

        sale.commit();
        completedSales.add(sale);
    }

    public double getSaleTotalRounded(Sale sale) {
        return sale == null ? 0.0 : round2(sale.total());
    }

    public List<Sale> getCompletedSales() {
        return Collections.unmodifiableList(completedSales);
    }
}
