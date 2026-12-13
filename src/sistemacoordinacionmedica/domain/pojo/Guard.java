/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain.pojo;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 *
 * @author estud
 */
public class Guard {
    
    private int guardId; 
    private int scheduleId; 
    private LocalDate guardDate; 
    private LocalTime inputTime; 
    private LocalTime outputTime; 
    private String description; 
    private boolean active;

    public Guard() {
    }

    public Guard(int guardId, int scheduleId, LocalDate guardDate, LocalTime inputTime, LocalTime outputTime, String description, boolean active) {
        this.guardId = guardId;
        this.scheduleId = scheduleId;
        this.guardDate = guardDate;
        this.inputTime = inputTime;
        this.outputTime = outputTime;
        this.description = description;
        this.active = active;
    }

    public int getGuardId() {
        return guardId;
    }

    public void setGuardId(int guardId) {
        this.guardId = guardId;
    }

    public int getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(int scheduleId) {
        this.scheduleId = scheduleId;
    }

    public LocalDate getGuardDate() {
        return guardDate;
    }

    public void setGuardDate(LocalDate guardDate) {
        this.guardDate = guardDate;
    }

    public LocalTime getInputTime() {
        return inputTime;
    }

    public void setInputTime(LocalTime inputTime) {
        this.inputTime = inputTime;
    }

    public LocalTime getOutputTime() {
        return outputTime;
    }

    public void setOutputTime(LocalTime outputTime) {
        this.outputTime = outputTime;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    
}
