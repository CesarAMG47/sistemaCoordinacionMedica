/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain.pojo;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 *
 * @author estud
 */
public class Document {
    
    private int idOficio;
    private String nombre;
    private String extension;
    private byte[] contenido;
    private LocalDate fechaSubida;
    private LocalTime horaSubida;
    private int idUsuario;
    private int idTipoOficio;

    public Document() {
    }

    public Document(int idOficio, String nombre, String extension, byte[] contenido, LocalDate fechaSubida, LocalTime horaSubida, int idUsuario, int idTipoOficio) {
        this.idOficio = idOficio;
        this.nombre = nombre;
        this.extension = extension;
        this.contenido = contenido;
        this.fechaSubida = fechaSubida;
        this.horaSubida = horaSubida;
        this.idUsuario = idUsuario;
        this.idTipoOficio = idTipoOficio;
    }

    public int getIdOficio() {
        return idOficio;
    }

    public void setIdOficio(int idOficio) {
        this.idOficio = idOficio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getExtension() {
        return extension;
    }

    public void setExtension(String extension) {
        this.extension = extension;
    }

    public byte[] getContenido() {
        return contenido;
    }

    public void setContenido(byte[] contenido) {
        this.contenido = contenido;
    }

    public LocalDate getFechaSubida() {
        return fechaSubida;
    }

    public void setFechaSubida(LocalDate fechaSubida) {
        this.fechaSubida = fechaSubida;
    }

    public LocalTime getHoraSubida() {
        return horaSubida;
    }

    public void setHoraSubida(LocalTime horaSubida) {
        this.horaSubida = horaSubida;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public int getIdTipoOficio() {
        return idTipoOficio;
    }

    public void setIdTipoOficio(int idTipoOficio) {
        this.idTipoOficio = idTipoOficio;
    }
      
}
