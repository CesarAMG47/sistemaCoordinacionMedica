/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sistemacoordinacionmedica.controller;

import java.io.IOException;
import java.net.URL;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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
import sistemacoordinacionmedica.SistemaCoordinacionMedica;
import sistemacoordinacionmedica.domain.CourseDomain;
import sistemacoordinacionmedica.domain.pojo.CourseSchedule;
import sistemacoordinacionmedica.domain.pojo.DetailsCourse;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.dao.CourseDAO;
import sistemacoordinacionmedica.utils.InputFilter;
import sistemacoordinacionmedica.utils.Utils;

/**
 * FXML Controller class
 *
 * @author zerol
 */
public class FXMLEditDetailsCourseController implements Initializable {

    private int staffUserId;
    private CourseDomain courseDomain;
    private DetailsCourse currentDetail;
    
    @FXML
    private ImageView imgGoBack;
    @FXML
    private TextField txtCode;
    @FXML
    private TextField txtName;
    @FXML
    private TextField txtRoom;
    @FXML
    private ComboBox<String> cboWeekDay;
    @FXML
    private TextField txtEntryTime;
    @FXML
    private TextField txtExitTime;
    @FXML
    private Button btnInsert;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cboWeekDay.getItems().setAll(
            "Lunes", "Martes", "Miércoles", "Jueves", "Viernes"
        );
        applyInputFilter();
    }    

    public void initializeInfo(int staffUserId, CourseSchedule selectedDetail) {
        this.staffUserId = staffUserId;
        this.courseDomain = new CourseDomain(new CourseDAO(), staffUserId);
        
        txtCode.setText(selectedDetail.getCode());
        txtName.setText(selectedDetail.getSubjectName());
        txtRoom.setText(String.valueOf(selectedDetail.getCapacity()));
        
        currentDetail = new DetailsCourse();
        currentDetail.setDetailCourseId(selectedDetail.getScheduleDetailId());
        currentDetail.setCourseId(selectedDetail.getCourseId());
        currentDetail.setWeekDay(selectedDetail.getWeekDay());
        currentDetail.setEntryTime(selectedDetail.getEntryTime());
        currentDetail.setExitTime(selectedDetail.getExitTime());

        loadAvailableWeekDays(selectedDetail);
        txtEntryTime.setText(selectedDetail.getEntryTime() != null ? selectedDetail.getEntryTime().toString() : "");
        txtExitTime.setText(selectedDetail.getExitTime() != null ? selectedDetail.getExitTime().toString() : "");
    }
    
    private void applyInputFilter(){
        InputFilter.applyFilter(txtCode, InputFilter.ALPHANUMERIC_PATTERN, 10);
        InputFilter.applyFilter(txtName, InputFilter.NAME_PATTERN, 50);
        InputFilter.applyFilter(txtRoom, InputFilter.NUMERIC_PATTERN, 2);
        InputFilter.applyFilter(txtEntryTime, InputFilter.TIME_CHARS_PATTERN, 5);
        InputFilter.applyFilter(txtExitTime, InputFilter.TIME_CHARS_PATTERN, 5);
    }
    
    private void loadAvailableWeekDays(CourseSchedule selectedDetail) {
        List<String> allWeekDays = Arrays.asList("Lunes", "Martes", "Miércoles", "Jueves", "Viernes");

        try {
            List<String> occupiedDays = courseDomain.getOccupiedWeekDays(
                    selectedDetail.getCourseId(), 
                    selectedDetail.getScheduleDetailId());

            List<String> availableDays = new ArrayList<>();
            for (String day : allWeekDays) {
                if (!occupiedDays.contains(day)) {
                    availableDays.add(day);
                }
            }

            cboWeekDay.getItems().setAll(availableDays);
            cboWeekDay.setValue(selectedDetail.getWeekDay());

        } catch (RuntimeException ex) {
            Utils.showSimpleAlert("Error al cargar días disponibles", ex.getMessage(), Alert.AlertType.ERROR);

            cboWeekDay.getItems().setAll(allWeekDays);
            cboWeekDay.setValue(selectedDetail.getWeekDay());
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
                "¿Está segur@ de cancelar la edición del detalle de este curso?\n" 
                        + "Dia original: " + currentDetail.getWeekDay()
                        + "\nHora de entrada original: " + currentDetail.getEntryTime() 
                        + "\nHora de salida original: " + currentDetail.getExitTime());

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
    private void handleInsertCourse(ActionEvent event) {
        if (cboWeekDay.getValue() == null || txtEntryTime.getText().isEmpty() 
                || txtExitTime.getText().isEmpty()) {
            Utils.showSimpleAlert("Aviso", "Complete todos los campos.", Alert.AlertType.WARNING);
            return;
        }

        try {
            currentDetail.setWeekDay(cboWeekDay.getValue());
            currentDetail.setEntryTime(LocalTime.parse(txtEntryTime.getText().trim()));
            currentDetail.setExitTime(LocalTime.parse(txtExitTime.getText().trim()));

            if (!currentDetail.getEntryTime().isBefore(currentDetail.getExitTime())) {
                Utils.showSimpleAlert("Aviso", "La hora de entrada debe ser anterior a la de salida.", Alert.AlertType.WARNING);
                return;
            }

            MethodResult result = courseDomain.updateCourseDetail(currentDetail);

            if (result.isError()) {
                Utils.showSimpleAlert("Error", result.getMensaje(), Alert.AlertType.WARNING);
            } else {
                Utils.showSimpleAlert("Éxito", result.getMensaje(), Alert.AlertType.INFORMATION);
                goToManageCourses();
            }
        } catch (DateTimeParseException ex) {
            Utils.showSimpleAlert("Error", "Formato de hora inválido. Use el formato HH:mm.", Alert.AlertType.WARNING);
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
