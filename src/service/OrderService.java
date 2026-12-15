package com.expiryengine.service;

import com.expiryengine.domain.*;
import java.time.LocalDate;
import java.util.*;

public class OrderService {
    private final Inventory inventory;
    private final Map<String, Supplier> suppliersById = new HashMap<>();

    public static class ReorderSuggestion {
        private final Item item;
        private final Supplier supplier;
        private final String supplierRef;
        private final double currentQty;
        private final double suggestedQty;
        private final double estimatedCost;
        private final LocalDate expectedArrival;
        private final String reason;

        public ReorderSuggestion(Item item, Supplier supplier, String supplierRef,
                double currentQty, double suggestedQty, double estimatedCost,
                LocalDate expectedArrival, String reason) {
            this.item = item;
            this.supplier = supplier;
            this.supplierRef = supplierRef;
            this.currentQty = currentQty;
            this.suggestedQty = suggestedQty;
            this.estimatedCost = estimatedCost;
            this.expectedArrival = expectedArrival;
            this.reason = reason;
        }

        public Item getItem() {
            return item;
        }

        public Supplier getSupplier() {
            return supplier;
        }

        public String getSupplierRef() {
            return supplierRef;
        }

        public double getCurrentQty() {
            return currentQty;
        }

        public double getSuggestedQty() {
            return suggestedQty;
        }

        public double getEstimatedCost() {
            return estimatedCost;
        }

        public LocalDate getExpectedArrival() {
            return expectedArrival;
        }

        public String getReason() {
            return reason;
        }

        @Override
        public String toString() {
            return String.format("%s [%s] | Qty: %.2f -> Order: %.2f | Est: %.2f | Supplier: %s | Reason: %s",
                    item.getName(), item.getItemId(), currentQty, suggestedQty, estimatedCost, supplierRef, reason);
        }
    }

    public OrderService(Inventory inventory) {
        if (inventory == null) {
            throw new IllegalArgumentException("Inventory cannot be null");
        }
        this.inventory = inventory;
    }

    public OrderService(Inventory inventory, Collection<Supplier> suppliers) {
        this(inventory);
        registerSuppliers(suppliers);
    }

    public void registerSupplier(Supplier supplier) {
        if (supplier != null) {
            suppliersById.put(supplier.getSupplierId(), supplier);
        }
    }

    public void registerSuppliers(Collection<Supplier> suppliers) {
        if (suppliers != null) {
            for (Supplier s : suppliers) {
                registerSupplier(s);
            }
        }
    }

    public List<ReorderSuggestion> generateReorderSuggestions(LocalDate today) {
        if (today == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }

        Set<String> lowStockIds = new HashSet<>();
        for (Item low : inventory.lowStock()) {
            lowStockIds.add(low.getItemId());
        }

        Map<String, Integer> expiredCountByItem = new HashMap<>();
        Map<String, Double> expiredQtyByItem = new HashMap<>();
        for (Batch b : inventory.expiredBatches(today)) {
            expiredCountByItem.merge(b.getItemId(), 1, Integer::sum);
            expiredQtyByItem.merge(b.getItemId(), b.getQty(), Double::sum);
        }

        Map<String, Integer> nearExpiryCountByItem = new HashMap<>();
        for (Batch b : inventory.nearExpiryBatches(today)) {
            nearExpiryCountByItem.merge(b.getItemId(), 1, Integer::sum);
        }

        List<ReorderSuggestion> suggestions = new ArrayList<>();

        for (Item item : inventory.getItems()) {
            String id = item.getItemId();
            boolean isLow = lowStockIds.contains(id);
            int expCount = expiredCountByItem.getOrDefault(id, 0);
            int nearCount = nearExpiryCountByItem.getOrDefault(id, 0);

            if (!isLow && expCount == 0 && nearCount == 0) {
                continue;
            }

            List<String> reasons = new ArrayList<>();
            if (isLow)
                reasons.add("LOW_STOCK");
            if (expCount > 0)
                reasons.add("EXPIRED_BATCHES(" + expCount + ")");
            if (nearCount > 0)
                reasons.add("NEAR_EXPIRY(" + nearCount + ")");

            double currentQty = inventory.totalQty(id);
            double lostToExpiry = expiredQtyByItem.getOrDefault(id, 0.0);
            double targetStock = Math.max(item.getMinStockLevel() * 2.0, item.getMinStockLevel() + lostToExpiry);
            double rawOrderQty = Math.max(0.0, targetStock - currentQty);
            if (rawOrderQty == 0.0 && (expCount > 0 || nearCount > 0 || isLow)) {
                rawOrderQty = Math.max(1.0, item.getMinStockLevel());
            }

            double suggestedQty = item.getPricingMode() == PricingMode.UNIT
                    ? Math.ceil(rawOrderQty)
                    : SalesService.round2(rawOrderQty);

            double estimatedCost = SalesService.round2(item.calculatePrice(suggestedQty));

            Supplier supplier = suppliersById.get(item.getSupplierId());
            String supplierRef = supplier != null
                    ? supplier.toString() + (supplier.getPhone().isBlank() ? "" : " (" + supplier.getPhone() + ")")
                    : (item.getSupplierId() != null ? "SupplierID:" + item.getSupplierId() : "Unassigned");
            LocalDate expectedArrival = supplier != null ? supplier.leadTime(today) : today;

            suggestions.add(new ReorderSuggestion(
                    item,
                    supplier,
                    supplierRef,
                    SalesService.round2(currentQty),
                    suggestedQty,
                    estimatedCost,
                    expectedArrival,
                    String.join(" + ", reasons)));
        }

        return suggestions;
    }
}
