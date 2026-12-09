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
    
    private int idStadisticType;
    private String nameStadisticType;

    public StatisticType() {
    }

    public StatisticType(int idStadisticType, String nameStadisticType) {
        this.idStadisticType = idStadisticType;
        this.nameStadisticType = nameStadisticType;
    }

    public int getIdStadisticType() {
        return idStadisticType;
    }

    public void setIdStadisticType(int idStadisticType) {
        this.idStadisticType = idStadisticType;
    }

    public String getNameStadisticType() {
        return nameStadisticType;
    }

    public void setNameStadisticType(String nameStadisticType) {
        this.nameStadisticType = nameStadisticType;
    }

}   