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
public class MedicalUser extends User {
    
    private int medicalCode;
    private String specialField;
    private boolean isTutor;

    public MedicalUser() {
    }

    public MedicalUser(int medicalCode, String specialField, boolean isTutor, 
            int userId, String firstName, String lastNameFirst, 
            String lastNameSecond, String email, LocalDate lastPasswordChange, 
            int statusId, String status, int roleId, String role) {
        super(userId, firstName, lastNameFirst, lastNameSecond, email, lastPasswordChange, statusId, status, roleId, role);
        this.medicalCode = medicalCode;
        this.specialField = specialField;
        this.isTutor = isTutor;
    }

    public int getMedicalCode() {
        return medicalCode;
    }

    public void setMedicalCode(int medicalCode) {
        this.medicalCode = medicalCode;
    }

    public String getSpecialField() {
        return specialField;
    }

    public void setSpecialField(String specialField) {
        this.specialField = specialField;
    }

    public boolean isIsTutor() {
        return isTutor;
    }

    public void setIsTutor(boolean isTutor) {
        this.isTutor = isTutor;
    }
    
    
    
}
