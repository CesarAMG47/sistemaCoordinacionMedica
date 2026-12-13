/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sistemacoordinacionmedica.controller;

import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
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
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import javafx.stage.Stage;
import sistemacoordinacionmedica.domain.pojo.CourseRegistration;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.dao.CourseRegistrationDAO;

/**
 * FXML Controller class
 *
 * @author estud
 */
public class FXMLInsertCourseInscriptionController implements Initializable {

    @FXML
    private Button btnGoBack;
    @FXML
    private Label lblUser;
    @FXML
    private Button btnCancel;
    @FXML
    private Button btnInsert;
    @FXML
    private ComboBox<?> cbxCourse;
    @FXML
    private Label lblState;
    @FXML
    private Label lblDate;
    private int studentUserId;
    private LocalDate currentDate;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        currentDate = LocalDate.now();
        if (lblDate != null) {
            lblDate.setText(currentDate.toString());
        }
    }    
    public void setStudentUserId(int studentUserId) {
        this.studentUserId = studentUserId;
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
    private void handleInsert(ActionEvent event) {
        if (insert(event) == true) {
            cerrar(event);
        }
    }

    private boolean insert(ActionEvent event) {
        if (validacion() == false) {
            return false;
        }

        LocalDate fechaInscripcion = LocalDate.now();
        int courseId = obtenerCourseIdSeleccionado();
        String estado = obtenerTextoEstado();
        boolean activa = true;

        CourseRegistration registration = new CourseRegistration();
        registration.setStudentId(this.studentUserId);
        registration.setCourseId(courseId);
        registration.setRegistrationDate(fechaInscripcion);
        registration.setState(estado);
        registration.setActive(activa);

        try {
            CourseRegistrationDAO courseRegistrationDAO = new CourseRegistrationDAO();
            MethodResult result = courseRegistrationDAO.insertCourseRegistration(registration);
            if (result != null && !result.isError()) {
                return true;
            }
            String mensajeError = (result != null && result.getMensaje() != null)
                    ? result.getMensaje()
                    : "No fue posible registrar la inscripción al curso.";
            mostrarConfirmacionFaltantes(Collections.singletonList(mensajeError));
            return false;
        } catch (RuntimeException ex) {
            mostrarConfirmacionFaltantes(
                    Collections.singletonList("Error al registrar inscripción: " + ex.getMessage())
            );
            return false;
        }
    }

    private boolean validacion() {
        List<String> faltantes = new ArrayList<>();

        if (validarIdEstudiante() == false) {
            faltantes.add("Identificador de estudiante (idEstudiante) no válido.");
        }
        if (validarIdCurso() == false) {
            faltantes.add("Curso (idCurso) no seleccionado o inválido.");
        }
        if (validarFecha() == false) {
            faltantes.add("Fecha de inscripción (fechaInscripcion) faltante o inválida.");
        }
        if (validarEstado() == false) {
            faltantes.add("Estado de inscripción (estado) faltante.");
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

    private boolean validarIdCurso() {
        return obtenerCourseIdSeleccionado() > 0;
    }

    private boolean validarFecha() {
        LocalDate fecha = LocalDate.now();
        return fecha != null;
    }

    private boolean validarEstado() {
        String estado = obtenerTextoEstado();
        return estado != null && !estado.trim().isEmpty();
    }

    private int obtenerCourseIdSeleccionado() {
        if (cbxCourse == null || cbxCourse.getValue() == null) {
            return 0;
        }
        Object seleccionado = cbxCourse.getValue();
        try {
            return Integer.parseInt(seleccionado.toString().trim());
        } catch (NumberFormatException ex) {
            // Si el ComboBox guarda un objeto POJO de curso con getCourseId(), ajustalo aqui
            return 0;
        }
    }

    private String obtenerTextoEstado() {
        if (lblState != null && lblState.getText() != null && !lblState.getText().trim().isEmpty()) {
            return lblState.getText().trim();
        }
        return "Inscrito";
    }

    private void mostrarConfirmacionFaltantes(List<String> faltantes) {
        StringBuilder detalle = new StringBuilder("Faltaron o no pasaron las siguientes validaciones:\n\n");
        for (String item : faltantes) {
            detalle.append("- ").append(item).append("\n");
        }
        detalle.append("\n¿Deseas continuar revisando el formulario?");

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Validación incompleta");
        alert.setHeaderText("Revisa los datos de inscripción");
        alert.setContentText(detalle.toString());
        alert.showAndWait();
    }
}