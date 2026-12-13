/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sistemacoordinacionmedica.controller;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import sistemacoordinacionmedica.domain.EventLogDomain;
import sistemacoordinacionmedica.domain.pojo.EventLog;
import sistemacoordinacionmedica.domain.pojo.Subject;
import sistemacoordinacionmedica.model.dao.EventLogDAO;
import sistemacoordinacionmedica.utils.Utils;

/**
 * FXML Controller class
 *
 * @author zerol
 */
public class FXMLManageLogsController implements Initializable {

    private int staffUserId;
    private static final int INVALID_ID = 0;
    private static final String DATE_TIME_PATTERN = "dd/MM/yyyy HH:mm:ss";
    private final ObservableList<EventLog> allLogs = FXCollections.observableArrayList();
    private final ObservableList<EventLog> displayedLogs = FXCollections.observableArrayList();
    
    @FXML
    private ImageView imgGoBack;
    @FXML
    private TextField txtSearchLog;
    @FXML
    private Button btnSearch;
    @FXML
    private TableView<EventLog> tbvLogs;
    @FXML
    private TableColumn<EventLog, String> colEventType;
    @FXML
    private TableColumn<EventLog, String> colDescription;
    @FXML
    private TableColumn<EventLog, String> colDateTime;
    
    EventLogDomain eventLogDomain;
    
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        eventLogDomain = new EventLogDomain(new EventLogDAO());
        configureTableColumns();
        tbvLogs.setItems(displayedLogs);
    }    

    void getInfoStaff(int userId) {
        this.staffUserId = userId;
        loadLogs();
    }
    
    private void configureTableColumns() {
        colEventType.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getEventType()));
        
        colDescription.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getEventDescription()));
        
        colDateTime.setCellValueFactory(cell -> {
            if (cell.getValue().getEventDateTime() == null) {
                return new SimpleStringProperty("");
            }
            return new SimpleStringProperty(
                    cell.getValue().getEventDateTime()
                            .format(java.time.format.DateTimeFormatter
                                    .ofPattern(DATE_TIME_PATTERN)));
        });
        
        colEventType.setCellFactory(tc -> {
            TableCell<EventLog, String> cell = new TableCell<EventLog, String>() {
                private Text text = new Text();
                {
                    setGraphic(text);
                    // Opcional: agregar un poco de padding visual
                    // text.setStyle("-fx-padding: 5px;"); 
                }
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        text.setText(null);
                        setPrefHeight(0);
                    } else {
                        text.setText(item);
                        // Vincular el ancho de envoltura al ancho de la columna (menos margen)
                        text.wrappingWidthProperty().bind(tc.widthProperty().subtract(10));
                        // Calcular la altura que ocupa el texto y asignarla a la celda
                        setPrefHeight(text.getLayoutBounds().getHeight() + 10);
                    }
                }
            };
            return cell;
        });

        // 3. Configurar la columna "Descripción" con ajuste de texto manual
        colDescription.setCellFactory(tc -> {
            TableCell<EventLog, String> cell = new TableCell<EventLog, String>() {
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
        
        colDateTime.setCellFactory(tc -> {
            TableCell<EventLog, String> cell = new TableCell<EventLog, String>() {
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

        // 4. Asegurar que la tabla no use un tamaño de celda fijo
        tbvLogs.setFixedCellSize(javafx.scene.layout.Region.USE_COMPUTED_SIZE);
        
    }
    
    private void loadLogs() {
        if (eventLogDomain == null) {
            Utils.showSimpleAlert("Error",
                    "No se configuró el dominio de bitácora.",
                    Alert.AlertType.ERROR);
            return;
        }

        if (staffUserId <= INVALID_ID) {
            Utils.showSimpleAlert("Error",
                    "No se identificó al usuario de la sesión.",
                    Alert.AlertType.ERROR);
            return;
        }

        try {
            List<EventLog> logs = eventLogDomain.listAllEventLogsById(staffUserId);
            allLogs.setAll(logs != null ? logs : new ArrayList<>());
            displayedLogs.setAll(allLogs);   // sin filtro al inicio
            tbvLogs.setItems(displayedLogs);

            if (allLogs.isEmpty()) {
                Utils.showSimpleAlert("Sin registros",
                        "Aún no hay acciones registradas para este usuario.",
                        Alert.AlertType.INFORMATION);
            }
        } catch (RuntimeException ex) {
            Utils.showSimpleAlert("Error al consultar bitácora",
                    ex.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void handleSearchLog(ActionEvent event) {
        String filter = txtSearchLog.getText();
        String normalizedFilter = (filter == null) ? "" : filter.trim().toLowerCase();

        if (normalizedFilter.isEmpty()) {
            displayedLogs.setAll(allLogs);
            return;
        }

        List<EventLog> filtered = new ArrayList<>();
        for (EventLog log : allLogs) {
            String eventType = log.getEventType();
            if (eventType != null && eventType.toLowerCase().contains(normalizedFilter)) {
                filtered.add(log);
            }
        }

        displayedLogs.setAll(filtered);

        if (filtered.isEmpty()) {
            Utils.showSimpleAlert("Sin coincidencias",
                    "No se encontraron registros para el tipo de evento: " + filter,
                    Alert.AlertType.INFORMATION);
        }
    }
    
    @FXML
    private void handleOnMouseEntered(MouseEvent event) {
        Stage stage = (Stage) tbvLogs.getScene().getWindow();
        Scene scene = stage.getScene();
        scene.setCursor(Cursor.HAND);
    }

    @FXML
    private void handleOnMouseExit(MouseEvent event) {
        Stage stage = (Stage) tbvLogs.getScene().getWindow();
        Scene scene = stage.getScene();
        scene.setCursor(Cursor.DEFAULT);
    }

    @FXML
    private void handleCloseWindow(MouseEvent event) {
        closeWindow();
    }
    
    private void closeWindow() {
        ((Stage) tbvLogs.getScene().getWindow()).close();
    }
    
}
