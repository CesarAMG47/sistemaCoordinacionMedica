/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain.pojo;

import java.time.LocalTime;

/**
 *
 * @author zerol
 */
public class SchoolTerm {
    
    private int schoolTermId;
    private String termName;
    private LocalTime effectiveFromTime;
    private LocalTime validUntilTime;

    public SchoolTerm() {
    }

    public SchoolTerm(int schoolTermId, String termName, LocalTime effectiveFromTime, LocalTime validUntilTime) {
        this.schoolTermId = schoolTermId;
        this.termName = termName;
        this.effectiveFromTime = effectiveFromTime;
        this.validUntilTime = validUntilTime;
    }

    public int getSchoolTermId() {
        return schoolTermId;
    }

    public void setSchoolTermId(int schoolTermId) {
        this.schoolTermId = schoolTermId;
    }

    public String getTermName() {
        return termName;
    }

    public void setTermName(String termName) {
        this.termName = termName;
    }

    public LocalTime getEffectiveFromTime() {
        return effectiveFromTime;
    }

    public void setEffectiveFromTime(LocalTime effectiveFromTime) {
        this.effectiveFromTime = effectiveFromTime;
    }

    public LocalTime getValidUntilTime() {
        return validUntilTime;
    }

    public void setValidUntilTime(LocalTime validUntilTime) {
        this.validUntilTime = validUntilTime;
    }
    
    
    
}
