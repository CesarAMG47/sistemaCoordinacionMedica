/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain.pojo;

/**
 *
 * @author estud
 */
public class StatisticType {
    
    private int idEstadisticaTipo;
    private String nombreTipoEstadistica;

    public StatisticType(int idEstadisticaTipo, String nombreTipoEstadistica) {
        this.idEstadisticaTipo = idEstadisticaTipo;
        this.nombreTipoEstadistica = nombreTipoEstadistica;
    }

    public StatisticType() {
    }

    public int getIdEstadisticaTipo() {
        return idEstadisticaTipo;
    }

    public void setIdEstadisticaTipo(int idEstadisticaTipo) {
        this.idEstadisticaTipo = idEstadisticaTipo;
    }

    public String getNombreTipoEstadistica() {
        return nombreTipoEstadistica;
    }

    public void setNombreTipoEstadistica(String nombreTipoEstadistica) {
        this.nombreTipoEstadistica = nombreTipoEstadistica;
    }

}
