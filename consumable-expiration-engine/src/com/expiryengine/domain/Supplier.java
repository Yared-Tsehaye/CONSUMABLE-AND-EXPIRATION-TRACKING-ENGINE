package com.expiryengine.domain;
import java.io.Serializable; import java.util.UUID;
public class Supplier implements Serializable {
    private String supplierId,name,phone; private int leadTimeDays;
    public Supplier(String name,String phone,int lead){ 
        if(name==null||name.isBlank()) throw new IllegalArgumentException("Supplier name required");
        this.supplierId="S"+UUID.randomUUID().toString().substring(0,5).toUpperCase();
        this.name=name.trim(); this.phone=phone==null?"":phone; this.leadTimeDays=lead;
    }
    public String supply(){ return "Order from "+name+" ("+phone+")"; }
    public java.time.LocalDate leadTime(java.time.LocalDate from){ return from.plusDays(leadTimeDays); }
    public String getSupplierId(){return supplierId;} public String getName(){return name;}
    public String getPhone(){return phone;} public int getLeadTimeDays(){return leadTimeDays;}
    @Override public String toString(){ return name+" ["+supplierId+"]"; }
}

