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
    
    // Uso solamente para Personal Administrativo
    public List<EventLog> listAllEventLogs() throws RuntimeException;
    
    // Uso publico para todo tipo de usuario: Todo usuario puede acceder a su bitácora de acciones
    public List<EventLog> listAllEventLogsById(int userId) throws RuntimeException;
    
    // Para ver los detalles de un registro en concreto
    public EventLog selectEventLog(int eventLogId) throws RuntimeException;
    
    // Dentro del sistema, encargado de registrar toda clase de eventos
    public MethodResult registerEventLog(EventLog eventLog) throws RuntimeException;
    
}
