package com.expiryengine.service;

import com.expiryengine.domain.*;
import java.time.LocalDate;
import java.util.*;

public class ReportService {
    private Inventory inv;
    private List<Sale> sales;

    public ReportService(Inventory inv, List<Sale> sales) {
        this.inv = inv;
        this.sales = sales;
    }

    public String dailyReport(LocalDate day) {
        StringBuilder sb = new StringBuilder("=== Daily Report " + day + " ===\n");
        double rev = 0;
        int n = 0;
        for (Sale s : sales)
            if (s.getDate().toLocalDate().equals(day) && !s.isBlocked()) {
                rev += s.total();
                n++;
            }
        sb.append("Sales count: ").append(n).append(", Revenue: ").append(String.format("%.2f", rev)).append("\n");
        sb.append("Stock status:\n");
        for (Item i : inv.getItems())
            sb.append(" - ").append(i.getName()).append(" qty=").append(inv.totalQty(i.getItemId())).append("\n");
        sb.append("Wastage (expired batches):\n");
        for (Batch b : inv.expiredBatches(day))
            sb.append(" - ").append(b.getBatchNo()).append(" qty=").append(b.getQty()).append("\n");
        return sb.toString();
    }
}
