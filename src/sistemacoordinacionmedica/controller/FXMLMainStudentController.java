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
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import javafx.stage.Stage;
import sistemacoordinacionmedica.domain.pojo.User; // [AGREGADO] Import para recibir el objeto User autenticado

/**
 * FXML Controller class
 *
 * @author estud
 */
public class FXMLMainStudentController implements Initializable {

    @FXML
    private Button btnRegresar;
    @FXML
    private Label lblUsuario;
    @FXML
    private Button btnAsistencia;
    @FXML
    private Button btnRegistrarInscripcion;
    @FXML
    private Button btnIncidenciaHorario;

    private User loggedStudent; // [AGREGADO] Guarda el usuario del alumno en sesión
    private int studentUserId;
    private int idStudent; // [AGREGADO] Guarda el id de usuario del alumno
    private int setStudentUserId;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    public void initializeInfo(User user) { // [METODO AGREGADO] Recibe al alumno desde FXMLLoginController y muestra su nombre
        this.loggedStudent = user;
        if (user != null) {
            this.studentUserId = user.getUserId();
            this.idStudent = user.getUserId();
            lblUsuario.setText("Hola, " + user.getFirstName() + " " + user.getLastNameFirst());
        } // [AGREGADO]
    } // [METODO AGREGADO]
    public void setStudentUserId(int setStudentUserId) {
        this.setStudentUserId = setStudentUserId;
    }

    public int getIdStudent() {
        return idStudent;
    }
    @FXML
    private void handleGoToBack(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmación");
        alert.setHeaderText(null);
        alert.setContentText("¿Deseas continuar con esta acción?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            
            try {
                Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                currentStage.close();
            } catch (NullPointerException | ClassCastException ex) {
                ex.printStackTrace();
            }finally{
                try {
                    URL fxmlUrl = getClass().getResource("/sistemacoordinacionmedica/ui/FXMLLogin.fxml");
                    if (fxmlUrl == null) {
                        throw new IllegalStateException("No se encontro FXMLLogin.fxml");
                    }

                    FXMLLoader loader = new FXMLLoader(fxmlUrl);
                    Parent vista = loader.load();

                    FXMLLoginController controller = loader.getController();
                    
                    Scene escena = new Scene(vista);
                    Stage secondaryStage = new Stage();
                    secondaryStage.setScene(escena);
                    secondaryStage.initModality(Modality.APPLICATION_MODAL);
                    secondaryStage.setTitle("Gestion de Guardias");
                    secondaryStage.showAndWait();
                } catch (IOException | IllegalStateException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    @FXML
    private void handleGoToMainAttendance(ActionEvent event) {
        try {
            URL fxmlUrl = getClass().getResource("/sistemacoordinacionmedica/ui/FXMLMainAttendance.fxml");
            if (fxmlUrl == null) {
                throw new IllegalStateException("No se encontro FXMLMainAttendance.fxml");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent vista = loader.load();

            FXMLMainAttendanceController controller = loader.getController();
            controller.setStudentUserId(this.studentUserId); // [AGREGADO] Pasa el id del alumno al controlador de asistencia
            Scene escena = new Scene(vista);
            Stage secondaryStage = new Stage();
            secondaryStage.setScene(escena);
            secondaryStage.initModality(Modality.APPLICATION_MODAL);
            secondaryStage.setTitle("Gestion de Guardias");
            secondaryStage.showAndWait();
        } catch (IOException | IllegalStateException ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void handleGoToCourseInscription(ActionEvent event) {
        try {
            URL fxmlUrl = getClass().getResource("/sistemacoordinacionmedica/ui/FXMLMainCourseInscription.fxml");
            if (fxmlUrl == null) {
                throw new IllegalStateException("No se encontro FXMLMainCourseInscription.fxml");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent vista = loader.load();

            FXMLMainCourseInscriptionController controller = loader.getController();
            controller.setStudentUserId(this.studentUserId); // [AGREGADO] Pasa el id del alumno al controlador de inscripción
            Scene escena = new Scene(vista);
            Stage secondaryStage = new Stage();
            secondaryStage.setScene(escena);
            secondaryStage.initModality(Modality.APPLICATION_MODAL);
            secondaryStage.setTitle("Gestion de Guardias");
            secondaryStage.showAndWait();
        } catch (IOException | IllegalStateException ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void handleGoToScheduleIncident(ActionEvent event) {
        try {
            URL fxmlUrl = getClass().getResource("/sistemacoordinacionmedica/ui/FXMLMainScheduleIncident.fxml");
            if (fxmlUrl == null) {
                throw new IllegalStateException("No se encontro FXMLMainScheduleIncident.fxml");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent vista = loader.load();

            FXMLMainScheduleIncidentStudentController controller = loader.getController();
            controller.setStudentUserId(this.studentUserId); // [AGREGADO] Pasa el id del alumno al controlador de inscripción
            Scene escena = new Scene(vista);
            Stage secondaryStage = new Stage();
            secondaryStage.setScene(escena);
            secondaryStage.initModality(Modality.APPLICATION_MODAL);
            secondaryStage.setTitle("Gestion de Guardias");
            secondaryStage.showAndWait();
        } catch (IOException | IllegalStateException ex) {
            ex.printStackTrace();
        }
    }
    
}
