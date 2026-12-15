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
import sistemacoordinacionmedica.domain.CourseDomain;
import sistemacoordinacionmedica.domain.pojo.CourseSchedule;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.dao.CourseDAO;
import sistemacoordinacionmedica.utils.Utils;

/**
 * FXML Controller class
 *
 * @author zerol
 */
public class FXMLManageCoursesController implements Initializable {
    
    private int staffUserId;
    CourseSchedule selectedCourseSchedule;
    private final ObservableList<CourseSchedule> ALL_COURSES_LIST = FXCollections.observableArrayList();
    private final ObservableList<CourseSchedule> DISPLAYED_COURSES_LIST = FXCollections.observableArrayList();
    private CourseDomain courseDomain;
    
    @FXML
    private ImageView imgGoBack;
    @FXML
    private TextField txtSearchCourse;
    @FXML
    private Button btnSearch;
    @FXML
    private Button btnInsert;
    @FXML
    private Button btnEdit;
    @FXML
    private Button btnDisable;
    @FXML
    private TableView<CourseSchedule> tbvCourses;
    @FXML
    private TableColumn<CourseSchedule, String> colCode;
    @FXML
    private TableColumn<CourseSchedule, String> colName;
    @FXML
    private TableColumn<CourseSchedule, String> colRoom;
    @FXML
    private TableColumn<CourseSchedule, String> colDescription;
    @FXML
    private TableColumn<CourseSchedule, String> colWeekDay;
    @FXML
    private TableColumn<CourseSchedule, String> colEntryTime;
    @FXML
    private TableColumn<CourseSchedule, String> colExitTime;
    @FXML
    private Button btnEditDetailsCourse;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configureColumns();
        tbvCourses.setItems(DISPLAYED_COURSES_LIST);
    }

    public void getInfoStaff(int userId) {
        this.staffUserId = userId;
        courseDomain = new CourseDomain(new CourseDAO(), staffUserId);
        loadCourses();
    }

    private void configureColumns() {
        colCode.setCellValueFactory(c -> 
                new SimpleStringProperty(c.getValue().getCode()));
        colName.setCellValueFactory(c -> 
                new SimpleStringProperty(c.getValue().getSubjectName()));
        colRoom.setCellValueFactory(c -> 
                new SimpleStringProperty(String.valueOf(c.getValue().getCapacity())));
        colDescription.setCellValueFactory(c -> 
                new SimpleStringProperty(c.getValue().getSubjectDescription()));
        colWeekDay.setCellValueFactory(c -> 
                new SimpleStringProperty(c.getValue().getWeekDay()));
        colEntryTime.setCellValueFactory(c -> 
                new SimpleStringProperty(
                c.getValue().getEntryTime() == null ? "" : c.getValue().getEntryTime().toString()));
        colExitTime.setCellValueFactory(c -> 
                new SimpleStringProperty(
                c.getValue().getExitTime() == null ? "" : c.getValue().getExitTime().toString()));
        
        colCode.setCellFactory(tc -> {
            TableCell<CourseSchedule, String> cell = new TableCell<CourseSchedule, String>() {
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
            TableCell<CourseSchedule, String> cell = new TableCell<CourseSchedule, String>() {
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
        
        colRoom.setCellFactory(tc -> {
            TableCell<CourseSchedule, String> cell = new TableCell<CourseSchedule, String>() {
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
        
        colDescription.setCellFactory(tc -> {
            TableCell<CourseSchedule, String> cell = new TableCell<CourseSchedule, String>() {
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
        
        colWeekDay.setCellFactory(tc -> {
            TableCell<CourseSchedule, String> cell = new TableCell<CourseSchedule, String>() {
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
        
        colEntryTime.setCellFactory(tc -> {
            TableCell<CourseSchedule, String> cell = new TableCell<CourseSchedule, String>() {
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
        
        colExitTime.setCellFactory(tc -> {
            TableCell<CourseSchedule, String> cell = new TableCell<CourseSchedule, String>() {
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
        
    }

    private void loadCourses() {
        try {
            List<CourseSchedule> list = courseDomain.listAllCoursesWithSchedule();
            ALL_COURSES_LIST.setAll(list);
            DISPLAYED_COURSES_LIST.setAll(ALL_COURSES_LIST);
        } catch (RuntimeException ex) {
            Utils.showSimpleAlert("Error al consultar cursos", ex.getMessage(), Alert.AlertType.ERROR);
        }
    }   

    @FXML
    private void handleCloseWindow(MouseEvent event) {
        closeWindow();
    }
    
    private void closeWindow() {
        ((Stage) tbvCourses.getScene().getWindow()).close();
    }
    
    @FXML
    private void handleOnMouseEntered(MouseEvent event) {
        Stage stage = (Stage) tbvCourses.getScene().getWindow();
        Scene scene = stage.getScene();
        scene.setCursor(Cursor.HAND);
    }

    @FXML
    private void handleOnMouseExit(MouseEvent event) {
        Stage stage = (Stage) tbvCourses.getScene().getWindow();
        Scene scene = stage.getScene();
        scene.setCursor(Cursor.DEFAULT);
    }

    @FXML
    private void handleGoToInsertCourse(ActionEvent event) {
        try {
            Stage stage = (Stage) tbvCourses.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SistemaCoordinacionMedica.class.getResource("ui/FXMLInsertCourse.fxml"));
            Parent view = loader.load();
            FXMLInsertCourseController controller = loader.getController();
            controller.initializeInfo(staffUserId);
            
            Scene escena = new Scene(view);
            stage.setScene(escena);
            stage.setTitle("Registrar curso");
            stage.show();
        } catch (IOException ex) {
            Utils.showSimpleAlert("Error", 
                    ex.getMessage(), Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void handleGoToEditCourse(ActionEvent event) {
        selectedCourseSchedule = tbvCourses.getSelectionModel().getSelectedItem();
        if (selectedCourseSchedule == null) {
            Utils.showSimpleAlert("Aviso", "Por favor, seleccione un curso de la tabla.", Alert.AlertType.WARNING);
            return;
        }
        goToEditCourse();
    }
    
    private void goToEditCourse(){
        try {
            Stage stage = (Stage) tbvCourses.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SistemaCoordinacionMedica.class.getResource("ui/FXMLEditCourse.fxml"));
            Parent view = loader.load();
            FXMLEditCourseController controller = loader.getController();
            controller.initializeInfo(staffUserId, selectedCourseSchedule.getCourseId());
            
            Scene escena = new Scene(view);
            stage.setScene(escena);
            stage.setTitle("Editar curso");
            stage.show();
        } catch (IOException ex) {
            Utils.showSimpleAlert("Error", 
                    ex.getMessage(), Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void handleDisableCourse(ActionEvent event) {
        CourseSchedule selected = tbvCourses.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Utils.showSimpleAlert("Aviso", "Por favor, seleccione un horario "
                    + "del curso que desea dar de baja.", Alert.AlertType.WARNING);
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirmar baja de curso");
        confirmAlert.setHeaderText(null);
        confirmAlert.setContentText("¿Está seguro de dar de baja el curso con clave '" 
                + selected.getCode() + "'?\n"
                + "Esto desactivará el curso y todos sus horarios asociados.");

        Optional<ButtonType> response = confirmAlert.showAndWait();
        if (response.isPresent() && response.get() == ButtonType.OK) {
            try {
                MethodResult result = courseDomain.disableCourse(selected.getCourseId());

                if (result.isError()) {
                    Utils.showSimpleAlert("Error", result.getMensaje(), Alert.AlertType.ERROR);
                } else {
                    Utils.showSimpleAlert("Éxito", result.getMensaje(), Alert.AlertType.INFORMATION);
                    loadCourses();
                }
            } catch (RuntimeException ex) {
                Utils.showSimpleAlert("Error", ex.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void handleGoToEditDetailsCourse(ActionEvent event) {
        selectedCourseSchedule = tbvCourses.getSelectionModel().getSelectedItem();
        if (selectedCourseSchedule == null) {
            Utils.showSimpleAlert("Aviso", "Por favor, seleccione un horario de "
                    + "la tabla para editar sus detalles.", Alert.AlertType.WARNING);
            return;
        }
        goToEditDetailsCourse();
    }
    
    private void goToEditDetailsCourse(){
        try {
            Stage stage = (Stage) tbvCourses.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SistemaCoordinacionMedica.class.getResource("ui/FXMLEditDetailsCourse.fxml"));
            Parent view = loader.load();
            FXMLEditDetailsCourseController controller = loader.getController();
            controller.initializeInfo(staffUserId, selectedCourseSchedule);
            
            Scene escena = new Scene(view);
            stage.setScene(escena);
            stage.setTitle("Editar detalle de curso");
            stage.show();
        } catch (IOException ex) {
            Utils.showSimpleAlert("Error", 
                    ex.getMessage(), Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void handleSearchCourse(ActionEvent event) {
        String searchTerm = txtSearchCourse.getText() != null ? 
                txtSearchCourse.getText().trim() : "";

        if (searchTerm.isEmpty()) {
            loadCourses();
            return;
        }

        try {
            List<CourseSchedule> filteredStudents = courseDomain.searchCourses(searchTerm);
            DISPLAYED_COURSES_LIST.setAll(filteredStudents);
            tbvCourses.setItems(DISPLAYED_COURSES_LIST);

            if (filteredStudents.isEmpty()) {
                Utils.showSimpleAlert("Sin resultados",
                        "No se encontraron cursos que coincidan con el nombre o clave ingresados.",
                        Alert.AlertType.INFORMATION);
            }
        } catch (RuntimeException exception) {
            Utils.showSimpleAlert("Error", exception.getMessage(), Alert.AlertType.ERROR);
        }
        
    }
    
}
