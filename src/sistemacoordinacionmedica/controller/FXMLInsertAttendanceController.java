/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sistemacoordinacionmedica.controller;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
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
import sistemacoordinacionmedica.domain.pojo.Attendance;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.dao.AttendanceDAO;

/**
 * FXML Controller class
 *
 * @author estud
 */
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
    private ComboBox<?> cbxInputTime;
    @FXML
    private ComboBox<?> cbxOutputTime;
    @FXML
    private Label lblDate;
    private int studentUserId;
    private LocalDate currentDate;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        this.currentDate = LocalDate.now();
        if (lblDate != null) {
            lblDate.setText(this.currentDate.toString());
        }
        cargarCbxInputTime();
        cargarCbxOutputTime();
    }
    public void setStudentUserId(int studentUserId) {
        this.studentUserId = studentUserId;
    }
    private void cargarCbxInputTime() {
        ObservableList opciones = FXCollections.observableArrayList(
            "7:00", "8:00", "9:00", "10:00", "11:00", "12:00", "13:00",
            "14:00", "15:00", "16:00", "17:00", "18:00", "19:00", "20:00", "21:00"
        );
        cbxInputTime.setItems(opciones);
    }
    
    private void cargarCbxOutputTime() {
        ObservableList opciones = FXCollections.observableArrayList(
            "7:00", "8:00", "9:00", "10:00", "11:00", "12:00", "13:00",
            "14:00", "15:00", "16:00", "17:00", "18:00", "19:00", "20:00", "21:00"
        );
        cbxOutputTime.setItems(opciones);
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

    /*private boolean validarHoraEntrada(String horaEntrada){
        //nulo        
        //vacio       
        //longitud    
        //duplicados
        //logica
        //formato
        //requisitos 
    }*/ 
    @FXML
    private void hadleInsertAndInsertScheduleIncident(ActionEvent event) {
        if (insert(event) == true) {
            try {
                URL fxmlUrl = getClass().getResource("/sistemacoordinacionmedica/ui/FXMLInsertScheduleIncident.fxml");
                if (fxmlUrl == null) {
                    throw new IllegalStateException("No se encontro FXMLInsertScheduleIncident.fxml");
                }

                FXMLLoader loader = new FXMLLoader(fxmlUrl);
                Parent vista = loader.load();

                FXMLInsertScheduleIncidentController controller = loader.getController();
                controller.setStudentUserId(this.studentUserId);
                
                Scene escena = new Scene(vista);
                Stage secondaryStage = new Stage();
                secondaryStage.setScene(escena);
                secondaryStage.initModality(Modality.APPLICATION_MODAL);
                secondaryStage.setTitle("Registrar incidencia de horario");
                secondaryStage.showAndWait();
            } catch (IOException | IllegalStateException ex) {
                ex.printStackTrace();
            }
        }
    }

    @FXML
    private void hadleInsert(ActionEvent event) {
        if (insert(event) == true) {
            cerrar(event);
        }
    }
    private boolean insert(ActionEvent event) {
        if (validacion() == false) {
            return false;
        }
        Object currentDate = null;

        LocalDate fechaRegistro = LocalDate.now();
        LocalTime horaEntrada = parsearHora(cbxInputTime.getValue());
        LocalTime horaSalida = parsearHora(cbxOutputTime.getValue());
        boolean esExtemporanea = false;
        boolean activa = true;

        Attendance attendance = new Attendance();
        attendance.setStudentId(this.studentUserId);
        attendance.setDate(fechaRegistro);
        attendance.setEntryTime(horaEntrada);
        attendance.setExitTime(horaSalida);
        attendance.setIsLateEntry(esExtemporanea);
        attendance.setActive(activa);

try {
            AttendanceDAO attendanceDAO = new AttendanceDAO();
            MethodResult result = attendanceDAO.insertAttendance(attendance);
            if (result != null && !result.isError()) {
                return true;
            }
            String mensajeError = (result != null && result.getMensaje() != null)
                    ? result.getMensaje()
                    : "No fue posible guardar la asistencia.";
            mostrarConfirmacionFaltantes(Collections.singletonList(mensajeError));
            return false;
        } catch (RuntimeException ex) {
            mostrarConfirmacionFaltantes(
                    Collections.singletonList("Error al guardar asistencia: " + ex.getMessage())
            );
            return false;
        }
    }
    private boolean validacion() {
        List<String> faltantes = new ArrayList<>();

        if (validarIdEstudiante() == false) {
            faltantes.add("Identificador de estudiante (idEstudiante) no válido.");
        }
        if (validarFecha() == false) {
            faltantes.add("Fecha de asistencia (fecha) faltante o inválida.");
        }
        if (validarHoraEntrada() == false) {
            faltantes.add("Hora de entrada (horaEntrada) faltante o con formato inválido.");
        }
        if (validarHoraSalida() == false) {
            faltantes.add("Hora de salida (horaSalida) faltante o con formato inválido.");
        }
        if (validarHoraEntrada() == true && validarHoraSalida() == true && validarOrdenHoras() == false) {
            faltantes.add("La hora de entrada debe ser anterior a la hora de salida.");
        }

        if (!faltantes.isEmpty()) {
            mostrarConfirmacionFaltantes(faltantes);
            return false;
        }
        return true;
    }

    private boolean validarIdEstudiante() {
        return this.studentUserId > 0;
    }

    private boolean validarFecha() {
        LocalDate fechaActual = LocalDate.now();
        if (this.currentDate == null) {
            this.currentDate = fechaActual;
        }
        return this.currentDate != null && fechaActual != null;
    }
    
    private boolean validarHoraEntrada() {
        return parsearHora(cbxInputTime.getValue()) != null;
    }

    private boolean validarHoraSalida() {
        return parsearHora(cbxOutputTime.getValue()) != null;
    }

    private boolean validarOrdenHoras() {
        LocalTime entrada = parsearHora(cbxInputTime.getValue());
        LocalTime salida = parsearHora(cbxOutputTime.getValue());
        if (entrada == null || salida == null) {
            return false;
        }
        return entrada.isBefore(salida);
    }
  
    private LocalTime parsearHora(Object valor) {
        if (valor == null) {
            return null;
        }

        String textoHora = valor.toString().trim();
        if (textoHora.isEmpty() || textoHora.length() < 4 || textoHora.length() > 5) {
            return null;
        }

        if (!textoHora.matches("^(?:[01]?\\d|2[0-3]):[0-5]\\d$")) {
            return null;
        }

        try {
            String horaNormalizada = textoHora.length() == 4 ? "0" + textoHora : textoHora;
            return LocalTime.parse(horaNormalizada);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private void mostrarConfirmacionFaltantes(List<String> faltantes) {
        StringBuilder detalle = new StringBuilder("Faltaron o no pasaron las siguientes validaciones:\n\n");
        for (String item : faltantes) {
            detalle.append("- ").append(item).append("\n");
        }
        detalle.append("\n¿Deseas continuar revisando el formulario?");

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Validación incompleta");
        alert.setHeaderText("Revisa los datos de asistencia");
        alert.setContentText(detalle.toString());
        alert.showAndWait();
    }
}
