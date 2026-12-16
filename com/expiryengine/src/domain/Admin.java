package com.expiryengine.domain;
public class Admin extends User {
    public Admin(String u,String p){ super(u,p,Role.ADMIN); }
    public Admin(String id,String u,String p){ super(id,u,p,Role.ADMIN); }
    @Override public boolean hasPermission(String a){ return true; }
}