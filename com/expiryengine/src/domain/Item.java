package com.expiryengine.domain;

import java.io.Serializable;
import java.time.LocalDateTime;


public abstract class Item implements PricedItem, Serializable {

    protected String itemId;
    protected String name;
    protected String category;
    protected String barcode;
    protected String supplierId;
    protected String description;
    protected PricingMode pricingMode;
    protected double unitPrice;
    protected double minStockLevel;
    protected LocalDateTime createdAt;

    protected Item(String name, String category, String barcode, PricingMode mode,
                   double unitPrice, String supplierId, double minStock) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Item name required");
        if (barcode == null || barcode.trim().length() < 4)
            throw new IllegalArgumentException("Barcode must be >= 4 chars");
        if (mode == null) throw new IllegalArgumentException("Pricing mode required");
        if (unitPrice < 0) throw new IllegalArgumentException("Price cannot be negative");
        if (minStock < 0) throw new IllegalArgumentException("Min stock cannot be negative");
        this.itemId = java.util.UUID.randomUUID().toString().substring(0, 8);
        this.name = name.trim();
        this.category = (category == null || category.isBlank()) ? "General" : category.trim();
        this.barcode = barcode.trim();
        this.pricingMode = mode;
        this.unitPrice = round2(unitPrice);
        this.supplierId = supplierId;
        this.minStockLevel = minStock;
        this.description = "";
        this.createdAt = LocalDateTime.now();
    }

    public String getDetails() {
        return name + " [" + barcode + "] " + category + " " + pricingMode + " @" + unitPrice;
    }

    @Override
    public abstract double calculatePrice(double quantity);

    public abstract boolean isPerishable();

    protected double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    /** Validates a quantity against the pricing mode (unit goods need integers). */
    protected void validateQty(double q) {
        if (q <= 0) throw new IllegalArgumentException("Quantity must be > 0");
        if (pricingMode == PricingMode.UNIT && q != Math.floor(q))
            throw new IllegalArgumentException("Unit-priced goods need whole quantities");
    }

    // ---- getters / setters with validation ----
    public String getItemId() { return itemId; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getBarcode() { return barcode; }
    public PricingMode getPricingMode() { return pricingMode; }
    public double getUnitPrice() { return unitPrice; }
    public String getSupplierId() { return supplierId; }
    public double getMinStockLevel() { return minStockLevel; }
    public String getDescription() { return description; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setName(String n) {
        if (n == null || n.isBlank()) throw new IllegalArgumentException("Name required");
        this.name = n.trim();
    }

    public void setUnitPrice(double p) {
        if (p < 0) throw new IllegalArgumentException("Price cannot be negative");
        this.unitPrice = round2(p);
    }

    public void setMinStockLevel(double m) {
        if (m < 0) throw new IllegalArgumentException("Min stock cannot be negative");
        this.minStockLevel = m;
    }

    public void setCategory(String c) {
        this.category = (c == null || c.isBlank()) ? "General" : c.trim();
    }

    public void setSupplierId(String s) { this.supplierId = s; }
    public void setDescription(String d) { this.description = (d == null) ? "" : d.trim(); }
    public void setPricingMode(PricingMode m) {
        if (m == null) throw new IllegalArgumentException("Pricing mode required");
        this.pricingMode = m;
    }
}

