/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sistemacoordinacionmedica.controller;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.beans.property.ReadOnlyObjectWrapper;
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
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import sistemacoordinacionmedica.SistemaCoordinacionMedica;
import sistemacoordinacionmedica.domain.StudentTutorAssignmentDomain;
import sistemacoordinacionmedica.domain.StudentUserDomain;
import sistemacoordinacionmedica.domain.pojo.DoctorUser;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.StudentUser;
import sistemacoordinacionmedica.model.dao.StudentTutorAssignmentDAO;
import sistemacoordinacionmedica.model.dao.StudentUserDAO;
import sistemacoordinacionmedica.utils.Utils;

/**
 * FXML Controller class
 *
 * @author zerol
 */
public class FXMLAssignMentoredToStudentController implements Initializable {

    @FXML
    private ImageView imgGoBack;
    @FXML
    private TextField txtSearchStudent;
    @FXML
    private TextField txtSelectedDoctor;
    @FXML
    private TableView<StudentUser> tbvStudents;
    @FXML
    private TableColumn colCode;
    @FXML
    private TableColumn colName;
    @FXML
    private TableColumn colLastNameFirst;
    @FXML
    private TableColumn colLastNameSecond;
    @FXML
    private TableColumn colEmail;
    @FXML
    private TableColumn colArea;
    @FXML
    private TableColumn<StudentUser, Integer> colYearIntroduction;
    @FXML
    private Button btnSearch;
    @FXML
    private Button btnAssignMentored;
    
    private int staffUserId;
    private StudentTutorAssignmentDomain assignmentDomain;
    private StudentUserDomain studentDomain;
    private ObservableList<StudentUser> studentObservableList;
    private DoctorUser selectedDoctor;
    
    /**
     * Initializes the controller class.
     */
    

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        this.studentObservableList = FXCollections.observableArrayList();

