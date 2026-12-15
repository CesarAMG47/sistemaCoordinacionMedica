/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sistemacoordinacionmedica.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import sistemacoordinacionmedica.SistemaCoordinacionMedica;
import sistemacoordinacionmedica.domain.CourseDomain;
import sistemacoordinacionmedica.domain.StudentScheduleDomain;
import sistemacoordinacionmedica.domain.pojo.CourseSchedule;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.StudentScheduleView;
import sistemacoordinacionmedica.model.dao.CourseDAO;
import sistemacoordinacionmedica.model.dao.WeeklyScheduleDAO;
import sistemacoordinacionmedica.utils.Utils;

/**
 * FXML Controller class
 *
 * @author zerol
 */
public class FXMLAssignCoursesToStudentController implements Initializable {
    
    private int studentId;
    private String studentName;
    private int staffUserId;
    private StudentScheduleDomain scheduleDomain;
    private CourseDomain courseDomain;
    
    private ObservableList<CourseSchedule> availableCoursesList = FXCollections.observableArrayList();
    private ObservableList<CourseSchedule> displayedCoursesList = FXCollections.observableArrayList();
    private List<StudentScheduleView> temporarilyAssignedDetails = new ArrayList<>();
    private List<Integer> temporarilyAssignedCourseIds = new ArrayList<>();
    
