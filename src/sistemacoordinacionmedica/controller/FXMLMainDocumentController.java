/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sistemacoordinacionmedica.controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;

/**
 * FXML Controller class
 *
 * @author estud
 */
public class FXMLMainDocumentController implements Initializable {

    @FXML
    private Button btnGoBack;
    @FXML
    private Label lblUser;
    @FXML
    private Pane btnTipoEstadistica;
    @FXML
    private Button btnDocumentType;
    @FXML
    private Button btnStadisticType;
    @FXML
    private Button btnGuard;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    @FXML
    private void handleGoToBack(ActionEvent event) {
    }

    @FXML
    private void handleGoToMainDocumentType(ActionEvent event) {
    }

    @FXML
    private void handleGoToStadisticType(ActionEvent event) {
    }

    @FXML
    private void handleGoToMainGuard(ActionEvent event) {
    }
    
}
