/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain.pojo;

import java.time.LocalDate;

/**
 *
 * @author zerol
 */
public class StatisticalReport {
    
    private int statisticalReportId;
    private String reportKey;
    private LocalDate generatedId;
    private int generatedById;
    private String parameters;
    private String reportData;
    private int statisticType;
    private int officialLetterId;

    public StatisticalReport() {
    }

    public StatisticalReport(int statisticalReportId, String reportKey, LocalDate generatedId, int generatedById, String parameters, String reportData, int statisticType, int officialLetterId) {
        this.statisticalReportId = statisticalReportId;
        this.reportKey = reportKey;
        this.generatedId = generatedId;
        this.generatedById = generatedById;
        this.parameters = parameters;
        this.reportData = reportData;
        this.statisticType = statisticType;
        this.officialLetterId = officialLetterId;
    }

    public int getStatisticalReportId() {
        return statisticalReportId;
    }

    public void setStatisticalReportId(int statisticalReportId) {
        this.statisticalReportId = statisticalReportId;
    }

    public String getReportKey() {
        return reportKey;
    }

    public void setReportKey(String reportKey) {
        this.reportKey = reportKey;
    }

    public LocalDate getGeneratedId() {
        return generatedId;
    }

    public void setGeneratedId(LocalDate generatedId) {
        this.generatedId = generatedId;
    }

    public int getGeneratedById() {
        return generatedById;
    }

    public void setGeneratedById(int generatedById) {
        this.generatedById = generatedById;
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

    public int getStatisticType() {
        return statisticType;
    }

    public void setStatisticType(int statisticType) {
        this.statisticType = statisticType;
    }

    public int getOfficialLetterId() {
        return officialLetterId;
    }

    public void setOfficialLetterId(int officialLetterId) {
        this.officialLetterId = officialLetterId;
    }
    
    
    
}
