package com.expiryengine.persistence;
import com.expiryengine.domain.*; import com.expiryengine.service.Inventory;
import java.io.*; import java.time.LocalDate; import java.util.*;
public class CsvUtil {
    public static void exportItems(File f,Inventory inv) throws IOException{
        try(PrintWriter p=new PrintWriter(f)){ p.println("name,category,barcode,mode,price,supplierId,minStock");
            for(Item i:inv.getItems()) p.println(String.join(",",esc(i.getName()),esc(i.getCategory()),i.getBarcode(),i.getPricingMode().name(),String.valueOf(i.getUnitPrice()),i.getSupplierId()==null?"":i.getSupplierId(),String.valueOf(i.getMinStockLevel())));
        }
    }
    public static void exportBatches(File f,Inventory inv) throws IOException{
        try(PrintWriter p=new PrintWriter(f)){ p.println("batchNo,itemBarcode,mfg,exp,qty,location");
            for(Batch b:inv.getBatches()){ Item it=inv.findItem(b.getItemId()).orElse(null); if(it==null) continue;
                p.println(String.join(",",b.getBatchNo(),it.getBarcode(),b.getMfgDate().toString(),b.getExpDate().toString(),String.valueOf(b.getQty()),esc(b.getLocation())));
            }
        }
    }
    private static String esc(String s){ return s==null?"":s.replace(",",";"); }
}