/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain.pojo;

import java.time.LocalDate;

/**
 *
 * @author zerol
 */
public class CourseInscription {
    
    private int courseInscriptionId;
    private int studentId;
    private int courseId;
    private LocalDate inscriptionDate;
    private String status;

    public CourseInscription() {
    }

    public CourseInscription(int courseInscriptionId, int studentId, int courseId, LocalDate inscriptionDate, String status) {
        this.courseInscriptionId = courseInscriptionId;
        this.studentId = studentId;
        this.courseId = courseId;
        this.inscriptionDate = inscriptionDate;
        this.status = status;
    }

    public int getCourseInscriptionId() {
        return courseInscriptionId;
    }

    public void setCourseInscriptionId(int courseInscriptionId) {
        this.courseInscriptionId = courseInscriptionId;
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

    public LocalDate getInscriptionDate() {
        return inscriptionDate;
    }

    public void setInscriptionDate(LocalDate inscriptionDate) {
        this.inscriptionDate = inscriptionDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    
    
    
}
