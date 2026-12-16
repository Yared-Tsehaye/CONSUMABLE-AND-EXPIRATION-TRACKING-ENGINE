package com.expiryengine.domain;

import java.io.Serializable;

/**
 * Member 4 - Yoseph: one POS line. FR-07.
 * Now carries unit price + discount so receipts can show savings.
 */
public class SaleLine implements Serializable {

    private String itemId;
    private String batchNo;
    private String itemName;
    private double qty;
    private double unitPrice;
    private double discount;
    private double lineTotal;

    public SaleLine(String itemId, String batchNo, String itemName,
            double qty, double lineTotal) {
        this(itemId, batchNo, itemName, qty, 0, 0, lineTotal);
    }

    public SaleLine(String itemId, String batchNo, String itemName,
            double qty, double unitPrice, double discount, double lineTotal) {
        this.itemId = itemId;
        this.batchNo = batchNo;
        this.itemName = itemName;
        this.qty = qty;
        this.unitPrice = Math.round(unitPrice * 100.0) / 100.0;
        this.discount = Math.round(discount * 100.0) / 100.0;
        this.lineTotal = Math.round(lineTotal * 100.0) / 100.0;
    }

    public String getItemId() {
        return itemId;
    }

    public String getBatchNo() {
        return batchNo;
    }

    public String getItemName() {
        return itemName;
    }

    public double getQty() {
        return qty;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getDiscount() {
        return discount;
    }

    public double getLineTotal() {
        return lineTotal;
    }
}
