/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain.pojo;

import java.time.LocalDate;

/**
 *
 * @author estud
 */
public class ScheduleIncident {
    
    private int idIncidencia;
    private int idEstudiante;
    private String asunto;
    private String cuerpo;
    private String tipoIncidencia;
    private LocalDate fechaRealizado;
    private int idOficio;

    public ScheduleIncident() {
    }

    public ScheduleIncident(int idIncidencia, int idEstudiante, String asunto, String cuerpo, String tipoIncidencia, LocalDate fechaRealizado, int idOficio) {
        this.idIncidencia = idIncidencia;
        this.idEstudiante = idEstudiante;
        this.asunto = asunto;
        this.cuerpo = cuerpo;
        this.tipoIncidencia = tipoIncidencia;
        this.fechaRealizado = fechaRealizado;
        this.idOficio = idOficio;
    }

    public int getIdIncidencia() {
        return idIncidencia;
    }

    public void setIdIncidencia(int idIncidencia) {
        this.idIncidencia = idIncidencia;
    }

    public int getIdEstudiante() {
        return idEstudiante;
    }

    public void setIdEstudiante(int idEstudiante) {
        this.idEstudiante = idEstudiante;
    }

    public String getAsunto() {
        return asunto;
    }

    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    public String getCuerpo() {
        return cuerpo;
    }

    public void setCuerpo(String cuerpo) {
        this.cuerpo = cuerpo;
    }

    public String getTipoIncidencia() {
        return tipoIncidencia;
    }

    public void setTipoIncidencia(String tipoIncidencia) {
        this.tipoIncidencia = tipoIncidencia;
    }

    public LocalDate getFechaRealizado() {
        return fechaRealizado;
    }

    public void setFechaRealizado(LocalDate fechaRealizado) {
        this.fechaRealizado = fechaRealizado;
    }

    public int getIdOficio() {
        return idOficio;
    }

    public void setIdOficio(int idOficio) {
        this.idOficio = idOficio;
    }
    
    
}
