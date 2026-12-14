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
    // import validates ALL rows first; rejects whole file on any error
    public static void importBatches(File f,Inventory inv) throws Exception{
        List<String> lines=java.nio.file.Files.readAllLines(f.toPath());
        List<Batch> toAdd=new ArrayList<>(); List<String> errors=new ArrayList<>();
        Map<String,Item> byBarcode=new HashMap<>(); for(Item i:inv.getItems()) byBarcode.put(i.getBarcode(),i);
        for(int n=1;n<lines.size();n++){ String ln=lines.get(n); if(ln.isBlank()) continue;
            try{ String[] c=ln.split(",",-1);
                String bno=c[0].trim(); Item it=byBarcode.get(c[1].trim());
                if(it==null) throw new IllegalArgumentException("unknown barcode "+c[1]);
                LocalDate m=LocalDate.parse(c[2].trim()), e=LocalDate.parse(c[3].trim());
                double q=Double.parseDouble(c[4].trim());
                toAdd.add(new Batch(bno,it.getItemId(),m,e,q,c.length>5?c[5]:"Shelf"));
            }catch(Exception ex){ errors.add("line "+(n+1)+": "+ex.getMessage()); }
        }
        if(!errors.isEmpty()) throw new IllegalArgumentException("CSV rejected:\n"+String.join("\n",errors));
        for(Batch b:toAdd) inv.addBatch(b);
    }
    private static String esc(String s){ return s==null?"":s.replace(",",";"); }
}