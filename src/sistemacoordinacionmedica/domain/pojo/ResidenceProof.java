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
public class ResidenceProof {
    
    private int residenceProofId;
    private boolean status;
    private String observationStatus;
    private int validatedById;
    private LocalDate validationDate;
    private int studentId;
    private int courseId;
    private int officialLetterId;

    public ResidenceProof() {
    }

    public ResidenceProof(int residenceProofId, boolean status, String observationStatus, int validatedById, LocalDate validationDate, int studentId, int courseId, int officialLetterId) {
        this.residenceProofId = residenceProofId;
        this.status = status;
        this.observationStatus = observationStatus;
        this.validatedById = validatedById;
        this.validationDate = validationDate;
        this.studentId = studentId;
        this.courseId = courseId;
        this.officialLetterId = officialLetterId;
    }

    public int getResidenceProofId() {
        return residenceProofId;
    }

    public void setResidenceProofId(int residenceProofId) {
        this.residenceProofId = residenceProofId;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public String getObservationStatus() {
        return observationStatus;
    }

    public void setObservationStatus(String observationStatus) {
        this.observationStatus = observationStatus;
    }

    public int getValidatedById() {
        return validatedById;
    }

    public void setValidatedById(int validatedById) {
        this.validatedById = validatedById;
    }

    public LocalDate getValidationDate() {
        return validationDate;
    }

    public void setValidationDate(LocalDate validationDate) {
        this.validationDate = validationDate;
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

    public int getOfficialLetterId() {
        return officialLetterId;
    }

    public void setOfficialLetterId(int officialLetterId) {
        this.officialLetterId = officialLetterId;
    }
    
    
    
}
