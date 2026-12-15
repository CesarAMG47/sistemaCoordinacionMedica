/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain;

import java.util.List;
import sistemacoordinacionmedica.domain.interfaces.ICourseRepository;
import sistemacoordinacionmedica.domain.pojo.Course;
import sistemacoordinacionmedica.domain.pojo.CourseSchedule;
import sistemacoordinacionmedica.domain.pojo.DetailsCourse;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.utils.IAuditFacade;
import sistemacoordinacionmedica.utils.SystemAudit;

/**
 *
 * @author zerol
 */
public class CourseDomain {
    
    private static final int INVALID_ID = 0;

    private final ICourseRepository contract;
    private final IAuditFacade audit;
    private final int performedByUserId;

    public CourseDomain(ICourseRepository contract, int performedByUserId) {
        if (contract == null) {
            throw new RuntimeException("El repositorio de cursos no puede ser nulo.");
        }
        if (performedByUserId <= INVALID_ID) {
            throw new RuntimeException(
                    "El dominio requiere un usuario de sesión válido para auditoría.");
        }
        this.contract = contract;
        this.performedByUserId = performedByUserId;
        this.audit = SystemAudit.getInstance();
    }

    public List<CourseSchedule> listAllCoursesWithSchedule() throws RuntimeException {
        return contract.listAllCoursesWithSchedule();
    }

    public List<CourseSchedule> searchCourses(String filter) throws RuntimeException {
        String normalized = filter == null ? "" : filter.trim();
        if (normalized.isEmpty()) {
            return contract.listAllCoursesWithSchedule();
        }
        return contract.searchCourses(normalized);
    }
    
    public MethodResult insertCourse(Course course, List<DetailsCourse> details)
        throws RuntimeException {

        // 1) Validación básica del curso
        MethodResult validation = validateCourseData(course);
        if (validation.isError()) {
            return validation;
        }

        // 2) Validación de detalles
        MethodResult detailValidation = validateScheduleDetails(details);
        if (detailValidation.isError()) {
            return detailValidation;
        }

        // 3) Unicidad de clave
        if (contract.existsCourseByCode(course.getCode().trim())) {
            MethodResult dup = new MethodResult();
            dup.setError(true);
            dup.setMensaje("Ya existe un curso con la clave '" + course.getCode() + "'.");
            return dup;
        }

        // 4) Resolver periodo activo
        int activePeriodId = contract.findActivePeriodId();
        if (activePeriodId <= INVALID_ID) {
            MethodResult noPeriod = new MethodResult();
            noPeriod.setError(true);
            noPeriod.setMensaje("No existe un periodo escolar activo para la fecha actual.");
            return noPeriod;
        }
        course.setPeriodId(activePeriodId);

        for (DetailsCourse detail : details) {
            detail.setWeekDay(detail.getWeekDay().trim());
        }

        MethodResult result = contract.insertCourseWithSchedule(course, details);

        if (!result.isError()) {
            audit.register(performedByUserId, EventLogDomain.EVENT_COURSE_REGISTER);
        }

        return result;
    }

    private MethodResult validateCourseData(Course course) {
        MethodResult result = new MethodResult();
        if (course == null) {
            result.setError(true); result.setMensaje("Los datos del curso son obligatorios."); 
            return result;
        }
        if (course.getCode() == null || course.getCode().trim().isEmpty()) {
            result.setError(true); result.setMensaje("La clave del curso es obligatoria."); 
            return result;
        }
        if (course.getCode().trim().length() > 30) {
            result.setError(true); result.setMensaje("La clave del curso no puede exceder 30 caracteres."); 
            return result;
        }
        if (course.getRoom() <= 0) {
            result.setError(true); result.setMensaje("El cupo del curso debe ser mayor a cero."); 
            return result;
        }
        if (course.getSubjectId() <= INVALID_ID) {
            result.setError(true); result.setMensaje("Debe seleccionar una materia válida."); 
            return result;
        }
        
        result.setError(false); 
        result.setMensaje("Curso válido."); 
        return result;
    }

    private MethodResult validateScheduleDetails(List<DetailsCourse> details) {
        MethodResult result = new MethodResult();
        if (details == null || details.isEmpty()) {
            result.setError(true);
            result.setMensaje("Debe seleccionar al menos un día con horario para el curso.");
            return result;
        }
        java.util.Set<String> seenDays = new java.util.HashSet<>();
        for (DetailsCourse d : details) {
            if (d.getWeekDay() == null || d.getWeekDay().trim().isEmpty()) {
                result.setError(true); 
                result.setMensaje("Cada detalle debe tener un día de la semana."); 
                return result;
            }
            if (!seenDays.add(d.getWeekDay().trim().toLowerCase())) {
                result.setError(true);
                result.setMensaje("El día '" + d.getWeekDay() + "' está duplicado.");
                return result;
            }
            if (d.getEntryTime() == null || d.getExitTime() == null) {
                result.setError(true);
                result.setMensaje("Debe indicar hora de entrada y salida para el día " + d.getWeekDay() + ".");
                return result;
            }
            if (!d.getEntryTime().isBefore(d.getExitTime())) {
                result.setError(true);
                result.setMensaje("La hora de entrada debe ser anterior a la de salida en " + d.getWeekDay() + ".");
                return result;
            }
        }
        
        result.setError(false); result.setMensaje("Horarios válidos."); 
        return result;
    }
    
    public List<String> getOccupiedWeekDays(int courseId, int excludeDetailId) throws RuntimeException {
        return contract.getOccupiedWeekDaysByCourse(courseId, excludeDetailId);
    }
    
    public Course getCourseById(int courseId) {
        return contract.getCourseById(courseId);
    }

    public MethodResult updateCourse(Course course) throws RuntimeException {
        // Se pueden agregar validaciones aquí (clave no vacía, cupo > 0, etc.)
        MethodResult result = contract.updateCourse(course);
        if (!result.isError()) {
            audit.register(performedByUserId, EventLogDomain.EVENT_COURSE_EDIT_OR_DEACTIVATE);
        }
        return result;
    }

    public MethodResult updateCourseDetail(DetailsCourse detail) throws RuntimeException {
        MethodResult result = contract.updateCourseDetail(detail);
        if (!result.isError()) { 
            audit.register(performedByUserId, EventLogDomain.EVENT_COURSE_EDIT_OR_DEACTIVATE);
        }
        return result;
    }
    
    public MethodResult disableCourse(int courseId) throws RuntimeException {
        MethodResult validation = new MethodResult();

        if (courseId <= INVALID_ID) {
            validation.setError(true);
            validation.setMensaje("El identificador del curso no es válido.");
            return validation;
        }

        Course course = contract.getCourseById(courseId);
        if (course == null) {
            validation.setError(true);
            validation.setMensaje("El curso seleccionado no existe.");
            return validation;
        }
        if (!course.isIsActive()) {
            validation.setError(true);
            validation.setMensaje("El curso seleccionado ya se encuentra dado de baja.");
            return validation;
        }

        MethodResult result = contract.disableCourse(courseId);

        // Si fue exitoso, registramos en bitácora
        if (!result.isError()) {
            audit.register(performedByUserId, EventLogDomain.EVENT_COURSE_EDIT_OR_DEACTIVATE);
        }

        return result;
    }
    
}
