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
public class Guard {
    
    private int idGuardia;
    private int idHorario;
    private LocalDate fechaGuardia;
    private LocalTime horaEntrada;
    private LocalTime horaSalida;
    private String descripcion;

    public Guard() {
    }

    public Guard(int idGuardia, int idHorario, LocalDate fechaGuardia, LocalTime horaEntrada, LocalTime horaSalida, String descripcion) {
        this.idGuardia = idGuardia;
        this.idHorario = idHorario;
        this.fechaGuardia = fechaGuardia;
        this.horaEntrada = horaEntrada;
        this.horaSalida = horaSalida;
        this.descripcion = descripcion;
    }

    public int getIdGuardia() {
        return idGuardia;
    }

    public void setIdGuardia(int idGuardia) {
        this.idGuardia = idGuardia;
    }

    public int getIdHorario() {
        return idHorario;
    }

    public void setIdHorario(int idHorario) {
        this.idHorario = idHorario;
    }

    public LocalDate getFechaGuardia() {
        return fechaGuardia;
    }

    public void setFechaGuardia(LocalDate fechaGuardia) {
        this.fechaGuardia = fechaGuardia;
    }

    public LocalTime getHoraEntrada() {
        return horaEntrada;
    }

    public void setHoraEntrada(LocalTime horaEntrada) {
        this.horaEntrada = horaEntrada;
    }

    public LocalTime getHoraSalida() {
        return horaSalida;
    }

    public void setHoraSalida(LocalTime horaSalida) {
        this.horaSalida = horaSalida;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
   
}
