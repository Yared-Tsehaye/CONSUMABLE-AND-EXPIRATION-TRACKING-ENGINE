package com.expiryengine.persistence;
import com.expiryengine.domain.*;
import java.io.Serializable; import java.util.*;
public class AuthService implements Serializable {
    private Map<String,User> users=new LinkedHashMap<>();
    private List<String> auditLog=new ArrayList<>();
    public void addUser(User u){ users.put(u.getUserId(),u); audit("ADD_USER "+u.getUsername()); }
    public User authenticate(String username,String password){
        User u=users.get(username.trim().toLowerCase());
        if(u!=null&&u.login(password)){ audit("LOGIN_OK "+username); return u; }
        audit("LOGIN_FAIL "+username); return null;
    }
    public Collection<User> allUsers(){ return Collections.unmodifiableCollection(users.values()); }
    public void audit(String s){ auditLog.add(java.time.LocalDateTime.now()+" "+s); }
    public List<String> getAuditLog(){ return Collections.unmodifiableList(auditLog); }
}