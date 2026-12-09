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
public class DetailsCourse {
    private int detailCourseId;
    private int courseId;
    private String weekDay;
    private LocalTime entryTime;
    private LocalTime exitTime;

    public DetailsCourse() {
    }

    public DetailsCourse(int detailCourseId, int courseId, String weekDay, LocalTime entryTime, LocalTime exitTime) {
        this.detailCourseId = detailCourseId;
        this.courseId = courseId;
        this.weekDay = weekDay;
        this.entryTime = entryTime;
        this.exitTime = exitTime;
    }

    public int getDetailCourseId() {
        return detailCourseId;
    }

    public void setDetailCourseId(int detailCourseId) {
        this.detailCourseId = detailCourseId;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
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
