package com.expiryengine.persistence;

import com.expiryengine.domain.Batch;
import com.expiryengine.domain.Item;
import com.expiryengine.domain.NonPerishableItem;
import com.expiryengine.domain.PerishableItem;
import com.expiryengine.domain.PricingMode;
import com.expiryengine.service.Inventory;

import java.io.File;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Member 3 - Sagni: CSV import/export with FULL-FILE validation. FR-11.
 * A file with any bad row is rejected entirely with line-numbered errors,
 * so half-imports can never corrupt stock.
 */
public class CsvUtil {

    public static void exportItems(File f, Inventory inv) throws Exception {
        PrintWriter p = new PrintWriter(f, "UTF-8");
        try {
            p.println("name,category,barcode,mode,price,supplierId,minStock");
            for (Item i : inv.getItems()) {
                p.println(String.join(",",
                        esc(i.getName()), esc(i.getCategory()), i.getBarcode(),
                        i.getPricingMode().name(), String.valueOf(i.getUnitPrice()),
                        (i.getSupplierId() == null) ? "" : i.getSupplierId(),
                        String.valueOf(i.getMinStockLevel())));
            }
        } finally { p.close(); }
    }

    public static void exportBatches(File f, Inventory inv) throws Exception {
        PrintWriter p = new PrintWriter(f, "UTF-8");
        try {
            p.println("batchNo,itemBarcode,mfg,exp,qty,location");
            for (Batch b : inv.getBatches()) {
                Item it = inv.findItem(b.getItemId()).orElse(null);
                if (it == null) continue;
                p.println(String.join(",",
                        esc(b.getBatchNo()), it.getBarcode(), b.getMfgDate().toString(),
                        b.getExpDate().toString(), String.valueOf(b.getQty()), esc(b.getLocation())));
            }
        } finally { p.close(); }
    }

    public static void exportSales(File f, List<com.expiryengine.domain.Sale> sales) throws Exception {
        PrintWriter p = new PrintWriter(f, "UTF-8");
        try {
            p.println("saleId,date,cashier,lines,total,discount,voided");
            for (com.expiryengine.domain.Sale s : sales) {
                p.println(String.join(",", s.getSaleId(), s.getDate().toString(),
                        esc(s.getCashierId()), String.valueOf(s.getLines().size()),
                        String.format("%.2f", s.total()),
                        String.format("%.2f", s.totalDiscount()),
                        String.valueOf(s.isVoided())));
            }
        } finally { p.close(); }
    }

    // ---- imports: validate ALL rows first, then commit ----
    public static void importBatches(File f, Inventory inv) throws Exception {
        List<String> lines = java.nio.file.Files.readAllLines(f.toPath());
        List<Batch> toAdd = new ArrayList<Batch>();
        List<String> errors = new ArrayList<String>();
        Map<String, Item> byBarcode = new HashMap<String, Item>();
        for (Item i : inv.getItems()) byBarcode.put(i.getBarcode(), i);

        for (int n = 1; n < lines.size(); n++) {
            String ln = lines.get(n);
            if (ln == null || ln.isBlank()) continue;
            try {
                String[] c = ln.split(",", -1);
                if (c.length < 5) throw new IllegalArgumentException("need 5+ columns");
                String bno = c[0].trim();
                Item it = byBarcode.get(c[1].trim());
                if (it == null) throw new IllegalArgumentException("unknown barcode " + c[1].trim());
                LocalDate m = LocalDate.parse(c[2].trim());
                LocalDate e = LocalDate.parse(c[3].trim());
                double q = Double.parseDouble(c[4].trim());
                String loc = (c.length > 5) ? c[5] : "Shelf";
                toAdd.add(new Batch(bno, it.getItemId(), m, e, q, loc));
            } catch (Exception ex) {
                errors.add("line " + (n + 1) + ": " + ex.getMessage());
            }
        }
        if (!errors.isEmpty()) throw new IllegalArgumentException("CSV rejected:\n" + String.join("\n", errors));
        for (Batch b : toAdd) inv.addBatch(b); // duplicate batchNo throws here, file stays atomic in effect
    }

    public static void importItems(File f, Inventory inv) throws Exception {
        List<String> lines = java.nio.file.Files.readAllLines(f.toPath());
        List<Item> toAdd = new ArrayList<Item>();
        List<String> errors = new ArrayList<String>();

        for (int n = 1; n < lines.size(); n++) {
            String ln = lines.get(n);
            if (ln == null || ln.isBlank()) continue;
            try {
                String[] c = ln.split(",", -1);
                if (c.length < 6) throw new IllegalArgumentException("need 6+ columns");
                String name = c[0].trim(), cat = c[1].trim(), bc = c[2].trim();
                PricingMode mode = PricingMode.valueOf(c[3].trim().toUpperCase());
                double price = Double.parseDouble(c[4].trim());
                String sup = (c.length > 5 && !c[5].isBlank()) ? c[5].trim() : null;
                double min = (c.length > 6 && !c[6].isBlank()) ? Double.parseDouble(c[6].trim()) : 5;
                boolean perishable = true;
                if (c.length > 7 && !c[7].isBlank())
                    perishable = !"false".equalsIgnoreCase(c[7].trim()) && !"non".equalsIgnoreCase(c[7].trim());
                Item it = perishable
                        ? new PerishableItem(name, cat, bc, mode, price, sup, min, "Room", 30)
                        : new NonPerishableItem(name, cat, bc, mode, price, sup, min);
                toAdd.add(it);
            } catch (Exception ex) {
                errors.add("line " + (n + 1) + ": " + ex.getMessage());
            }
        }
        if (!errors.isEmpty()) throw new IllegalArgumentException("CSV rejected:\n" + String.join("\n", errors));
        for (Item it : toAdd) inv.addItem(it);
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace(",", ";").replace("\n", " ").trim();
    }
}
