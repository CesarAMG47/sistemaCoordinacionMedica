/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package sistemacoordinacionmedica.domain.interfaces;

import java.util.List;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.Subject;

/**
 *
 * @author zerol
 */
public interface ISubjectRepository {
    
    public List<Subject> listAllSubjects() throws RuntimeException;
    
    public List<Subject> searchSubjectsByName(String name) throws RuntimeException;
    
    public MethodResult insertSubject(Subject subject) throws RuntimeException;
    
    public MethodResult editSubject(Subject subject) throws RuntimeException;
    
    public MethodResult deleteSubject(int idSubject) throws RuntimeException;
    
}
