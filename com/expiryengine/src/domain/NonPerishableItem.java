package com.expiryengine.domain;
public class NonPerishableItem extends Item {
    public NonPerishableItem(String n,String c,String b,PricingMode m,double p,String s,double min){ super(n,c,b,m,p,s,min); }
    @Override public double calculatePrice(double q){
        if(q<=0) throw new IllegalArgumentException("Quantity must be >0");
        if(pricingMode==PricingMode.UNIT && q!=(long)q) throw new IllegalArgumentException("Unit goods need integer qty");
        return round2(getUnitPrice()*q);
    }
}
