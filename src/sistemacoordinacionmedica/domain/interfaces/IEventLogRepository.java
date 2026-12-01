/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package sistemacoordinacionmedica.domain.interfaces;

import java.util.List;
import sistemacoordinacionmedica.domain.pojo.EventLog;
import sistemacoordinacionmedica.domain.pojo.MethodResult;

/**
 *
 * @author zerol
 */
public interface IEventLogRepository {
    
    public List<EventLog> listAllEventLogs() throws RuntimeException;
    
    public List<EventLog> listAllEventLogsById(int userId) throws RuntimeException;
    
    public EventLog selectEventLog(int eventLogId) throws RuntimeException;
    
    public MethodResult registerEventLog(EventLog eventLog) throws RuntimeException;
    
}
