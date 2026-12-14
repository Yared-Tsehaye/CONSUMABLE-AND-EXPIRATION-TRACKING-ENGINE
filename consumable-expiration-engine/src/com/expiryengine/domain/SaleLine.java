package com.expiryengine.domain;
import java.io.Serializable;
public class SaleLine implements Serializable {
    private String itemId,batchNo,itemName; private double qty,lineTotal;
    public SaleLine(String itemId,String batchNo,String itemName,double qty,double lineTotal){
        this.itemId=itemId; this.batchNo=batchNo; this.itemName=itemName; this.qty=qty; this.lineTotal=lineTotal;
    }
    public String getItemId(){return itemId;} public String getBatchNo(){return batchNo;}
    public String getItemName(){return itemName;} public double getQty(){return qty;} public double getLineTotal(){return lineTotal;}
}