    @FXML
    private ImageView imgGoBack;
    @FXML
    private TextField txtStudent;
    @FXML
    private Button btnAssign;
    @FXML
    private Button btnEndAssign;
    @FXML
    private TableView<CourseSchedule> tbvCourses;
    @FXML
    private TableColumn<CourseSchedule, String> colCode;
    @FXML
    private TableColumn<CourseSchedule, String> colName;
    @FXML
    private TableColumn<CourseSchedule, String> colRoom;
    @FXML
    private TableColumn<CourseSchedule, String> colWeekDay;
    @FXML
    private TableColumn<CourseSchedule, String> colEntryTime;
    @FXML
    private TableColumn<CourseSchedule, String> colExitTime;
    @FXML
    private TextArea txaAssignedCourses;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configureColumns();
    }
    
    
    public void initializeInfo(int studentId, String studentName, int staffUserId) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.staffUserId = staffUserId;
        this.scheduleDomain = new StudentScheduleDomain(new WeeklyScheduleDAO(), staffUserId);
        this.courseDomain = new CourseDomain(new CourseDAO(), staffUserId);
        
        txtStudent.setText(studentName);
        txtStudent.setEditable(false);
        
        loadAvailableCourses();
        tbvCourses.setItems(displayedCoursesList);
    }
    
    private void configureColumns() {
        colCode.setCellValueFactory(c -> 
                new SimpleStringProperty(c.getValue().getCode()));
        colName.setCellValueFactory(c -> 
                new SimpleStringProperty(c.getValue().getSubjectName()));
        colRoom.setCellValueFactory(c -> 
                new SimpleStringProperty(String.valueOf(c.getValue().getCapacity())));
        colWeekDay.setCellValueFactory(c -> 
                new SimpleStringProperty(c.getValue().getWeekDay()));
        colEntryTime.setCellValueFactory(c -> 
                new SimpleStringProperty(
                c.getValue().getEntryTime() == null ? "" : c.getValue().getEntryTime().toString()));
        colExitTime.setCellValueFactory(c -> 
                new SimpleStringProperty(
                c.getValue().getExitTime() == null ? "" : c.getValue().getExitTime().toString()));
    }
    
    private void loadAvailableCourses() {
        try {
            displayedCoursesList.clear();

            // 1. Traemos los cursos con cupo > 0 desde el DAO
            List<CourseSchedule> availableCourses = scheduleDomain.getAvailableCoursesWithCapacity();

            // 2. Filtramos los que el estudiante ya tiene asignados en este periodo
            for (CourseSchedule c : availableCourses) {
                if (!scheduleDomain.isCourseAssigned(studentId, c.getCourseId())) {
                    displayedCoursesList.add(c);
                }
            }

        } catch (RuntimeException ex) {
            Utils.showSimpleAlert("Error", ex.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
        
    @FXML
    private void handleAssignCourse(ActionEvent event) {
        CourseSchedule selected = tbvCourses.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Utils.showSimpleAlert("Aviso", "Seleccione un curso de la tabla.", Alert.AlertType.WARNING);
            return;
        }

        try {
            // 1. Obtener todos los detalles (días/horas) del curso seleccionado
            List<StudentScheduleView> courseDetails = scheduleDomain.getCourseDetails(selected.getCourseId());

            // 2. Validar choques de horario contra la lista temporal
            if (hasScheduleConflict(courseDetails)) {
                Utils.showSimpleAlert("Choque de horario", 
                        "El curso seleccionado se empalma con otro curso ya asignado en esta sesión.", 
                        Alert.AlertType.ERROR);
                return;
            }

            // 3. Si no hay choque, guardarlo en las listas temporales
            temporarilyAssignedDetails.addAll(courseDetails);
            temporarilyAssignedCourseIds.add(selected.getCourseId());

            // 4. Actualizar UI (Quitar de la tabla y agregar al TextArea)
            displayedCoursesList.remove(selected);
            updateAssignedTextArea();

        } catch (RuntimeException ex) {
            Utils.showSimpleAlert("Error", ex.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    private boolean hasScheduleConflict(List<StudentScheduleView> newCourseDetails) {
        for (StudentScheduleView newDetail : newCourseDetails) {
            for (StudentScheduleView assignedDetail : temporarilyAssignedDetails) {
                // Si es el mismo día, verificar si los rangos de hora se cruzan
                if (newDetail.getWeekDay().equals(assignedDetail.getWeekDay())) {
                    // Choque: (EntradaNueva < SalidaExistente) && (SalidaNueva > EntradaExistente)
                    if (newDetail.getEntryTime().isBefore(assignedDetail.getExitTime()) && 
                        newDetail.getExitTime().isAfter(assignedDetail.getEntryTime())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void updateAssignedTextArea() {
        StringBuilder sb = new StringBuilder();
        for (StudentScheduleView detail : temporarilyAssignedDetails) {
            sb.append(detail.getWeekDay())
              .append(" ")
              .append(detail.getEntryTime())
              .append(" - ")
              .append(detail.getExitTime())
              .append(" | ")
              .append(detail.getSubjectName())
              .append("\n");
        }
        txaAssignedCourses.setText(sb.toString());
    }
    
        @FXML
    private void handleEndAssign(ActionEvent event) {
        if (temporarilyAssignedCourseIds.isEmpty()) {
            Utils.showSimpleAlert("Aviso", "No ha seleccionado ningún curso para asignar.", Alert.AlertType.WARNING);
            return;
        }

        try {
            MethodResult result = scheduleDomain.assignCoursesToStudent(studentId, temporarilyAssignedCourseIds);
            
            if (result.isError()) {
                Utils.showSimpleAlert("Error", result.getMensaje(), Alert.AlertType.ERROR);
            } else {
                Utils.showSimpleAlert("Éxito", result.getMensaje(), Alert.AlertType.INFORMATION);
                goToManageWeeklySchedule();
            }
        } catch (RuntimeException ex) {
            Utils.showSimpleAlert("Error", ex.getMessage(), Alert.AlertType.ERROR);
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
    private void handleGoToManageWeeklySchedule(MouseEvent event) {
        goToManageWeeklySchedule();
    }
    
    private void goToManageWeeklySchedule(){
        try {
            Stage stage = (Stage) tbvCourses.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SistemaCoordinacionMedica.class.getResource("ui/FXMLMainWeeklySchedule.fxml"));
            Parent view = loader.load();
            FXMLMainWeeklyScheduleController controller = loader.getController();
            controller.initializeInfo(studentId, studentName, staffUserId);
            
            Scene escena = new Scene(view);
            stage.setScene(escena);
            stage.setTitle("Gestionar horario de estudiante");
            stage.show();
        } catch (IOException ex) {
            Utils.showSimpleAlert("Error", 
                    ex.getMessage(), Alert.AlertType.WARNING);
        }
    }
    
}
