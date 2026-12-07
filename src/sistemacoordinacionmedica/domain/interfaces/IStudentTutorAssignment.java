/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package sistemacoordinacionmedica.domain.interfaces;

import sistemacoordinacionmedica.domain.pojo.MethodResult;

/**
 *
 * @author zerol
 */
public interface IStudentTutorAssignment {
    
    public MethodResult assignStudentToTutor(int studentId, int doctorId) throws RuntimeException;
    
    boolean markDoctorAsTutor(int doctorId) throws RuntimeException;
    
}
