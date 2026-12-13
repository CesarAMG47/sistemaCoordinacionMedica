/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain.pojo;

import java.time.LocalDate;

/**
 *
 * @author estud
 */
public class ScheduleIncident {
    
    private int incidentId; 
    private int studentId; 
    private String subject; 
    private String body; 
    private String incidentType; 
    private LocalDate dateDone; 
    private int attendanceId; 
    private boolean active;

    public ScheduleIncident() {
    }

    public ScheduleIncident(int incidentId, int studentId, String subject, String body, String incidentType, LocalDate dateDone, int attendanceId, boolean active) {
        this.incidentId = incidentId;
        this.studentId = studentId;
        this.subject = subject;
        this.body = body;
        this.incidentType = incidentType;
        this.dateDone = dateDone;
        this.attendanceId = attendanceId;
        this.active = active;
    }

    public int getIncidentId() {
        return incidentId;
    }

    public void setIncidentId(int incidentId) {
        this.incidentId = incidentId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getIncidentType() {
        return incidentType;
    }

    public void setIncidentType(String incidentType) {
        this.incidentType = incidentType;
    }

    public LocalDate getDateDone() {
        return dateDone;
    }

    public void setDateDone(LocalDate dateDone) {
        this.dateDone = dateDone;
    }

    public int getAttendanceId() {
        return attendanceId;
    }

    public void setAttendanceId(int attendanceId) {
        this.attendanceId = attendanceId;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    
}
