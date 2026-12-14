package com.expiryengine.persistence;
import com.expiryengine.domain.*; import com.expiryengine.service.Inventory;
import java.io.*; import java.util.*;
public class DataStore implements Serializable {
    private Inventory inventory=new Inventory();
    private AuthService auth=new AuthService();
    private List<Supplier> suppliers=new ArrayList<>();
    private List<Sale> sales=new ArrayList<>();
    private List<Alert> alerts=new ArrayList<>();
    public Inventory getInventory(){return inventory;} public AuthService getAuth(){return auth;}
    public List<Supplier> getSuppliers(){return suppliers;} public List<Sale> getSales(){return sales;}
    public List<Alert> getAlerts(){return alerts;}
    public void refreshAlerts(){
        alerts.clear(); java.time.LocalDate t=java.time.LocalDate.now();
        for(Batch b:inventory.getBatches()){
            ExpiryStatus st=inventory.checkExpiry(b,t);
            String iname=inventory.findItem(b.getItemId()).map(Item::getName).orElse("?");
            if(st==ExpiryStatus.EXPIRED) alerts.add(new Alert(b.getBatchNo(),iname,Alert.Level.EXPIRED,"EXPIRED - quarantine "+b.getBatchNo()));
            else if(st==ExpiryStatus.NEAR_EXPIRY) alerts.add(new Alert(b.getBatchNo(),iname,Alert.Level.NEAR_EXPIRY,"Near-expiry ("+b.daysToExpiry(t)+" days) "+b.getBatchNo()));
        }
        for(Item i:inventory.lowStock()) alerts.add(new Alert("-",i.getName(),Alert.Level.LOW_STOCK,"Low stock: "+i.getName()+" qty="+inventory.totalQty(i.getItemId())));
    }
    public void save(File f) throws IOException{
        File tmp=new File(f.getAbsolutePath()+".tmp");
        try(ObjectOutputStream o=new ObjectOutputStream(new FileOutputStream(tmp))){ o.writeObject(this); }
        if(!tmp.renameTo(f)){ java.nio.file.Files.move(tmp.toPath(),f.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING); }
    }
    public static DataStore load(File f) throws Exception{
        if(!f.exists()) return new DataStore();
        try(ObjectInputStream o=new ObjectInputStream(new FileInputStream(f))){ return (DataStore)o.readObject(); }
    }
}