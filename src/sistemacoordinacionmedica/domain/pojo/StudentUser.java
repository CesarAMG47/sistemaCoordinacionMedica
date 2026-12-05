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
public class StudentUser extends User{
    
    private int studentId;
    private String studentCode;
    private LocalDate entryDate;
    private int areaId;

    public StudentUser() {
    }

    public StudentUser(int studentId, String studentCode, LocalDate entryDate, int areaId) {
        this.studentId = studentId;
        this.studentCode = studentCode;
        this.entryDate = entryDate;
        this.areaId = areaId;
    }

    public StudentUser(int studentId, String studentCode, LocalDate entryDate, int areaId, 
            int userId, String firstName, String lastNameFirst, String lastNameSecond, 
            String email, LocalDate lastPasswordChange, int statusId, String status, 
            int roleId, String role) {
        super(userId, firstName, lastNameFirst, lastNameSecond, email, 
                lastPasswordChange, statusId, status, roleId, role);
        this.studentId = studentId;
        this.studentCode = studentCode;
        this.entryDate = entryDate;
        this.areaId = areaId;
    }

    

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getStudentCode() {
        return studentCode;
    }

    public void setStudentCode(String studentCode) {
        this.studentCode = studentCode;
    }

    public LocalDate getEntryDate() {
        return entryDate;
    }

    public void setEntryDate(LocalDate entryDate) {
        this.entryDate = entryDate;
    }

    public int getAreaId() {
        return areaId;
    }

    public void setAreaId(int areaId) {
        this.areaId = areaId;
    }
    
    
    
}
