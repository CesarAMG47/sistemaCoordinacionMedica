/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sistemacoordinacionmedica.controller;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.ScheduleIncident;
import sistemacoordinacionmedica.model.dao.ScheduleIncidentDAO;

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
    private TableView<ScheduleIncident> tvScheduleIncidents;
    @FXML
    private TableColumn<ScheduleIncident, String> colSubject;
    @FXML
    private TableColumn<ScheduleIncident, String> colBody;
    @FXML
    private TableColumn<ScheduleIncident, String> colIncidentType;
    @FXML
    private TableColumn<ScheduleIncident, LocalDate> dateDone;
    @FXML
    private Button btnEdit;
    @FXML
    private Button btnInsert;
    @FXML
    private Button btnDelete;

    private int studentUserId;
    private final ObservableList<ScheduleIncident> scheduleIncidentsList = FXCollections.observableArrayList();

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (colSubject != null) {
            colSubject.setCellValueFactory(new PropertyValueFactory<>("subject"));
        }
        if (colBody != null) {
            colBody.setCellValueFactory(new PropertyValueFactory<>("body"));
        }
        if (colIncidentType != null) {
            colIncidentType.setCellValueFactory(new PropertyValueFactory<>("incidentType"));
        }
        if (dateDone != null) {
            dateDone.setCellValueFactory(new PropertyValueFactory<>("dateDone"));
        }
        cargarTabla();
    }

    public void setStudentUserId(int studentUserId) {
        this.studentUserId = studentUserId;
        cargarTabla();
    }

    private void cargarTabla() {
        try {
            ScheduleIncidentDAO scheduleIncidentDAO = new ScheduleIncidentDAO();
            List<ScheduleIncident> origen = this.studentUserId > 0
                    ? scheduleIncidentDAO.selectScheduleIncidentsByStudent(this.studentUserId)
                    : scheduleIncidentDAO.listAllScheduleIncidents();

            List<ScheduleIncident> activos = new ArrayList<>();
            for (ScheduleIncident item : origen) {
                if (item != null && item.isActive()) {
                    activos.add(item);
                }
            }

            scheduleIncidentsList.setAll(activos);
            if (tvScheduleIncidents != null) {
                tvScheduleIncidents.setItems(scheduleIncidentsList);
                tvScheduleIncidents.refresh();
            }
        } catch (RuntimeException ex) {
            ex.printStackTrace();
        }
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
            }
        }
    }

    @FXML
    private void handleGoToEditScheduleIncident(ActionEvent event) {
        if (tvScheduleIncidents == null) {
            return;
        }
        ScheduleIncident seleccionado = tvScheduleIncidents.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alert aviso = new Alert(Alert.AlertType.WARNING);
            aviso.setTitle("Selección requerida");
            aviso.setHeaderText(null);
            aviso.setContentText("Debes seleccionar una incidencia de horario de la tabla para editarla.");
            aviso.showAndWait();
            return;
        }

        try {
            URL fxmlUrl = getClass().getResource("/sistemacoordinacionmedica/ui/FXMLEditScheduleIncident.fxml");
            if (fxmlUrl == null) {
                throw new IllegalStateException("No se encontro FXMLEditScheduleIncident.fxml");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent vista = loader.load();

            FXMLEditScheduleIncidentController controller = loader.getController();
            if (controller != null) {
                controller.setStudentUserId(this.studentUserId);
                controller.setScheduleIncident(seleccionado);
            }

            Scene escena = new Scene(vista);
            Stage secondaryStage = new Stage();
            secondaryStage.setScene(escena);
            secondaryStage.initModality(Modality.APPLICATION_MODAL);
            secondaryStage.setTitle("Editar incidencia de horario");
            secondaryStage.showAndWait();
            cargarTabla();
        } catch (IOException | IllegalStateException ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void handleGoToInsertScheduleIncident(ActionEvent event) {
        try {
            URL fxmlUrl = getClass().getResource("/sistemacoordinacionmedica/ui/FXMLInsertScheduleIncident.fxml");
            if (fxmlUrl == null) {
                throw new IllegalStateException("No se encontro FXMLInsertScheduleIncident.fxml");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent vista = loader.load();

            FXMLInsertScheduleIncidentController controller = loader.getController();
            if (controller != null) {
                controller.setStudentUserId(this.studentUserId);
            }

            Scene escena = new Scene(vista);
            Stage secondaryStage = new Stage();
            secondaryStage.setScene(escena);
            secondaryStage.initModality(Modality.APPLICATION_MODAL);
            secondaryStage.setTitle("Registrar incidencia de horario");
            secondaryStage.showAndWait();
            cargarTabla();
        } catch (IOException | IllegalStateException ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void handleDeleteScheduleIncident(ActionEvent event) {
        if (tvScheduleIncidents == null) {
            return;
        }
        ScheduleIncident seleccionado = tvScheduleIncidents.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alert aviso = new Alert(Alert.AlertType.WARNING);
            aviso.setTitle("Selección requerida");
            aviso.setHeaderText(null);
            aviso.setContentText("Debes seleccionar una incidencia de horario de la tabla para eliminarla.");
            aviso.showAndWait();
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmación");
        alert.setHeaderText(null);
        alert.setContentText("¿Deseas continuar con esta acción?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                ScheduleIncidentDAO scheduleIncidentDAO = new ScheduleIncidentDAO();
                MethodResult methodResult = scheduleIncidentDAO.deleteScheduleIncident(seleccionado.getIncidentId());
                if (methodResult != null && !methodResult.isError()) {
                    cargarTabla();
                }
            } catch (RuntimeException ex) {
                ex.printStackTrace();
            }
        }
    }

}