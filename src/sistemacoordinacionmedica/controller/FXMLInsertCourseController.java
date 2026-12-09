/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sistemacoordinacionmedica.controller;

import java.io.IOException;
import java.net.URL;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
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
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import sistemacoordinacionmedica.SistemaCoordinacionMedica;
import sistemacoordinacionmedica.domain.CourseDomain;
import sistemacoordinacionmedica.domain.SubjectDomain;
import sistemacoordinacionmedica.domain.pojo.Course;
import sistemacoordinacionmedica.domain.pojo.DetailsCourse;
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
public class FXMLInsertCourseController implements Initializable {

    private int staffUserId;
    private CourseDomain courseDomain;
    private SubjectDomain subjectDomain;
    private final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    
    @FXML
    private ImageView imgGoBack;
    @FXML
    private TextField txtCode;
    @FXML
    private TextField txtRoom;
    @FXML
    private ComboBox<Subject> cboName;
    @FXML
    private Button btnInsert;
    @FXML
    private CheckBox chkMonday;
    @FXML
    private CheckBox chkTuesday;
    @FXML
    private CheckBox chkWednesday;
    @FXML
    private CheckBox chkThursday;
    @FXML
    private CheckBox chkFriday;
    @FXML
    private TextField txtEntryMonday;
    @FXML
    private TextField txtExitMonday;
    @FXML
    private TextField txtEntryTuesday;
    @FXML
    private TextField txtExitTuesday;
    @FXML
    private TextField txtEntryWednesday;
    @FXML
    private TextField txtExitWednesday;
    @FXML
    private TextField txtEntryThursday;
    @FXML
    private TextField txtExitThursday;
    @FXML
    private TextField txtEntryFriday;
    @FXML
    private TextField txtExitFriday;

    /**
     * Initializes the controller class.
     */
    public void initialize(URL url, ResourceBundle rb) {
        bindDayToggle(chkMonday, txtEntryMonday, txtExitMonday);
        bindDayToggle(chkTuesday, txtEntryTuesday, txtExitTuesday);
        bindDayToggle(chkWednesday, txtEntryWednesday, txtExitWednesday);
        bindDayToggle(chkThursday, txtEntryThursday, txtExitThursday);
        bindDayToggle(chkFriday, txtEntryFriday, txtExitFriday);
        applyInputFilter();
        cboName.setConverter(new StringConverter<Subject>() {
            @Override
            public String toString(Subject subject) {
                return subject == null ? null : subject.getName();
            }
            @Override
            public Subject fromString(String string) { return null; }
        });
    }  

    public void initializeInfo(int userId) {
        this.staffUserId = userId;
        courseDomain = new CourseDomain(new CourseDAO(), staffUserId);
        subjectDomain = new SubjectDomain(new SubjectDAO(), staffUserId);
        loadSubjects();
    }
    
    private void applyInputFilter(){
        InputFilter.applyFilter(txtCode, InputFilter.ALPHANUMERIC_PATTERN, 10);
        InputFilter.applyFilter(txtRoom, InputFilter.NUMERIC_PATTERN, 2);
        InputFilter.applyFilter(txtEntryMonday, InputFilter.TIME_CHARS_PATTERN, 5);
        InputFilter.applyFilter(txtExitMonday, InputFilter.TIME_CHARS_PATTERN, 5);
        InputFilter.applyFilter(txtEntryTuesday, InputFilter.TIME_CHARS_PATTERN, 5);
        InputFilter.applyFilter(txtExitTuesday, InputFilter.TIME_CHARS_PATTERN, 5);
        InputFilter.applyFilter(txtEntryWednesday, InputFilter.TIME_CHARS_PATTERN, 5);
        InputFilter.applyFilter(txtExitWednesday, InputFilter.TIME_CHARS_PATTERN, 5);
        InputFilter.applyFilter(txtEntryThursday, InputFilter.TIME_CHARS_PATTERN, 5);
        InputFilter.applyFilter(txtExitThursday, InputFilter.TIME_CHARS_PATTERN, 5);
        InputFilter.applyFilter(txtEntryFriday, InputFilter.TIME_CHARS_PATTERN, 5);
        InputFilter.applyFilter(txtExitFriday, InputFilter.TIME_CHARS_PATTERN, 5);
    }

