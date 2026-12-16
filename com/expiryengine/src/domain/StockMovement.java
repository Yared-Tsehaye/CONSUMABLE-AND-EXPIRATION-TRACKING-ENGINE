package com.expiryengine.domain;
w();
    }

    public Type getType() { return type; }
    public String getBatchNo() { return batchNo; }
    public String getItemName() { return itemName; }
    public double getQty() { return qty; }
    public String getReason() { return reason; }
    public String getBy() { return by; }
    public LocalDateTime getAt() { return at; }
}

import java.io.Serializable;
import java.time.LocalDateTime;

public class StockMovement implements Serializable {

    public enum Type { IN, OUT, ADJUST, WASTE }

    private Type type;
    private String batchNo;
    private String itemName;
    private double qty;
    private String reason;
    private String by;
    private LocalDateTime at;

    public StockMovement(Type type, String batchNo, String itemName,
                         double qty, String reason, String by) {
        this.type = type;
        this.batchNo = (batchNo == null) ? "-" : batchNo;
        this.itemName = (itemName == null) ? "?" : itemName;
        this.qty = qty;
        this.reason = (reason == null) ? "" : reason;
        this.by = (by == null) ? "" : by;
        this.at = LocalDateTime.no
