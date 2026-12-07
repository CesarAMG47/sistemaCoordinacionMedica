/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package sistemacoordinacionmedica.domain.interfaces;

import java.util.List;
import sistemacoordinacionmedica.domain.pojo.DoctorUser;
import sistemacoordinacionmedica.domain.pojo.MethodResult;

/**
 *
 * @author zerol
 */
public interface IDoctorUserRepository {
    
    public List<DoctorUser> listAllDoctors() throws RuntimeException;
    
    public List<DoctorUser> selectDoctorsByName(String name) throws RuntimeException;
    
    public MethodResult insertDoctors(DoctorUser user, String passwordHash) throws RuntimeException;
    
    public MethodResult editDoctor(DoctorUser user) throws RuntimeException;
    
    public MethodResult disableDoctor(DoctorUser user) throws RuntimeException;
    
    public boolean markDoctorAsTutor(int doctorId) throws RuntimeException;
    
}
