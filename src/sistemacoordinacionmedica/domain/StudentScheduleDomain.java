/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain;

import java.util.List;
import sistemacoordinacionmedica.domain.interfaces.IWeeklyScheduleRepository;
import sistemacoordinacionmedica.domain.pojo.AssignedCourse;
import sistemacoordinacionmedica.domain.pojo.CourseSchedule;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.StudentScheduleView;
import sistemacoordinacionmedica.utils.IAuditFacade;
import sistemacoordinacionmedica.utils.SystemAudit;

/**
 *
 * @author zerol
 */
public class StudentScheduleDomain {
    
    private final IWeeklyScheduleRepository contract;
    private final IAuditFacade audit;
    private final int performedByUserId;

    public StudentScheduleDomain(IWeeklyScheduleRepository contract, int performedByUserId) {
        this.contract = contract;
        this.audit = SystemAudit.getInstance();
        this.performedByUserId = performedByUserId;
    }
    
    public List<StudentScheduleView> getStudentSchedule(int studentId) throws RuntimeException {
        int activePeriodId = contract.findActivePeriodId();
        if (activePeriodId <= 0) {
            throw new RuntimeException("No hay un periodo escolar activo.");
        }
        return contract.getStudentSchedule(studentId, activePeriodId);
    }
    
    public List<StudentScheduleView> getCourseDetails(int courseId) {
    return contract.getCourseDetailsByCourseId(courseId);
}

    public boolean isCourseAssigned(int studentId, int courseId) {
        int periodId = contract.findActivePeriodId();
        return contract.isCourseAlreadyAssigned(studentId, periodId, courseId);
    }

    public MethodResult assignCoursesToStudent(int studentId, List<Integer> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) {
            MethodResult res = new MethodResult();
            res.setError(true);
            res.setMensaje("Debe seleccionar al menos un curso para asignar.");
            return res;
        }

        int activePeriodId = contract.findActivePeriodId();
        if (activePeriodId <= 0) {
            throw new RuntimeException("No hay un periodo escolar activo.");
        }

        MethodResult result = contract.assignCoursesToStudent(studentId, activePeriodId, courseIds);

        if (!result.isError()) {
            audit.register(performedByUserId, EventLogDomain.EVENT_SCHEDULE_ASSIGN_OR_MODIFY);
        }
        
        return result;
    }
    
    public List<CourseSchedule> getAvailableCoursesWithCapacity() {
        return contract.getAvailableCoursesWithCapacity();
    }
    
    public List<AssignedCourse> getAssignedCourses(int studentId) throws RuntimeException {
        int activePeriodId = contract.findActivePeriodId();
        if (activePeriodId <= 0) {
            throw new RuntimeException("No hay un periodo escolar activo.");
        }
        return contract.getAssignedCoursesByStudent(studentId, activePeriodId);
    }

    public MethodResult disableCourseFromStudent(int studentId, int courseId) throws RuntimeException {
        int activePeriodId = contract.findActivePeriodId();
        if (activePeriodId <= 0) {
            throw new RuntimeException("No hay un periodo escolar activo.");
        }

        MethodResult result = contract.disableCourseFromStudentSchedule(studentId, activePeriodId, courseId);

        if (!result.isError()) {
            audit.register(performedByUserId, EventLogDomain.EVENT_SCHEDULE_ASSIGN_OR_MODIFY);
        }
        return result;
    }
    
}
