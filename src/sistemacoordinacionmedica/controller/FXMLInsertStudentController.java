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
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import sistemacoordinacionmedica.SistemaCoordinacionMedica;
import sistemacoordinacionmedica.domain.AreaDomain;
import sistemacoordinacionmedica.domain.StudentUserDomain;
import sistemacoordinacionmedica.domain.pojo.Area;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.StudentUser;
import sistemacoordinacionmedica.model.dao.AreaDAO;
import sistemacoordinacionmedica.model.dao.StudentUserDAO;
import sistemacoordinacionmedica.utils.InputFilter;
import sistemacoordinacionmedica.utils.Utils;

/**
 * FXML Controller class
 *
 * @author zerol
 */
public class FXMLInsertStudentController implements Initializable {

    int staffUserId;
    AreaDomain areaDomain;
    StudentUserDomain studentUserDomain;
    private ObservableList<Area> areaOptions;
    private static final int NO_AREA_SELECTED = 0;
    private static final int DEFAULT_STUDENT_ROLE_ID = 1;
    private static final int DEFAULT_ACTIVE_STATUS_ID = 1;
    
    @FXML
    private ImageView imgGoBack;
    @FXML
    private TextField txtName;
    @FXML
    private TextField txtEmail;
    @FXML
    private Button btnInsert;
    @FXML
    private TextField txtLastNameFirst;
    @FXML
    private TextField txtLastNameSecond;
    @FXML
    private PasswordField psfPassword;
    @FXML
    private TextField txtStudentCode;
    @FXML
    private ComboBox<Area> cboArea;
    @FXML
    private DatePicker dtpEntryDate;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        areaDomain = new AreaDomain(new AreaDAO());
        areaOptions = FXCollections.observableArrayList();
        applyInputFilter();
        configureAreaComboBox();
        loadAreaOptions();
    }
    
    public void initializeInfo(int userId){
        this.staffUserId = userId;
        studentUserDomain = new StudentUserDomain(new StudentUserDAO(), staffUserId);
    }
    
    private void loadAreaOptions() {
        try {
            List<Area> areas = areaDomain.listAllAreas();
            areaOptions.setAll(areas);

            if (!areaOptions.isEmpty()) {
                cboArea.getSelectionModel().selectFirst();
            }
        } catch (RuntimeException ex) {
            Utils.showSimpleAlert("Error",
                    "No fue posible obtener las áreas médicas disponibles: " + ex,
                    Alert.AlertType.ERROR);
            
        }
    }
    
    private void configureAreaComboBox() {
        cboArea.setItems(areaOptions);
        cboArea.setPromptText("Seleccione un área");

        cboArea.setConverter(new StringConverter<Area>() {
            @Override
            public String toString(Area area) {
                if (area == null || area.getName() == null) {
                    return "";
                }
                return area.getName();
            }

            @Override
            public Area fromString(String string) {
                if (string == null || string.isEmpty()) {
                    return null;
                }
                for (Area area : areaOptions) {
                    if (string.equals(area.getName())) {
                        return area;
                    }
                }
                return null;
            }
        });
    }
    
    private void goToManageStudents() {
        try {
            Stage stage = (Stage) txtName.getScene().getWindow();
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
        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationAlert.setTitle("Cancelar registro");
        confirmationAlert.setHeaderText(null);
        confirmationAlert.setContentText(
                "¿Está segur@ de cancelar el registro en curso del nuevo estudiante?");

        ButtonType acceptButton = new ButtonType("Aceptar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirmationAlert.getButtonTypes().setAll(acceptButton, cancelButton);

        Optional<ButtonType> resultChoice = confirmationAlert.showAndWait();
        if (!resultChoice.isPresent() || resultChoice.get() != acceptButton) {
            return;
        }
        
        goToManageStudents();
    }
    
    private void applyInputFilter(){
        InputFilter.applyFilter(txtName, InputFilter.NAME_PATTERN, 80);
        InputFilter.applyFilter(txtLastNameFirst, InputFilter.NAME_PATTERN, 50);
        InputFilter.applyFilter(txtLastNameSecond, InputFilter.NAME_PATTERN, 50);
        InputFilter.applyFilter(txtEmail, InputFilter.EMAIL_CHARS_PATTERN, 100);
        InputFilter.applyFilter(txtStudentCode, InputFilter.ALPHANUMERIC_PATTERN, 10);
        InputFilter.applyFilter(psfPassword, InputFilter.PASSWORD_ALLOWED_CHARS_PATTERN, 8);
    }

    @FXML
    private void handlePasswordInformation(MouseEvent event) {
        Utils.showSimpleAlert("Información de la contraseña.", 
                "La contraseña debe tener al menos: \n"
                        + "- 8 caracteres exactos \n"
                        + "- 1 caracter en mayuscula \n"
                        + "- 1 numero entero \n"
                        + "- 1 caracter especial", 
                Alert.AlertType.INFORMATION);
    }

    private StudentUser buildStudentFromForm() {
        StudentUser student = new StudentUser();
        student.setFirstName(txtName.getText().trim());
        student.setLastNameFirst(txtLastNameFirst.getText().trim());
        student.setLastNameSecond(txtLastNameSecond.getText().trim());
        student.setEmail(txtEmail.getText().trim());
        student.setStudentCode(txtStudentCode.getText().trim());
        student.setEntryDate(dtpEntryDate.getValue());
        student.setRoleId(DEFAULT_STUDENT_ROLE_ID);
        student.setStatusId(DEFAULT_ACTIVE_STATUS_ID);
        student.setLastPasswordChange(LocalDate.now());

        Area selectedArea = cboArea.getValue();
        student.setAreaId(selectedArea != null ? selectedArea.getAreaId() : NO_AREA_SELECTED);

        return student;
    }
    
    private void clearForm() {
        txtName.clear();
        txtLastNameFirst.clear();
        txtLastNameSecond.clear();
        txtEmail.clear();
        txtStudentCode.clear();
        psfPassword.clear();
        dtpEntryDate.setValue(null);
        cboArea.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleInsertStudent(ActionEvent event) {
        String rawPassword = psfPassword.getText();
        String hashedPassword = Utils.encodeToSHA256(rawPassword);

        StudentUser student = buildStudentFromForm();

        try {
            MethodResult result = studentUserDomain.registerStudent(
                    student, rawPassword, hashedPassword);
            if (result.isError()) {
                Utils.showSimpleAlert("Validación de datos", result.getMensaje(), 
                        Alert.AlertType.WARNING);
                return;
            }

            Utils.showSimpleAlert("Registro exitoso", result.getMensaje(), 
                    Alert.AlertType.INFORMATION);
            clearForm();
        } catch (RuntimeException exception) {
            Utils.showSimpleAlert("Error del sistema",
                    "Ocurrió un error al intentar registrar al estudiante.", 
                    Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void handleOnMouseEntered(MouseEvent event) {
        Stage stage = (Stage) txtName.getScene().getWindow();
        Scene scene = stage.getScene();
        scene.setCursor(Cursor.HAND);
    }

    @FXML
    private void handleOnMouseExit(MouseEvent event) {
        Stage stage = (Stage) txtName.getScene().getWindow();
        Scene scene = stage.getScene();
        scene.setCursor(Cursor.DEFAULT);
    }
    
}
