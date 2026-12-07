/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.utils;

import sistemacoordinacionmedica.domain.EventLogDomain;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.dao.EventLogDAO;

/**
 *
 * @author zerol
 */
public final class SystemAudit implements IAuditFacade{
    private static SystemAudit instance;
    private EventLogDomain eventLogDomain;

    private SystemAudit() {
        this.eventLogDomain = new EventLogDomain(new EventLogDAO());
    }

    public static synchronized SystemAudit getInstance() {
        if (instance == null) {
            instance = new SystemAudit();
        }
        return instance;
    }

    public void configure(EventLogDomain domain) {
        if (domain != null) this.eventLogDomain = domain;
    }

    @Override
    public void register(int userId, int eventId) {
        if (userId <= 0 || eventId <= 0) return;
        try {
            MethodResult result = eventLogDomain.registerEvent(userId, eventId);
            if (result != null && result.isError()) {
                System.err.println("Bitácora no registrada: " + result.getMensaje());
            }
        } catch (RuntimeException ex) {
            System.err.println("Error al registrar evento: " + ex.getMessage());
        }
    }
}
