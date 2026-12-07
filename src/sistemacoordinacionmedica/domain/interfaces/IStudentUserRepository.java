/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package sistemacoordinacionmedica.domain.interfaces;

import java.util.List;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.StudentUser;
import sistemacoordinacionmedica.domain.pojo.User;

/**
 *
 * @author zerol
 */
public interface IStudentUserRepository {
    
    public List<StudentUser> listAllStudents() throws RuntimeException;
    
    public List<StudentUser> selectStudentsByName(String name) throws RuntimeException;
    
    public MethodResult insertStudent(StudentUser user, String passwordHash) throws RuntimeException;
    
    public MethodResult editStudent(StudentUser user) throws RuntimeException;
    
    public MethodResult disableStudent(StudentUser student) throws RuntimeException;
    
}
