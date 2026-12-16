package com.expiryengine.domain;
public class PerishableItem extends Item implements Expirable {
    private String storageTemp; private int thresholdDays;
    public PerishableItem(String name,String category,String barcode,PricingMode mode,double unitPrice,String supplierId,double minStock,String storageTemp,int thresholdDays){
        super(name,category,barcode,mode,unitPrice,supplierId,minStock);
        this.storageTemp=storageTemp==null?"Room":storageTemp;
        this.thresholdDays=thresholdDays<=0?30:thresholdDays;
    }
    public boolean isExpired(java.time.LocalDate exp, java.time.LocalDate today){ return !exp.isAfter(today); }
    @Override public long daysToExpiry(java.time.LocalDate today){ return Long.MAX_VALUE; } // item-level: see Batch
    @Override public ExpiryStatus status(java.time.LocalDate today,int t){ return ExpiryStatus.SAFE; }
    @Override public double calculatePrice(double q){
        if(q<=0) throw new IllegalArgumentException("Quantity must be >0");
        return round2(unitPrice*q);
    }
    public int getThresholdDays(){return thresholdDays;} public void setThresholdDays(int t){ if(t<0) throw new IllegalArgumentException("threshold<0"); this.thresholdDays=t; }
    public String getStorageTemp(){return storageTemp;} public void setStorageTemp(String s){ this.storageTemp=s; }
}
