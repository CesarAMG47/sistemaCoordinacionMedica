/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain.pojo;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 *
 * @author zerol
 */
public class OfficialLetter {
    
    private int officialLetterId;
    private String name;
    private String extension;
    private byte[] content;
    private LocalDate uploadDate;
    private LocalTime uploadTime;
    private int userId;
    private int officialLetterTypeId;

    public OfficialLetter() {
    }

    public OfficialLetter(int officialLetterId, String name, String extension, byte[] content, LocalDate uploadDate, LocalTime uploadTime, int userId, int officialLetterTypeId) {
        this.officialLetterId = officialLetterId;
        this.name = name;
        this.extension = extension;
        this.content = content;
        this.uploadDate = uploadDate;
        this.uploadTime = uploadTime;
        this.userId = userId;
        this.officialLetterTypeId = officialLetterTypeId;
    }

    public int getOfficialLetterId() {
        return officialLetterId;
    }

    public void setOfficialLetterId(int officialLetterId) {
        this.officialLetterId = officialLetterId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getExtension() {
        return extension;
    }

    public void setExtension(String extension) {
        this.extension = extension;
    }

    public byte[] getContent() {
        return content;
    }

    public void setContent(byte[] content) {
        this.content = content;
    }

    public LocalDate getUploadDate() {
        return uploadDate;
    }

    public void setUploadDate(LocalDate uploadDate) {
        this.uploadDate = uploadDate;
    }

    public LocalTime getUploadTime() {
        return uploadTime;
    }

    public void setUploadTime(LocalTime uploadTime) {
        this.uploadTime = uploadTime;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getOfficialLetterTypeId() {
        return officialLetterTypeId;
    }

    public void setOfficialLetterTypeId(int officialLetterTypeId) {
        this.officialLetterTypeId = officialLetterTypeId;
    }
    
    
    
}
