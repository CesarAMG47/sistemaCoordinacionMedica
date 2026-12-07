/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */

package sistemacoordinacionmedica.controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.Initializable;
import sistemacoordinacionmedica.domain.pojo.User;

/**
 * FXML Controller class
 *
 * @author estud
 */
public class FXMLMainStudentController implements Initializable {
   
    User studentUser;
    
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    void initializeInfo(User user) {
        this.studentUser = user;
    }

}
