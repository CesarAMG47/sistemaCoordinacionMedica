/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain.pojo;

/**
 *
 * @author zerol
 */
public class StatisticType {
    
    private int statisticTypeId;
    private String name;

    public StatisticType() {
    }

    public StatisticType(int statisticTypeId, String name) {
        this.statisticTypeId = statisticTypeId;
        this.name = name;
    }

    public int getStatisticTypeId() {
        return statisticTypeId;
    }

    public void setStatisticTypeId(int statisticTypeId) {
        this.statisticTypeId = statisticTypeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
    
    
    
}
