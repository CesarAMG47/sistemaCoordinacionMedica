/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain.pojo;

/**
 *
 * @author zerol
 */
public class AdministrativeStaffUser {
    
    private String staffCode;
    private boolean isCoordinator;

    public AdministrativeStaffUser() {
    }

    public AdministrativeStaffUser(String staffCode, boolean isCoordinator) {
        this.staffCode = staffCode;
        this.isCoordinator = isCoordinator;
    }

    public String getStaffCode() {
        return staffCode;
    }

    public void setStaffCode(String staffCode) {
        this.staffCode = staffCode;
    }

    public boolean isIsCoordinator() {
        return isCoordinator;
    }

    public void setIsCoordinator(boolean isCoordinator) {
        this.isCoordinator = isCoordinator;
    }
    
    
    
}
