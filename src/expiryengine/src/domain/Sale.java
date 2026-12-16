package com.expiryengine.domain;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Member 4 - Yoseph: POS sale header. FR-05, FR-07.
 * Enhancements: void support, payment note, receipt text, discount totals.
 */
public class Sale implements Serializable {

    private String saleId;
    private String cashierId;
    private LocalDateTime date;
    private List<SaleLine> lines = new ArrayList<SaleLine>();
    private boolean blocked;
    private String blockReason;
    private boolean voided;
    private String paymentNote;

    public Sale(String cashierId) {
        this.saleId = "SL" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        this.cashierId = (cashierId == null) ? "?" : cashierId;
        this.date = LocalDateTime.now();
    }

    public void addLine(SaleLine l) {
        if (l == null)
            throw new IllegalArgumentException("Sale line required");
        lines.add(l);
    }

    public double total() {
        double s = 0;
        for (SaleLine l : lines)
            s += l.getLineTotal();
        return Math.round(s * 100.0) / 100.0;
    }

    public double totalDiscount() {
        double s = 0;
        for (SaleLine l : lines)
            s += l.getDiscount();
        return Math.round(s * 100.0) / 100.0;
    }

    public void commit() {
        if (blocked)
            throw new IllegalStateException("Blocked sale cannot commit: " + blockReason);
        if (lines.isEmpty())
            throw new IllegalStateException("Sale has no lines");
    }

    public boolean isBlocked() {
        return blocked;
    }

    public void setBlocked(boolean b, String r) {
        this.blocked = b;
        this.blockReason = r;
    }

    public String getBlockReason() {
        return blockReason;
    }

    public List<SaleLine> getLines() {
        return lines;
    }

    public String getSaleId() {
        return saleId;
    }

    public String getCashierId() {
        return cashierId;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public boolean isVoided() {
        return voided;
    }

    public void setVoided(boolean v) {
        this.voided = v;
    }

    public String getPaymentNote() {
        return paymentNote;
    }

    public void setPaymentNote(String p) {
        this.paymentNote = (p == null) ? "" : p;
    }

    /** Printable receipt text (used by POS + Reports). */
    public String receiptText() {
        StringBuilder sb = new StringBuilder();
        sb.append("*** EXPIRY ENGINE RECEIPT ***\n");
        sb.append("Sale: ").append(saleId).append("  Cashier: ").append(cashierId).append("\n");
        sb.append("Date: ").append(date).append("\n");
        sb.append("--------------------------------\n");
        for (SaleLine l : lines) {
            sb.append(String.format("%-18s %6.2f x %.2f = %.2f", l.getItemName(), l.getQty(), l.getUnitPrice(),
                    l.getLineTotal()));
            if (l.getDiscount() > 0)
                sb.append(String.format(" (save %.2f)", l.getDiscount()));
            sb.append(" [").append(l.getBatchNo()).append("]\n");
        }
        sb.append("--------------------------------\n");
        sb.append(String.format("TOTAL: %.2f", total())).append("\n");
        if (totalDiscount() > 0)
            sb.append(String.format("You saved: %.2f (near-expiry discount)", totalDiscount())).append("\n");
        if (paymentNote != null && !paymentNote.isEmpty())
            sb.append("Note: ").append(paymentNote).append("\n");
        sb.append("Thank you!\n");
        return sb.toString();
    }
}
