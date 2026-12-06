/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package sistemacoordinacionmedica.domain.interfaces;

import java.util.List;
import sistemacoordinacionmedica.domain.pojo.Area;

/**
 *
 * @author zerol
 */
public interface IAreaRepository {
    
    public List<Area> listAllAreas() throws RuntimeException;
    
}
