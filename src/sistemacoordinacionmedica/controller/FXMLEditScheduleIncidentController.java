package sistemacoordinacionmedica.controller;

import java.net.URL;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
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
import sistemacoordinacionmedica.domain.ScheduleIncidentDomain;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.ScheduleIncident;
import sistemacoordinacionmedica.model.dao.ScheduleIncidentDAO;

public class FXMLEditScheduleIncidentController implements Initializable {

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

    private int incidentId;
    private int studentUserId;
    private int attendanceId;
    private LocalDate dateDone;
    private ScheduleIncident currentIncident;
    private final ScheduleIncidentDomain scheduleIncidentDomain = new ScheduleIncidentDomain();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cargarTiposIncidencia();
        if (dateDone != null && lblDateDone != null) {
            lblDateDone.setText(dateDone.toString());
        }
    }

    private void cargarTiposIncidencia() {
        if (cbxIncidentType != null) {
            ObservableList<String> opciones = FXCollections.observableArrayList(
                "internas", "externas"
            );
            cbxIncidentType.setItems(opciones);
        }
    }

    public void setStudentUserId(int studentUserId) {
        this.studentUserId = studentUserId;
    }

    public void setAttendanceId(int attendanceId) {
        this.attendanceId = attendanceId;
    }

    public void setScheduleIncident(ScheduleIncident incident) {
        this.currentIncident = incident;
        if (incident != null) {
            this.incidentId = incident.getIncidentId();
            this.studentUserId = incident.getStudentId();
            this.attendanceId = incident.getAttendanceId();
            this.dateDone = incident.getDateDone() != null ? incident.getDateDone() : LocalDate.now();

            if (tfSubject != null && incident.getSubject() != null) {
                tfSubject.setText(incident.getSubject());
            }
            if (taBody != null && incident.getBody() != null) {
                taBody.setText(incident.getBody());
            }
            if (cbxIncidentType != null && incident.getIncidentType() != null) {
                cbxIncidentType.setValue(incident.getIncidentType());
            }
            if (lblDateDone != null) {
                lblDateDone.setText(this.dateDone.toString());
            }
        }
    }

    private void cerrar(ActionEvent event) {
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
    private void handleGoToBack(ActionEvent event) {
        cerrar(event);
    }

    @FXML
    private void hadleCancel(ActionEvent event) {
        cerrar(event);
    }

    @FXML
    private void hadleAccept(ActionEvent event) {
        if (insert(event) == true) {
            cerrar(event);
        }
    }

    private boolean insert(ActionEvent event) {
        if (validacion() == false) {
            return false;
        }

        String asunto = tfSubject.getText().trim();
        String cuerpo = taBody.getText().trim();
        String tipoIncidencia = cbxIncidentType.getValue().trim();
        LocalDate fechaRealizacion = this.dateDone != null ? this.dateDone : LocalDate.now();
        boolean activo = true;

        ScheduleIncident incident = new ScheduleIncident();
        incident.setIncidentId(this.incidentId);
        incident.setStudentId(this.studentUserId);
        incident.setAttendanceId(this.attendanceId);
        incident.setSubject(asunto);
        incident.setBody(cuerpo);
        incident.setIncidentType(tipoIncidencia);
        incident.setDateDone(fechaRealizacion);
        incident.setActive(activo);

        try {
            ScheduleIncidentDAO scheduleIncidentDAO = new ScheduleIncidentDAO();
            MethodResult result = scheduleIncidentDAO.editScheduleIncident(incident);
            if (result != null && !result.isError()) {
                this.currentIncident = incident;
                return true;
            }
            String mensajeError = (result != null && result.getMensaje() != null)
                    ? result.getMensaje()
                    : "No fue posible actualizar la incidencia de horario.";
            mostrarConfirmacionFaltantes(Collections.singletonList(mensajeError));
            return false;
        } catch (RuntimeException ex) {
            mostrarConfirmacionFaltantes(
                    Collections.singletonList("Error al actualizar incidencia de horario: " + ex.getMessage())
            );
            return false;
        }
    }

    private boolean validacion() {
        String subject = (tfSubject != null) ? tfSubject.getText() : null;
        String body = (taBody != null) ? taBody.getText() : null;
        String incidentType = (cbxIncidentType != null) ? cbxIncidentType.getValue() : null;

        List<String> faltantes = scheduleIncidentDomain.validarEdicion(
                this.incidentId,
                this.studentUserId,
                subject,
                body,
                incidentType,
                this.dateDone
        );

        if (!faltantes.isEmpty()) {
            mostrarConfirmacionFaltantes(faltantes);
            return false;
        }

        return true;
    }

    private void mostrarConfirmacionFaltantes(List<String> faltantes) {
        StringBuilder detalle = new StringBuilder("Faltaron o no pasaron las siguientes validaciones:\n\n");
        for (String item : faltantes) {
            detalle.append("- ").append(item).append("\n");
        }
        detalle.append("\n¿Deseas continuar revisando el formulario?");

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Validación incompleta");
        alert.setHeaderText("Revisa los datos de la incidencia de horario");
        alert.setContentText(detalle.toString());
        alert.showAndWait();
    }
}