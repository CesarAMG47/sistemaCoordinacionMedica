/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain.pojo;

import java.time.LocalDate;

/**
 *
 * @author estud
 */
public class StadisticReport {
    
    private int reportId; 
    private String key; 
    private LocalDate generatedDate; 
    private int generatedBy; 
    private String parameters; 
    private String reportData; 
    private int statTypeId; 
    private int documentId; 
    private boolean active;

    public StadisticReport() {
    }

    public StadisticReport(int reportId, String key, LocalDate generatedDate, int generatedBy, String parameters, String reportData, int statTypeId, int documentId, boolean active) {
        this.reportId = reportId;
        this.key = key;
        this.generatedDate = generatedDate;
        this.generatedBy = generatedBy;
        this.parameters = parameters;
        this.reportData = reportData;
        this.statTypeId = statTypeId;
        this.documentId = documentId;
        this.active = active;
    }

    public int getReportId() {
        return reportId;
    }

    public void setReportId(int reportId) {
        this.reportId = reportId;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public LocalDate getGeneratedDate() {
        return generatedDate;
    }

    public void setGeneratedDate(LocalDate generatedDate) {
        this.generatedDate = generatedDate;
    }

    public int getGeneratedBy() {
        return generatedBy;
    }

    public void setGeneratedBy(int generatedBy) {
        this.generatedBy = generatedBy;
    }

    public String getParameters() {
        return parameters;
    }

    public void setParameters(String parameters) {
        this.parameters = parameters;
    }

    public String getReportData() {
        return reportData;
    }

    public void setReportData(String reportData) {
        this.reportData = reportData;
    }

    public int getStatTypeId() {
        return statTypeId;
    }

    public void setStatTypeId(int statTypeId) {
        this.statTypeId = statTypeId;
    }

    public int getDocumentId() {
        return documentId;
    }

    public void setDocumentId(int documentId) {
        this.documentId = documentId;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    
} 