package com.expiryengine.domain;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
public class Batch implements Expirable, Serializable {
    private String batchNo, itemId, location, storageNote;
    private LocalDate mfgDate, expDate; private double qty;
    public Batch(String batchNo,String itemId,LocalDate mfg,LocalDate exp,double qty,String location){
        if(batchNo==null||batchNo.isBlank()) throw new IllegalArgumentException("Batch no required");
        if(mfg==null||exp==null) throw new IllegalArgumentException("Dates required");
        if(!mfg.isBefore(exp)) throw new IllegalArgumentException("Mfg date must be before exp date");
        if(qty<=0) throw new IllegalArgumentException("Quantity must be >0");
        this.batchNo=batchNo.trim(); this.itemId=itemId; this.mfgDate=mfg; this.expDate=exp;
        this.qty=qty; this.location=location==null?"Shelf":location;
    }
    @Override public long daysToExpiry(LocalDate today){ return ChronoUnit.DAYS.between(today,expDate); }
    @Override public ExpiryStatus status(LocalDate today,int threshold){
        long d=daysToExpiry(today);
        if(d<=0) return ExpiryStatus.EXPIRED;
        if(d<=threshold) return ExpiryStatus.NEAR_EXPIRY;
        return ExpiryStatus.SAFE;
    }
    public void adjustQty(double delta){
        double nq=this.qty+delta;
        if(nq<0) throw new IllegalArgumentException("Insufficient stock in batch "+batchNo);
        this.qty=Math.round(nq*1000.0)/1000.0;
    }
    public String getBatchNo(){return batchNo;} public String getItemId(){return itemId;}
    public LocalDate getMfgDate(){return mfgDate;} public LocalDate getExpDate(){return expDate;}
    public double getQty(){return qty;} public String getLocation(){return location;}
    public void setLocation(String l){ this.location=l; }
    @Override public String toString(){ return batchNo+" exp:"+expDate+" qty:"+qty; }
}
