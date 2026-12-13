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
import javafx.beans.property.ReadOnlyStringWrapper;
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
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import sistemacoordinacionmedica.SistemaCoordinacionMedica;
import sistemacoordinacionmedica.domain.DoctorUserDomain;
import sistemacoordinacionmedica.domain.pojo.DoctorUser;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.StudentUser;
import sistemacoordinacionmedica.model.dao.DoctorUserDAO;
import sistemacoordinacionmedica.utils.Utils;

/**
 * FXML Controller class
 *
 * @author zerol
 */
public class FXMLManageDoctorsController implements Initializable {

    private int staffUserId;
    private DoctorUser selectedDoctor;
    private DoctorUserDomain doctorUserDomain;
    private ObservableList<DoctorUser> doctorObservableList;
    
    @FXML
    private ImageView imgGoBack;
    @FXML
    private TextField txtSearchDoctor;
    @FXML
    private Button btnSearch;
    @FXML
    private Button btnInsert;
    @FXML
    private Button btnEdit;
    @FXML
    private Button btnDisable;
    @FXML
    private TableView<DoctorUser> tbvDoctors;
    @FXML
    private TableColumn<DoctorUser, String> colCode;
    @FXML
    private TableColumn<DoctorUser, String> colName;
    @FXML
    private TableColumn<DoctorUser, String> colLastNameFirst;
    @FXML
    private TableColumn<DoctorUser, String> colLastNameSecond;
    @FXML
    private TableColumn<DoctorUser, String> colEmail;
    @FXML
    private TableColumn<DoctorUser, String> colSpecialField;
    @FXML
    private TableColumn<DoctorUser, String> colIsTutor;
    @FXML
    private TableColumn<DoctorUser, String> colArea;
    @FXML
    private Button btnAssign;
    

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        this.doctorUserDomain = new DoctorUserDomain(new DoctorUserDAO(), staffUserId);
        this.doctorObservableList = FXCollections.observableArrayList();
        configureDoctorsTableView();
    }
    
    private void configureDoctorsTableView() {
        colCode.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getMedicalCode()));
        colName.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFirstName()));
        colLastNameFirst.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getLastNameFirst()));
        colLastNameSecond.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getLastNameSecond()));
        colEmail.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEmail()));
        colArea.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getAreaName()));
        colSpecialField.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getSpecialField()));

        colCode.setCellFactory(tc -> {
            TableCell<DoctorUser, String> cell = new TableCell<DoctorUser, String>() {
                private Text text = new Text();
                {
                    setGraphic(text);
                }
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        text.setText(null);
                        setPrefHeight(0);
                    } else {
                        text.setText(item);
                        text.wrappingWidthProperty().bind(tc.widthProperty().subtract(10));
                        setPrefHeight(text.getLayoutBounds().getHeight() + 10);
                    }
                }
            };
            return cell;
        });

        colName.setCellFactory(tc -> {
            TableCell<DoctorUser, String> cell = new TableCell<DoctorUser, String>() {
                private Text text = new Text();
                {
                    setGraphic(text);
                }
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        text.setText(null);
                        setPrefHeight(0);
                    } else {
                        text.setText(item);
                        text.wrappingWidthProperty().bind(tc.widthProperty().subtract(10));
                        setPrefHeight(text.getLayoutBounds().getHeight() + 10);
                    }
                }
            };
            return cell;
        });
        
        colLastNameFirst.setCellFactory(tc -> {
            TableCell<DoctorUser, String> cell = new TableCell<DoctorUser, String>() {
                private Text text = new Text();
                {
                    setGraphic(text);
                }
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        text.setText(null);
                        setPrefHeight(0);
                    } else {
                        text.setText(item);
                        text.wrappingWidthProperty().bind(tc.widthProperty().subtract(10));
                        setPrefHeight(text.getLayoutBounds().getHeight() + 10);
                    }
                }
            };
            return cell;
        });
        
        colLastNameSecond.setCellFactory(tc -> {
            TableCell<DoctorUser, String> cell = new TableCell<DoctorUser, String>() {
                private Text text = new Text();
                {
                    setGraphic(text);
                }
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        text.setText(null);
                        setPrefHeight(0);
                    } else {
                        text.setText(item);
                        text.wrappingWidthProperty().bind(tc.widthProperty().subtract(10));
                        setPrefHeight(text.getLayoutBounds().getHeight() + 10);
                    }
                }
            };
            return cell;
        });
        
        colEmail.setCellFactory(tc -> {
            TableCell<DoctorUser, String> cell = new TableCell<DoctorUser, String>() {
                private Text text = new Text();
                {
                    setGraphic(text);
                }
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        text.setText(null);
                        setPrefHeight(0);
                    } else {
                        text.setText(item);
                        text.wrappingWidthProperty().bind(tc.widthProperty().subtract(10));
                        setPrefHeight(text.getLayoutBounds().getHeight() + 10);
                    }
                }
            };
            return cell;
        });
        
        colArea.setCellFactory(tc -> {
            TableCell<DoctorUser, String> cell = new TableCell<DoctorUser, String>() {
                private Text text = new Text();
                {
                    setGraphic(text);
                }
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        text.setText(null);
                        setPrefHeight(0);
                    } else {
                        text.setText(item);
                        text.wrappingWidthProperty().bind(tc.widthProperty().subtract(10));
                        setPrefHeight(text.getLayoutBounds().getHeight() + 10);
                    }
                }
            };
            return cell;
        });
        
        colSpecialField.setCellFactory(tc -> {
            TableCell<DoctorUser, String> cell = new TableCell<DoctorUser, String>() {
                private Text text = new Text();
                {
                    setGraphic(text);
                }
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        text.setText(null);
                        setPrefHeight(0);
                    } else {
                        text.setText(item);
                        text.wrappingWidthProperty().bind(tc.widthProperty().subtract(10));
                        setPrefHeight(text.getLayoutBounds().getHeight() + 10);
                    }
                }
            };
            return cell;
        });

        colIsTutor.setCellValueFactory(cellData -> {
            DoctorUser doctor = cellData.getValue();
            String label = (doctor != null && doctor.isIsTutor()) ? "Sí" : "No";
            return new ReadOnlyStringWrapper(label);
        });
        
        tbvDoctors.setFixedCellSize(javafx.scene.layout.Region.USE_COMPUTED_SIZE);

    }
    
    private void loadTableViewData() {
        doctorObservableList.clear();
        try {
            List<DoctorUser> doctorsList = doctorUserDomain.listAllDoctors();
            doctorObservableList.addAll(doctorsList);
            tbvDoctors.setItems(doctorObservableList);

            if (doctorsList.isEmpty()) {
                Utils.showSimpleAlert("Sin registros",
                        "No hay médicos registrados actualmente.",
                        Alert.AlertType.INFORMATION);
            }
        } catch (RuntimeException exception) {
            Utils.showSimpleAlert("Error", exception.getMessage(), Alert.AlertType.ERROR);
            closeWindow();
        }
    }
    
    void getInfoStaff(int userId) {
        this.staffUserId = userId;
        loadTableViewData();
    }

    @FXML
    private void handleCloseWindow(MouseEvent event) {
        closeWindow();
    }
    
    private void closeWindow() {
        ((Stage) tbvDoctors.getScene().getWindow()).close();
    }

    @FXML
    private void handleSearchDoctor(ActionEvent event) {
        String searchTerm = txtSearchDoctor.getText() != null ? txtSearchDoctor.getText().trim() : "";
        if (searchTerm.isEmpty()) {
            loadTableViewData();
            return;
        }

        try {
            List<DoctorUser> filteredDoctors = doctorUserDomain.selectDoctorsByName(searchTerm);
            doctorObservableList.setAll(filteredDoctors);
            tbvDoctors.setItems(doctorObservableList);

            if (filteredDoctors.isEmpty()) {
                Utils.showSimpleAlert("Sin resultados",
                        "No se encontraron médicos que coincidan con el nombre ingresado.",
                        Alert.AlertType.INFORMATION);
            }
        } catch (RuntimeException exception) {
            Utils.showSimpleAlert("Error", exception.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleGoToInsertDoctor(ActionEvent event) {
        try {
            Stage stage = (Stage) tbvDoctors.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SistemaCoordinacionMedica.class.getResource("ui/FXMLInsertDoctor.fxml"));
            Parent view = loader.load();
            FXMLInsertDoctorController controller = loader.getController();
            controller.initializeInfo(staffUserId);
            
            Scene escena = new Scene(view);
            stage.setScene(escena);
            stage.setTitle("Registrar médico");
            stage.show();
        } catch (IOException ex) {
            Utils.showSimpleAlert("Error", 
                    ex.getMessage(), Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void handleGoToEditDoctor(ActionEvent event) {
        selectedDoctor = tbvDoctors.getSelectionModel().getSelectedItem();

        if (selectedDoctor == null) {
            Utils.showSimpleAlert("Selección requerida",
                "Debe seleccionar un médico de la tabla para editarlo.", 
                Alert.AlertType.WARNING);
            return;
        }
        goToEditDoctor();
    }
    
    private void goToEditDoctor(){
        try {
            Stage stage = (Stage) tbvDoctors.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(
                    SistemaCoordinacionMedica.class.getResource("ui/FXMLEditDoctor.fxml"));
            Parent view = loader.load();
            FXMLEditDoctorController controller = loader.getController();
            controller.initializeInfo(staffUserId);
            controller.setDoctorToEdit(selectedDoctor);
            
            Scene escena = new Scene(view);
            stage.setScene(escena);
            stage.setTitle("Registrar médico");
            stage.show();
        } catch (IOException ex) {
            Utils.showSimpleAlert("Error", 
                    ex.getMessage(), Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void handleDisableDoctor(ActionEvent event) {
        selectedDoctor = tbvDoctors.getSelectionModel().getSelectedItem();
        if (selectedDoctor == null) {
            Utils.showSimpleAlert("Selección requerida",
                    "Debe seleccionar un médico de la tabla para desactivarlo.",
                    Alert.AlertType.WARNING);
            return;
        }

        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationAlert.setTitle("Confirmar desactivación");
        confirmationAlert.setHeaderText(null);
        confirmationAlert.setContentText("¿Está seguro de que desea desactivar al médico "
                + selectedDoctor.getFirstName() + " " + selectedDoctor.getLastNameFirst() + "?");

        Optional<ButtonType> response = confirmationAlert.showAndWait();
        if (!response.isPresent() || response.get() != ButtonType.OK) {
            return;
        }

        try {
            MethodResult result = doctorUserDomain.disableDoctor(selectedDoctor);
            if (result.isError()) {
                Utils.showSimpleAlert("Advertencia", result.getMensaje(), 
                        Alert.AlertType.WARNING);
                return;
            }

            Utils.showSimpleAlert("Desactivación exitosa", result.getMensaje(), 
                    Alert.AlertType.INFORMATION);
            loadTableViewData();
        } catch (RuntimeException exception) {
            Utils.showSimpleAlert("Error", exception.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void handleOnMouseEntered(MouseEvent event) {
        Stage stage = (Stage) tbvDoctors.getScene().getWindow();
        Scene scene = stage.getScene();
        scene.setCursor(Cursor.HAND);
    }

    @FXML
    private void handleOnMouseExit(MouseEvent event) {
        Stage stage = (Stage) tbvDoctors.getScene().getWindow();
        Scene scene = stage.getScene();
        scene.setCursor(Cursor.DEFAULT);
    }

    @FXML
    private void handleAssignTutor(ActionEvent event) {
        selectedDoctor = tbvDoctors.getSelectionModel().getSelectedItem();
        if (selectedDoctor == null) {
            Utils.showSimpleAlert("Selección requerida",
                    "Debe seleccionar un médico de la tabla para asignarle un tutorado.",
                    Alert.AlertType.WARNING);
            return;
        }
        
        goToAssignMentored();
        
    }
    
    private void goToAssignMentored(){
        try {
            Stage stage = (Stage) tbvDoctors.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(
                    SistemaCoordinacionMedica.class.getResource("ui/FXMLAssignMentoredToStudent.fxml"));
            Parent view = loader.load();
            FXMLAssignMentoredToStudentController controller = loader.getController();
            controller.initializeInfo(staffUserId);
            controller.setSelectedDoctor(selectedDoctor);
            
            
            Scene escena = new Scene(view);
            stage.setScene(escena);
            stage.setTitle("Registrar médico");
            stage.show();
        } catch (IOException ex) {
            Utils.showSimpleAlert("Error", 
                    ex.getMessage(), Alert.AlertType.WARNING);
        }
    }
    
}
