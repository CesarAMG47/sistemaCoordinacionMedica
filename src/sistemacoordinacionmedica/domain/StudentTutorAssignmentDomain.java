/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain;

import sistemacoordinacionmedica.domain.interfaces.IStudentTutorAssignment;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.utils.IAuditFacade;
import sistemacoordinacionmedica.utils.SystemAudit;

/**
 *
 * @author zerol
 */
public class StudentTutorAssignmentDomain {
    
    private IStudentTutorAssignment contract;
    private final int performedByUserId;
    private final IAuditFacade audit;
    private static final int INVALID_ID = 0;
    
    public StudentTutorAssignmentDomain(IStudentTutorAssignment contract, int performedByUserId){
        this.contract = contract;
        this.performedByUserId = performedByUserId;
        this.audit = SystemAudit.getInstance();
    }
    
    public MethodResult assignStudentToTutor(int studentId, int doctorId) throws RuntimeException {
        MethodResult validationResult = validateAssignmentIds(studentId, doctorId);
        if (validationResult.isError()) {
            return validationResult;
        }

        MethodResult result = contract.assignStudentToTutor(studentId, doctorId);
        if (result.isError()) return result;

        try {
            contract.markDoctorAsTutor(doctorId);
        } catch (RuntimeException ex) {
            result.setMensaje(result.getMensaje()
                    + " (Advertencia: no se pudo marcar al médico como tutor.)");
        }

        audit.register(performedByUserId, EventLogDomain.EVENT_TUTORSHIP_ASSIGN_OR_STATUS_CHANGE);

        return result;
    }

    public MethodResult validateAssignmentIds(int studentId, int doctorId) {
        MethodResult result = new MethodResult();

        if (studentId <= INVALID_ID) {
            result.setError(true);
            result.setMensaje("Debe seleccionar un estudiante válido para realizar la asignación.");
            return result;
        }

        if (doctorId <= INVALID_ID) {
            result.setError(true);
            result.setMensaje("Debe seleccionar un médico tutor válido para realizar la asignación.");
            return result;
        }

        result.setError(false);
        result.setMensaje("Identificadores de asignación válidos.");
        return result;
    }
    
}
