/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain.pojo;

/**
 *
 * @author zerol
 */
public class StudentUser {
    
    private int studentId;
    private String studentCode;
    private String entryDate;
    private int areaId;

    public StudentUser() {
    }

    public StudentUser(int studentId, String studentCode, String entryDate, int areaId) {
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

    public String getEntryDate() {
        return entryDate;
    }

    public void setEntryDate(String entryDate) {
        this.entryDate = entryDate;
    }

    public int getAreaId() {
        return areaId;
    }

    public void setAreaId(int areaId) {
        this.areaId = areaId;
    }
    
    
    
}
