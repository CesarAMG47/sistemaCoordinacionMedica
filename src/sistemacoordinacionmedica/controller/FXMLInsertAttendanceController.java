package sistemacoordinacionmedica.controller;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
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
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import javafx.stage.Stage;
import sistemacoordinacionmedica.domain.AttendanceDomain;
import sistemacoordinacionmedica.domain.pojo.Attendance;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.dao.AttendanceDAO;

public class FXMLInsertAttendanceController implements Initializable {

    @FXML
    private Button btnGoBack;
    @FXML
    private Label lblUser;
    @FXML
    private Button btnCancel;
    @FXML
    private Button btnInsert;
    @FXML
    private Button btnInsertAndInsertScheduleIncident;
    @FXML
    private Label lblIsLateEntry;
    @FXML
    private ComboBox<String> cbxInputTime;
    @FXML
    private ComboBox<String> cbxOutputTime;
    @FXML
    private Label lblDate;

    private int studentId;
    private LocalDate attendanceDate;
    private int lastInsertedAttendanceId;
    private final AttendanceDomain attendanceDomain = new AttendanceDomain();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        this.attendanceDate = LocalDate.now();
        if (lblDate != null) {
            lblDate.setText(this.attendanceDate.toString());
        }
        cargarHoras();
        configurarDeteccionExtemporanea();
        actualizarEstadoExtemporanea();
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public void setStudentUserId(int studentUserId) {
        setStudentId(studentUserId);
    }

    public void setAttendanceDate(LocalDate attendanceDate) {
        if (attendanceDate != null) {
            this.attendanceDate = attendanceDate;
            if (lblDate != null) {
                lblDate.setText(this.attendanceDate.toString());
            }
        }
    }

    private void cargarHoras() {
        ObservableList<String> horas = FXCollections.observableArrayList();
        for (int hora = 7; hora <= 21; hora++) {
            horas.add(String.format("%02d:00", hora));
        }

        if (cbxInputTime != null) {
            cbxInputTime.setItems(horas);
        }
        if (cbxOutputTime != null) {
            cbxOutputTime.setItems(FXCollections.observableArrayList(horas));
        }
    }

    private void configurarDeteccionExtemporanea() {
        if (cbxInputTime != null) {
            cbxInputTime.valueProperty().addListener((obs, oldVal, newVal) -> actualizarEstadoExtemporanea());
            cbxInputTime.getEditor().textProperty().addListener((obs, oldVal, newVal) -> actualizarEstadoExtemporanea());
        }
    }

    private String obtenerTextoHoraCombo(ComboBox<String> comboBox) {
        if (comboBox == null) {
            return null;
        }
        String valor = comboBox.getValue();
        if ((valor == null || valor.trim().isEmpty()) && comboBox.isEditable()) {
            valor = comboBox.getEditor().getText();
        }
        return valor;
    }

    private LocalTime parsearHoraCombo(ComboBox<String> comboBox) {
        return attendanceDomain.parsearHoraTexto(obtenerTextoHoraCombo(comboBox));
    }

    private boolean esEntradaExtemporanea() {
        return attendanceDomain.esEntradaExtemporanea(parsearHoraCombo(cbxInputTime));
    }

    private void actualizarEstadoExtemporanea() {
        if (lblIsLateEntry != null) {
            lblIsLateEntry.setText("No");
        }
    }

    @FXML
    private void handleGoToBack(ActionEvent event) {
        cerrar(event);
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        cerrar(event);
    }

    @FXML
    private void handleInsert(ActionEvent event) {
        if (insert(event)) {
            cerrar(event);
        }
    }

    public int getLastInsertedAttendanceId() {
        return lastInsertedAttendanceId;
    }

    @FXML
    private void handleInsertAndInsertScheduleIncident(ActionEvent event) {
        if (!insert(event)) {
            return;
        }

        try {
            URL fxmlUrl = getClass().getResource("/sistemacoordinacionmedica/ui/FXMLInsertScheduleIncident.fxml");
            if (fxmlUrl == null) {
                throw new IllegalStateException("No se encontró FXMLInsertScheduleIncident.fxml");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent vista = loader.load();

            FXMLInsertScheduleIncidentController controller = loader.getController();
            if (controller != null) {
                controller.initIncidentData(this.studentId, this.lastInsertedAttendanceId);
            }

            Scene escena = new Scene(vista);
            Stage secondaryStage = new Stage();
            secondaryStage.setScene(escena);
            secondaryStage.initModality(Modality.APPLICATION_MODAL);
            secondaryStage.setTitle("Generar incidencia de horario");
            secondaryStage.showAndWait();

            cerrar(event);
        } catch (IOException | IllegalStateException ex) {
            ex.printStackTrace();
            mostrarAlertaFaltantes(Collections.singletonList("No fue posible abrir la ventana de incidencia: " + ex.getMessage()));
        }
    }

    private boolean insert(ActionEvent event) {
        if (!validacion()) {
            return false;
        }

        LocalDate fechaRegistro = this.attendanceDate != null ? this.attendanceDate : LocalDate.now();
        LocalTime horaEntrada = parsearHoraCombo(cbxInputTime);
        LocalTime horaSalida = parsearHoraCombo(cbxOutputTime);
        boolean extemporanea = esEntradaExtemporanea();

        Attendance attendance = new Attendance();
        attendance.setStudentId(this.studentId);
        attendance.setDate(fechaRegistro);
        attendance.setEntryTime(horaEntrada);
        attendance.setExitTime(horaSalida);
        attendance.setIsLateEntry(extemporanea);
        attendance.setActive(true);

        try {
            AttendanceDAO attendanceDAO = new AttendanceDAO();
            MethodResult result = attendanceDAO.insertAttendance(attendance);
            if (result != null && !result.isError()) {
                this.lastInsertedAttendanceId = attendance.getAttendanceId();
                return true;
            }
            String mensajeError = (result != null && result.getMensaje() != null)
                    ? result.getMensaje()
                    : "No fue posible registrar la asistencia.";
            mostrarAlertaFaltantes(Collections.singletonList(mensajeError));
            return false;
        } catch (RuntimeException ex) {
            ex.printStackTrace();
            String detalleSql = (ex.getCause() != null && ex.getCause().getMessage() != null)
                    ? ex.getCause().getMessage()
                    : ex.getMessage();
            mostrarAlertaFaltantes(
                    Collections.singletonList("Error al registrar asistencia: " + detalleSql)
            );
            return false;
        }
    }

    private boolean validacion() {
        String textoHoraEntrada = obtenerTextoHoraCombo(cbxInputTime);
        String textoHoraSalida = obtenerTextoHoraCombo(cbxOutputTime);

        List<String> faltantes = attendanceDomain.validarInsercion(
                this.studentId,
                this.attendanceDate,
                textoHoraEntrada,
                textoHoraSalida
        );

        if (!faltantes.isEmpty()) {
            mostrarAlertaFaltantes(faltantes);
            return false;
        }

        return true;
    }

    private void mostrarAlertaFaltantes(List<String> faltantes) {
        StringBuilder detalle = new StringBuilder("Revisa los siguientes datos antes de continuar:\n\n");
        for (String item : faltantes) {
            detalle.append("- ").append(item).append("\n");
        }

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Validación incompleta");
        alert.setHeaderText(null);
        alert.setContentText(detalle.toString());
        alert.showAndWait();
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
}