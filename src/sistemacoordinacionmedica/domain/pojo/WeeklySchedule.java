/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain.pojo;

/**
 *
 * @author zerol
 */
public class WeeklySchedule {
    
    private int weeklyScheduleId;
    private int studentId;
    private int schoolTermId;
    private boolean status;

    public WeeklySchedule() {
    }

    public WeeklySchedule(int weeklyScheduleId, int studentId, int schoolTermId, boolean status) {
        this.weeklyScheduleId = weeklyScheduleId;
        this.studentId = studentId;
        this.schoolTermId = schoolTermId;
        this.status = status;
    }

    public int getWeeklyScheduleId() {
        return weeklyScheduleId;
    }

    public void setWeeklyScheduleId(int weeklyScheduleId) {
        this.weeklyScheduleId = weeklyScheduleId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getSchoolTermId() {
        return schoolTermId;
    }

    public void setSchoolTermId(int schoolTermId) {
        this.schoolTermId = schoolTermId;
    }

    public boolean getStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }
    
    
    
}
