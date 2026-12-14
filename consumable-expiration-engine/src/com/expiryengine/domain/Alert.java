package com.expiryengine.domain;
import java.io.Serializable; import java.time.LocalDateTime; import java.util.UUID;
public class Alert implements Serializable {
    public enum Level { SAFE, NEAR_EXPIRY, EXPIRED, LOW_STOCK }
    private String alertId,batchRef,itemName,message,ackReason;
    private Level level; private LocalDateTime raisedAt; private boolean ack;
    public Alert(String batchRef,String itemName,Level level,String message){
        this.alertId=UUID.randomUUID().toString().substring(0,8);
        this.batchRef=batchRef; this.itemName=itemName; this.level=level;
        this.message=message; this.raisedAt=LocalDateTime.now(); this.ack=false;
    }
    public void raise(){ this.raisedAt=LocalDateTime.now(); this.ack=false; }
    public void acknowledge(String reason){ this.ack=true; this.ackReason=reason; }
    public String getAlertId(){return alertId;} public String getBatchRef(){return batchRef;}
    public String getItemName(){return itemName;} public Level getLevel(){return level;}
    public String getMessage(){return message;} public boolean isAck(){return ack;}
    public LocalDateTime getRaisedAt(){return raisedAt;} public String getAckReason(){return ackReason;}
}


