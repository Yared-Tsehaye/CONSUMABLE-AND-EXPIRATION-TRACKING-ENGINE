package com.expiryengine.persistence;
import com.expiryengine.domain.*; import com.expiryengine.service.Inventory;
import java.io.*; import java.util.*;
public class DataStore implements Serializable {
    private Inventory inventory=new Inventory();
    private AuthService auth=new AuthService();
    private List<Supplier> suppliers=new ArrayList<>();
    private List<Sale> sales=new ArrayList<>();
    private List<Alert> alerts=new ArrayList<>();
    public Inventory getInventory(){return inventory;} public AuthService getAuth(){return auth;}
    public List<Supplier> getSuppliers(){return suppliers;} public List<Sale> getSales(){return sales;}
    public List<Alert> getAlerts(){return alerts;}
}