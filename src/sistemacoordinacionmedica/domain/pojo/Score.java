/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain.pojo;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 *
 * @author zerol
 */
public class Score {
    
    private int scoreId;
    private int studentId;
    private int courseInscriptionId;
    private BigDecimal score;
    private LocalDate registerDate;
    private int registeredById;

    public Score() {
    }

    public Score(int scoreId, int studentId, int courseInscriptionId, BigDecimal score, LocalDate registerDate, int registeredById) {
        this.scoreId = scoreId;
        this.studentId = studentId;
        this.courseInscriptionId = courseInscriptionId;
        this.score = score;
        this.registerDate = registerDate;
        this.registeredById = registeredById;
    }

    public int getScoreId() {
        return scoreId;
    }

    public void setScoreId(int scoreId) {
        this.scoreId = scoreId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getCourseInscriptionId() {
        return courseInscriptionId;
    }

    public void setCourseInscriptionId(int courseInscriptionId) {
        this.courseInscriptionId = courseInscriptionId;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public LocalDate getRegisterDate() {
        return registerDate;
    }

    public void setRegisterDate(LocalDate registerDate) {
        this.registerDate = registerDate;
    }

    public int getRegisteredById() {
        return registeredById;
    }

    public void setRegisteredById(int registeredById) {
        this.registeredById = registeredById;
    }
    
    
    
}
