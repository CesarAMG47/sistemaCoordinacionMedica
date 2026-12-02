/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain.pojo;

import java.time.LocalDateTime;

/**
 *
 * @author zerol
 */
public class Message {
    
    private int messageId;
    private int userSenderId;
    private int userAddresseeId;
    private String matter;
    private String body;
    private LocalDateTime deliveryDateTime;
    private LocalDateTime readDateTime;
    private boolean isRead;

    public Message() {
    }

    public Message(int messageId, int userSenderId, int userAddresseeId, String matter, String body, LocalDateTime deliveryDateTime, LocalDateTime readDateTime, boolean isRead) {
        this.messageId = messageId;
        this.userSenderId = userSenderId;
        this.userAddresseeId = userAddresseeId;
        this.matter = matter;
        this.body = body;
        this.deliveryDateTime = deliveryDateTime;
        this.readDateTime = readDateTime;
        this.isRead = isRead;
    }

    public int getMessageId() {
        return messageId;
    }

    public void setMessageId(int messageId) {
        this.messageId = messageId;
    }

    public int getUserSenderId() {
        return userSenderId;
    }

    public void setUserSenderId(int userSenderId) {
        this.userSenderId = userSenderId;
    }

    public int getUserAddresseeId() {
        return userAddresseeId;
    }

    public void setUserAddresseeId(int userAddresseeId) {
        this.userAddresseeId = userAddresseeId;
    }

    public String getMatter() {
        return matter;
    }

    public void setMatter(String matter) {
        this.matter = matter;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public LocalDateTime getDeliveryDateTime() {
        return deliveryDateTime;
    }

    public void setDeliveryDateTime(LocalDateTime deliveryDateTime) {
        this.deliveryDateTime = deliveryDateTime;
    }

    public LocalDateTime getReadDateTime() {
        return readDateTime;
    }

    public void setReadDateTime(LocalDateTime readDateTime) {
        this.readDateTime = readDateTime;
    }

    public boolean isIsRead() {
        return isRead;
    }

    public void setIsRead(boolean isRead) {
        this.isRead = isRead;
    }
    
    
    
}
