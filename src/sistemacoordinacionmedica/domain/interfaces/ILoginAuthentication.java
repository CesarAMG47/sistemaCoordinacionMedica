/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package sistemacoordinacionmedica.domain.interfaces;

import sistemacoordinacionmedica.domain.pojo.User;
import sistemacoordinacionmedica.domain.pojo.UserStatus;

/**
 *
 * @author zerol
 */
public interface ILoginAuthentication {
    
    public int verifyCredentials(String userCode, String password) throws RuntimeException;
    // Criterio: Si no existe un usuario, regresará 0, si existe, regresará un userId mayor a 0
    
    public UserStatus verifyUserStatus(int userId) throws RuntimeException;
    
    public User obtainUserInfo(int userId) throws RuntimeException;
    
    public boolean existsStudentByCode(int userId, String studentCode) throws RuntimeException;
    
    public boolean existsDoctorByCode(int userId, String doctorCode) throws RuntimeException;
    
    public boolean existsAdministrativeStaffByCode(int userId, String staffCode) throws RuntimeException;
    
}
