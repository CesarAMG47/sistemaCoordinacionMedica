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
public class FXMLEditStudentController implements Initializable {

    private int staffUserId;
    private AreaDomain areaDomain;
    StudentUserDomain studentUserDomain;
    private ObservableList<Area> areaOptions;
    private StudentUser studentToEdit;
    private static final int NO_AREA_SELECTED = 0;
    
    @FXML
    private ImageView imgGoBack;
    @FXML
    private TextField txtName;
    @FXML
    private TextField txtEmail;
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
    @FXML
    private Button btnUpdate;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        areaDomain = new AreaDomain(new AreaDAO());
        areaOptions = FXCollections.observableArrayList();
        psfPassword.setDisable(true);
        applyInputFilter();
        loadAreaOptions();
        configureAreaComboBox();
    }    

    void getSelectedStudentAndStaff(StudentUser selectedStudent, int userId) {
        this.studentToEdit = selectedStudent;
        this.staffUserId = userId;
        studentUserDomain = new StudentUserDomain(new StudentUserDAO(), staffUserId);
        populateFields();
    }
    
    private void populateFields() {
        if (studentToEdit == null) {
            return;
        }
        txtName.setText(studentToEdit.getFirstName());
        txtLastNameFirst.setText(studentToEdit.getLastNameFirst());
        txtLastNameSecond.setText(studentToEdit.getLastNameSecond());
        txtEmail.setText(studentToEdit.getEmail());
        txtStudentCode.setText(studentToEdit.getStudentCode());
        dtpEntryDate.setValue(studentToEdit.getEntryDate());

        selectMatchingArea(studentToEdit.getAreaId());
    }
    
    @FXML
    private void handleGoToManageStudents(MouseEvent event) {
        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationAlert.setTitle("Cancelar edición");
        confirmationAlert.setHeaderText(null);
        confirmationAlert.setContentText(
                "¿Está segur@ de cancelar la edición en curso del estudiante " 
                        + studentToEdit.getFirstName() + " ?");

        ButtonType acceptButton = new ButtonType("Aceptar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirmationAlert.getButtonTypes().setAll(acceptButton, cancelButton);

        Optional<ButtonType> resultChoice = confirmationAlert.showAndWait();
        if (!resultChoice.isPresent() || resultChoice.get() != acceptButton) {
            return;
        }
        
        goToManageStudents();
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
    private void handlePasswordInformation(MouseEvent event) {
        Utils.showSimpleAlert("Modificación de la contraseña.", 
                "Por motivos de seguridad, para modificar la contraseña se debe realizar mediante la "
                        + "función específica de cambiar contraseña. Esto en "
                        + "presencia del estudiante.", 
                Alert.AlertType.INFORMATION);
    }

    @FXML
    private void handleUpdateStudent(ActionEvent event) {
        if (studentToEdit == null) {
            Utils.showSimpleAlert("Sin estudiante seleccionado",
                "No se encontró un estudiante válido para actualizar.",
                Alert.AlertType.WARNING);
            goToManageStudents();
            return;
        }

        updateStudentObjectFromForm();

        try {
            MethodResult result = studentUserDomain.editStudent(studentToEdit);
            if (result.isError()) {
                Utils.showSimpleAlert("Validación de datos", 
                        result.getMensaje(),
                        Alert.AlertType.WARNING);
                return;
            }

            Utils.showSimpleAlert("Actualización exitosa", 
                    result.getMensaje(),
                    Alert.AlertType.INFORMATION);
            goToManageStudents();
        } catch (RuntimeException ex) {
            Utils.showSimpleAlert("Error del sistema",
                    "Ocurrió un error al intentar actualizar los datos del estudiante: " + ex,
                    Alert.AlertType.ERROR);
        }
    }
    
    private void updateStudentObjectFromForm() {
        studentToEdit.setFirstName(txtName.getText().trim());
        studentToEdit.setLastNameFirst(txtLastNameFirst.getText().trim());
        studentToEdit.setLastNameSecond(txtLastNameSecond.getText().trim());
        studentToEdit.setEmail(txtEmail.getText().trim());
        studentToEdit.setStudentCode(txtStudentCode.getText().trim());
        studentToEdit.setEntryDate(dtpEntryDate.getValue());

        Area selectedArea = cboArea.getValue();
        studentToEdit.setAreaId(selectedArea != null ? selectedArea.getAreaId() : NO_AREA_SELECTED);
    }
    
    private void selectMatchingArea(int areaId) {
        for (Area area : areaOptions) {
            if (area.getAreaId() == areaId) {
                cboArea.getSelectionModel().select(area);
                return;
            }
        }
        cboArea.getSelectionModel().clearSelection();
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
                if (string == null || string.trim().isEmpty()) {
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

    private void loadAreaOptions() {
        try {
            List<Area> areas = areaDomain.listAllAreas();
            areaOptions.setAll(areas);
        } catch (RuntimeException exception) {
            Utils.showSimpleAlert("Error al cargar áreas",
                    "No fue posible obtener las áreas médicas disponibles.",
                    Alert.AlertType.ERROR);
        }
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
