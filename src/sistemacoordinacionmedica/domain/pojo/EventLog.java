/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain.pojo;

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
    private String logDescription;
    private String eventDateTime;
    
    public EventLog(){
        
    }

    public EventLog(int eventLogId, int userId, int eventId, String eventType, String eventDescription, String logDescription, String eventDateTime) {
        this.eventLogId = eventLogId;
        this.userId = userId;
        this.eventId = eventId;
        this.eventType = eventType;
        this.eventDescription = eventDescription;
        this.logDescription = logDescription;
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

    public String getLogDescription() {
        return logDescription;
    }

    public void setLogDescription(String logDescription) {
        this.logDescription = logDescription;
    }

    public String getEventDateTime() {
        return eventDateTime;
    }

    public void setEventDateTime(String eventDateTime) {
        this.eventDateTime = eventDateTime;
    }
    
    
    
}
