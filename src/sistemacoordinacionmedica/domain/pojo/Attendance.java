/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain.pojo;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 *
 * @author estud
 */
public class Attendance {
    
    private int attendanceId;
    private int studentId;
    private LocalDate date;//asignar con date.now
    private LocalTime entryTime;
    private LocalTime exitTime;
    private boolean isLateEntry;//deafult 0
    private boolean active;//default 1

    public Attendance() {
    }

    public Attendance(int attendanceId, int studentId, LocalDate date, LocalTime entryTime, LocalTime exitTime, boolean isLateEntry, boolean active) {
        this.attendanceId = attendanceId;
        this.studentId = studentId;
        this.date = date;
        this.entryTime = entryTime;
        this.exitTime = exitTime;
        this.isLateEntry = isLateEntry;
        this.active = active;
    }

    public int getAttendanceId() {
        return attendanceId;
    }

    public void setAttendanceId(int attendanceId) {
        this.attendanceId = attendanceId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(LocalTime entryTime) {
        this.entryTime = entryTime;
    }

    public LocalTime getExitTime() {
        return exitTime;
    }

    public void setExitTime(LocalTime exitTime) {
        this.exitTime = exitTime;
    }

    public boolean isIsLateEntry() {
        return isLateEntry;
    }

    public void setIsLateEntry(boolean isLateEntry) {
        this.isLateEntry = isLateEntry;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    

}
