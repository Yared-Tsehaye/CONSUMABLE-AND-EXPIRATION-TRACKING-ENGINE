package com.expiryengine.domain;
import java.io.Serializable; import java.security.MessageDigest;
public abstract class User implements Serializable {
    protected String userId,username,passwordHash; protected Role role; protected boolean active=true;
    protected User(String username,String rawPassword,Role role){
        this(username,username,rawPassword,role);
    }
    protected User(String userId,String username,String rawPassword,Role role){
        if(username==null||username.isBlank()) throw new IllegalArgumentException("username required");
        this.userId=(userId==null||userId.isBlank())?username.trim().toLowerCase():userId.trim().toLowerCase();
        this.username=username.trim();
        this.passwordHash=hash(rawPassword); this.role=role;
    }
    public static String hash(String raw){
        try{ MessageDigest md=MessageDigest.getInstance("SHA-256");
            byte[] b=md.digest(raw.getBytes("UTF-8")); StringBuilder sb=new StringBuilder();
            for(byte x:b) sb.append(String.format("%02x",x)); return sb.toString();
        }catch(Exception e){ throw new RuntimeException(e); }
    }
    public boolean login(String raw){ return active && passwordHash.equals(hash(raw)); }
    public abstract boolean hasPermission(String action);
    public String getUserId(){return userId;} public String getUsername(){return username;}
    public Role getRole(){return role;} public boolean isActive(){return active;} public void setActive(boolean a){active=a;}
    public void setPassword(String raw){ this.passwordHash=hash(raw); }
}