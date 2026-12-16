package com.expiryengine.service;

import com.expiryengine.domain.Batch;
import com.expiryengine.domain.ExpiryStatus;
import com.expiryengine.domain.Item;
import com.expiryengine.domain.Sale;
import com.expiryengine.domain.SaleLine;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class SalesService {

    private Inventory inv;
    private DiscountService discounts;

    public SalesService(Inventory inv) {
        this(inv, new DiscountService());
    }

    public SalesService(Inventory inv, DiscountService discounts) {
        if (inv == null)
            throw new IllegalArgumentException("Inventory required");
        this.inv = inv;
        this.discounts = (discounts == null) ? new DiscountService() : discounts;
    }

    public static class SaleResult {
        public Sale sale;
        public boolean needNearConfirm;
        public String msg;
    }

    public SaleResult buildSale(String cashierId, Map<String, Double> batchQty, boolean nearConfirmed) {
        SaleResult r = new SaleResult();
        Sale s = new Sale(cashierId);
        LocalDate today = LocalDate.now();
        boolean hasNear = false;

        if (batchQty == null || batchQty.isEmpty()) {
            s.setBlocked(true, "Sale has no lines");
            r.sale = s;
            r.msg = "Add at least one line";
            return r;
        }

        for (Map.Entry<String, Double> e : batchQty.entrySet()) {
            String bno = (e.getKey() == null) ? "" : e.getKey().trim();
            Batch b = null;
            for (Batch x : inv.getBatches())
                if (x.getBatchNo().equals(bno)) {
                    b = x;
                    break;
                }
            if (b == null) {
                s.setBlocked(true, "Unknown batch " + bno);
                r.sale = s;
                r.msg = "Unknown batch: " + bno;
                return r;
            }
            double q = (e.getValue() == null) ? 0 : e.getValue();
            if (q <= 0) {
                s.setBlocked(true, "Qty must be > 0");
                r.sale = s;
                r.msg = "Bad qty for " + bno;
                return r;
            }
            if (q - b.getQty() > 0.000001) {
                s.setBlocked(true, "Insufficient stock in " + b.getBatchNo());
                r.sale = s;
                r.msg = "Insufficient stock in " + b.getBatchNo();
                return r;
            }
            ExpiryStatus st = inv.checkExpiry(b, today);
            if (st == ExpiryStatus.EXPIRED) {
                s.setBlocked(true, "Expired batch blocked: " + b.getBatchNo());
                r.sale = s;
                r.msg = "BLOCKED: expired " + b.getBatchNo();
                return r;
            }
            if (st == ExpiryStatus.NEAR_EXPIRY)
                hasNear = true;

            Item it = inv.findItem(b.getItemId())
                    .orElseThrow(() -> new IllegalStateException("Item missing for batch " + bno));
            double gross;
            try {
                gross = it.calculatePrice(q);
            } catch (IllegalArgumentException ex) {
                s.setBlocked(true, ex.getMessage());
                r.sale = s;
                r.msg = ex.getMessage();
                return r;
            }
            double pct = discounts.bestPercent(it, b.daysToExpiry(today), st == ExpiryStatus.NEAR_EXPIRY);
            double disc = discounts.discountedTotal(gross, pct);
            double net = Math.round((gross - disc) * 100.0) / 100.0;
            s.addLine(new SaleLine(b.getItemId(), b.getBatchNo(), it.getName(), q,
                    it.getUnitPrice(), disc, net));
        }

        if (hasNear && !nearConfirmed) {
            r.sale = s;
            r.needNearConfirm = true;
            r.msg = "NEAR-EXPIRY items in cart: tick the confirm checkbox to proceed"
                    + " (discount applied automatically).";
            return r;
        }
        try {
            s.commit();
        } catch (IllegalStateException ex) {
            r.sale = s;
            r.msg = ex.getMessage();
            return r;
        }
        r.sale = s;
        r.msg = "OK total=" + String.format("%.2f", s.total());
        return r;
    }

    /**
     * Convenience: build FEFO plan from item barcodes (barcode -> qty),
     * expanding to batch lines before calling buildSale.
     */
    public Map<String, Double> expandBarcodesToBatches(Map<String, Double> barcodeQty) {
        Map<String, Double> out = new LinkedHashMap<String, Double>();
        LocalDate today = LocalDate.now();
        for (Map.Entry<String, Double> e : barcodeQty.entrySet()) {
            String code = e.getKey();
            // direct batch number?
            boolean isBatch = false;
            for (Batch b : inv.getBatches())
                if (b.getBatchNo().equals(code))
                    isBatch = true;
            if (isBatch) {
                out.put(code, e.getValue());
                continue;
            }
            Item it = inv.findByBarcode(code)
                    .orElseThrow(() -> new IllegalArgumentException("Unknown barcode/batch: " + code));
            Map<String, Double> plan = inv.fefoPlan(it.getItemId(), e.getValue(), today);
            for (Map.Entry<String, Double> p : plan.entrySet()) {
                Double prev = out.get(p.getKey());
                out.put(p.getKey(), (prev == null ? 0 : prev) + p.getValue());
            }
        }
        return out;
    }

    public void applyCommit(Sale s) {
        for (SaleLine l : s.getLines()) {
            for (Batch b : inv.getBatches()) {
                if (b.getBatchNo().equals(l.getBatchNo())) {
                    b.adjustQty(-l.getQty());
                    break;
                }
            }
        }
    }

    /** Void a committed sale: restock every line. */
    public void voidSale(Sale s) {
        for (SaleLine l : s.getLines()) {
            for (Batch b : inv.getBatches()) {
                if (b.getBatchNo().equals(l.getBatchNo())) {
                    b.adjustQty(l.getQty());
                    break;
                }
            }
        }
        s.setVoided(true);
    }
}
