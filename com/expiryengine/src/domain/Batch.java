package com.expiryengine.domain;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;


public class Batch implements Expirable, Serializable {

    private String batchNo;
    private String itemId;
    private String location;
    private String storageNote;
    private LocalDate mfgDate;
    private LocalDate expDate;
    private double qty;

    public Batch(String batchNo, String itemId, LocalDate mfg, LocalDate exp,
                 double qty, String location) {
        if (batchNo == null || batchNo.isBlank()) throw new IllegalArgumentException("Batch no required");
        if (itemId == null || itemId.isBlank()) throw new IllegalArgumentException("Item link required");
        if (mfg == null || exp == null) throw new IllegalArgumentException("Mfg and exp dates required");
        if (!mfg.isBefore(exp)) throw new IllegalArgumentException("Mfg date must be before exp date");
        if (mfg.isAfter(LocalDate.now().plusDays(1)))
            throw new IllegalArgumentException("Mfg date cannot be in the future");
        if (qty <= 0) throw new IllegalArgumentException("Quantity must be > 0");
        this.batchNo = batchNo.trim();
        this.itemId = itemId;
        this.mfgDate = mfg;
        this.expDate = exp;
        this.qty = Math.round(qty * 1000.0) / 1000.0;
        this.location = (location == null || location.isBlank()) ? "Shelf" : location.trim();
        this.storageNote = "";
    }

    @Override
    public long daysToExpiry(LocalDate today) {
        if (today == null) today = LocalDate.now();
        return ChronoUnit.DAYS.between(today, expDate);
    }

    @Override
    public ExpiryStatus status(LocalDate today, int threshold) {
        long d = daysToExpiry(today);
        if (d <= 0) return ExpiryStatus.EXPIRED;
        if (d <= threshold) return ExpiryStatus.NEAR_EXPIRY;
        return ExpiryStatus.SAFE;
    }

    /** True when this batch can still be sold today. */
    public boolean isSellable(LocalDate today, int threshold) {
        return status(today, threshold) != ExpiryStatus.EXPIRED && qty > 0;
    }

    public void adjustQty(double delta) {
        double nq = this.qty + delta;
        if (nq < -0.000001) throw new IllegalArgumentException("Insufficient stock in batch " + batchNo);
        if (nq < 0) nq = 0;
        this.qty = Math.round(nq * 1000.0) / 1000.0;
    }

    public String getBatchNo() { return batchNo; }
    public String getItemId() { return itemId; }
    public LocalDate getMfgDate() { return mfgDate; }
    public LocalDate getExpDate() { return expDate; }
    public double getQty() { return qty; }
    public String getLocation() { return location; }
    public String getStorageNote() { return storageNote; }

    public void setLocation(String l) {
        this.location = (l == null || l.isBlank()) ? "Shelf" : l.trim();
    }

    public void setStorageNote(String s) { this.storageNote = (s == null) ? "" : s.trim(); }

    @Override
    public String toString() { return batchNo + " exp:" + expDate + " qty:" + qty; }
}

