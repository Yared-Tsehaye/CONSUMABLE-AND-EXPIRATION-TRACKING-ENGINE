package com.expiryengine.persistence;

import com.expiryengine.domain.Admin;
import com.expiryengine.domain.Cashier;
import com.expiryengine.domain.Role;
import com.expiryengine.domain.User;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Member 3 - Sagni: SHA-256 login, roles, audit. FR-10.
 * Enhancements: create/deactivate/reset-password, blocked-attempt audit,
 * last-login tracking note in audit log, permission helper.
 */
public class AuthService implements Serializable {

    private Map<String, User> users = new LinkedHashMap<String, User>();
    private List<String> auditLog = new ArrayList<String>();

    public void addUser(User u) {
        if (u == null) throw new IllegalArgumentException("User required");
        String key = u.getUserId();
        if (users.containsKey(key)) throw new IllegalArgumentException("Username already exists: " + u.getUsername());
        users.put(key, u);
        audit("ADD_USER " + u.getUsername() + " role=" + u.getRole());
    }

    public User createUser(String username, String password, Role role) {
        if (username == null || username.isBlank()) throw new IllegalArgumentException("Username required");
        if (password == null || password.length() < 6)
            throw new IllegalArgumentException("Password must be >= 6 chars");
        User u = (role == Role.ADMIN) ? new Admin(username.trim(), password) : new Cashier(username.trim(), password);
        addUser(u);
        return u;
    }

    public User authenticate(String username, String password) {
        if (username == null) { audit("LOGIN_FAIL (null user)"); return null; }
        User u = users.get(username.trim().toLowerCase());
        if (u != null && u.isActive() && u.login(password == null ? "" : password)) {
            audit("LOGIN_OK " + username.trim());
            return u;
        }
        audit("LOGIN_FAIL " + username.trim());
        return null;
    }

    public void setActive(String username, boolean active, String by) {
        User u = users.get(username.trim().toLowerCase());
        if (u == null) throw new IllegalArgumentException("Unknown user");
        u.setActive(active);
        audit(((active) ? "ENABLE_USER " : "DISABLE_USER ") + username + " by " + by);
    }

    public void resetPassword(String username, String newPassword, String by) {
        if (newPassword == null || newPassword.length() < 6)
            throw new IllegalArgumentException("Password must be >= 6 chars");
        User u = users.get(username.trim().toLowerCase());
        if (u == null) throw new IllegalArgumentException("Unknown user");
        u.setPassword(newPassword);
        audit("RESET_PW " + username + " by " + by);
    }

    public boolean can(String username, String action) {
        User u = users.get(username.trim().toLowerCase());
        return u != null && u.hasPermission(action);
    }

    public Collection<User> allUsers() { return Collections.unmodifiableCollection(users.values()); }

    public void audit(String s) {
        auditLog.add(LocalDateTime.now() + " " + s);
    }

    public List<String> getAuditLog() { return Collections.unmodifiableList(auditLog); }
}
