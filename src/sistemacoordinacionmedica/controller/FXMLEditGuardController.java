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
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.stage.Modality;
import javafx.stage.Stage;

import sistemacoordinacionmedica.domain.GuardDomain;
import sistemacoordinacionmedica.domain.pojo.Guard;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.dao.GuardDAO;

public class FXMLEditGuardController implements Initializable {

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
    private final GuardDomain guardDomain = new GuardDomain();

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
        LocalTime horaEntrada = guardDomain.parsearHora(cbxInputTime.getValue());
        LocalTime horaSalida = guardDomain.parsearHora(cbxOutputTime.getValue());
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
        LocalDate fechaGuardia = (dpDate != null) ? dpDate.getValue() : null;
        Object valorHoraEntrada = (cbxInputTime != null) ? cbxInputTime.getValue() : null;
        Object valorHoraSalida = (cbxOutputTime != null) ? cbxOutputTime.getValue() : null;
        String textoDescripcion = (taDescription != null) ? taDescription.getText() : null;

        List<String> faltantes = guardDomain.validarEdicion(
                this.guardId,
                fechaGuardia,
                valorHoraEntrada,
                valorHoraSalida,
                textoDescripcion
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
        alert.setHeaderText("Revisa los datos de la guardia");
        alert.setContentText(detalle.toString());
        alert.showAndWait();
    }
}