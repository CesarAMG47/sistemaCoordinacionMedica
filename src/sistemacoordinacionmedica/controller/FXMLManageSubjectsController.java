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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import sistemacoordinacionmedica.SistemaCoordinacionMedica;
import sistemacoordinacionmedica.domain.SubjectDomain;
import sistemacoordinacionmedica.domain.pojo.StudentUser;
import sistemacoordinacionmedica.domain.pojo.Subject;
import sistemacoordinacionmedica.model.dao.SubjectDAO;
import sistemacoordinacionmedica.utils.Utils;

/**
 * FXML Controller class
 *
 * @author zerol
 */
public class FXMLManageSubjectsController implements Initializable {

    private int staffUserId;
    ObservableList<Subject> subjectObservableList;
    SubjectDomain subjectDomain;
    Subject selectedSubject;
    
    @FXML
    private ImageView imgGoBack;
    @FXML
    private TextField txtSearchSubject;
    @FXML
    private Button btnSearch;
    @FXML
    private Button btnInsertSubject;
    @FXML
    private Button btnEditSubject;
    @FXML
    private TableView<Subject> tbvSubjects;
    @FXML
    private TableColumn colName;
    @FXML
    private TableColumn colDescription;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        this.subjectObservableList = FXCollections.observableArrayList();
        this.subjectDomain = new SubjectDomain(new SubjectDAO(), staffUserId);
        configureSubjectsTableView();
        loadTableViewData();
    }    


    void getInfoStaff(int userId) {
        this.staffUserId = userId;
        
    }
    
    private void configureSubjectsTableView(){
        colName.setCellValueFactory(new PropertyValueFactory("name"));
        colDescription.setCellValueFactory(new PropertyValueFactory("description"));
    }
    
    private void loadTableViewData() {
        subjectObservableList.clear();

        try {
            List<Subject> subjectsList = subjectDomain.listAllSubjects();
            subjectObservableList.addAll(subjectsList);
            tbvSubjects.setItems(subjectObservableList);

            if (subjectsList.isEmpty()) {
                Utils.showSimpleAlert("Sin registros",
                        "La lista de materias está vacía.",
                        Alert.AlertType.INFORMATION);
            }
        } catch (RuntimeException ex) {
            Utils.showSimpleAlert("Error al cargar materias", 
                    ex.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }
    
    private void closeWindow() {
        ((Stage) tbvSubjects.getScene().getWindow()).close();
    }

    @FXML
    private void handleCloseWindow(MouseEvent event) {
        closeWindow();
    }

    @FXML
    private void handleInsertSubject(ActionEvent event) {
        try {
            Stage stage = (Stage) tbvSubjects.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SistemaCoordinacionMedica.class.getResource("ui/FXMLInsertSubject.fxml"));
            Parent view = loader.load();
            FXMLInsertSubjectController controller = loader.getController();
            controller.initializeInfo(staffUserId);
            
            Scene escena = new Scene(view);
            stage.setScene(escena);
            stage.setTitle("Registrar materia");
            stage.show();
        } catch (IOException ex) {
            Utils.showSimpleAlert("Error", 
                    ex.getMessage(), Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void handleEditSubject(ActionEvent event) {
        selectedSubject = tbvSubjects.getSelectionModel().getSelectedItem();

        if (selectedSubject == null) {
            Utils.showSimpleAlert("Selección requerida",
                "Debe seleccionar una materia de la tabla para editarla.", 
                Alert.AlertType.WARNING);
            return;
        }
        goToEditSubject();
    }
    
    private void goToEditSubject(){
        try {
            Stage stage = (Stage) tbvSubjects.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SistemaCoordinacionMedica.class.getResource("ui/FXMLEditSubject.fxml"));
            Parent view = loader.load();
            FXMLEditSubjectController controller = loader.getController();
            controller.getSelectedSubjectAndStaff(selectedSubject, staffUserId);
            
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
    private void handleOnMouseEntered(MouseEvent event) {
        Stage stage = (Stage) tbvSubjects.getScene().getWindow();
        Scene scene = stage.getScene();
        scene.setCursor(Cursor.HAND);
    }

    @FXML
    private void handleOnMouseExit(MouseEvent event) {
        Stage stage = (Stage) tbvSubjects.getScene().getWindow();
        Scene scene = stage.getScene();
        scene.setCursor(Cursor.DEFAULT);
    }

    @FXML
    private void handleSearchSubject(ActionEvent event) {
        String searchTerm = txtSearchSubject.getText() != null ? 
                txtSearchSubject.getText().trim() : "";

        if (searchTerm.isEmpty()) {
            loadTableViewData();
            return;
        }

        try {
            List<Subject> filteredSubjects = subjectDomain.searchSubjectsByName(searchTerm);
            subjectObservableList.setAll(filteredSubjects);
            tbvSubjects.setItems(subjectObservableList);

            if (filteredSubjects.isEmpty()) {
                Utils.showSimpleAlert("Sin resultados",
                        "No se encontraron materias que coincidan con el nombre ingresado.",
                        Alert.AlertType.INFORMATION);
            }
        } catch (RuntimeException ex) {
            Utils.showSimpleAlert("Error al buscar materias", ex.getMessage(), 
                    Alert.AlertType.ERROR);
        }
    }
    
}
