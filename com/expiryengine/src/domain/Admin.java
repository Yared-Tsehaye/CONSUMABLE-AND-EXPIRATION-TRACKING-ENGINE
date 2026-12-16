package com.expiryengine.domain;
public class Admin extends User {
    public Admin(String u,String p){ super(u,p,Role.ADMIN); }
    @Override public boolean hasPermission(String a){ return true; }
}
