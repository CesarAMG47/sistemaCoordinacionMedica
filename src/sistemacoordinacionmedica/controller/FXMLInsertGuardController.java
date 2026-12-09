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
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

/**
 * FXML Controller class
 *
 * @author estud
 */
public class FXMLInsertGuardController implements Initializable {

    @FXML
    private Button btnGoBack;
    @FXML
    private Label lblUser;
    @FXML
    private Button btnInsertAndAssignToStudent;
    @FXML
    private Button btnInsert;
    @FXML
    private Button btnCancel;
    @FXML
    private TextArea taDescription;
    @FXML
    private ComboBox<?> cbxOutputTime;
    @FXML
    private ComboBox<?> cbxInputTime;
    @FXML
    private DatePicker dpDate;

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
    private void handleInsertAndAssignToStudent(ActionEvent event) {
    }

    @FXML
    private void handleAccept(ActionEvent event) {
    }

    @FXML
    private void handleCancel(ActionEvent event) {
    }
    
}
