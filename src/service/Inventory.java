package com.expiryengine.service;
import com.expiryengine.domain.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.*;
// Member 2: Tsarkan - FEFO engine + expiry + alerts
public class Inventory implements Serializable {
    private List<Item> items=new ArrayList<>();
    private List<Batch> batches=new ArrayList<>();
    private int thresholdDefault=30;
    private Map<String,Integer> categoryThreshold=new HashMap<>();
    public void setThresholdDefault(int d){ if(d<0) throw new IllegalArgumentException("threshold<0"); thresholdDefault=d; }
    public int getThresholdDefault(){return thresholdDefault;}
    public void setCategoryThreshold(String cat,int d){ categoryThreshold.put(cat.toLowerCase(),d); }
    public int thresholdFor(Item it){
        if(it instanceof PerishableItem) return ((PerishableItem)it).getThresholdDays();
        Integer c=categoryThreshold.get(it.getCategory().toLowerCase());
        return c!=null?c:thresholdDefault;
    }
    public void addItem(Item it){
        for(Item x:items) if(x.getBarcode().equals(it.getBarcode())) throw new IllegalArgumentException("Duplicate barcode: "+it.getBarcode());
        items.add(it);
    }
    public void removeItem(String itemId){
        items.removeIf(i->i.getItemId().equals(itemId));
        batches.removeIf(b->b.getItemId().equals(itemId));
    }
    public void addBatch(Batch b){
        findItem(b.getItemId()).orElseThrow(()->new IllegalArgumentException("Unknown item for batch"));
        for(Batch x:batches) if(x.getBatchNo().equals(b.getBatchNo())&&x.getItemId().equals(b.getItemId()))
            throw new IllegalArgumentException("Duplicate batch no for item");
        batches.add(b);
    }
    public Optional<Item> findItem(String id){ return items.stream().filter(i->i.getItemId().equals(id)).findFirst(); }
    public Optional<Item> findByBarcode(String code){
        return items.stream().filter(i->i.getBarcode().equals(code.trim())).findFirst();
    }
    public List<Item> searchByName(String q){
        String s=q==null?"":q.toLowerCase();
        List<Item> r=new ArrayList<>();
        for(Item i:items) if(i.getName().toLowerCase().contains(s)||i.getBarcode().contains(s)) r.add(i);
        return r;
    }
    public List<Batch> getBatchesForItem(String itemId){
        List<Batch> r=new ArrayList<>();
        for(Batch b:batches) if(b.getItemId().equals(itemId)) r.add(b);
        return r;
    }
    // FEFO: earliest expiry first; FIFO (earliest mfg) tie-break
    public List<Batch> fefoSort(String itemId){
        List<Batch> r=getBatchesForItem(itemId);
        r.sort(Comparator.comparing(Batch::getExpDate).thenComparing(Batch::getMfgDate));
        return Collections.unmodifiableList(r);
    }
    public List<Batch> fefoSortAll(){
        List<Batch> r=new ArrayList<>(batches);
        r.sort(Comparator.comparing(Batch::getExpDate).thenComparing(Batch::getMfgDate));
        return r;
    }
    public ExpiryStatus checkExpiry(Batch b, LocalDate today){
        Item it=findItem(b.getItemId()).orElse(null);
        int th=it==null?thresholdDefault:thresholdFor(it);
        return b.status(today,th);
    }
    public double totalQty(String itemId){ double s=0; for(Batch b:getBatchesForItem(itemId)) s+=b.getQty(); return s; }
    public List<Item> lowStock(){
        List<Item> r=new ArrayList<>();
        for(Item i:items) if(totalQty(i.getItemId())<=i.getMinStockLevel()) r.add(i);
        return r;
    }
    public List<Batch> expiredBatches(LocalDate t){ List<Batch> r=new ArrayList<>(); for(Batch b:batches) if(checkExpiry(b,t)==ExpiryStatus.EXPIRED) r.add(b); return r; }
    public List<Batch> nearExpiryBatches(LocalDate t){ List<Batch> r=new ArrayList<>(); for(Batch b:batches) if(checkExpiry(b,t)==ExpiryStatus.NEAR_EXPIRY) r.add(b); return r; }
    public List<Item> getItems(){ return Collections.unmodifiableList(items); }
    public List<Batch> getBatches(){ return Collections.unmodifiableList(batches); }
}


