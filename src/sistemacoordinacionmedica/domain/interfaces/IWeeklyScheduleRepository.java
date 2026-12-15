/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package sistemacoordinacionmedica.domain.interfaces;

import java.util.List;
import sistemacoordinacionmedica.domain.pojo.AssignedCourse;
import sistemacoordinacionmedica.domain.pojo.CourseSchedule;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.StudentScheduleView;

/**
 *
 * @author zerol
 */
public interface IWeeklyScheduleRepository {
    
    public List<StudentScheduleView> getStudentSchedule(int studentId, int periodId) throws RuntimeException;
    
    public int findActivePeriodId() throws RuntimeException;
    
    List<StudentScheduleView> getCourseDetailsByCourseId(int courseId) throws RuntimeException;
    
    boolean isCourseAlreadyAssigned(int studentId, int periodId, int courseId) throws RuntimeException;
    
    MethodResult assignCoursesToStudent(int studentId, int periodId, List<Integer> courseIds) throws RuntimeException;
    
    List<CourseSchedule> getAvailableCoursesWithCapacity() throws RuntimeException;
    
    List<AssignedCourse> getAssignedCoursesByStudent(int studentId, int periodId) throws RuntimeException;
    
    MethodResult disableCourseFromStudentSchedule(int studentId, int periodId, int courseId) throws RuntimeException;
    
}
