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
public class AttendanceReport {
    
    private int attendanceReportId;
    private LocalDate generatedDate;
    private String areaName;
    private int officialLetterId;
    private int userId;

    public AttendanceReport() {
    }

    public AttendanceReport(int attendanceReportId, LocalDate generatedDate, String areaName, int officialLetterId, int userId) {
        this.attendanceReportId = attendanceReportId;
        this.generatedDate = generatedDate;
        this.areaName = areaName;
        this.officialLetterId = officialLetterId;
        this.userId = userId;
    }

    public int getAttendanceReportId() {
        return attendanceReportId;
    }

    public void setAttendanceReportId(int attendanceReportId) {
        this.attendanceReportId = attendanceReportId;
    }

    public LocalDate getGeneratedDate() {
        return generatedDate;
    }

    public void setGeneratedDate(LocalDate generatedDate) {
        this.generatedDate = generatedDate;
    }

    public String getAreaName() {
        return areaName;
    }

    public void setAreaName(String areaName) {
        this.areaName = areaName;
    }

    public int getOfficialLetterId() {
        return officialLetterId;
    }

    public void setOfficialLetterId(int officialLetterId) {
        this.officialLetterId = officialLetterId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    
    
}
