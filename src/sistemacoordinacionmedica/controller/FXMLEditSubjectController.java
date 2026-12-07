/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sistemacoordinacionmedica.controller;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import sistemacoordinacionmedica.SistemaCoordinacionMedica;
import sistemacoordinacionmedica.domain.SubjectDomain;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.Subject;
import sistemacoordinacionmedica.model.dao.SubjectDAO;
import sistemacoordinacionmedica.utils.InputFilter;
import sistemacoordinacionmedica.utils.Utils;

/**
 * FXML Controller class
 *
 * @author zerol
 */
public class FXMLEditSubjectController implements Initializable {

    private Subject subjectToEdit;
    private int staffUserId;
    SubjectDomain subjectDomain;
    
    @FXML
    private ImageView imgGoBack;
    @FXML
    private TextField txtName;
    @FXML
    private TextArea txaDescription;
    @FXML
    private Button btnInsert;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        applyInputFilter();
    }    

    void getSelectedSubjectAndStaff(Subject selectedSubject, int staffUserId) {
        this.subjectToEdit = selectedSubject;
        if (subjectToEdit != null) {
            txtName.setText(subjectToEdit.getName());
            txaDescription.setText(subjectToEdit.getDescription());
        }
        this.staffUserId = staffUserId;
        this.subjectDomain = new SubjectDomain(new SubjectDAO(), staffUserId);
    }

    @FXML
    private void handleOnMouseEntered(MouseEvent event) {
        Stage stage = (Stage) txtName.getScene().getWindow();
        Scene scene = stage.getScene();
        scene.setCursor(Cursor.HAND);
    }

    @FXML
    private void handleOnMouseExit(MouseEvent event) {
        Stage stage = (Stage) txtName.getScene().getWindow();
        Scene scene = stage.getScene();
        scene.setCursor(Cursor.DEFAULT);
    }
    
    private void applyInputFilter(){
        InputFilter.applyFilter(txtName, InputFilter.NAME_PATTERN, 50);
        InputFilter.applyFilter(txaDescription, InputFilter.ALPHANUMERIC_PATTERN, 255);
    }

    @FXML
    private void handleGoToManageSubjects(MouseEvent event) {
        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationAlert.setTitle("Cancelar edición");
        confirmationAlert.setHeaderText(null);
        confirmationAlert.setContentText(
                "¿Está segur@ de cancelar la edición en curso de la materia " 
                        + subjectToEdit.getName() + " ?");

        ButtonType acceptButton = new ButtonType("Aceptar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirmationAlert.getButtonTypes().setAll(acceptButton, cancelButton);

        Optional<ButtonType> resultChoice = confirmationAlert.showAndWait();
        if (!resultChoice.isPresent() || resultChoice.get() != acceptButton) {
            return;
        }
        
        goToManageSubjects();
    }
    
    private void goToManageSubjects(){
        try {
            Stage stage = (Stage) txtName.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SistemaCoordinacionMedica.class.
                    getResource("ui/FXMLManageSubjects.fxml"));
            Parent view = loader.load();
            FXMLManageSubjectsController controller = loader.getController();
            controller.getInfoStaff(staffUserId);
            
            Scene escena = new Scene(view);
            stage.setScene(escena);
            stage.setTitle("Administracion de Materias");
            stage.show();
        } catch (IOException ex) {
            Utils.showSimpleAlert("Error", 
                    ex.getMessage(), Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void handleEditSubject(ActionEvent event) {
        if (subjectToEdit == null) {
            Utils.showSimpleAlert("Sin materia seleccionada",
                    "No se encontró una materia válida para actualizar.",
                    Alert.AlertType.WARNING);
            return;
        }

        subjectToEdit.setName(txtName.getText() != null ? txtName.getText().trim() : "");
        subjectToEdit.setDescription(txaDescription.getText() != null
                ? txaDescription.getText().trim()
                : "");

        try {
            MethodResult result = subjectDomain.editSubject(subjectToEdit);
            if (result.isError()) {
                Utils.showSimpleAlert("Validación de datos", result.getMensaje(),
                        Alert.AlertType.WARNING);
                return;
            }

            Utils.showSimpleAlert("Actualización exitosa", result.getMensaje(),
                    Alert.AlertType.INFORMATION);
            goToManageSubjects();
        } catch (RuntimeException exception) {
            Utils.showSimpleAlert("Error del sistema", exception.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }
    
}
