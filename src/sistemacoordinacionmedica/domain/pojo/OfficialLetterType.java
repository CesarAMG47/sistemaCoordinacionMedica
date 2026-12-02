/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain.pojo;

/**
 *
 * @author zerol
 */
public class OfficialLetterType {
    
    private int officialLetterTypeId;
    private String name;

    public OfficialLetterType() {
    }

    public OfficialLetterType(int officialLetterTypeId, String name) {
        this.officialLetterTypeId = officialLetterTypeId;
        this.name = name;
    }

    public int getOfficialLetterTypeId() {
        return officialLetterTypeId;
    }

    public void setOfficialLetterTypeId(int officialLetterTypeId) {
        this.officialLetterTypeId = officialLetterTypeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
    
    
    
}
