package com.expiryengine.domain;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class PurchaseOrder implements Serializable {

    public enum Status { DRAFT, SENT, RECEIVED, CANCELLED }

    private String orderId;
    private String itemId;
    private String itemName;
    private double qty;
    private String supplierId;
    private String supplierName;
    private LocalDate expectedDate;
    private Status status;
    private LocalDateTime createdAt;

    public PurchaseOrder(String itemId, String itemName, double qty,
                         String supplierId, String supplierName, LocalDate expected) {
        if (qty <= 0) throw new IllegalArgumentException("Order qty must be > 0");
        this.orderId = "PO-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        this.itemId = itemId;
        this.itemName = (itemName == null) ? "?" : itemName;
        this.qty = qty;
        this.supplierId = supplierId;
        this.supplierName = (supplierName == null) ? "(no supplier)" : supplierName;
        this.expectedDate = (expected == null) ? LocalDate.now().plusDays(3) : expected;
        this.status = Status.DRAFT;
        this.createdAt = LocalDateTime.now();
    }

    public String getOrderId() { return orderId; }
    public String getItemId() { return itemId; }
    public String getItemName() { return itemName; }
    public double getQty() { return qty; }
    public String getSupplierId() { return supplierId; }
    public String getSupplierName() { return supplierName; }
    public LocalDate getExpectedDate() { return expectedDate; }
    public Status getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setStatus(Status s) {
        if (s == null) throw new IllegalArgumentException("Status required");
        this.status = s;
    }
    public void setExpectedDate(LocalDate d) { if (d != null) this.expectedDate = d; }
}

