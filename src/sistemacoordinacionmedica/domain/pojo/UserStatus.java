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
public class UserStatus {
    
    private int statusId;
    private String status;
    private LocalDate lastPasswordChange;
    private boolean passwordExpired;
    
    public UserStatus(){
        
    }

    public UserStatus(int statusId, String status, LocalDate lastPasswordChange, boolean passwordExpired) {
        this.statusId = statusId;
        this.status = status;
        this.lastPasswordChange = lastPasswordChange;
        this.passwordExpired = passwordExpired;
    }

    public int getStatusId() {
        return statusId;
    }

    public void setStatusId(int statusId) {
        this.statusId = statusId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getLastPasswordChange() {
        return lastPasswordChange;
    }

    public void setLastPasswordChange(LocalDate lastPasswordChange) {
        this.lastPasswordChange = lastPasswordChange;
    }

    public boolean isPasswordExpired() {
        return passwordExpired;
    }

    public void setPasswordExpired(boolean passwordExpired) {
        this.passwordExpired = passwordExpired;
    }

    
    
}
