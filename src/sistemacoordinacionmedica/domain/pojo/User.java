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
public class User {
    
    private int userId;
    private String firstName;
    private String lastNameFirst;   // ???
    private String lastNameSecond;  // ???
    private String email;
    private LocalDate lastPasswordChange;
    private int statusId;
    private String status;
    private int roleId;
    private String role;
    
    public User(){
        
    }

    public User(int userId, String firstName, String lastNameFirst, String lastNameSecond, String email, LocalDate lastPasswordChange, int statusId, String status, int roleId, String role) {
        this.userId = userId;
        this.firstName = firstName;
        this.lastNameFirst = lastNameFirst;
        this.lastNameSecond = lastNameSecond;
        this.email = email;
        this.lastPasswordChange = lastPasswordChange;
        this.statusId = statusId;
        this.status = status;
        this.roleId = roleId;
        this.role = role;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastNameFirst() {
        return lastNameFirst;
    }

    public void setLastNameFirst(String lastNameFirst) {
        this.lastNameFirst = lastNameFirst;
    }

    public String getLastNameSecond() {
        return lastNameSecond;
    }

    public void setLastNameSecond(String lastNameSecond) {
        this.lastNameSecond = lastNameSecond;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getLastPasswordChange() {
        return lastPasswordChange;
    }

    public void setLastPasswordChange(LocalDate lastPasswordChange) {
        this.lastPasswordChange = lastPasswordChange;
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

    public int getRoleId() {
        return roleId;
    }

    public void setRoleId(int roleId) {
        this.roleId = roleId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
    
    
    
}
