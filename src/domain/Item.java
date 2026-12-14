package com.expiryengine.domain;
import java.io.Serializable;
import java.util.UUID;
public abstract class Item implements PricedItem, Serializable {
    protected String itemId, name, category, barcode, supplierId;
    protected PricingMode pricingMode;
    protected double unitPrice, minStockLevel;
    protected Item(String name,String category,String barcode,PricingMode mode,double unitPrice,String supplierId,double minStock){
        if(name==null||name.isBlank()) throw new IllegalArgumentException("Item name required");
        if(barcode==null||barcode.length()<4) throw new IllegalArgumentException("Barcode must be >=4 chars");
        if(unitPrice<0) throw new IllegalArgumentException("Price cannot be negative");
        this.itemId=UUID.randomUUID().toString().substring(0,8);
        this.name=name.trim(); this.category=category==null?"General":category.trim();
        this.barcode=barcode.trim(); this.pricingMode=mode;
        this.unitPrice=Math.round(unitPrice*100.0)/100.0;
        this.supplierId=supplierId; this.minStockLevel=minStock;
    public String getDetails(){ return name+" ["+barcode+"] "+category+" "+pricingMode+" @"+unitPrice; }
    @Override public abstract double calculatePrice(double quantity);
    protected double round2(double v){ return Math.round(v*100.0)/100.0; }
    public String getItemId(){return itemId;} public String getName(){return name;}
    public String getCategory(){return category;} public String getBarcode(){return barcode;}
    public PricingMode getPricingMode(){return pricingMode;} public double getUnitPrice(){return unitPrice;}
    public String getSupplierId(){return supplierId;} public double getMinStockLevel(){return minStockLevel;}
    public void setName(String n){ if(n==null||n.isBlank()) throw new IllegalArgumentException("Name required"); this.name=n.trim(); }
    public void setUnitPrice(double p){ if(p<0) throw new IllegalArgumentException("Price<0"); this.unitPrice=round2(p); }
    public void setMinStockLevel(double m){ this.minStockLevel=m; }
    public void setCategory(String c){ this.category=c; } public void setSupplierId(String s){ this.supplierId=s; }
}
