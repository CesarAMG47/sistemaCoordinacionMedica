/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */

package sistemacoordinacionmedica.controller;

import java.io.IOException;
import java.net.URL;
import java.time.LocalTime;
import java.util.ArrayList;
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
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import sistemacoordinacionmedica.SistemaCoordinacionMedica;
import sistemacoordinacionmedica.domain.StudentScheduleDomain;
import sistemacoordinacionmedica.domain.pojo.StudentScheduleView;
import sistemacoordinacionmedica.model.dao.WeeklyScheduleDAO;
import sistemacoordinacionmedica.utils.Utils;

/**
 * FXML Controller class
 *
 * @author estud
 */
public class FXMLMainWeeklyScheduleController implements Initializable {

    private int staffUserId;
    private StudentScheduleDomain scheduleDomain;
    private int studentId;
    private String studentName;
    private List<StudentScheduleView> cachedSchedule = new ArrayList<>();
    private ObservableList<ScheduleSlot> tableData = FXCollections.observableArrayList();
    
    @FXML
    private ImageView imgGoBack;
    @FXML
    private TextField txtStudent;
    @FXML
    private Button btnAssignCourse;
    @FXML
    private TableView<ScheduleSlot> tbvWeeklySchedule;
    @FXML
    private TableColumn<ScheduleSlot, String> colTime;
    @FXML
    private TableColumn<ScheduleSlot, String> colMonday;
    @FXML
    private TableColumn<ScheduleSlot, String> colTuesday;
    @FXML
    private TableColumn<ScheduleSlot, String> colWednesday;
    @FXML
    private TableColumn<ScheduleSlot, String> colThursday;
    @FXML
    private TableColumn<ScheduleSlot, String> colFriday;
    @FXML
    private Button btnDisableDetailsCourse;
    
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configureColumns();
        tbvWeeklySchedule.setItems(tableData);
    }    
    
    public void initializeInfo(int studentId, String studentName, int staffUserId) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.staffUserId = staffUserId;
        scheduleDomain = new StudentScheduleDomain(new WeeklyScheduleDAO(), staffUserId);
        txtStudent.setText(studentName);
        loadSchedule();
    }
    
    private void configureColumns() {
        colTime.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTime()));
        colMonday.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMonday()));
        colTuesday.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTuesday()));
        colWednesday.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getWednesday()));
        colThursday.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getThursday()));
        colFriday.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFriday()));
    }
    
    private void loadSchedule() {
        try {
            cachedSchedule = scheduleDomain.getStudentSchedule(studentId);
            buildWeeklyGrid(cachedSchedule);
        } catch (RuntimeException ex) {
            Utils.showSimpleAlert("Error", ex.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    private void goToManageStudents() {
        try {
            Stage stage = (Stage) tbvWeeklySchedule.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SistemaCoordinacionMedica.class.
                    getResource("ui/FXMLManageStudents.fxml"));
            Parent view = loader.load();
            FXMLManageStudentsController controller = loader.getController();
            controller.getInfoStaff(staffUserId);
            
            Scene escena = new Scene(view);
            stage.setScene(escena);
            stage.setTitle("Administracion de Estudiantes");
            stage.show();
        } catch (IOException ex) {
            Utils.showSimpleAlert("Error", 
                    ex.getMessage(), Alert.AlertType.WARNING);
        }
    }
    
    @FXML
    private void handleGoToManageStudents(MouseEvent event){
        goToManageStudents();
    }
    
    private void goToAssignCourseToStudent() {
        try {
            Stage stage = (Stage) tbvWeeklySchedule.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SistemaCoordinacionMedica.class.
                    getResource("ui/FXMLAssignCoursesToStudent.fxml"));
            Parent view = loader.load();
            FXMLAssignCoursesToStudentController controller = loader.getController();
            controller.initializeInfo(studentId, studentName, staffUserId);
            
            Scene escena = new Scene(view);
            stage.setScene(escena);
            stage.setTitle("Administracion de Estudiantes");
            stage.show();
        } catch (IOException ex) {
            Utils.showSimpleAlert("Error", 
                    ex.getMessage(), Alert.AlertType.WARNING);
        }
    }
    
    @FXML
    private void handleGoToAssignCourseToStudent(ActionEvent event) {
        goToAssignCourseToStudent();
    }
    
    private void buildWeeklyGrid(List<StudentScheduleView> courses) {
        tableData.clear();
        
        int startHour = 7;
        int endHour = 21;

        for (int hour = startHour; hour <= endHour; hour++) {
            String timeLabel = String.format("%02d:00 - %02d:00", hour, hour + 1);
            ScheduleSlot slot = new ScheduleSlot(timeLabel);

            for (StudentScheduleView course : courses) {
                LocalTime slotStart = LocalTime.of(hour, 0);
                LocalTime slotEnd = LocalTime.of(hour + 1, 0);

                if (course.getEntryTime().isBefore(slotEnd) && course.getExitTime().isAfter(slotStart)) {
                    
                    switch (course.getWeekDay()) {
                        case "Lunes":
                            slot.setMonday(course.getSubjectName());
                            break;
                        case "Martes":
                            slot.setTuesday(course.getSubjectName());
                            break;
                        case "Miércoles":
                            slot.setWednesday(course.getSubjectName());
                            break;
                        case "Jueves":
                            slot.setThursday(course.getSubjectName());
                            break;
                        case "Viernes":
                            slot.setFriday(course.getSubjectName());
                            break;
                    }
                }
            }
            tableData.add(slot);
        }
    }

    @FXML
    private void handleOnMouseEntered(MouseEvent event) {
        Stage stage = (Stage) tbvWeeklySchedule.getScene().getWindow();
        Scene scene = stage.getScene();
        scene.setCursor(Cursor.HAND);
    }

    @FXML
    private void handleOnMouseExit(MouseEvent event) {
        Stage stage = (Stage) tbvWeeklySchedule.getScene().getWindow();
        Scene scene = stage.getScene();
        scene.setCursor(Cursor.DEFAULT);
    }

    @FXML
    private void handleGoToDisableCourseToStudent(ActionEvent event) {
        if (cachedSchedule == null || cachedSchedule.isEmpty()) {
            Utils.showSimpleAlert("Sin cursos asignados",
                    "El estudiante no tiene cursos asignados en el periodo actual.",
                    Alert.AlertType.INFORMATION);
            return;
        }
        goToDisableCourseFromStudent();
    }
    
    private void goToDisableCourseFromStudent() {
        try {
            Stage stage = (Stage) tbvWeeklySchedule.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SistemaCoordinacionMedica.class.
                    getResource("ui/FXMLDisableCourseFromStudent.fxml"));
            Parent view = loader.load();
            FXMLDisableCourseFromStudentController controller = loader.getController();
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
    
    
    
    
    
    public static class ScheduleSlot {
    
        private String time;
        private String monday = "";
        private String tuesday = "";
        private String wednesday = "";
        private String thursday = "";
        private String friday = "";

        public ScheduleSlot() {
        }

        public ScheduleSlot(String time) {
            this.time = time;
        }

        public String getTime() {
            return time;
        }

        public void setTime(String time) {
            this.time = time;
        }

        public String getMonday() {
            return monday;
        }

        public void setMonday(String monday) {
            this.monday = monday;
        }

        public String getTuesday() {
            return tuesday;
        }

        public void setTuesday(String tuesday) {
            this.tuesday = tuesday;
        }

        public String getWednesday() {
            return wednesday;
        }

        public void setWednesday(String wednesday) {
            this.wednesday = wednesday;
        }

        public String getThursday() {
            return thursday;
        }

        public void setThursday(String thursday) {
            this.thursday = thursday;
        }

        public String getFriday() {
            return friday;
        }

        public void setFriday(String friday) {
            this.friday = friday;
        }
    }
    
}
