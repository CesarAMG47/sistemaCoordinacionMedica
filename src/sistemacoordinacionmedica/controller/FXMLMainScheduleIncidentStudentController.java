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
import javafx.scene.control.TableColumn;

/**
 * FXML Controller class
 *
 * @author estud
 */
public class FXMLMainScheduleIncidentStudentController implements Initializable {

    @FXML
    private Button btnGoBack;
    @FXML
    private Label lblUser;
    @FXML
    private TableColumn<?, ?> colSubject;
    @FXML
    private TableColumn<?, ?> colBody;
    @FXML
    private TableColumn<?, ?> colIncidentType;
    @FXML
    private TableColumn<?, ?> dateDone;
    @FXML
    private Button btnEdit;
    @FXML
    private Button btnInsert;
    @FXML
    private Button btnDelete;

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
    private void handleGoToEditScheduleIncident(ActionEvent event) {
    }

    @FXML
    private void handleGoToInsertScheduleIncident(ActionEvent event) {
    }

    @FXML
    private void handleDeleteScheduleIncident(ActionEvent event) {
    }
    
}
