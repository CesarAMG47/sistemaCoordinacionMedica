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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;

/**
 * FXML Controller class
 *
 * @author zerol
 */
public class FXMLManageStudentsController implements Initializable {

    @FXML
    private ImageView imgGoBack;
    @FXML
    private TextField txtSearchStudent;
    @FXML
    private Button btnSearch;
    @FXML
    private Button btnInsert;
    @FXML
    private Button btnEdit;
    @FXML
    private Button btnDisable;
    @FXML
    private TableView<?> tbvCourses;
    @FXML
    private TableColumn<?, ?> colCode;
    @FXML
    private TableColumn<?, ?> colName;
    @FXML
    private TableColumn<?, ?> colLastNameFirst;
    @FXML
    private TableColumn<?, ?> colLastNameSecond;
    @FXML
    private TableColumn<?, ?> colEmail;
    @FXML
    private TableColumn<?, ?> colArea;
    @FXML
    private TableColumn<?, ?> colYearIntroduction;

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
