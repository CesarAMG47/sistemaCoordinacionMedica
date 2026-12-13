/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sistemacoordinacionmedica.controller;

import java.net.URL;
import java.time.LocalDate;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.ScheduleIncident;
import sistemacoordinacionmedica.model.dao.ScheduleIncidentDAO;
import sistemacoordinacionmedica.utils.Utils;

/**
 * FXML Controller class
 *
 * @author estud
 */
public class FXMLInsertScheduleIncidentController implements Initializable {

    private static final int MAX_TEXT_LENGTH = 150;
    private static final int ACTIVE_STATUS = 1;

    private int studentUserId;
    private int attendanceId;

    @FXML
    private Button btnGoBack;
    @FXML
    private Label lblUser;
    @FXML
    private Button btnAccept;
    @FXML
    private Button btnCancel;
    @FXML
    private Label lblDateDone;
    @FXML
    private ComboBox<String> cbxIncidentType;
    @FXML
    private TextArea taBody;
    @FXML
    private TextField tfSubject;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        loadIncidentTypes();
        if (lblDateDone != null) {
            lblDateDone.setText(LocalDate.now().toString());
        }
    }

    private void loadIncidentTypes() {
        ObservableList<String> incidentTypes = FXCollections.observableArrayList("internas", "externas");
        cbxIncidentType.setItems(incidentTypes);
    }

    void setStudentUserId(int studentUserId) {
        this.studentUserId = studentUserId;
    }

    void setAttendanceId(int attendanceId) {
        this.attendanceId = attendanceId;
    }

    void initIncidentData(int studentUserId, int attendanceId) {
        this.studentUserId = studentUserId;
        this.attendanceId = attendanceId;
    }

    private boolean isValidTextField(String value) {
        if (value == null) {
            return false;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_TEXT_LENGTH) {
            return false;
        }
        return trimmed.matches("^[\\p{L}\\s.,;:¿?¡!()-]+$");
    }

    private boolean validateIncidentForm() {
        String subject = tfSubject.getText();
        String body = taBody.getText();
        String incidentType = cbxIncidentType.getValue();

        if (!isValidTextField(subject)) {
            Utils.showSimpleAlert("Validación", "El asunto es obligatorio, debe ser texto y no superar 150 caracteres.", Alert.AlertType.WARNING);
            return false;
        }

        if (!isValidTextField(body)) {
            Utils.showSimpleAlert("Validación", "El cuerpo es obligatorio, debe ser texto y no superar 150 caracteres.", Alert.AlertType.WARNING);
            return false;
        }

        if (incidentType == null || incidentType.trim().isEmpty()) {
            Utils.showSimpleAlert("Validación", "Debes seleccionar el tipo de incidencia.", Alert.AlertType.WARNING);
            return false;
        }

        return true;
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
    private void handleAccept(ActionEvent event) {
        if (!validateIncidentForm()) {
            return;
        }

        if (this.studentUserId <= 0) {
            Utils.showSimpleAlert("Validación", "No se recibió un identificador válido de estudiante.", Alert.AlertType.WARNING);
            return;
        }

        ScheduleIncident incident = new ScheduleIncident();
        incident.setStudentId(this.studentUserId);
        incident.setAttendanceId(this.attendanceId);
        incident.setSubject(tfSubject.getText().trim());
        incident.setBody(taBody.getText().trim());
        incident.setIncidentType(cbxIncidentType.getValue().trim());
        incident.setDateDone(LocalDate.now());
        incident.setActive(true);

        try {
            ScheduleIncidentDAO dao = new ScheduleIncidentDAO();
            MethodResult result = dao.insertScheduleIncident(incident);
            if (!result.isError()) {
                Utils.showSimpleAlert("Registro exitoso", result.getMensaje(), Alert.AlertType.INFORMATION);
                Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                currentStage.close();
            } else {
                Utils.showSimpleAlert("Aviso", result.getMensaje(), Alert.AlertType.WARNING);
            }
        } catch (RuntimeException ex) {
            ex.printStackTrace();
            String detalleSql = (ex.getCause() != null && ex.getCause().getMessage() != null)
                    ? ex.getCause().getMessage()
                    : ex.getMessage();
            Utils.showSimpleAlert("Error", detalleSql, Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleCancel(ActionEvent event) {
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
}