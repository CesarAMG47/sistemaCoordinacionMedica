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
    private int documentTypeId;
    private String documentTypeName;
    private boolean active;
    
    public DocumentType(){    
    }

    public DocumentType(int documentTypeId, String documentTypeName, boolean active) {
        this.documentTypeId = documentTypeId;
        this.documentTypeName = documentTypeName;
        this.active = active;
    }

    public int getDocumentTypeId() {
        return documentTypeId;
    }

    public void setDocumentTypeId(int documentTypeId) {
        this.documentTypeId = documentTypeId;
    }

    public String getDocumentTypeName() {
        return documentTypeName;
    }

    public void setDocumentTypeName(String documentTypeName) {
        this.documentTypeName = documentTypeName;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    
}
