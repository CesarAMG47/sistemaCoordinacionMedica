/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package sistemacoordinacionmedica.domain.interfaces;

import java.util.List;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.User;

/**
 *
 * @author zerol
 */
public interface IUserRepository {
        
    public MethodResult insertUser(User user) throws RuntimeException;
    
    public MethodResult editUser(User user) throws RuntimeException;
    
    public MethodResult disableUser(int userId) throws RuntimeException;
    
}
