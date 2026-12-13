/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sistemacoordinacionmedica.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import sistemacoordinacionmedica.domain.pojo.DocumentType;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.dao.DocumentTypeDAO;

/**
 * FXML Controller class
 *
 * @author estud
 */
public class FXMLMainDocumentTypeController implements Initializable {

    @FXML
    private Button btnGoBack;
    @FXML
    private Label lblUser;
    @FXML
    private Button btnDelete;
    @FXML
    private Button btnEdit;
    @FXML
    private Button btnInsert;
    @FXML
    private TableView<DocumentType> tvDocumentTypes;
    @FXML
    private TableColumn<DocumentType, String> colName;

    private final ObservableList<DocumentType> documentTypesList = FXCollections.observableArrayList();

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (colName != null) {
            colName.setCellValueFactory(new PropertyValueFactory<>("documentTypeName"));
        }
        cargarTabla();
    }

    private void cargarTabla() {
        try {
            DocumentTypeDAO documentTypeDAO = new DocumentTypeDAO();
            List<DocumentType> todos = documentTypeDAO.listAllDocumentTypes();
            List<DocumentType> activos = new ArrayList<>();
            for (DocumentType item : todos) {
                if (item != null && item.isActive()) {
                    activos.add(item);
                }
            }
            documentTypesList.setAll(activos);
            if (tvDocumentTypes != null) {
                tvDocumentTypes.setItems(documentTypesList);
            }
        } catch (RuntimeException ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void handleGoToBack(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmación");
        alert.setHeaderText(null);
        alert.setContentText("¿Deseas continuar con esta acción?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                currentStage.close();
            } catch (NullPointerException | ClassCastException ex) {
                ex.printStackTrace();
            }
        }
    }

    @FXML
    private void handleDeleteDocumentType(ActionEvent event) {
        if (tvDocumentTypes == null) {
            return;
        }
        DocumentType seleccionado = tvDocumentTypes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmación");
        alert.setHeaderText(null);
        alert.setContentText("¿Deseas continuar con esta acción?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                DocumentTypeDAO documentTypeDAO = new DocumentTypeDAO();
                MethodResult methodResult = documentTypeDAO.deleteDocumentType(seleccionado.getDocumentTypeId());
                if (methodResult != null && !methodResult.isError()) {
                    cargarTabla();
                }
            } catch (RuntimeException ex) {
                ex.printStackTrace();
            }
        }
    }

    @FXML
    private void handleGoToEditDocumentType(ActionEvent event) {
        try {
            URL fxmlUrl = getClass().getResource("/sistemacoordinacionmedica/ui/FXMLEditDocumentType.fxml");
            if (fxmlUrl == null) {
                throw new IllegalStateException("No se encontro FXMLEditDocumentType.fxml");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent vista = loader.load();

            FXMLEditDocumentTypeController controller = loader.getController();
            if (tvDocumentTypes != null && tvDocumentTypes.getSelectionModel().getSelectedItem() != null) {
                controller.setDocumentType(tvDocumentTypes.getSelectionModel().getSelectedItem());
            }

            Scene escena = new Scene(vista);
            Stage secondaryStage = new Stage();
            secondaryStage.setScene(escena);
            secondaryStage.initModality(Modality.APPLICATION_MODAL);
            secondaryStage.setTitle("Gestion de Documentos");
            secondaryStage.showAndWait();
            cargarTabla();
        } catch (IOException | IllegalStateException ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void handleGoToInsertDocumentType(ActionEvent event) {
        try {
            URL fxmlUrl = getClass().getResource("/sistemacoordinacionmedica/ui/FXMLInsertDocumentType.fxml");
            if (fxmlUrl == null) {
                throw new IllegalStateException("No se encontro FXMLInsertDocumentType.fxml");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent vista = loader.load();

            FXMLInsertDocumentTypeController controller = loader.getController();

            Scene escena = new Scene(vista);
            Stage secondaryStage = new Stage();
            secondaryStage.setScene(escena);
            secondaryStage.initModality(Modality.APPLICATION_MODAL);
            secondaryStage.setTitle("Gestion de Documentos");
            secondaryStage.showAndWait();
            cargarTabla();
        } catch (IOException | IllegalStateException ex) {
            ex.printStackTrace();
        }
    }

}