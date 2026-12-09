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
public class CourseSchedule {
    
    // POJO compuesto para la consulta de cursos registrados en el sistema
    
    // --- Curso ---
    private int courseId;
    private String code;
    private int capacity;
    private boolean active;
    private int periodId;
    private int subjectId;

    // --- Materia ---
    private String subjectName;
    private String subjectDescription;

    // --- Periodo ---
    private String periodName;

    // --- DetalleHorarioCurso ---
    private int scheduleDetailId;
    private String weekDay;
    private LocalTime entryTime;
    private LocalTime exitTime;

    public CourseSchedule() {
    }

    public CourseSchedule(int courseId, String code, int capacity, boolean active, int periodId, int subjectId, String subjectName, String subjectDescription, String periodName, int scheduleDetailId, String weekDay, LocalTime entryTime, LocalTime exitTime) {
        this.courseId = courseId;
        this.code = code;
        this.capacity = capacity;
        this.active = active;
        this.periodId = periodId;
        this.subjectId = subjectId;
        this.subjectName = subjectName;
        this.subjectDescription = subjectDescription;
        this.periodName = periodName;
        this.scheduleDetailId = scheduleDetailId;
        this.weekDay = weekDay;
        this.entryTime = entryTime;
        this.exitTime = exitTime;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getPeriodId() {
        return periodId;
    }

    public void setPeriodId(int periodId) {
        this.periodId = periodId;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public String getSubjectDescription() {
        return subjectDescription;
    }

    public void setSubjectDescription(String subjectDescription) {
        this.subjectDescription = subjectDescription;
    }

    public String getPeriodName() {
        return periodName;
    }

    public void setPeriodName(String periodName) {
        this.periodName = periodName;
    }

    public int getScheduleDetailId() {
        return scheduleDetailId;
    }

    public void setScheduleDetailId(int scheduleDetailId) {
        this.scheduleDetailId = scheduleDetailId;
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
