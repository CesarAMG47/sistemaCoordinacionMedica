/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain;

import java.util.List;
import sistemacoordinacionmedica.domain.interfaces.IDoctorUserRepository;
import sistemacoordinacionmedica.domain.pojo.DoctorUser;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.utils.IAuditFacade;
import sistemacoordinacionmedica.utils.SystemAudit;
import sistemacoordinacionmedica.utils.Utils;

/**
 *
 * @author zerol
 */
public class DoctorUserDomain {
    private IDoctorUserRepository contract;
    private int performedByUserId;
    private static final int INVALID_ID = 0;
    private static final int MAX_MEDICAL_CODE_LENGTH = 8;
    private IAuditFacade audit;
    
    public DoctorUserDomain(IDoctorUserRepository contract, int performedByUserId) {
        this.contract = contract;
        this.performedByUserId = performedByUserId;
        this.audit = SystemAudit.getInstance();
    }
    
    public List<DoctorUser> listAllDoctors() throws RuntimeException {
        return contract.listAllDoctors();
    }

    public List<DoctorUser> selectDoctorsByName(String name) throws RuntimeException {
        String normalizedName = name == null ? "" : name.trim();
        if (normalizedName.isEmpty()) {
            return contract.listAllDoctors();
        }
        return contract.selectDoctorsByName(normalizedName);
    }

    public MethodResult insertDoctor(DoctorUser user, String plainPassword) throws RuntimeException {
        MethodResult validationResult = validateDoctorData(user, true, plainPassword);
        if (validationResult.isError()) {
            return validationResult;
        }

        String passwordHash = Utils.encodeToSHA256(plainPassword);
        MethodResult result = contract.insertDoctors(user, passwordHash);

        if (!result.isError()) {
            audit.register(performedByUserId, EventLogDomain.EVENT_USER_REGISTER_OR_UPDATE);
        }

        return result;
    }

    public MethodResult editDoctor(DoctorUser user) throws RuntimeException {
        MethodResult validationResult = validateDoctorData(user, false, null);
        if (validationResult.isError()) {
            return validationResult;
        }

        if (user.getUserId() <= INVALID_ID) {
            MethodResult idError = new MethodResult();
            idError.setError(true);
            idError.setMensaje("El identificador del médico no es válido.");
            return idError;
        }
        
        MethodResult result = contract.editDoctor(user);

        if (!result.isError()) {
            audit.register(performedByUserId, EventLogDomain.EVENT_USER_REGISTER_OR_UPDATE);
        }

        return result;
    }

    public MethodResult disableDoctor(DoctorUser user) throws RuntimeException {
        MethodResult result = new MethodResult();
        if (user == null || user.getMedicalCode() == null || user.getMedicalCode().trim().isEmpty()) {
            result.setError(true);
            result.setMensaje("Debe seleccionar un médico con clave válida para desactivarlo.");
            return result;
        }
        
        MethodResult disableResult = contract.disableDoctor(user);

        if (!disableResult.isError()) {
            audit.register(performedByUserId, EventLogDomain.EVENT_USER_STATUS_OR_PASSWORD_CHANGE);
        }

        return disableResult;
        
    }

    public MethodResult validateDoctorData(DoctorUser user, boolean requirePassword, String plainPassword) {
        MethodResult result = new MethodResult();

        if (user == null) {
            result.setError(true);
            result.setMensaje("Los datos del médico son obligatorios.");
            return result;
        }

        if (user.getFirstName().isEmpty() || user.getLastNameFirst().isEmpty() || user.getLastNameSecond().isEmpty()) {
            result.setError(true);
            result.setMensaje("El nombre y ambos apellidos del médico son obligatorios.");
            return result;
        }

        if (user.getEmail().isEmpty()) {
            result.setError(true);
            result.setMensaje("El correo electrónico es obligatorio.");
            return result;
        }

        if (user.getMedicalCode().isEmpty()) {
            result.setError(true);
            result.setMensaje("La clave del médico es obligatoria.");
            return result;
        }

        if (user.getMedicalCode().trim().length() > MAX_MEDICAL_CODE_LENGTH) {
            result.setError(true);
            result.setMensaje("La clave del médico no puede exceder los 8 caracteres.");
            return result;
        }

        if (user.getSpecialField().isEmpty()) {
            result.setError(true);
            result.setMensaje("La especialidad médica es obligatoria.");
            return result;
        }

        if (user.getAreaId() <= INVALID_ID) {
            result.setError(true);
            result.setMensaje("Debe seleccionar un área médica válida.");
            return result;
        }

        if (requirePassword && plainPassword.isEmpty()) {
            result.setError(true);
            result.setMensaje("La contraseña es obligatoria para registrar un médico.");
            return result;
        }

        result.setError(false);
        result.setMensaje("Datos del médico válidos.");
        return result;
    }
    
    public MethodResult markDoctorAsTutor(int doctorId) throws RuntimeException {
        MethodResult result = new MethodResult();
        if (doctorId <= INVALID_ID) {
            result.setError(true);
            result.setMensaje("Debe proporcionar un identificador de médico válido.");
            return result;
        }

        boolean updated = contract.markDoctorAsTutor(doctorId);
        if (!updated) {
            result.setError(true);
            result.setMensaje("No fue posible actualizar el estado de tutor del médico.");
            return result;
        }

        audit.register(performedByUserId, EventLogDomain.EVENT_TUTORSHIP_ASSIGN_OR_STATUS_CHANGE);

        result.setError(false);
        result.setMensaje("El estado de tutor del médico se actualizó correctamente.");
        return result;
    }
    
}
