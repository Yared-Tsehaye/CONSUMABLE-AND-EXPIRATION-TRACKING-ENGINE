package com.expiryengine.persistence;
import com.expiryengine.domain.*;
import java.io.Serializable; import java.util.*;
public class AuthService implements Serializable {
    private Map<String,User> users=new LinkedHashMap<>();
    private List<String> auditLog=new ArrayList<>();
    public void addUser(User u){ users.put(u.getUserId(),u); audit("ADD_USER "+u.getUsername()); }
    public void audit(String s){ auditLog.add(java.time.LocalDateTime.now()+" "+s); }
}