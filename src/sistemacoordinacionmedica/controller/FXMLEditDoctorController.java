/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sistemacoordinacionmedica.controller;

import java.io.IOException;
import java.net.URL;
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
public class FXMLEditDoctorController implements Initializable {

    private int staffUserId;
    private DoctorUserDomain doctorUserDomain;
    private AreaDomain areaDomain;
    private ObservableList<Area> areaObservableList;
    private DoctorUser doctorToEdit;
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
    private TextField txtSpecialField;
    @FXML
    private Button btnEdit;

    /**
     * Initializes the controller class.
     */
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        psfPassword.setDisable(true);
        this.doctorUserDomain = new DoctorUserDomain(new DoctorUserDAO(), staffUserId);
        this.areaDomain = new AreaDomain(new AreaDAO());
        this.areaObservableList = FXCollections.observableArrayList();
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
    
    public void setDoctorToEdit(DoctorUser doctor) {
        this.doctorToEdit = doctor;
        if (doctor != null) {
            txtName.setText(doctor.getFirstName());
            txtLastNameFirst.setText(doctor.getLastNameFirst());
            txtLastNameSecond.setText(doctor.getLastNameSecond());
            txtEmail.setText(doctor.getEmail());
            txtDoctorCode.setText(doctor.getMedicalCode());
            txtSpecialField.setText(doctor.getSpecialField());
            selectAreaById(doctor.getAreaId());
        }
    }

    private void selectAreaById(int areaId) {
        for (Area area : areaObservableList) {
            if (area.getAreaId() == areaId) {
                cboArea.getSelectionModel().select(area);
                return;
            }
        }
        cboArea.getSelectionModel().clearSelection();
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
            stage.setTitle("Administracion de Médicos");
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
                        + "presencia del médico.", 
                Alert.AlertType.INFORMATION);
    }

    @FXML
    private void handleEditDoctor(ActionEvent event) {
        if (doctorToEdit == null) {
            Utils.showSimpleAlert("Sin selección",
                    "No se encontró un médico válido para actualizar.",
                    Alert.AlertType.WARNING);
            return;
        }

        applyFormChangesToDoctor();

        try {
            MethodResult result = doctorUserDomain.editDoctor(doctorToEdit);
            if (result.isError()) {
                Utils.showSimpleAlert("Validación de datos", result.getMensaje(),
                        Alert.AlertType.WARNING);
                return;
            }

            Utils.showSimpleAlert("Actualización exitosa", result.getMensaje(),
                    Alert.AlertType.INFORMATION);
            goToManageDoctors();
        } catch (RuntimeException exception) {
            Utils.showSimpleAlert("Error del sistema",
                    "Ocurrió un error al actualizar al médico.",
                    Alert.AlertType.ERROR);
        }
    }
    
    private void applyFormChangesToDoctor() {
        doctorToEdit.setFirstName(txtName.getText().trim());
        doctorToEdit.setLastNameFirst(txtLastNameFirst.getText().trim());
        doctorToEdit.setLastNameSecond(txtLastNameSecond.getText().trim());
        doctorToEdit.setEmail(txtEmail.getText().trim());
        doctorToEdit.setMedicalCode(txtDoctorCode.getText().trim());
        doctorToEdit.setSpecialField(txtSpecialField.getText().trim());

        Area selectedArea = cboArea.getValue();
        doctorToEdit.setAreaId(selectedArea != null ? selectedArea.getAreaId() : NO_AREA_SELECTED);
    }
    
    private void applyInputFilter(){
        InputFilter.applyFilter(txtName, InputFilter.NAME_PATTERN, 80);
        InputFilter.applyFilter(txtLastNameFirst, InputFilter.NAME_PATTERN, 50);
        InputFilter.applyFilter(txtLastNameSecond, InputFilter.NAME_PATTERN, 50);
        InputFilter.applyFilter(txtEmail, InputFilter.EMAIL_CHARS_PATTERN, 100);
        InputFilter.applyFilter(txtDoctorCode, InputFilter.ALPHANUMERIC_PATTERN, 8);
        InputFilter.applyFilter(psfPassword, InputFilter.PASSWORD_ALLOWED_CHARS_PATTERN, 8);
        InputFilter.applyFilter(txtSpecialField, InputFilter.NAME_PATTERN, 100);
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
