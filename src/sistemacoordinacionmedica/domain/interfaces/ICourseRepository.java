/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package sistemacoordinacionmedica.domain.interfaces;

import java.util.List;
import sistemacoordinacionmedica.domain.pojo.Course;
import sistemacoordinacionmedica.domain.pojo.MethodResult;

/**
 *
 * @author zerol
 */
public interface ICourseRepository {
    
    public List<Course> listAllCourses() throws RuntimeException;
    
    public MethodResult insertCourse(Course course) throws RuntimeException;
    
    public MethodResult editCourse(Course course) throws RuntimeException;
    
    public MethodResult disableCourse(int idSubject) throws RuntimeException;
    
}
