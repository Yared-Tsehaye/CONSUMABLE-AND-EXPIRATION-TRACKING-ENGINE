package com.expiryengine.domain;

import java.io.Serializable;
import java.util.UUID;


public class Supplier implements Serializable {

    private String supplierId;
    private String name;
    private String phone;
    private String email;
    private String address;
    private int leadTimeDays;
    private boolean active;

    public Supplier(String name, String phone, int lead) {
        this(name, phone, "", "", lead);
    }

    public Supplier(String name, String phone, String email, String address, int lead) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Supplier name required");
        if (lead < 0) throw new IllegalArgumentException("Lead time cannot be negative");
        this.supplierId = "S" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        this.name = name.trim();
        this.phone = (phone == null) ? "" : phone.trim();
        this.email = (email == null) ? "" : email.trim();
        this.address = (address == null) ? "" : address.trim();
        this.leadTimeDays = lead;
        this.active = true;
    }

    public String supply() { return "Order from " + name + " (" + phone + ")"; }

    public java.time.LocalDate leadTime(java.time.LocalDate from) {
        if (from == null) from = java.time.LocalDate.now();
        return from.plusDays(leadTimeDays);
    }

    public String getSupplierId() { return supplierId; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
    public int getLeadTimeDays() { return leadTimeDays; }
    public boolean isActive() { return active; }

    public void setName(String n) {
        if (n == null || n.isBlank()) throw new IllegalArgumentException("Supplier name required");
        this.name = n.trim();
    }
    public void setPhone(String p) { this.phone = (p == null) ? "" : p.trim(); }
    public void setEmail(String e) { this.email = (e == null) ? "" : e.trim(); }
    public void setAddress(String a) { this.address = (a == null) ? "" : a.trim(); }
    public void setLeadTimeDays(int d) {
        if (d < 0) throw new IllegalArgumentException("Lead time cannot be negative");
        this.leadTimeDays = d;
    }
    public void setActive(boolean a) { this.active = a; }

    @Override
    public String toString() { return name + " [" + supplierId + "]"; }
}
