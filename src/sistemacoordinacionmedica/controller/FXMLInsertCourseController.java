/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sistemacoordinacionmedica.controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;

/**
 * FXML Controller class
 *
 * @author zerol
 */
public class FXMLInsertCourseController implements Initializable {

    @FXML
    private ImageView imgGoBack;
    @FXML
    private TextField txtCode;
    @FXML
    private TextField txtRoom;
    @FXML
    private ComboBox<?> cboName;
    @FXML
    private Button btnInsert;
    @FXML
    private CheckBox chkMonday;
    @FXML
    private CheckBox chkTuesday;
    @FXML
    private CheckBox chkWednesday;
    @FXML
    private CheckBox chkThursday;
    @FXML
    private CheckBox chkFriday;
    @FXML
    private TextField txtEntryMonday;
    @FXML
    private TextField txtExitMonday;
    @FXML
    private TextField txtEntryTuesday;
    @FXML
    private TextField txtExitTuesday;
    @FXML
    private TextField txtEntryWednesday;
    @FXML
    private TextField txtExitWednesday;
    @FXML
    private TextField txtEntryThursday;
    @FXML
    private TextField txtExitThursday;
    @FXML
    private TextField txtEntryFriday;
    @FXML
    private TextField txtExitFriday;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    @FXML
    private void cerrarVentana(MouseEvent event) {
    }
    
}
