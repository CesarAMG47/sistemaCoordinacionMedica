package sistemacoordinacionmedica.controller;

import java.net.URL;
import java.util.ArrayList;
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
import javafx.stage.Stage;
import javafx.util.StringConverter;

import sistemacoordinacionmedica.domain.AssignGuardDomain;
import sistemacoordinacionmedica.domain.pojo.Guard;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.StudentUser;
import sistemacoordinacionmedica.model.dao.GuardDAO;
import sistemacoordinacionmedica.model.dao.StudentUserDAO;

public class FXMLAssingGuardToStudentController implements Initializable {

    private static final int STATUS_DISABLED = 3;

    @FXML
    private Button btnGoBack;

    @FXML
    private Label lblUser;

    @FXML
    private Button btnCancel;

    @FXML
    private Button btnAccept;

    @FXML
    private ComboBox<StudentUser> cbxStudent;

    private Guard currentGuard;
    private int guardId;
    private int scheduleId;
    private final AssignGuardDomain assignGuardDomain = new AssignGuardDomain();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cargarEstudiantes();
    }

    public void setGuard(Guard guard) {
        this.currentGuard = guard;
        if (guard != null) {
            this.guardId = guard.getGuardId();
            this.scheduleId = guard.getScheduleId();
        }
    }

    public void setScheduleId(int scheduleId) {
        this.scheduleId = scheduleId;
    }

    private void cargarEstudiantes() {
        if (cbxStudent == null) {
            return;
        }

        try {
            StudentUserDAO studentUserDAO = new StudentUserDAO();
            List<StudentUser> todos = studentUserDAO.listAllStudents();
            List<StudentUser> disponibles = new ArrayList<>();

            for (StudentUser student : todos) {
                if (student != null && student.getStatusId() != STATUS_DISABLED) {
                    disponibles.add(student);
                }
            }

            ObservableList<StudentUser> items = FXCollections.observableArrayList(disponibles);
            cbxStudent.setItems(items);

            cbxStudent.setConverter(new StringConverter<StudentUser>() {
                @Override
                public String toString(StudentUser student) {
                    if (student == null) {
                        return "";
                    }
                    String nombre = student.getFirstName() != null ? student.getFirstName().trim() : "";
                    String paterno = student.getLastNameFirst() != null ? student.getLastNameFirst().trim() : "";
                    String materno = student.getLastNameSecond() != null ? student.getLastNameSecond().trim() : "";
                    String completo = (nombre + " " + paterno + " " + materno).trim().replaceAll("\\s+", " ");
                    return completo.isEmpty() ? "Estudiante #" + student.getStudentId() : completo;
                }

                @Override
                public StudentUser fromString(String string) {
                    if (string == null || string.trim().isEmpty()) {
                        return null;
                    }
                    for (StudentUser item : cbxStudent.getItems()) {
                        if (toString(item).equalsIgnoreCase(string.trim())) {
                            return item;
                        }
                    }
                    return null;
                }
            });
        } catch (RuntimeException ex) {
            ex.printStackTrace();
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
        if (assign(event) == true) {
            cerrar(event);
        }
    }

    private boolean assign(ActionEvent event) {
        if (validacion() == false) {
            return false;
        }

        StudentUser estudianteSeleccionado = cbxStudent.getValue();
        int studentId = assignGuardDomain.resolverStudentId(estudianteSeleccionado);
        int idHorarioConector = assignGuardDomain.obtenerScheduleIdPorEstudiante(studentId);

        Guard guardActualizada = new Guard();
        if (this.currentGuard != null) {
            guardActualizada.setGuardId(this.currentGuard.getGuardId());
            guardActualizada.setGuardDate(this.currentGuard.getGuardDate());
            guardActualizada.setInputTime(this.currentGuard.getInputTime());
            guardActualizada.setOutputTime(this.currentGuard.getOutputTime());
            guardActualizada.setDescription(this.currentGuard.getDescription());
            guardActualizada.setActive(this.currentGuard.isActive());
        } else {
            guardActualizada.setGuardId(this.guardId);
            guardActualizada.setActive(true);
        }
        guardActualizada.setScheduleId(idHorarioConector);

        try {
            GuardDAO guardDAO = new GuardDAO();
            MethodResult result = guardDAO.editGuard(guardActualizada);
            if (result != null && !result.isError()) {
                this.currentGuard = guardActualizada;
                this.scheduleId = idHorarioConector;
                return true;
            }
            String mensajeError = (result != null && result.getMensaje() != null)
                    ? result.getMensaje()
                    : "No fue posible asignar la guardia al estudiante.";
            mostrarConfirmacionFaltantes(Collections.singletonList(mensajeError));
            return false;
        } catch (RuntimeException ex) {
            mostrarConfirmacionFaltantes(
                    Collections.singletonList("Error al asignar guardia: " + ex.getMessage())
            );
            return false;
        }
    }

    private boolean validacion() {
        StudentUser estudianteSeleccionado = (cbxStudent != null) ? cbxStudent.getValue() : null;
        List<String> faltantes = assignGuardDomain.validarAsignacion(
                this.guardId,
                this.currentGuard,
                estudianteSeleccionado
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
        alert.setHeaderText("Revisa la asignación de la guardia");
        alert.setContentText(detalle.toString());
        alert.showAndWait();
    }
}