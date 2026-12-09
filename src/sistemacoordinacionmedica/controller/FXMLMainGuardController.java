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
public class FXMLMainGuardController implements Initializable {

    @FXML
    private Button btnGoBack;
    @FXML
    private Label lblUser;
    @FXML
    private Button btnDelete;
    @FXML
    private Button btnEdit;
    @FXML
    private Button btnInsert;
    @FXML
    private TableColumn<?, ?> colGuardDate;
    @FXML
    private TableColumn<?, ?> colInputTime;
    @FXML
    private TableColumn<?, ?> colOutputTime;
    @FXML
    private TableColumn<?, ?> colDescription;
    @FXML
    private Button btnAssign;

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
    private void handleDeleteGuard(ActionEvent event) {
    }

    @FXML
    private void handleGoToEditGuard(ActionEvent event) {
    }

    @FXML
    private void handleGoToInsertGuard(ActionEvent event) {
    }

    @FXML
    private void handleGoToAssignGuardToStudent(ActionEvent event) {
    }
    
}
