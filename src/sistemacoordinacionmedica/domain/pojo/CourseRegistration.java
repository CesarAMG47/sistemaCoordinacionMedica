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
public class CourseRegistration {
    
    private int courseRegistrationId; 
    private int studentId; 
    private int courseId; 
    private LocalDate registrationDate; 
    private boolean active;
    

    public CourseRegistration() {
    }

    public CourseRegistration(int courseRegistrationId, int studentId, int courseId, LocalDate registrationDate, boolean active) {
        this.courseRegistrationId = courseRegistrationId;
        this.studentId = studentId;
        this.courseId = courseId;
        this.registrationDate = registrationDate;
        this.active = active;
    }

    public int getCourseRegistrationId() {
        return courseRegistrationId;
    }

    public void setCourseRegistrationId(int courseRegistrationId) {
        this.courseRegistrationId = courseRegistrationId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void setState(String estado) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    
}
