package com.expiryengine.domain;
import java.io.Serializable; import java.time.LocalDateTime; import java.util.*;
public class Sale implements Serializable {
    private String saleId,cashierId; private LocalDateTime date; private List<SaleLine> lines=new ArrayList<>();
    private boolean blocked; private String blockReason;
    public Sale(String cashierId){ this.saleId="SL"+UUID.randomUUID().toString().substring(0,6).toUpperCase(); this.cashierId=cashierId; this.date=LocalDateTime.now(); }
    public void addLine(SaleLine l){ lines.add(l); }
    public double total(){ double s=0; for(SaleLine l:lines) s+=l.getLineTotal(); return Math.round(s*100.0)/100.0; }
    public boolean isBlocked(){ return blocked; } public void setBlocked(boolean b,String r){ this.blocked=b; this.blockReason=r; }
    public String getBlockReason(){return blockReason;} public List<SaleLine> getLines(){return lines;}
    public String getSaleId(){return saleId;} public String getCashierId(){return cashierId;} public LocalDateTime getDate(){return date;}
    public void commit(){ if(blocked) throw new IllegalStateException("Blocked sale cannot commit: "+blockReason); }
}






