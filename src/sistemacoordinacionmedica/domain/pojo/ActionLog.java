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
public class ActionLog {
    
    private int logId;
    private int userId;
    private int eventId;
    private LocalDateTime dateTimeLog;

    public ActionLog() {
    }

    public ActionLog(int logId, int userId, int eventId, LocalDateTime dateTimeLog) {
        this.logId = logId;
        this.userId = userId;
        this.eventId = eventId;
        this.dateTimeLog = dateTimeLog;
    }

    public int getLogId() {
        return logId;
    }

    public void setLogId(int logId) {
        this.logId = logId;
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

    public LocalDateTime getDateTimeLog() {
        return dateTimeLog;
    }

    public void setDateTimeLog(LocalDateTime dateTimeLog) {
        this.dateTimeLog = dateTimeLog;
    }
    
}
