/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain;

import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;
import sistemacoordinacionmedica.domain.interfaces.IStudentUserRepository;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.StudentUser;

/**
 *
 * @author zerol
 */
public class StudentUserDomain {
    
    private IStudentUserRepository contract;
    private static final int INVALID_ID = 0;
    private static final Pattern EMAIL_CHARS_PATTERN = Pattern.compile("[a-zA-Z0-9@._\\-]*");
    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8}$");
    
    public StudentUserDomain(IStudentUserRepository contract){
        this.contract = contract;
    }
    
    public List<StudentUser> listAllStudents() throws RuntimeException{
        return contract.listAllStudents();
    }
    
    public MethodResult registerStudent(StudentUser student, String rawPassword, String hashedPassword)
            throws RuntimeException {
        MethodResult validationResult = validateStudentForRegistration(student, rawPassword, hashedPassword);
        if (validationResult.isError()) {
            return validationResult;
        }

        return contract.insertStudent(student, hashedPassword);
    }

    
    
    public MethodResult validateStudentForRegistration(
            StudentUser student, String rawPassword, String hashedPassword) {
        MethodResult result = new MethodResult();

        if (student == null) {
            result.setError(true);
            result.setMensaje("Los datos del estudiante son obligatorios.");
            return result;
        }

        if (student.getFirstName() == null || student.getFirstName().trim().isEmpty()) {
            result.setError(true);
            result.setMensaje("El nombre del estudiante es obligatorio.");
            return result;
        }

        if (student.getLastNameFirst() == null || 
                student.getLastNameFirst().trim().isEmpty()) {
            result.setError(true);
            result.setMensaje("El apellido paterno del estudiante es obligatorio.");
            return result;
        }

        if (student.getLastNameSecond() == null || 
                student.getLastNameSecond().trim().isEmpty()) {
            result.setError(true);
            result.setMensaje("El apellido materno del estudiante es obligatorio.");
            return result;
        }

        if (student.getEmail() == null || student.getEmail().trim().isEmpty()) {
            result.setError(true);
            result.setMensaje("El correo electrónico del estudiante es obligatorio.");
            return result;
        }

        if (!EMAIL_CHARS_PATTERN.matcher(student.getEmail().trim()).matches()) {
            result.setError(true);
            result.setMensaje("El correo electrónico contiene caracteres no válidos.");
            return result;
        }

        if (rawPassword == null || rawPassword.isEmpty()) {
            result.setError(true);
            result.setMensaje("La contraseña del estudiante es obligatoria.");
            return result;
        }

        if (!PASSWORD_PATTERN.matcher(rawPassword).matches()) {
            result.setError(true);
            result.setMensaje("La contraseña no contiene los requisitos mínimos. "
                    + "Para más información, haga clic en el símbolo de interrogación "
                    + "junto al contenedor de la contraseña.");
            return result;
        }

        if (hashedPassword == null || hashedPassword.trim().isEmpty()) {
            result.setError(true);
            result.setMensaje("No fue posible procesar la contraseña del estudiante.");
            return result;
        }

        if (student.getStudentCode() == null || student.getStudentCode().trim().isEmpty()) {
            result.setError(true);
            result.setMensaje("La matrícula del estudiante es obligatoria.");
            return result;
        }

        if (student.getEntryDate() == null) {
            result.setError(true);
            result.setMensaje("La fecha de ingreso del estudiante es obligatoria.");
            return result;
        }

        if (student.getAreaId() <= INVALID_ID) {
            result.setError(true);
            result.setMensaje("Debe seleccionar un área médica.");
            return result;
        }
        
        if (student.getEntryDate() == null) {
            result.setError(true);
            result.setMensaje("La fecha de ingreso del estudiante es obligatoria.");
            return result;
        }

        if (student.getEntryDate().isAfter(LocalDate.now())) {
            result.setError(true);
            result.setMensaje("La fecha de ingreso no puede ser posterior a la fecha actual.");
            return result;
        }

        result.setError(false);
        result.setMensaje("Datos válidos.");
        return result;
    }
    
    
}
