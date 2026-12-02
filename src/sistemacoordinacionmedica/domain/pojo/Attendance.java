/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain.pojo;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 *
 * @author zerol
 */
public class Attendance {
    
    private int attendanceId;
    private int studentId;
    private LocalDate date;
    private LocalTime entryTime;
    private LocalTime exitTime;
    private boolean isUntimely;

    public Attendance() {
    }

    public Attendance(int attendanceId, int studentId, LocalDate date, LocalTime entryTime, LocalTime exitTime, boolean isUntimely) {
        this.attendanceId = attendanceId;
        this.studentId = studentId;
        this.date = date;
        this.entryTime = entryTime;
        this.exitTime = exitTime;
        this.isUntimely = isUntimely;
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

    public boolean isIsUntimely() {
        return isUntimely;
    }

    public void setIsUntimely(boolean isUntimely) {
        this.isUntimely = isUntimely;
    }
    
    
    
}
