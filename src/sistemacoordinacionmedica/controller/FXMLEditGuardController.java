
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
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.stage.Modality;
import javafx.stage.Stage;

import sistemacoordinacionmedica.domain.pojo.Guard;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.dao.GuardDAO;

public class FXMLEditGuardController implements Initializable {

    private static final int MAX_DESCRIPTION_LENGTH = 200;

    @FXML
    private Button btnGoBack;

    @FXML
    private Label lblUser;

    @FXML
    private Button btnInsertAndAssignToStudent;

    @FXML
    private Button btnInsert;

    @FXML
    private Button btnCancel;

    @FXML
    private TextArea taDescription;

    @FXML
    private ComboBox<String> cbxOutputTime;

    @FXML
    private ComboBox<String> cbxInputTime;

    @FXML
    private DatePicker dpDate;

    private int guardId;
    private int scheduleId;
    private boolean active = true;
    private Guard currentGuard;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cargarCbxInputTime();
        cargarCbxOutputTime();
    }

    public void setGuard(Guard guard) {
        this.currentGuard = guard;
        if (guard != null) {
            this.guardId = guard.getGuardId();
            this.scheduleId = guard.getScheduleId();
            this.active = guard.isActive();

            if (dpDate != null && guard.getGuardDate() != null) {
                dpDate.setValue(guard.getGuardDate());
            }
            if (cbxInputTime != null && guard.getInputTime() != null) {
                cbxInputTime.setValue(formatearHoraCombo(guard.getInputTime()));
            }
            if (cbxOutputTime != null && guard.getOutputTime() != null) {
                cbxOutputTime.setValue(formatearHoraCombo(guard.getOutputTime()));
            }
            if (taDescription != null && guard.getDescription() != null) {
                taDescription.setText(guard.getDescription());
            }
        }
    }

    private String formatearHoraCombo(LocalTime hora) {
        String texto = hora.toString();
        if (texto.endsWith(":00") && texto.length() >= 5) {
            String sinSegundos = texto.substring(0, 5);
            return sinSegundos.startsWith("0") ? sinSegundos.substring(1) : sinSegundos;
        }
        return texto;
    }

    private void cargarCbxInputTime() {
        if (cbxInputTime != null) {
            ObservableList<String> opciones = FXCollections.observableArrayList(
                "7:00", "8:00", "9:00", "10:00", "11:00", "12:00", "13:00",
                "14:00", "15:00", "16:00", "17:00", "18:00", "19:00", "20:00", "21:00"
            );
            cbxInputTime.setItems(opciones);
        }
    }

    private void cargarCbxOutputTime() {
        if (cbxOutputTime != null) {
            ObservableList<String> opciones = FXCollections.observableArrayList(
                "7:00", "8:00", "9:00", "10:00", "11:00", "12:00", "13:00",
                "14:00", "15:00", "16:00", "17:00", "18:00", "19:00", "20:00", "21:00"
            );
            cbxOutputTime.setItems(opciones);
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
    private void handleCancel(ActionEvent event) {
        cerrar(event);
    }

    @FXML
    private void hadleAccept(ActionEvent event) {
        if (updateGuard(event) == true) {
            cerrar(event);
        }
    }

    @FXML
    private void hadleInsertAndAssignToStudent(ActionEvent event) {
        if (updateGuard(event) == true && this.currentGuard != null) {
            try {
                URL fxmlUrl = getClass().getResource("/sistemacoordinacionmedica/ui/FXMLAssingGuardToStudent.fxml");
                if (fxmlUrl == null) {
                    throw new IllegalStateException("No se encontro FXMLAssignGuardToStudent.fxml");
                }

                FXMLLoader loader = new FXMLLoader(fxmlUrl);
                Parent vista = loader.load();

                FXMLAssingGuardToStudentController controller = loader.getController();
                if (controller != null) {
                    controller.setGuard(this.currentGuard);
                }

                Scene escena = new Scene(vista);
                Stage secondaryStage = new Stage();
                secondaryStage.setScene(escena);
                secondaryStage.initModality(Modality.APPLICATION_MODAL);
                secondaryStage.setTitle("Asignar guardia a estudiante");
                secondaryStage.showAndWait();

                Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                currentStage.close();
            } catch (IOException | IllegalStateException ex) {
                ex.printStackTrace();
            }
        }
    }

    private boolean updateGuard(ActionEvent event) {
        if (validacion() == false) {
            return false;
        }

        LocalDate fechaGuardia = dpDate.getValue();
        LocalTime horaEntrada = parsearHora(cbxInputTime.getValue());
        LocalTime horaSalida = parsearHora(cbxOutputTime.getValue());
        String descripcion = taDescription.getText().trim();

        Guard guard = new Guard();
        guard.setGuardId(this.guardId);
        guard.setScheduleId(this.scheduleId);
        guard.setGuardDate(fechaGuardia);
        guard.setInputTime(horaEntrada);
        guard.setOutputTime(horaSalida);
        guard.setDescription(descripcion);
        guard.setActive(this.active);

        try {
            GuardDAO guardDAO = new GuardDAO();
            MethodResult result = guardDAO.editGuard(guard);
            if (result != null && !result.isError()) {
                this.currentGuard = guard;
                return true;
            }
            String mensajeError = (result != null && result.getMensaje() != null)
                    ? result.getMensaje()
                    : "No fue posible actualizar la guardia.";
            mostrarConfirmacionFaltantes(Collections.singletonList(mensajeError));
            return false;
        } catch (RuntimeException ex) {
            mostrarConfirmacionFaltantes(
                    Collections.singletonList("Error al actualizar guardia: " + ex.getMessage())
            );
            return false;
        }
    }

    private boolean validacion() {
        List<String> faltantes = new ArrayList<>();

        if (validarIdGuardia() == false) {
            faltantes.add("Identificador de guardia (guardId) no válido.");
        }
        if (validarFechaGuardia() == false) {
            faltantes.add("Fecha de guardia (guardDate) faltante o inválida.");
        }
        if (validarHoraEntrada() == false) {
            faltantes.add("Hora de entrada (inputTime) faltante o con formato inválido.");
        }
        if (validarHoraSalida() == false) {
            faltantes.add("Hora de salida (outputTime) faltante o con formato inválido.");
        }
        if (validarHoraEntrada() == true && validarHoraSalida() == true && validarOrdenHoras() == false) {
            faltantes.add("La hora de entrada debe ser anterior a la hora de salida.");
        }
        if (validarDescripcion() == false) {
            faltantes.add("Descripción de guardia (description) faltante, con caracteres inválidos o mayor a " + MAX_DESCRIPTION_LENGTH + " caracteres.");
        }

        if (!faltantes.isEmpty()) {
            mostrarConfirmacionFaltantes(faltantes);
            return false;
        }

        return true;
    }

    private boolean validarIdGuardia() {
        return this.guardId > 0;
    }

    private boolean validarFechaGuardia() {
        return dpDate != null && dpDate.getValue() != null;
    }

    private boolean validarHoraEntrada() {
        return cbxInputTime != null && parsearHora(cbxInputTime.getValue()) != null;
    }

    private boolean validarHoraSalida() {
        return cbxOutputTime != null && parsearHora(cbxOutputTime.getValue()) != null;
    }

    private boolean validarOrdenHoras() {
        LocalTime entrada = parsearHora(cbxInputTime.getValue());
        LocalTime salida = parsearHora(cbxOutputTime.getValue());
        if (entrada == null || salida == null) {
            return false;
        }
        return entrada.isBefore(salida);
    }

    private boolean validarDescripcion() {
        if (taDescription == null || taDescription.getText() == null) {
            return false;
        }
        String texto = taDescription.getText().trim();
        if (texto.isEmpty() || texto.length() > MAX_DESCRIPTION_LENGTH) {
            return false;
        }
        return texto.matches("^[\\p{L}\\d\\s.,;:¿?¡!()-]+$");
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
        alert.setHeaderText("Revisa los datos de la guardia");
        alert.setContentText(detalle.toString());
        alert.showAndWait();
    }
}
