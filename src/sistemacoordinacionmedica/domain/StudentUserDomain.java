/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain;

import java.util.List;
import sistemacoordinacionmedica.domain.interfaces.IStudentUserRepository;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.StudentUser;

/**
 *
 * @author zerol
 */
public class StudentUserDomain {
    
    private IStudentUserRepository contract;
    
    public StudentUserDomain(IStudentUserRepository contract){
        this.contract = contract;
    }
    
    public List<StudentUser> listAllStudents() throws RuntimeException{
        return contract.listAllStudents();
    }
    
    public MethodResult registerStudent(StudentUser student, String hashedPassword) throws RuntimeException {
        MethodResult validationResult = validateStudentForRegistration(student, hashedPassword);
        if (validationResult.isError()) {
            return validationResult;
        }

        return contract.insertStudent(student, hashedPassword);
    }

    public MethodResult validateStudentForRegistration(StudentUser student, String hashedPassword) {
        MethodResult result = new MethodResult();

        if (student == null) {
            result.setError(true);
            result.setMensaje("Los datos del estudiante son obligatorios.");
            return result;
        }

        if (student.getFirstName() == null || student.getFirstName().isEmpty()) {
            result.setError(true);
            result.setMensaje("El nombre del estudiante es obligatorio.");
            return result;
        }

        if (student.getLastNameFirst() == null || student.getLastNameFirst().isEmpty()) {
            result.setError(true);
            result.setMensaje("El apellido paterno del estudiante es obligatorio.");
            return result;
        }

        if (student.getEmail() == null || student.getEmail().isEmpty()) {
            result.setError(true);
            result.setMensaje("El correo electrónico del estudiante es obligatorio.");
            return result;
        }

        if (hashedPassword == null || hashedPassword.isEmpty()) {
            result.setError(true);
            result.setMensaje("La contraseña del estudiante es obligatoria.");
            return result;
        }

        if (student.getStudentCode() == null || student.getStudentCode().isEmpty()) {
            result.setError(true);
            result.setMensaje("La matrícula del estudiante es obligatoria.");
            return result;
        }

        if (student.getEntryDate() == null) {
            result.setError(true);
            result.setMensaje("La fecha de ingreso del estudiante es obligatoria.");
            return result;
        }

        result.setError(false);
        result.setMensaje("Datos válidos.");
        return result;
    }
    
    
}
