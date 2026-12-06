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
public class StadisticReport {
    
    private int idReporte;
    private String clave;
    private LocalDate fechaGenerado;
    private int generadoPor;
    private String parametros;
    private String datosReporte;
    private int idTipoEstadistica;
    private int idOficio;

    public StadisticReport() {
    }

    public StadisticReport(int idReporte, String clave, LocalDate fechaGenerado, int generadoPor, String parametros, String datosReporte, int idTipoEstadistica, int idOficio) {
        this.idReporte = idReporte;
        this.clave = clave;
        this.fechaGenerado = fechaGenerado;
        this.generadoPor = generadoPor;
        this.parametros = parametros;
        this.datosReporte = datosReporte;
        this.idTipoEstadistica = idTipoEstadistica;
        this.idOficio = idOficio;
    }

    public int getIdReporte() {
        return idReporte;
    }

    public void setIdReporte(int idReporte) {
        this.idReporte = idReporte;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public LocalDate getFechaGenerado() {
        return fechaGenerado;
    }

    public void setFechaGenerado(LocalDate fechaGenerado) {
        this.fechaGenerado = fechaGenerado;
    }

    public int getGeneradoPor() {
        return generadoPor;
    }

    public void setGeneradoPor(int generadoPor) {
        this.generadoPor = generadoPor;
    }

    public String getParametros() {
        return parametros;
    }

    public void setParametros(String parametros) {
        this.parametros = parametros;
    }

    public String getDatosReporte() {
        return datosReporte;
    }

    public void setDatosReporte(String datosReporte) {
        this.datosReporte = datosReporte;
    }

    public int getIdTipoEstadistica() {
        return idTipoEstadistica;
    }

    public void setIdTipoEstadistica(int idTipoEstadistica) {
        this.idTipoEstadistica = idTipoEstadistica;
    }

    public int getIdOficio() {
        return idOficio;
    }

    public void setIdOficio(int idOficio) {
        this.idOficio = idOficio;
    }
    
  
}
