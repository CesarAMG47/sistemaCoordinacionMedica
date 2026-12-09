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
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.stage.Modality;
import static javafx.stage.Modality.APPLICATION_MODAL;
import javafx.stage.Stage;
import sistemacoordinacionmedica.SistemaCoordinacionMedica;
import sistemacoordinacionmedica.domain.pojo.User;
import sistemacoordinacionmedica.utils.Utils;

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
    @FXML
    private Button btnLogOut;
    @FXML
    private Button btnSubject;
    @FXML
    private Button btnCourse;
    @FXML
    private Button btnWeeklySchedule;
    @FXML
    private Button btnStudent;
    @FXML
    private Button btnDoctor;
    @FXML
    private Button btnLogs;
    @FXML
    private Button btnDocument;
    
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

    @FXML
    private void handleLogOut() {
        Alert alertLogOut = new Alert(Alert.AlertType.CONFIRMATION);
        alertLogOut.setTitle("Cerrar sesión");
        alertLogOut.setHeaderText(null);
        alertLogOut.setResizable(false);
        alertLogOut.setContentText("¿Está segur@ de cerrar sesión?");

        Optional<ButtonType> result = alertLogOut.showAndWait();
        ButtonType btnResult = result.orElse(ButtonType.CANCEL);

        if (btnResult == ButtonType.OK) {
            goToLogin();
        } else {
            alertLogOut.close();
        }
    }

    @FXML
    private void handleGoToManageSubjects(ActionEvent event) {
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource(""
                    + "/sistemacoordinacionmedica/ui/FXMLManageSubjects.fxml"));
            Parent vista = loader.load();
            FXMLManageSubjectsController controller = loader.getController();
            controller.getInfoStaff(userInfo.getUserId());
            
            Scene escena = new Scene(vista);
            Stage secondaryStage = new Stage();
            secondaryStage.setScene(escena);
            secondaryStage.initModality(APPLICATION_MODAL);
            secondaryStage.setTitle("Administracion de Estudiantes");
            secondaryStage.showAndWait();
        }catch (IOException ex){
            ex.printStackTrace();
        }
    }

    @FXML
    private void handleGoToManageCourses(ActionEvent event) {
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource(""
                    + "/sistemacoordinacionmedica/ui/FXMLManageCourses.fxml"));
            Parent vista = loader.load();
            FXMLManageCoursesController controller = loader.getController();
            controller.getInfoStaff(userInfo.getUserId());
            
            Scene escena = new Scene(vista);
            Stage secondaryStage = new Stage();
            secondaryStage.setScene(escena);
            secondaryStage.initModality(APPLICATION_MODAL);
            secondaryStage.setTitle("Administracion de Estudiantes");
            secondaryStage.showAndWait();
        }catch (IOException ex){
            ex.printStackTrace();
        }
    }

    @FXML
    private void handleGoToManageSchedule(ActionEvent event) {
    }

    @FXML
    private void handleGoToManageStudents(ActionEvent event) {
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource(""
                    + "/sistemacoordinacionmedica/ui/FXMLManageStudents.fxml"));
            Parent vista = loader.load();
            FXMLManageStudentsController controller = loader.getController();
            controller.getInfoStaff(userInfo.getUserId());
            
            Scene escena = new Scene(vista);
            Stage secondaryStage = new Stage();
            secondaryStage.setScene(escena);
            secondaryStage.initModality(APPLICATION_MODAL);
            secondaryStage.setTitle("Administracion de Estudiantes");
            secondaryStage.showAndWait();
        }catch (IOException ex){
            ex.printStackTrace();
        }
    }
    
    private void goToLogin(){
        try {
            Stage stage = (Stage) lblUser.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SistemaCoordinacionMedica.class.getResource("ui/FXMLLogin.fxml"));
            Parent view = loader.load();
            FXMLLoginController controller = loader.getController();
            
            Scene escena = new Scene(view);
            stage.setScene(escena);
            stage.setTitle("Iniciar sesión");
            stage.show();
        } catch (IOException ex) {
            Utils.showSimpleAlert("Error", 
                    ex.getMessage(), Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void handleOnMouseEntered(MouseEvent event) {
        Stage stage = (Stage) lblUser.getScene().getWindow();
        Scene scene = stage.getScene();
        scene.setCursor(Cursor.HAND);
    }

    @FXML
    private void handleOnMouseExit(MouseEvent event) {
        Stage stage = (Stage) lblUser.getScene().getWindow();
        Scene scene = stage.getScene();
        scene.setCursor(Cursor.DEFAULT);
    }

    @FXML
    private void handleGoToManageDoctors(ActionEvent event) {
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource(""
                    + "/sistemacoordinacionmedica/ui/FXMLManageDoctors.fxml"));
            Parent vista = loader.load();
            FXMLManageDoctorsController controller = loader.getController();
            controller.getInfoStaff(userInfo.getUserId());
            
            Scene escena = new Scene(vista);
            Stage secondaryStage = new Stage();
            // Se puede crear un objeto Stage para reemplazar al primaryStage
            secondaryStage.setScene(escena);
            secondaryStage.initModality(APPLICATION_MODAL);
            secondaryStage.setTitle("Administracion de Estudiantes");
            secondaryStage.showAndWait();
        }catch (IOException ex){
            ex.printStackTrace();
        }
    }

    @FXML
    private void handleGoToManageLogs(ActionEvent event) {
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource(""
                    + "/sistemacoordinacionmedica/ui/FXMLManageLogs.fxml"));
            Parent vista = loader.load();
            FXMLManageLogsController controller = loader.getController();
            controller.getInfoStaff(userInfo.getUserId());
            
            Scene escena = new Scene(vista);
            Stage secondaryStage = new Stage();
            secondaryStage.setScene(escena);
            secondaryStage.initModality(APPLICATION_MODAL);
            secondaryStage.setTitle("Administracion de Estudiantes");
            secondaryStage.showAndWait();
        }catch (IOException ex){
            ex.printStackTrace();
        }
    }

    @FXML
    private void handleGoToMainDocument(ActionEvent event) {
        try {
            URL fxmlUrl = getClass().getResource("/sistemacoordinacionmedica/ui/FXMLMainDocument.fxml");
            if (fxmlUrl == null) {
                throw new IllegalStateException("No se encontro FXMLMainDocument.fxml");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent vista = loader.load();

            FXMLMainDocumentController controller = loader.getController();
            
            Scene escena = new Scene(vista);
            Stage secondaryStage = new Stage();
            secondaryStage.setScene(escena);
            secondaryStage.initModality(Modality.APPLICATION_MODAL);
            secondaryStage.setTitle("Gestion de Documentos");
            secondaryStage.showAndWait();
        } catch (IOException | IllegalStateException ex) {
            ex.printStackTrace();
        }
    }    
}
