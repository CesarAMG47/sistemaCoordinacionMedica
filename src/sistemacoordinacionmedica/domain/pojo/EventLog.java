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
public class EventLog {
    
    private int eventLogId;
    private int userId;
    private int eventId;
    private String eventType;
    private String eventDescription;
    private LocalDateTime eventDateTime;
    
    public EventLog(){
        
    }

    public EventLog(int eventLogId, int userId, int eventId, String eventType, String eventDescription, LocalDateTime eventDateTime) {
        this.eventLogId = eventLogId;
        this.userId = userId;
        this.eventId = eventId;
        this.eventType = eventType;
        this.eventDescription = eventDescription;
        this.eventDateTime = eventDateTime;
    }

    public int getEventLogId() {
        return eventLogId;
    }

    public void setEventLogId(int eventLogId) {
        this.eventLogId = eventLogId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getEventDescription() {
        return eventDescription;
    }

    public void setEventDescription(String eventDescription) {
        this.eventDescription = eventDescription;
    }

    public LocalDateTime getEventDateTime() {
        return eventDateTime;
    }

    public void setEventDateTime(LocalDateTime eventDateTime) {
        this.eventDateTime = eventDateTime;
    }
    
}
