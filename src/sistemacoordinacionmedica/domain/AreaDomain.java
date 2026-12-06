/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain;

import java.util.List;
import sistemacoordinacionmedica.domain.interfaces.IAreaRepository;
import sistemacoordinacionmedica.domain.pojo.Area;

/**
 *
 * @author zerol
 */
public class AreaDomain {
    
    private IAreaRepository contract;
    
    public AreaDomain(IAreaRepository contract){
        this.contract = contract;
    }
    
    public List<Area> listAllAreas() throws RuntimeException{
        return contract.listAllAreas();
    }
    
}
