/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package sistemacoordinacionmedica.domain.interfaces;

import java.util.List;
import sistemacoordinacionmedica.domain.pojo.Course;
import sistemacoordinacionmedica.domain.pojo.CourseSchedule;
import sistemacoordinacionmedica.domain.pojo.DetailsCourse;
import sistemacoordinacionmedica.domain.pojo.MethodResult;

/**
 *
 * @author zerol
 */
public interface ICourseRepository {
    
    public List<CourseSchedule> listAllCoursesWithSchedule() throws RuntimeException;

    public List<CourseSchedule> searchCourses(String filter) throws RuntimeException;
    
    MethodResult insertCourseWithSchedule(Course course, List<DetailsCourse> details) throws RuntimeException;
    
    public boolean existsCourseByCode(String code) throws RuntimeException;
    
    public int findActivePeriodId() throws RuntimeException;
    
    List<String> getOccupiedWeekDaysByCourse(int courseId, int excludeDetailId) throws RuntimeException;
    
    Course getCourseById(int courseId) throws RuntimeException;
    
    MethodResult updateCourse(Course course) throws RuntimeException;
    
    MethodResult updateCourseDetail(DetailsCourse detail) throws RuntimeException;
    
    MethodResult disableCourse(int courseId) throws RuntimeException;
    
}
