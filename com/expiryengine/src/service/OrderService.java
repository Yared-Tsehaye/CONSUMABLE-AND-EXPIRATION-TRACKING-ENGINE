package com.expiryengine.service;

import com.expiryengine.domain.Batch;
import com.expiryengine.domain.ExpiryStatus;
import com.expiryengine.domain.Item;
import com.expiryengine.domain.PurchaseOrder;
import com.expiryengine.domain.Supplier;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrderService {

    private Inventory inv;
    private List<Supplier> suppliers;

    public OrderService(Inventory inv, List<Supplier> suppliers) {
        this.inv = inv;
        this.suppliers = suppliers;
    }

    public static class Suggestion {
        public String itemId;
        public String itemName;
        public String supplier;
        public String msg;
        public double qty;
    }

    public List<Suggestion> reorderSuggestions() {
        List<Suggestion> out = new ArrayList<Suggestion>();
        LocalDate t = LocalDate.now();
        for (Item i : inv.getItems()) {
            double q = inv.totalQty(i.getItemId());
            boolean low = q <= i.getMinStockLevel();
            boolean hasNearOrExp = false;
            long minDays = Long.MAX_VALUE;
            for (Batch b : inv.getBatchesForItem(i.getItemId())) {
                ExpiryStatus st = inv.checkExpiry(b, t);
                if (st != ExpiryStatus.SAFE)
                    hasNearOrExp = true;
                minDays = Math.min(minDays, b.daysToExpiry(t));
            }
            if (low || hasNearOrExp) {
                Suggestion s = new Suggestion();
                s.itemId = i.getItemId();
                s.itemName = i.getName();
                s.qty = Math.round(Math.max(i.getMinStockLevel() * 2 - q, 1) * 1000.0) / 1000.0;
                Supplier sup = findSup(i.getSupplierId());
                s.supplier = (sup == null) ? "(no supplier)" : sup.supply() + " ETA " + sup.leadTime(t);
                String daysTxt = (minDays == Long.MAX_VALUE) ? "no batches" : ("min " + minDays + "d left");
                s.msg = (low ? "LOW-STOCK " : "") + (hasNearOrExp ? "EXPIRING " : "")
                        + "on-hand=" + q + " | " + daysTxt;
                out.add(s);
            }
        }
        return out;
    }

    public PurchaseOrder createOrder(String itemId, double qty, LocalDate expected) {
        Item it = inv.findItem(itemId).orElseThrow(() -> new IllegalArgumentException("Unknown item"));
        Supplier sup = findSup(it.getSupplierId());
        return new PurchaseOrder(itemId, it.getName(), qty,
                (sup == null) ? null : sup.getSupplierId(),
                (sup == null) ? "(no supplier)" : sup.getName(), expected);
    }

    /** Receiving an order mints a real Batch so stock actually grows. */
    public Batch receiveOrder(PurchaseOrder po, String batchNo, LocalDate mfg, LocalDate exp, String location) {
        if (po == null)
            throw new IllegalArgumentException("Order required");
        if (po.getStatus() == PurchaseOrder.Status.RECEIVED)
            throw new IllegalArgumentException("Order already received");
        if (po.getStatus() == PurchaseOrder.Status.CANCELLED)
            throw new IllegalArgumentException("Order was cancelled");
        Batch b = new Batch(batchNo, po.getItemId(), mfg, exp, po.getQty(), location);
        inv.addBatch(b);
        po.setStatus(PurchaseOrder.Status.RECEIVED);
        return b;
    }

    private Supplier findSup(String id) {
        if (id == null || suppliers == null)
            return null;
        for (Supplier s : suppliers)
            if (s.getSupplierId().equals(id))
                return s;
        return null;
    }
}
