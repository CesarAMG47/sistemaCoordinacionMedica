/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain.pojo;

/**
 *
 * @author zerol
 */
public class Authentication {
    
    private boolean isCredentialsValid;
    private String message;
    private boolean isActive;
    private User userToVerify;
    private boolean passwordExpired;

    public Authentication() {
    }

    public Authentication(boolean isCredentialsValid, String message, boolean isActive, User userToVerify, boolean passwordExpired) {
        this.isCredentialsValid = isCredentialsValid;
        this.message = message;
        this.isActive = isActive;
        this.userToVerify = userToVerify;
        this.passwordExpired = passwordExpired;
    }

    public boolean isIsCredentialsValid() {
        return isCredentialsValid;
    }

    public void setIsCredentialsValid(boolean isCredentialsValid) {
        this.isCredentialsValid = isCredentialsValid;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isIsActive() {
        return isActive;
    }

    public void setIsActive(boolean isActive) {
        this.isActive = isActive;
    }

    public User getUserToVerify() {
        return userToVerify;
    }

    public void setUserToVerify(User userToVerify) {
        this.userToVerify = userToVerify;
    }

    public boolean isPasswordExpired() {
        return passwordExpired;
    }

    public void setPasswordExpired(boolean passwordExpired) {
        this.passwordExpired = passwordExpired;
    }
    
        
    
}
