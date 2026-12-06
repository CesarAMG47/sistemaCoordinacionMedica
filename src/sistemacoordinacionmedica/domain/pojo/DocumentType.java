/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain.pojo;

/**
 *
 * @author estud
 */
public class DocumentType {
    private int idTipoOficio;
    private String nombreTipoOficio;
    
    public DocumentType(){    
    }

    public DocumentType(int idTipoOficio, String nombreTipoOficio) {
        this.idTipoOficio = idTipoOficio;
        this.nombreTipoOficio = nombreTipoOficio;
    }

    public int getIdTipoOficio() {
        return idTipoOficio;
    }

    public void setIdTipoOficio(int idTipoOficio) {
        this.idTipoOficio = idTipoOficio;
    }

    public String getNombreTipoOficio() {
        return nombreTipoOficio;
    }

    public void setNombreTipoOficio(String nombreTipoOficio) {
        this.nombreTipoOficio = nombreTipoOficio;
    }
    
    
}
