/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sistemacoordinacionmedica.controller;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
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
import sistemacoordinacionmedica.domain.pojo.Guard;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.dao.GuardDAO;

/**
 * FXML Controller class
 *
 * @author estud
 */
public class FXMLMainGuardController implements Initializable {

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
    private TableView<Guard> tvGuards;
    @FXML
    private TableColumn<Guard, LocalDate> colGuardDate;
    @FXML
    private TableColumn<Guard, LocalTime> colInputTime;
    @FXML
    private TableColumn<Guard, LocalTime> colOutputTime;
    @FXML
    private TableColumn<Guard, String> colDescription;
    @FXML
    private Button btnAssign;

    private final ObservableList<Guard> guardsList = FXCollections.observableArrayList();

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (colGuardDate != null) {
            colGuardDate.setCellValueFactory(new PropertyValueFactory<>("guardDate"));
        }
        if (colInputTime != null) {
            colInputTime.setCellValueFactory(new PropertyValueFactory<>("inputTime"));
        }
        if (colOutputTime != null) {
            colOutputTime.setCellValueFactory(new PropertyValueFactory<>("outputTime"));
        }
        if (colDescription != null) {
            colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        }
        cargarTabla();
    }

    private void cargarTabla() {
        try {
            GuardDAO guardDAO = new GuardDAO();
            List<Guard> todas = guardDAO.listAllGuards();
            List<Guard> activas = new ArrayList<>();
            for (Guard item : todas) {
                if (item != null && item.isActive()) {
                    activas.add(item);
                }
            }
            guardsList.setAll(activas);
            if (tvGuards != null) {
                tvGuards.setItems(guardsList);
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
    private void handleDeleteGuard(ActionEvent event) {
        if (tvGuards == null) {
            return;
        }
        Guard seleccionada = tvGuards.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmación");
        alert.setHeaderText(null);
        alert.setContentText("¿Deseas continuar con esta acción?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                GuardDAO guardDAO = new GuardDAO();
                MethodResult methodResult = guardDAO.deleteGuard(seleccionada.getGuardId());
                if (methodResult != null && !methodResult.isError()) {
                    cargarTabla();
                }
            } catch (RuntimeException ex) {
                ex.printStackTrace();
            }
        }
    }

    @FXML
    private void handleGoToEditGuard(ActionEvent event) {
        try {
            URL fxmlUrl = getClass().getResource("/sistemacoordinacionmedica/ui/FXMLEditGuard.fxml");
            if (fxmlUrl == null) {
                throw new IllegalStateException("No se encontro FXMLEditGuard.fxml");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent vista = loader.load();

            FXMLEditGuardController controller = loader.getController();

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
    private void handleGoToInsertGuard(ActionEvent event) {
        try {
            URL fxmlUrl = getClass().getResource("/sistemacoordinacionmedica/ui/FXMLInsertGuard.fxml");
            if (fxmlUrl == null) {
                throw new IllegalStateException("No se encontro FXMLInsertGuard.fxml");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent vista = loader.load();

            FXMLInsertGuardController controller = loader.getController();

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
    private void handleGoToAssignGuardToStudent(ActionEvent event) {
        try {
            URL fxmlUrl = getClass().getResource("/sistemacoordinacionmedica/ui/FXMLAssingGuardToStudent.fxml");
            if (fxmlUrl == null) {
                throw new IllegalStateException("No se encontro FXMLAssingGuardToStudent.fxml");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent vista = loader.load();

            FXMLAssingGuardToStudentController controller = loader.getController();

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