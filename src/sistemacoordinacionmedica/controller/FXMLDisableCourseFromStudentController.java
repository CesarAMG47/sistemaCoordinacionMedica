/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sistemacoordinacionmedica.controller;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import sistemacoordinacionmedica.SistemaCoordinacionMedica;
import sistemacoordinacionmedica.domain.StudentScheduleDomain;
import sistemacoordinacionmedica.domain.pojo.AssignedCourse;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.dao.WeeklyScheduleDAO;
import sistemacoordinacionmedica.utils.Utils;

/**
 * FXML Controller class
 *
 * @author zerol
 */
public class FXMLDisableCourseFromStudentController implements Initializable {

    private int studentId;
    private String studentName;
    private int staffUserId;
    private StudentScheduleDomain scheduleDomain;

    private final ObservableList<AssignedCourse> coursesList = FXCollections.observableArrayList();
    
    
    @FXML
    private ImageView imgGoBack;
    @FXML
    private TextField txtSelectedStudent;
    @FXML
    private Button btnDisable;
    @FXML
    private TableView<AssignedCourse> tbvCourses;
    @FXML
    private TableColumn<AssignedCourse, String> colCode;
    @FXML
    private TableColumn<AssignedCourse, String> colName;
    @FXML
    private TableColumn<AssignedCourse, String> colRoom;
    @FXML
    private TableColumn<AssignedCourse, String> colDescription;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configureColumns();
        tbvCourses.setItems(coursesList);
    }
    
    public void initializeInfo(int studentId, String studentName, int staffUserId) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.staffUserId = staffUserId;
        this.scheduleDomain = new StudentScheduleDomain(new WeeklyScheduleDAO(), staffUserId);
        
        txtSelectedStudent.setText(studentName);
        txtSelectedStudent.setEditable(false);
        
        loadAssignedCourses();
    }
    
    private void configureColumns() {
        colCode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCode()));
        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSubjectName()));
        colRoom.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getRoom())));
        colDescription.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSubjectDescription()));
    }

    private void loadAssignedCourses() {
        try {
            List<AssignedCourse> assigned = scheduleDomain.getAssignedCourses(studentId);
            coursesList.setAll(assigned);
            if (assigned.isEmpty()) {
                Utils.showSimpleAlert("Sin cursos",
                        "El estudiante no tiene cursos asignados en el periodo actual.",
                        Alert.AlertType.INFORMATION);
            }
        } catch (RuntimeException ex) {
            Utils.showSimpleAlert("Error al cargar cursos", ex.getMessage(), Alert.AlertType.ERROR);
        }
    }
    

    @FXML
    private void handleOnMouseEntered(MouseEvent event) {
        Stage stage = (Stage) tbvCourses.getScene().getWindow();
        Scene scene = stage.getScene();
        scene.setCursor(Cursor.HAND);
    }

    @FXML
    private void handleOnMouseExit(MouseEvent event) {
        Stage stage = (Stage) tbvCourses.getScene().getWindow();
        Scene scene = stage.getScene();
        scene.setCursor(Cursor.DEFAULT);
    }

    @FXML
    private void handleGoToStudentSchedule(MouseEvent event) {
        goToStudentSchedule();
    }
    
    private void goToStudentSchedule() {
        try {
            Stage stage = (Stage) tbvCourses.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SistemaCoordinacionMedica.class.
                    getResource("ui/FXMLMainWeeklySchedule.fxml"));
            Parent view = loader.load();
            FXMLMainWeeklyScheduleController controller = loader.getController();
            controller.initializeInfo(studentId, studentName, staffUserId);
            
            Scene escena = new Scene(view);
            stage.setScene(escena);
            stage.setTitle("Dar baja curso de estudiante");
            stage.show();
        } catch (IOException ex) {
            Utils.showSimpleAlert("Error", 
                    ex.getMessage(), Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void handleDisableCourseFromSchedule(ActionEvent event) {
            AssignedCourse selected = tbvCourses.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Utils.showSimpleAlert("Selección requerida",
                    "Debe seleccionar un curso de la tabla para darlo de baja.",
                    Alert.AlertType.WARNING);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar baja de curso");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Está seguro de dar de baja el curso '" + selected.getSubjectName() +
                "' del horario del estudiante?\n\n" +
                "Esta acción no podrá revertirse y el curso no podrá ser asignado nuevamente en este periodo escolar.");

        Optional<ButtonType> response = confirm.showAndWait();
        if (!response.isPresent() || response.get() != ButtonType.OK) return;

        try {
            MethodResult result = scheduleDomain.disableCourseFromStudent(studentId, selected.getCourseId());
            if (result.isError()) {
                Utils.showSimpleAlert("Error", result.getMensaje(), Alert.AlertType.WARNING);
            } else {
                Utils.showSimpleAlert("Baja exitosa", result.getMensaje(), Alert.AlertType.INFORMATION);
                loadAssignedCourses();
            }
        } catch (RuntimeException ex) {
            Utils.showSimpleAlert("Error", ex.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
}
