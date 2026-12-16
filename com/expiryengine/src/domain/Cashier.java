package com.expiryengine.domain;
public class Cashier extends User {
    public Cashier(String u,String p){ super(u,p,Role.CASHIER); }
    public Cashier(String id,String u,String p){ super(id,u,p,Role.CASHIER); }
    @Override public boolean hasPermission(String a){
        if(a==null) return false;
        String s=a.toLowerCase();
        if(s.contains("user")||s.contains("threshold")||s.contains("delete_item")||s.contains("report_config")) return false;
        return true;
    }
}