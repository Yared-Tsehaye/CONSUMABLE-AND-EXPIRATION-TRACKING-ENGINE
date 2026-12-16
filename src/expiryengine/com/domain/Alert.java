package com.expiryengine.domain;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;


public class Alert implements Serializable {

    public enum Level { SAFE, NEAR_EXPIRY, EXPIRED, LOW_STOCK }

    private String alertId;
    private String batchRef;
    private String itemName;
    private String message;
    private String ackReason;
    private String ackBy;
    private Level level;
    private LocalDateTime raisedAt;
    private boolean ack;

    public Alert(String batchRef, String itemName, Level level, String message) {
        if (level == null) throw new IllegalArgumentException("Alert level required");
        this.alertId = UUID.randomUUID().toString().substring(0, 8);
        this.batchRef = (batchRef == null) ? "-" : batchRef;
        this.itemName = (itemName == null) ? "?" : itemName;
        this.level = level;
        this.message = (message == null) ? "" : message;
        this.raisedAt = LocalDateTime.now();
        this.ack = false;
    }

    public void raise() { this.raisedAt = LocalDateTime.now(); this.ack = false; }

    public void acknowledge(String reason, String by) {
        if (reason == null || reason.isBlank()) throw new IllegalArgumentException("Ack reason required");
        this.ack = true;
        this.ackReason = reason.trim();
        this.ackBy = (by == null) ? "" : by.trim();
    }

    public void acknowledge(String reason) { acknowledge(reason, ""); }

    public String getAlertId() { return alertId; }
    public String getBatchRef() { return batchRef; }
    public String getItemName() { return itemName; }
    public Level getLevel() { return level; }
    public String getMessage() { return message; }
    public boolean isAck() { return ack; }
    public LocalDateTime getRaisedAt() { return raisedAt; }
    public String getAckReason() { return ackReason; }
    public String getAckBy() { return ackBy; }
}
