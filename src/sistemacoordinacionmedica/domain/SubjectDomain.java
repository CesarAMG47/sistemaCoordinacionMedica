/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain;

import java.util.List;
import sistemacoordinacionmedica.domain.interfaces.ISubjectRepository;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.Subject;
import sistemacoordinacionmedica.utils.IAuditFacade;
import sistemacoordinacionmedica.utils.SystemAudit;

/**
 *
 * @author zerol
 */
public class SubjectDomain {
    private ISubjectRepository contract;
    private final int performedByUserId;
    private IAuditFacade audit;
    private static final int INVALID_ID = 0;
    
    public SubjectDomain(ISubjectRepository contract, int performedByUserId){
        this.contract = contract;
        this.performedByUserId = performedByUserId;
        this.audit = SystemAudit.getInstance();
    }
    
    public List<Subject> listAllSubjects() throws RuntimeException {
        return contract.listAllSubjects();
    }
    
    public List<Subject> searchSubjectsByName(String name) throws RuntimeException {
        String normalizedName = name == null ? "" : name.trim();
        if (normalizedName.isEmpty()) {
            return contract.listAllSubjects();
        }

        return contract.searchSubjectsByName(normalizedName);
    }
    
    public MethodResult insertSubject(Subject subject) throws RuntimeException {
        MethodResult validationResult = validateSubjectData(subject);
        if (validationResult.isError()) {
            return validationResult;
        }

        MethodResult result = contract.insertSubject(subject);

        if (!result.isError()) {
            audit.register(performedByUserId, EventLogDomain.EVENT_SUBJECT_REGISTER);
        }

        return result;
    }

    public MethodResult validateSubjectData(Subject subject) {
        MethodResult result = new MethodResult();

        if (subject == null) {
            result.setError(true);
            result.setMensaje("Los datos de la materia son obligatorios.");
            return result;
        }

        if (subject.getName() == null || subject.getName().trim().isEmpty()) {
            result.setError(true);
            result.setMensaje("El nombre de la materia es obligatorio.");
            return result;
        }

        if (subject.getDescription() == null || subject.getDescription().trim().isEmpty()) {
            result.setError(true);
            result.setMensaje("La descripción de la materia es obligatoria.");
            return result;
        }

        result.setError(false);
        result.setMensaje("Datos de la materia válidos.");
        return result;
    }
    
    public MethodResult editSubject(Subject subject) throws RuntimeException {
        MethodResult validationResult = validateSubjectForUpdate(subject);
        if (validationResult.isError()) {
            return validationResult;
        }

        MethodResult result = contract.editSubject(subject);

        if (!result.isError()) {
            audit.register(performedByUserId, EventLogDomain.EVENT_SUBJECT_EDIT_OR_DELETE);
        }

        return result;
    }

    public MethodResult validateSubjectForUpdate(Subject subject) {
        MethodResult result = new MethodResult();

        if (subject == null) {
            result.setError(true);
            result.setMensaje("Los datos de la materia son obligatorios.");
            return result;
        }

        if (subject.getSubjectId() <= INVALID_ID) {
            result.setError(true);
            result.setMensaje("El identificador de la materia no es válido.");
            return result;
        }

        return validateSubjectData(subject);
    }
    
}