        configureSelectedDoctorField();
        configureStudentsTableView();
        loadAvailableStudents("");
    }

    private void configureSelectedDoctorField() {
        txtSelectedDoctor.setEditable(false);
        txtSelectedDoctor.setFocusTraversable(false);
    }

    private void configureStudentsTableView() {
        colCode.setCellValueFactory(new PropertyValueFactory<>("studentCode"));
        colName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colLastNameFirst.setCellValueFactory(new PropertyValueFactory<>("lastNameFirst"));
        colLastNameSecond.setCellValueFactory(new PropertyValueFactory<>("lastNameSecond"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colArea.setCellValueFactory(new PropertyValueFactory<>("areaId"));

        colYearIntroduction.setCellValueFactory(cellData -> {
            StudentUser student = cellData.getValue();
            LocalDate entryDate = student != null ? student.getEntryDate() : null;
            Integer entryYear = entryDate != null ? entryDate.getYear() : null;
            return new ReadOnlyObjectWrapper<>(entryYear);
        });
    }
    
    void initializeInfo(int staffUserId) {
        this.staffUserId = staffUserId;
        this.assignmentDomain = new StudentTutorAssignmentDomain(new StudentTutorAssignmentDAO(), staffUserId);
        this.studentDomain = new StudentUserDomain(new StudentUserDAO(), staffUserId);
    }

    public void setSelectedDoctor(DoctorUser doctor) {
        this.selectedDoctor = doctor;
        if (doctor != null) {
            txtSelectedDoctor.setText(formatDoctorFullName(doctor));
        } else {
            txtSelectedDoctor.clear();
        }
    }

    private String formatDoctorFullName(DoctorUser doctor) {
        StringBuilder fullName = new StringBuilder();
        appendNamePart(fullName, doctor.getFirstName());
        appendNamePart(fullName, doctor.getLastNameFirst());
        appendNamePart(fullName, doctor.getLastNameSecond());
        return fullName.toString().trim();
    }

    private void appendNamePart(StringBuilder builder, String part) {
        if (part != null && !part.trim().isEmpty()) {
            if (builder.length() > 0) {
                builder.append(" ");
            }
            builder.append(part.trim());
        }
    }

    private void loadAvailableStudents(String nameFilter) {
        studentObservableList.clear();
        try {
            List<StudentUser> students = studentDomain.searchStudentsByName(nameFilter);
            studentObservableList.addAll(students);
            tbvStudents.setItems(studentObservableList);
        } catch (RuntimeException exception) {
            Utils.showSimpleAlert("Error al cargar estudiantes",
                    "No fue posible obtener la lista de estudiantes disponibles.",
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleSearchStudent(ActionEvent event) {
        String searchName = getSearchText();
        loadAvailableStudents(searchName);
    }

    @FXML
    private void handleAssignMentored(ActionEvent event) {
        if (selectedDoctor == null) {
            Utils.showSimpleAlert("Médico no seleccionado",
                    "No se ha especificado un médico tutor válido.",
                    Alert.AlertType.WARNING);
            return;
        }

        StudentUser selectedStudent = tbvStudents.getSelectionModel().getSelectedItem();
        if (selectedStudent == null) {
            Utils.showSimpleAlert("Selección requerida",
                    "Debe seleccionar un estudiante de la tabla para asignarlo.",
                    Alert.AlertType.WARNING);
            return;
        }

        String doctorFullName = formatPersonFullName(
                selectedDoctor.getFirstName(),
                selectedDoctor.getLastNameFirst(),
                selectedDoctor.getLastNameSecond());
        String studentFullName = formatPersonFullName(
                selectedStudent.getFirstName(),
                selectedStudent.getLastNameFirst(),
                selectedStudent.getLastNameSecond());

        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationAlert.setTitle("Confirmar asignación");
        confirmationAlert.setHeaderText(null);
        confirmationAlert.setContentText(
                "¿Está seguro de asignarle al médico " + doctorFullName
                + " el estudiante " + studentFullName + "?");

        ButtonType acceptButton = new ButtonType("Aceptar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirmationAlert.getButtonTypes().setAll(acceptButton, cancelButton);

        Optional<ButtonType> resultChoice = confirmationAlert.showAndWait();
        if (!resultChoice.isPresent() || resultChoice.get() != acceptButton) {
            return;
        }

        try {
            MethodResult result = assignmentDomain.assignStudentToTutor(
                    selectedStudent.getUserId(),
                    selectedDoctor.getUserId());

            if (result.isError()) {
                Utils.showSimpleAlert("Asignación no realizada",
                        result.getMensaje(),
                        Alert.AlertType.WARNING);
                return;
            }

            Utils.showSimpleAlert("Asignación exitosa",
                    result.getMensaje(),
                    Alert.AlertType.INFORMATION);

            goToManageDoctors();
        } catch (RuntimeException exception) {
            Utils.showSimpleAlert("Error del sistema",
                    "Ocurrió un error al registrar la asignación del tutorado.",
                    Alert.AlertType.ERROR);
        }
    }

    private String formatPersonFullName(String firstName, String lastNameFirst, String lastNameSecond) {
        StringBuilder fullName = new StringBuilder();
        appendNamePart(fullName, firstName);
        appendNamePart(fullName, lastNameFirst);
        appendNamePart(fullName, lastNameSecond);
        return fullName.toString().trim();
    }

    @FXML
    private void handleGoToManageDoctors(MouseEvent event) {
        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationAlert.setTitle("Cancelar asignación");
        confirmationAlert.setHeaderText(null);
        confirmationAlert.setContentText(
                "¿Está seguro de cancelar la asignación de tutorado en curso al médico " 
                        + selectedDoctor.getFirstName());

        ButtonType acceptButton = new ButtonType("Aceptar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirmationAlert.getButtonTypes().setAll(acceptButton, cancelButton);

        Optional<ButtonType> resultChoice = confirmationAlert.showAndWait();
        if (!resultChoice.isPresent() || resultChoice.get() != acceptButton) {
            return;
        }
        
        goToManageDoctors();
    }
    
    private void goToManageDoctors(){
        try {
            Stage stage = (Stage) tbvStudents.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SistemaCoordinacionMedica.class.
                    getResource("ui/FXMLManageDoctors.fxml"));
            Parent view = loader.load();
            FXMLManageDoctorsController controller = loader.getController();
            controller.getInfoStaff(staffUserId);
            
            Scene escena = new Scene(view);
            stage.setScene(escena);
            stage.setTitle("Administracion de Médicos");
            stage.show();
        } catch (IOException ex) {
            Utils.showSimpleAlert("Error", 
                    ex.getMessage(), Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void handleOnMouseEntered(MouseEvent event) {
        Stage stage = (Stage) tbvStudents.getScene().getWindow();
        Scene scene = stage.getScene();
        scene.setCursor(Cursor.HAND);
    }

    @FXML
    private void handleOnMouseExit(MouseEvent event) {
        Stage stage = (Stage) tbvStudents.getScene().getWindow();
        Scene scene = stage.getScene();
        scene.setCursor(Cursor.DEFAULT);
    }

    private String getSearchText() {
        return txtSearchStudent != null && txtSearchStudent.getText() != null
                ? txtSearchStudent.getText().trim()
                : "";
    }
    
}
