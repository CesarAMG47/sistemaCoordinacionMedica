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
import sistemacoordinacionmedica.utils.IAuditFacade;
import sistemacoordinacionmedica.utils.SystemAudit;

/**
 *
 * @author zerol
 */
public class StudentUserDomain {
    
    private IStudentUserRepository contract;
    private final int performedByUserId;
    private final IAuditFacade audit;
    private static final int INVALID_ID = 0;
    private static final int STATUS_DISABLED = 3;
    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9._-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PASSWORD_VALIDATION_PATTERN =
            Pattern.compile("^(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8}$");
    
    public StudentUserDomain(IStudentUserRepository contract, int performedByUserId){
        this.contract = contract;
        this.performedByUserId = performedByUserId;
        this.audit = SystemAudit.getInstance();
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
        
        MethodResult result = contract.insertStudent(student, hashedPassword);

        if (!result.isError()) {
            audit.register(performedByUserId, EventLogDomain.EVENT_USER_REGISTER_OR_UPDATE);
        }

        return result;
    }
    
    public List<StudentUser> searchStudentsByName(String name) throws RuntimeException {
        String normalizedName = name == null ? "" : name.trim();
        if (normalizedName.isEmpty()) {
            return contract.listAllStudents();
        }

        return contract.selectStudentsByName(normalizedName);
    }
    
    public MethodResult validateStudentForRegistration(
        StudentUser student, String rawPassword, String hashedPassword) {
        MethodResult commonValidation = validateCommonStudentFields(student);
        if (commonValidation.isError()) {
            return commonValidation;
        }

        MethodResult result = new MethodResult();

        if (rawPassword == null || rawPassword.isEmpty()) {
            result.setError(true);
            result.setMensaje("La contraseña del estudiante es obligatoria.");
            return result;
        }

        if (!PASSWORD_VALIDATION_PATTERN.matcher(rawPassword).matches()) {
            result.setError(true);
            result.setMensaje("La contraseña debe tener exactamente 8 caracteres, al menos una mayúscula, "
                    + "un número y un carácter especial.");
            return result;
        }

        if (hashedPassword == null || hashedPassword.trim().isEmpty()) {
            result.setError(true);
            result.setMensaje("No fue posible procesar la contraseña del estudiante.");
            return result;
        }

        result.setError(false);
        result.setMensaje("Datos válidos.");
        return result;
    }
    
    public MethodResult editStudent(StudentUser student) throws RuntimeException {
            MethodResult validationResult = validateStudentForUpdate(student);
        if (validationResult.isError()) {
            return validationResult;
        }
        
        MethodResult result = contract.editStudent(student);

        if (!result.isError()) {
            audit.register(performedByUserId, EventLogDomain.EVENT_USER_REGISTER_OR_UPDATE);
        }

        return result;
    }
    
    public MethodResult disableStudent(StudentUser student) throws RuntimeException {
        MethodResult validationResult = validateStudentForDeactivation(student);
        if (validationResult.isError()) {
            return validationResult;
        }
        
        MethodResult result = contract.disableStudent(student);

        if (!result.isError()) {
            audit.register(performedByUserId, EventLogDomain.EVENT_USER_STATUS_OR_PASSWORD_CHANGE);
        }

        return result;
    }

    public MethodResult validateStudentForDeactivation(StudentUser student) {
        MethodResult result = new MethodResult();

        if (student == null) {
            result.setError(true);
            result.setMensaje("Debe seleccionar un estudiante válido para desactivarlo.");
            return result;
        }

        int targetId = student.getUserId() > INVALID_ID
                ? student.getUserId()
                : student.getStudentId();

        if (targetId <= INVALID_ID) {
            result.setError(true);
            result.setMensaje("El identificador del estudiante no es válido.");
            return result;
        }
        
        if(student.getStatusId() == STATUS_DISABLED){
            result.setError(true);
            result.setMensaje("El estudiante seleccionado ya ha sido desactivado");
        }

        result.setError(false);
        result.setMensaje("Estudiante válido para desactivación.");
        return result;
    }

    public MethodResult validateStudentForUpdate(StudentUser student) {
        MethodResult result = new MethodResult();

        if (student == null) {
            result.setError(true);
            result.setMensaje("Los datos del estudiante son obligatorios.");
            return result;
        }

        int targetId = student.getStudentId() > INVALID_ID
                ? student.getStudentId()
                : student.getUserId();
        if (targetId <= INVALID_ID) {
            result.setError(true);
            result.setMensaje("El identificador del estudiante no es válido.");
            return result;
        }

        return validateCommonStudentFields(student);
    }

    private MethodResult validateCommonStudentFields(StudentUser student) {
        MethodResult result = new MethodResult();

        if (student == null) {
            result.setError(true);
            result.setMensaje("Los datos del estudiante son obligatorios.");
            return result;
        }

        if (student.getFirstName() == null || 
                student.getFirstName().trim().isEmpty()) {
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

        if (!EMAIL_PATTERN.matcher(student.getEmail().trim()).matches()) {
            result.setError(true);
            result.setMensaje("El correo electrónico no tiene un formato válido.");
            return result;
        }

        if (student.getStudentCode() == null || 
                student.getStudentCode().trim().isEmpty()) {
            result.setError(true);
            result.setMensaje("La matrícula del estudiante es obligatoria.");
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
    
        if (student.getAreaId() <= INVALID_ID) {
            result.setError(true);
            result.setMensaje("Debe seleccionar un área médica.");
            return result;
        }
        
        result.setError(false);
        result.setMensaje("Datos válidos.");
        return result;
    }
    
}
