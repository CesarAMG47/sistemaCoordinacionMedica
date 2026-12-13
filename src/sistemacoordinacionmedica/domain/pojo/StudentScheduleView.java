/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain.pojo;

import java.time.LocalTime;

/**
 *
 * @author zerol
 */
public class StudentScheduleView {
    
    private String subjectName;
    private String weekDay;
    private LocalTime entryTime;
    private LocalTime exitTime;

    public StudentScheduleView() {
    }

    public StudentScheduleView(String subjectName, String weekDay, LocalTime entryTime, LocalTime exitTime) {
        this.subjectName = subjectName;
        this.weekDay = weekDay;
        this.entryTime = entryTime;
        this.exitTime = exitTime;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public String getWeekDay() {
        return weekDay;
    }

    public void setWeekDay(String weekDay) {
        this.weekDay = weekDay;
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
    
    
    
}
