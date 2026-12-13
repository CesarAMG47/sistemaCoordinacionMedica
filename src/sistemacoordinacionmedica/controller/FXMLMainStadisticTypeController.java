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
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.StatisticType;
import sistemacoordinacionmedica.model.dao.StadisticTypeDAO;

/**
 * FXML Controller class
 *
 * @author estud
 */
public class FXMLMainStadisticTypeController implements Initializable {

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
    private TableView<StatisticType> tvStadisticTypes;
    @FXML
    private TableColumn<StatisticType, String> colName;

    private final ObservableList<StatisticType> statisticTypesList = FXCollections.observableArrayList();

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (colName != null) {
            colName.setCellValueFactory(new PropertyValueFactory<>("nameStadisticType"));
        }
        cargarTabla();
    }

    private void cargarTabla() {
        try {
            StadisticTypeDAO stadisticTypeDAO = new StadisticTypeDAO();
            List<StatisticType> todos = stadisticTypeDAO.listAllStatisticTypes();
            List<StatisticType> activos = new ArrayList<>();
            for (StatisticType item : todos) {
                if (item != null && item.isActive()) {
                    activos.add(item);
                }
            }
            statisticTypesList.setAll(activos);
            if (tvStadisticTypes != null) {
                tvStadisticTypes.setItems(statisticTypesList);
                tvStadisticTypes.refresh();
            }
        } catch (RuntimeException ex) {
            ex.printStackTrace();
            Alert errorAlert = new Alert(Alert.AlertType.ERROR);
            errorAlert.setTitle("Error al cargar");
            errorAlert.setHeaderText(null);
            errorAlert.setContentText("No se pudieron cargar los tipos de estadística: " + ex.getMessage());
            errorAlert.showAndWait();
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
    private void handleDeleteStadisticType(ActionEvent event) {
        if (tvStadisticTypes == null) {
            return;
        }
        StatisticType seleccionado = tvStadisticTypes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alert aviso = new Alert(Alert.AlertType.WARNING);
            aviso.setTitle("Selección requerida");
            aviso.setHeaderText(null);
            aviso.setContentText("Debes seleccionar un tipo de estadística de la tabla para eliminarlo.");
            aviso.showAndWait();
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmación");
        alert.setHeaderText(null);
        alert.setContentText("¿Deseas continuar con esta acción?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                StadisticTypeDAO stadisticTypeDAO = new StadisticTypeDAO();
                MethodResult methodResult = stadisticTypeDAO.deleteStatisticType(seleccionado.getIdStadisticType());
                if (methodResult != null && !methodResult.isError()) {
                    cargarTabla();
                }
            } catch (RuntimeException ex) {
                ex.printStackTrace();
            }
        }
    }

    @FXML
    private void handleGoToEditStadisticType(ActionEvent event) {
        if (tvStadisticTypes == null) {
            return;
        }
        StatisticType seleccionado = tvStadisticTypes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alert aviso = new Alert(Alert.AlertType.WARNING);
            aviso.setTitle("Selección requerida");
            aviso.setHeaderText(null);
            aviso.setContentText("Debes seleccionar un tipo de estadística de la tabla para editarlo.");
            aviso.showAndWait();
            return;
        }

        try {
            URL fxmlUrl = getClass().getResource("/sistemacoordinacionmedica/ui/FXMLEditStadisticType.fxml");
            if (fxmlUrl == null) {
                throw new IllegalStateException("No se encontro FXMLEditStadisticType.fxml");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent vista = loader.load();

            FXMLEditStadisticTypeController controller = loader.getController();
            if (controller != null) {
                controller.setStatisticType(seleccionado);
            }

            Scene escena = new Scene(vista);
            Stage secondaryStage = new Stage();
            secondaryStage.setScene(escena);
            secondaryStage.initModality(Modality.APPLICATION_MODAL);
            secondaryStage.setTitle("Gestion de Tipos de Estadistica");
            secondaryStage.showAndWait();
            cargarTabla();
        } catch (IOException | IllegalStateException ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void handleGoToInsertStadisticType(ActionEvent event) {
        try {
            URL fxmlUrl = getClass().getResource("/sistemacoordinacionmedica/ui/FXMLInsertStadisticType.fxml");
            if (fxmlUrl == null) {
                throw new IllegalStateException("No se encontro FXMLInsertStadisticType.fxml");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent vista = loader.load();

            FXMLInsertStadisticTypeController controller = loader.getController();

            Scene escena = new Scene(vista);
            Stage secondaryStage = new Stage();
            secondaryStage.setScene(escena);
            secondaryStage.initModality(Modality.APPLICATION_MODAL);
            secondaryStage.setTitle("Gestion de Tipos de Estadistica");
            secondaryStage.showAndWait();
            cargarTabla();
        } catch (IOException | IllegalStateException ex) {
            ex.printStackTrace();
        }
    }

}