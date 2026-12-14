package com.expiryengine.persistence;
import com.expiryengine.domain.*; import com.expiryengine.service.Inventory;
import java.io.*; import java.time.LocalDate; import java.util.*;
public class CsvUtil {
    public static void exportItems(File f,Inventory inv) throws IOException{
        try(PrintWriter p=new PrintWriter(f)){ p.println("name,category,barcode,mode,price,supplierId,minStock");
            for(Item i:inv.getItems()) p.println(String.join(",",esc(i.getName()),esc(i.getCategory()),i.getBarcode(),i.getPricingMode().name(),String.valueOf(i.getUnitPrice()),i.getSupplierId()==null?"":i.getSupplierId(),String.valueOf(i.getMinStockLevel())));
        }
    }
    private static String esc(String s){ return s==null?"":s.replace(",",";"); }
}