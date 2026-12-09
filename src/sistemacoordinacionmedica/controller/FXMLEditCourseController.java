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
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import sistemacoordinacionmedica.SistemaCoordinacionMedica;
import sistemacoordinacionmedica.controller.FXMLManageCoursesController;
import sistemacoordinacionmedica.domain.CourseDomain;
import sistemacoordinacionmedica.domain.SubjectDomain;
import sistemacoordinacionmedica.domain.pojo.Course;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.Subject;
import sistemacoordinacionmedica.model.dao.CourseDAO;
import sistemacoordinacionmedica.model.dao.SubjectDAO;
import sistemacoordinacionmedica.utils.InputFilter;
import sistemacoordinacionmedica.utils.Utils;

/**
 * FXML Controller class
 *
 * @author zerol
 */
public class FXMLEditCourseController implements Initializable {
    
    private int staffUserId;
    private CourseDomain courseDomain;
    private Course currentCourse;
    
    @FXML
    private ImageView imgGoBack;
    @FXML
    private TextField txtCode;
    @FXML
    private ComboBox<Subject> cboName;
    @FXML
    private TextField txtRoom;
    @FXML
    private Button btnEdit;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Configurar ComboBox de materias
        cboName.setConverter(new StringConverter<Subject>() {
            @Override
            public String toString(Subject subject) {
                return subject != null ? subject.getName() : "";
            }
            @Override
            public Subject fromString(String string) { return null; }
        });
        applyInputFilter();
    }
    
    public void initializeInfo(int staffUserId, int courseId) {
        this.staffUserId = staffUserId;
        this.courseDomain = new CourseDomain(new CourseDAO(), staffUserId);
        loadCourseData(courseId);
    }
    
    private void applyInputFilter(){
        InputFilter.applyFilter(txtCode, InputFilter.ALPHANUMERIC_PATTERN, 10);
        InputFilter.applyFilter(txtRoom, InputFilter.NUMERIC_PATTERN, 2);
    }
    
    private void loadCourseData(int courseId) {
        try {
            // Cargar lista de materias
            SubjectDomain subjectDomain = new SubjectDomain(new SubjectDAO(), staffUserId);
            cboName.getItems().setAll(subjectDomain.listAllSubjects());

            // Cargar datos del curso
            currentCourse = courseDomain.getCourseById(courseId);
            if (currentCourse == null) {
                Utils.showSimpleAlert("Error", "No se encontró el curso.", Alert.AlertType.ERROR);
                goToManageCourses();
                return;
            }

            txtCode.setText(currentCourse.getCode());
            txtCode.setEditable(false); // Como pediste, solo se cambian atributos específicos
            txtRoom.setText(String.valueOf(currentCourse.getRoom()));
            
            // Seleccionar la materia en el ComboBox
            for (Subject s : cboName.getItems()) {
                if (s.getSubjectId() == currentCourse.getSubjectId()) {
                    cboName.getSelectionModel().select(s);
                    break;
                }
            }
        } catch (RuntimeException ex) {
            Utils.showSimpleAlert("Error", ex.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void goToManageCourses() {
        try {
            Stage stage = (Stage) txtCode.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SistemaCoordinacionMedica.class.
                    getResource("ui/FXMLManageCourses.fxml"));
            Parent view = loader.load();
            FXMLManageCoursesController controller = loader.getController();
            controller.getInfoStaff(staffUserId);
            
            Scene escena = new Scene(view);
            stage.setScene(escena);
            stage.setTitle("Administracion de Cursos");
            stage.show();
        } catch (IOException ex) {
            Utils.showSimpleAlert("Error", 
                    ex.getMessage(), Alert.AlertType.WARNING);
        }
    }
    
    @FXML
    private void handleGoToManageCourses(MouseEvent event){
        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationAlert.setTitle("Cancelar registro");
        confirmationAlert.setHeaderText(null);
        confirmationAlert.setContentText(
                "¿Está segur@ de cancelar la edición del detalle de este curso?"
                        + "\nCódigo  de curso: " + currentCourse.getCode());

        ButtonType acceptButton = new ButtonType("Aceptar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirmationAlert.getButtonTypes().setAll(acceptButton, cancelButton);

        Optional<ButtonType> resultChoice = confirmationAlert.showAndWait();
        if (!resultChoice.isPresent() || resultChoice.get() != acceptButton) {
            return;
        }
        
        goToManageCourses();
    }

    @FXML
    private void handleEditCourse(ActionEvent event) {
        if (cboName.getValue() == null || txtRoom.getText().trim().isEmpty()) {
            Utils.showSimpleAlert("Aviso", "Complete todos los campos.", Alert.AlertType.WARNING);
            return;
        }

        try {
            currentCourse.setRoom(Integer.parseInt(txtRoom.getText().trim()));
            currentCourse.setSubjectId(cboName.getValue().getSubjectId());

            MethodResult result = courseDomain.updateCourse(currentCourse);

            if (result.isError()) {
                Utils.showSimpleAlert("Error", result.getMensaje(), Alert.AlertType.WARNING);
            } else {
                Utils.showSimpleAlert("Éxito", result.getMensaje(), Alert.AlertType.INFORMATION);
                goToManageCourses();
            }
        } catch (NumberFormatException ex) {
            Utils.showSimpleAlert("Error", "El cupo debe ser un número válido.", Alert.AlertType.WARNING);
        } catch (RuntimeException ex) {
            Utils.showSimpleAlert("Error", ex.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void handleOnMouseEntered(MouseEvent event) {
        Stage stage = (Stage) txtCode.getScene().getWindow();
        Scene scene = stage.getScene();
        scene.setCursor(Cursor.HAND);
    }

    @FXML
    private void handleOnMouseExit(MouseEvent event) {
        Stage stage = (Stage) txtCode.getScene().getWindow();
        Scene scene = stage.getScene();
        scene.setCursor(Cursor.DEFAULT);
    }
    
}
