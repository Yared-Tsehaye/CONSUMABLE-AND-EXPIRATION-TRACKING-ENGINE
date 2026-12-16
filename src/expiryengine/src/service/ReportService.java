package com.expiryengine.service;

import com.expiryengine.domain.Batch;
import com.expiryengine.domain.Item;
import com.expiryengine.domain.Sale;
import com.expiryengine.domain.WastageRecord;

import java.time.LocalDate;
import java.util.List;

/**
 * Member 4 - Yoseph: daily sales / wastage / stock reports. FR-12.
 * All reports are plain text so they print and export without libraries.
 */
public class ReportService {

    private Inventory inv;
    private List<Sale> sales;
    private List<WastageRecord> wastage;

    public ReportService(Inventory inv, List<Sale> sales) {
        this(inv, sales, null);
    }

    public ReportService(Inventory inv, List<Sale> sales, List<WastageRecord> wastage) {
        this.inv = inv;
        this.sales = sales;
        this.wastage = wastage;
    }

    public String dailyReport(LocalDate day) {
        StringBuilder sb = new StringBuilder("=== Daily Report " + day + " ===\n");
        double rev = 0, saved = 0;
        int n = 0;
        if (sales != null) {
            for (Sale s : sales) {
                if (s.getDate().toLocalDate().equals(day) && !s.isBlocked() && !s.isVoided()) {
                    rev += s.total();
                    saved += s.totalDiscount();
                    n++;
                }
            }
        }
        sb.append("Sales count : ").append(n).append("\n");
        sb.append("Revenue     : ").append(String.format("%.2f", rev)).append("\n");
        sb.append("Discounts   : ").append(String.format("%.2f", saved)).append("\n");
        sb.append("Stock value : ").append(String.format("%.2f", inv.stockValue())).append("\n\n");
        sb.append("--- Stock status ---\n");
        for (Item i : inv.getItems()) {
            sb.append(" - ").append(i.getName()).append(" [").append(i.getBarcode()).append("]")
                    .append(" qty=").append(String.format("%.2f", inv.totalQty(i.getItemId())))
                    .append(" min=").append(String.format("%.2f", i.getMinStockLevel())).append("\n");
        }
        sb.append("\n--- Wastage (expired batches on hand) ---\n");
        for (Batch b : inv.expiredBatches(day)) {
            String in = inv.findItem(b.getItemId()).map(Item::getName).orElse("?");
            sb.append(" - ").append(b.getBatchNo()).append(" ").append(in)
                    .append(" qty=").append(String.format("%.2f", b.getQty())).append("\n");
        }
        if (wastage != null && !wastage.isEmpty()) {
            sb.append("\n--- Disposal log ---\n");
            for (WastageRecord w : wastage) {
                if (w.getAt().toLocalDate().equals(day)) {
                    sb.append(" - ").append(w.getBatchNo()).append(" ").append(w.getItemName())
                            .append(" qty=").append(w.getQty()).append(" (").append(w.getReason()).append(")\n");
                }
            }
        }
        return sb.toString();
    }

    public String stockStatusReport(LocalDate today) {
        StringBuilder sb = new StringBuilder("=== Stock Status " + today + " ===\n");
        int safe = 0, near = 0, exp = 0;
        for (Batch b : inv.fefoSortAll()) {
            com.expiryengine.domain.ExpiryStatus st = inv.checkExpiry(b, today);
            if (st == com.expiryengine.domain.ExpiryStatus.SAFE)
                safe++;
            else if (st == com.expiryengine.domain.ExpiryStatus.NEAR_EXPIRY)
                near++;
            else
                exp++;
            String in = inv.findItem(b.getItemId()).map(Item::getName).orElse("?");
            sb.append(String.format("%-12s %-20s exp=%s days=%4d %-11s qty=%8.2f %s\n",
                    b.getBatchNo(), in, b.getExpDate(), b.daysToExpiry(today), st, b.getQty(), b.getLocation()));
        }
        sb.append(String.format("\nBatches: SAFE=%d NEAR=%d EXPIRED=%d | SKUs=%d | value=%.2f\n",
                safe, near, exp, inv.getItems().size(), inv.stockValue()));
        return sb.toString();
    }

    public String wastageReport() {
        StringBuilder sb = new StringBuilder("=== Wastage Report ===\n");
        if (wastage == null || wastage.isEmpty())
            return sb.append("No disposals recorded.\n").toString();
        double tot = 0;
        for (WastageRecord w : wastage) {
            sb.append(" - ").append(w.getAt().toLocalDate()).append(" ")
                    .append(w.getBatchNo()).append(" ").append(w.getItemName())
                    .append(" qty=").append(w.getQty()).append(" reason=").append(w.getReason()).append("\n");
            tot += w.getQty();
        }
        sb.append("Total wasted qty: ").append(String.format("%.2f", tot)).append("\n");
        return sb.toString();
    }

    public String salesCsv() {
        StringBuilder sb = new StringBuilder("saleId,date,cashier,lines,total,discount\n");
        if (sales == null)
            return sb.toString();
        for (Sale s : sales) {
            sb.append(s.getSaleId()).append(",").append(s.getDate().toLocalDate()).append(",")
                    .append(s.getCashierId()).append(",").append(s.getLines().size()).append(",")
                    .append(String.format("%.2f", s.total())).append(",")
                    .append(String.format("%.2f", s.totalDiscount())).append("\n");
        }
        return sb.toString();
    }
}
