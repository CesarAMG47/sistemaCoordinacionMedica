/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sistemacoordinacionmedica.controller;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import sistemacoordinacionmedica.SistemaCoordinacionMedica;
import sistemacoordinacionmedica.domain.StudentUserDomain;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.StudentUser;
import sistemacoordinacionmedica.model.dao.StudentUserDAO;
import sistemacoordinacionmedica.utils.Utils;

/**
 * FXML Controller class
 *
 * @author zerol
 */
public class FXMLManageStudentsController implements Initializable {

    int staffUserId;
    ObservableList<StudentUser> studentObservableList;
    StudentUserDomain studentUserDomain;
    final Map<Integer, String> areaNamesById = new HashMap<>();
    StudentUser selectedStudent; 
    
    @FXML
    private ImageView imgGoBack;
    @FXML
    private TextField txtSearchStudent;
    @FXML
    private Button btnSearch;
    @FXML
    private Button btnInsert;
    @FXML
    private Button btnEdit;
    @FXML
    private Button btnDisable;
    @FXML
    private TableView<StudentUser> tbvStudents;
    @FXML
    private TableColumn<StudentUser, String> colCode;
    @FXML
    private TableColumn<StudentUser, String> colName;
    @FXML
    private TableColumn<StudentUser, String> colLastNameFirst;
    @FXML
    private TableColumn<StudentUser, String> colLastNameSecond;
    @FXML
    private TableColumn<StudentUser, String> colEmail;
    @FXML
    private TableColumn<StudentUser, String> colArea;
    @FXML
    private TableColumn<StudentUser, String> colYearIntroduction;
    @FXML
    private Button btnManageSchedule;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        studentUserDomain = new StudentUserDomain(new StudentUserDAO(), staffUserId);
        configureStudentsTableView();
    }    
    
    private void configureStudentsTableView(){
        colCode.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStudentCode()));
        colName.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFirstName()));
        colLastNameFirst.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getLastNameFirst()));
        colLastNameSecond.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getLastNameSecond()));
        colEmail.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEmail()));
        colArea.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getAreaName()));
        colYearIntroduction.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEntryDate().toString()));

        colCode.setCellFactory(tc -> {
            TableCell<StudentUser, String> cell = new TableCell<StudentUser, String>() {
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
            TableCell<StudentUser, String> cell = new TableCell<StudentUser, String>() {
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
            TableCell<StudentUser, String> cell = new TableCell<StudentUser, String>() {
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
            TableCell<StudentUser, String> cell = new TableCell<StudentUser, String>() {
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
            TableCell<StudentUser, String> cell = new TableCell<StudentUser, String>() {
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
            TableCell<StudentUser, String> cell = new TableCell<StudentUser, String>() {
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
        
        colYearIntroduction.setCellFactory(tc -> {
            TableCell<StudentUser, String> cell = new TableCell<StudentUser, String>() {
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
        
        tbvStudents.setFixedCellSize(javafx.scene.layout.Region.USE_COMPUTED_SIZE);
    }
    
    private void loadTableViewData(){
        studentObservableList = FXCollections.observableArrayList();
        try{
            List<StudentUser> studentsList = studentUserDomain.listAllStudents();
            studentObservableList.addAll(studentsList);
            tbvStudents.setItems(studentObservableList);
            if(studentsList.isEmpty()){
                Utils.showSimpleAlert("Advertencia", 
                        "La lista de estudiantes está vacía. Puede registrarlos usando la opción Dar Alta.", 
                        Alert.AlertType.INFORMATION);
            }
        }catch(RuntimeException ex){
            Utils.showSimpleAlert("Error", ex.getMessage(), Alert.AlertType.ERROR);
            closeWindow();
        }
    }

    void getInfoStaff(int userId) {
        this.staffUserId = userId;
        loadTableViewData();
    }
    
    private void closeWindow() {
        ((Stage) tbvStudents.getScene().getWindow()).close();
    }

    @FXML
    private void handleGoToInsertStudent(ActionEvent event) {
        try {
            Stage stage = (Stage) tbvStudents.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SistemaCoordinacionMedica.class.getResource("ui/FXMLInsertStudent.fxml"));
            Parent view = loader.load();
            FXMLInsertStudentController controller = loader.getController();
            controller.initializeInfo(staffUserId);
            
            Scene escena = new Scene(view);
            stage.setScene(escena);
            stage.setTitle("Registrar estudiante");
            stage.show();
        } catch (IOException ex) {
            Utils.showSimpleAlert("Error", 
                    ex.getMessage(), Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void handleGoToEditStudent(ActionEvent event) {
        selectedStudent = tbvStudents.getSelectionModel().getSelectedItem();

        if (selectedStudent == null) {
            Utils.showSimpleAlert("Selección requerida",
                "Debe seleccionar un estudiante de la tabla para editarlo.", 
                Alert.AlertType.WARNING);
            return;
        }
        goToEditStudent();
    }
    
    private void goToEditStudent(){
        try {
            Stage stage = (Stage) tbvStudents.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SistemaCoordinacionMedica.class.getResource("ui/FXMLEditStudent.fxml"));
            Parent view = loader.load();
            FXMLEditStudentController controller = loader.getController();
            controller.getSelectedStudentAndStaff(selectedStudent, staffUserId);
            
            Scene escena = new Scene(view);
            stage.setScene(escena);
            stage.setTitle("Editar estudiante");
            stage.show();
        } catch (IOException ex) {
            Utils.showSimpleAlert("Error", 
                    ex.getMessage(), Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void handleDisableStudent(ActionEvent event) {
        selectedStudent = tbvStudents.getSelectionModel().getSelectedItem();

        if (selectedStudent == null) {
            Utils.showSimpleAlert("Selección requerida",
                "Debe seleccionar un estudiante de la tabla para editarlo.", 
                Alert.AlertType.WARNING);
            return;
        }
        
        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationAlert.setTitle("Confirmar desactivación");
        confirmationAlert.setHeaderText(null);
        confirmationAlert.setContentText("¿Está seguro de que desea desactivar al estudiante "
                + selectedStudent.getFirstName() + " " + selectedStudent.getLastNameFirst() + "?");

        Optional<ButtonType> response = confirmationAlert.showAndWait();
        if (!response.isPresent() || response.get() != ButtonType.OK) {
            return;
        }

        try {
            MethodResult result = studentUserDomain.disableStudent(selectedStudent);
            if (result.isError()) {
                Utils.showSimpleAlert("Advertencia", result.getMensaje(), Alert.AlertType.WARNING);
                return;
            }

            Utils.showSimpleAlert("Desactivación exitosa", result.getMensaje(), Alert.AlertType.INFORMATION);
            loadTableViewData();
        } catch (RuntimeException exception) {
            Utils.showSimpleAlert("Error", exception.getMessage(), Alert.AlertType.ERROR);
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

    @FXML
    private void handleCloseWindow(MouseEvent event) {
        ((Stage) tbvStudents.getScene().getWindow()).close();
    }

    @FXML
    private void handleSearchStudent(ActionEvent event) {
        String searchTerm = txtSearchStudent.getText() != null ? 
                txtSearchStudent.getText().trim() : "";

        if (searchTerm.isEmpty()) {
            loadTableViewData();
            return;
        }

        try {
            List<StudentUser> filteredStudents = studentUserDomain.searchStudentsByName(searchTerm);
            studentObservableList.setAll(filteredStudents);
            tbvStudents.setItems(studentObservableList);

            if (filteredStudents.isEmpty()) {
                Utils.showSimpleAlert("Sin resultados",
                        "No se encontraron estudiantes que coincidan con el nombre ingresado.",
                        Alert.AlertType.INFORMATION);
            }
        } catch (RuntimeException exception) {
            Utils.showSimpleAlert("Error", exception.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleGoToManageSchedule(ActionEvent event) {
        selectedStudent = tbvStudents.getSelectionModel().getSelectedItem();

        if (selectedStudent == null) {
            Utils.showSimpleAlert("Selección requerida",
                "Debe seleccionar un estudiante de la tabla para gestionar su horario semanal.", 
                Alert.AlertType.WARNING);
            return;
        }
        
        try {
            Stage stage = (Stage) tbvStudents.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SistemaCoordinacionMedica.class.getResource("ui/FXMLMainWeeklySchedule.fxml"));
            Parent view = loader.load();
            FXMLMainWeeklyScheduleController controller = loader.getController();
            controller.initializeInfo(selectedStudent.getStudentId(), 
                    selectedStudent.getFirstName() + " " + selectedStudent.getLastNameFirst(), staffUserId);
            
            Scene escena = new Scene(view);
            stage.setScene(escena);
            stage.setTitle("Editar horario de estudiante");
            stage.show();
        } catch (IOException ex) {
            Utils.showSimpleAlert("Error", 
                    ex.getMessage(), Alert.AlertType.WARNING);
        }
    }
    
}
