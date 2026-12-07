/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import sistemacoordinacionmedica.domain.interfaces.IEventLogRepository;
import sistemacoordinacionmedica.domain.pojo.EventLog;
import sistemacoordinacionmedica.domain.pojo.MethodResult;

/**
 *
 * @author zerol
 */
public class EventLogDomain {
    
    private static final int INVALID_ID = 0;
    private final IEventLogRepository contract;
    
    public static final int EVENT_LOGIN_SUCCESS = 1;
    public static final int EVENT_LOGIN_FAILED = 2;
    public static final int EVENT_USER_REGISTER_OR_UPDATE = 3;
    public static final int EVENT_USER_STATUS_OR_PASSWORD_CHANGE = 4;
    public static final int EVENT_SUBJECT_REGISTER = 5;
    public static final int EVENT_SUBJECT_EDIT_OR_DELETE = 6;
    public static final int EVENT_COURSE_REGISTER = 7;
    public static final int EVENT_COURSE_EDIT_OR_DEACTIVATE = 8;
    public static final int EVENT_ENROLLMENT_REGISTER_OR_STATUS_CHANGE = 9;
    public static final int EVENT_GRADE_REGISTER_OR_UPDATE = 10;
    public static final int EVENT_RESIDENCE_CERTIFICATE_UPLOAD_OR_VALIDATE = 11;
    public static final int EVENT_ATTENDANCE_REGISTER = 12;
    public static final int EVENT_SCHEDULE_ASSIGN_OR_MODIFY = 13;
    public static final int EVENT_SCHEDULE_INCIDENT_REGISTER = 14;
    public static final int EVENT_TUTORSHIP_ASSIGN_OR_STATUS_CHANGE = 15;
    public static final int EVENT_OFFICIAL_DOCUMENT_UPLOAD_OR_CLASSIFY = 16;
    public static final int EVENT_REPORT_GENERATE = 17;
    public static final int EVENT_MESSAGE_SEND_OR_READ = 18;
    

    public EventLogDomain(IEventLogRepository contract) {
        this.contract = contract;
    }
    
    public List<EventLog> listAllEventLogs() throws RuntimeException {
        List<EventLog> logs = contract.listAllEventLogs();
        return logs != null ? logs : Collections.emptyList();
    }

    public List<EventLog> listAllEventLogsById(int userId) throws RuntimeException {
        if (userId <= INVALID_ID) {
            return Collections.emptyList();
        }
        List<EventLog> logs = contract.listAllEventLogsById(userId);
        return logs != null ? logs : Collections.emptyList();
    }

    public EventLog selectEventLog(int eventLogId) throws RuntimeException {
        if (eventLogId <= INVALID_ID) {
            return null;
        }
        return contract.selectEventLog(eventLogId);
    }

    public MethodResult registerEventLog(EventLog eventLog) throws RuntimeException {
        MethodResult validationResult = validateEventLog(eventLog);
        if (validationResult.isError()) {
            return validationResult;
        }

        if (eventLog.getEventDateTime() == null) {
            eventLog.setEventDateTime(LocalDateTime.now());
        }

        return contract.registerEventLog(eventLog);
    }

    public MethodResult registerEvent(int userId, int eventId) throws RuntimeException {
        EventLog eventLog = new EventLog();
        eventLog.setUserId(userId);
        eventLog.setEventId(eventId);
        eventLog.setEventDateTime(LocalDateTime.now());
        return registerEventLog(eventLog);
    }

    public MethodResult validateEventLog(EventLog eventLog) {
        MethodResult result = new MethodResult();

        if (eventLog == null) {
            result.setError(true);
            result.setMensaje("El registro de bitácora no puede ser nulo.");
            return result;
        }

        if (eventLog.getUserId() <= INVALID_ID) {
            result.setError(true);
            result.setMensaje("Debe especificar un identificador de usuario válido.");
            return result;
        }

        if (eventLog.getEventId() <= INVALID_ID) {
            result.setError(true);
            result.setMensaje("Debe especificar un identificador de evento válido.");
            return result;
        }

        result.setError(false);
        result.setMensaje("Datos de bitácora válidos.");
        return result;
    }
    
}
