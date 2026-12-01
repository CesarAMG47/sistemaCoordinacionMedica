/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sistemacoordinacionmedica.controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import sistemacoordinacionmedica.domain.pojo.User;

/**
 * FXML Controller class
 *
 * @author zerol
 */
public class FXMLMainMenuController implements Initializable {

    private User userInfo;
    @FXML
    private Label lblUser;
    @FXML
    private Label lblRole;
    @FXML
    private Pane panAdministrative;
    
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }
    
    public void initializeInfo(User user){
        this.userInfo = user;
        showInfo();
    }
    
    private void showInfo(){
        if(userInfo != null){
            lblUser.setText("Hola, " + userInfo.getFirstName() + " " + userInfo.getLastNameFirst());
            lblRole.setText("Rol: " + userInfo.getRole());
        }
    }
    
}
