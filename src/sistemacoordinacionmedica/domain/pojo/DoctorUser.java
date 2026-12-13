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
public class DoctorUser extends User {
    
    private String medicalCode;
    private String specialField;
    private boolean isTutor;
    private int areaId;
    private String areaName;

    public DoctorUser() {
    }

    public DoctorUser(String medicalCode, String specialField, boolean isTutor, 
            int areaId, String areaName, int userId, String firstName, 
            String lastNameFirst, String lastNameSecond, String email, 
            LocalDate lastPasswordChange, int statusId, String status, int roleId, 
            String role) {
        super(userId, firstName, lastNameFirst, lastNameSecond, email, lastPasswordChange, statusId, status, roleId, role);
        this.medicalCode = medicalCode;
        this.specialField = specialField;
        this.isTutor = isTutor;
        this.areaId = areaId;
        this.areaName = areaName;
    }

    public String getMedicalCode() {
        return medicalCode;
    }

    public void setMedicalCode(String medicalCode) {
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

    public int getAreaId() {
        return areaId;
    }

    public void setAreaId(int areaId) {
        this.areaId = areaId;
    }

    public String getAreaName() {
        return areaName;
    }

    public void setAreaName(String areaName) {
        this.areaName = areaName;
    }
    
    
    
}
