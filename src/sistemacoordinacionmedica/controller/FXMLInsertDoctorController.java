/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sistemacoordinacionmedica.controller;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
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
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import sistemacoordinacionmedica.SistemaCoordinacionMedica;
import sistemacoordinacionmedica.domain.AreaDomain;
import sistemacoordinacionmedica.domain.DoctorUserDomain;
import sistemacoordinacionmedica.domain.pojo.Area;
import sistemacoordinacionmedica.domain.pojo.DoctorUser;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.dao.AreaDAO;
import sistemacoordinacionmedica.model.dao.DoctorUserDAO;
import sistemacoordinacionmedica.utils.InputFilter;
import sistemacoordinacionmedica.utils.Utils;

/**
 * FXML Controller class
 *
 * @author zerol
 */
public class FXMLInsertDoctorController implements Initializable {

    private int staffUserId;
    private DoctorUserDomain doctorUserDomain;
    private AreaDomain areaDomain;
    private ObservableList<Area> areaObservableList;
    private static final int DEFAULT_ACTIVE_STATUS_ID = 1;
    private static final int DEFAULT_DOCTOR_ROLE_ID = 3;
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
    private TextField txtDoctorCode;
    @FXML
    private ComboBox<Area> cboArea;
    @FXML
    private Button btnInsert;
    @FXML
    private TextField txtSpecialField;
    
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        this.doctorUserDomain = new DoctorUserDomain(new DoctorUserDAO(), staffUserId);
        this.areaDomain = new AreaDomain(new AreaDAO());
        this.areaObservableList = FXCollections.observableArrayList();
        applyInputFilter();
        configureAreaComboBox();
        loadAreas();
    }    

    void initializeInfo(int staffUserId) {
        this.staffUserId = staffUserId;
    }
    
    private void configureAreaComboBox() {
        cboArea.setConverter(new StringConverter<Area>() {
            @Override
            public String toString(Area area) {
                return area != null ? area.getName() : "";
            }

            @Override
            public Area fromString(String string) {
                return null;
            }
        });
    }

    private void loadAreas() {
        areaObservableList.clear();
        try {
            List<Area> areasList = areaDomain.listAllAreas();
            areaObservableList.addAll(areasList);
            cboArea.setItems(areaObservableList);
        } catch (RuntimeException exception) {
            Utils.showSimpleAlert("Error al cargar áreas", exception.getMessage(), Alert.AlertType.ERROR);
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

    @FXML
    private void handleGoToManageDoctors(MouseEvent event) {
        goToManageDoctors();
    }
    
    private void goToManageDoctors(){
        try {
            Stage stage = (Stage) txtName.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SistemaCoordinacionMedica.class.
                    getResource("ui/FXMLManageDoctors.fxml"));
            Parent view = loader.load();
            FXMLManageDoctorsController controller = loader.getController();
            controller.getInfoStaff(staffUserId);
            
            Scene escena = new Scene(view);
            stage.setScene(escena);
            stage.setTitle("Administracion de Materias");
            stage.show();
        } catch (IOException ex) {
            Utils.showSimpleAlert("Error", 
                    ex.getMessage(), Alert.AlertType.WARNING);
        }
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

    @FXML
    private void handleInsertDoctor(ActionEvent event) {
        String rawPassword = psfPassword.getText();
        String hashedPassword = Utils.encodeToSHA256(rawPassword);

        DoctorUser doctor = buildDoctorFromForm();

        try {
            MethodResult result = doctorUserDomain.insertDoctor(doctor, hashedPassword);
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
                    "Ocurrió un error al intentar registrar al médico.",
                    Alert.AlertType.ERROR);
        }
    }
    
    private DoctorUser buildDoctorFromForm() {
    DoctorUser doctor = new DoctorUser();
    doctor.setFirstName(txtName.getText().trim());
    doctor.setLastNameFirst(txtLastNameFirst.getText().trim());
    doctor.setLastNameSecond(txtLastNameSecond.getText().trim());
    doctor.setEmail(txtEmail.getText().trim());
    doctor.setMedicalCode(txtDoctorCode.getText().trim());
    doctor.setSpecialField(txtSpecialField.getText().trim());
    doctor.setIsTutor(false);
    doctor.setRoleId(DEFAULT_DOCTOR_ROLE_ID);
    doctor.setStatusId(DEFAULT_ACTIVE_STATUS_ID);
    doctor.setLastPasswordChange(LocalDate.now());

    Area selectedArea = cboArea.getValue();
    doctor.setAreaId(selectedArea != null ? selectedArea.getAreaId() : NO_AREA_SELECTED);

    return doctor;
}

    private void clearForm() {
        txtName.clear();
        txtLastNameFirst.clear();
        txtLastNameSecond.clear();
        txtEmail.clear();
        txtDoctorCode.clear();
        txtSpecialField.clear();
        psfPassword.clear();
        cboArea.getSelectionModel().clearSelection();
    }
    
    private void applyInputFilter(){
        InputFilter.applyFilter(txtName, InputFilter.NAME_PATTERN, 100);
        InputFilter.applyFilter(txtLastNameFirst, InputFilter.NAME_PATTERN, 100);
        InputFilter.applyFilter(txtLastNameSecond, InputFilter.NAME_PATTERN, 100);
        InputFilter.applyFilter(txtEmail, InputFilter.EMAIL_CHARS_PATTERN, 150);
        InputFilter.applyFilter(txtDoctorCode, InputFilter.ALPHANUMERIC_PATTERN, 8);
        InputFilter.applyFilter(psfPassword, InputFilter.PASSWORD_ALLOWED_CHARS_PATTERN, 8);
        InputFilter.applyFilter(txtSpecialField, InputFilter.NAME_PATTERN, 80);
    }
    
}