    private void loadSubjects() {
        try {
            cboName.getItems().setAll(subjectDomain.listAllSubjects());
        } catch (RuntimeException ex) {
            Utils.showSimpleAlert("Error", ex.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void bindDayToggle(CheckBox chk, TextField entry, TextField exit) {
        entry.disableProperty().bind(chk.selectedProperty().not());
        exit.disableProperty().bind(chk.selectedProperty().not());
        
        chk.selectedProperty().addListener((obs, was, is) -> {
            if (!is) { entry.clear(); exit.clear(); }
        });
    }

    private Course buildCourseFromForm() {
        Subject selected = cboName.getValue();
        if (selected == null) {
            throw new IllegalArgumentException("Debe seleccionar una materia.");
        }
        Course c = new Course();
        c.setCode(txtCode.getText() == null ? "" : txtCode.getText().trim());
        c.setRoom(parseIntSafe(txtRoom.getText(), "cupo"));
        c.setSubjectId(selected.getSubjectId());
        c.setIsActive(true);
        return c;
    }

    private List<DetailsCourse> buildDetailsFromForm() {
        List<DetailsCourse> list = new ArrayList<>();
        addDetailIfChecked(list, chkMonday, "Lunes", txtEntryMonday, txtExitMonday);
        addDetailIfChecked(list, chkTuesday, "Martes", txtEntryTuesday, txtExitTuesday);
        addDetailIfChecked(list, chkWednesday, "Miércoles", txtEntryWednesday, txtExitWednesday);
        addDetailIfChecked(list, chkThursday, "Jueves", txtEntryThursday, txtExitThursday);
        addDetailIfChecked(list, chkFriday, "Viernes", txtEntryFriday, txtExitFriday);
        return list;
    }

    private void addDetailIfChecked(List<DetailsCourse> list, CheckBox chk,
                                    String day, TextField entry, TextField exit) {
        if (!chk.isSelected()) return;
        DetailsCourse d = new DetailsCourse();
        d.setWeekDay(day);
        d.setEntryTime(parseTimeSafe(entry.getText(), day + " entrada"));
        d.setExitTime(parseTimeSafe(exit.getText(), day + " salida"));
        list.add(d);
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
                "¿Está segur@ de cancelar el registro del nuevo curso?");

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

    @FXML
    private void handleInsertCourse(ActionEvent event) {
        try {
            Course course = buildCourseFromForm();
            List<DetailsCourse> details = buildDetailsFromForm();

            MethodResult result = courseDomain.insertCourse(course, details);

            if (result.isError()) {
                Utils.showSimpleAlert("No se pudo registrar", result.getMensaje(), Alert.AlertType.WARNING);
                return;
            }

            Utils.showSimpleAlert("Curso registrado", result.getMensaje(), Alert.AlertType.INFORMATION);
            goToManageCourses();

        } catch (IllegalArgumentException ex) {
            Utils.showSimpleAlert("Datos inválidos", ex.getMessage(), Alert.AlertType.WARNING);
        } catch (RuntimeException ex) {
            Utils.showSimpleAlert("Error", ex.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    private int parseIntSafe(String text, String fieldName) {
        try {
            int v = Integer.parseInt(text.trim());
            if (v <= 0) throw new NumberFormatException();
            return v;
        } catch (Exception ex) {
            throw new RuntimeException("El " + fieldName + " debe ser un número mayor a cero.");
        }
    }

    private LocalTime parseTimeSafe(String text, String fieldName) {
        try {
            return LocalTime.parse(text.trim(), TIME_FORMAT);
        } catch (Exception ex) {
            throw new RuntimeException("Hora inválida en " + fieldName + ". Use formato HH:mm.");
        }
    }
    
}
