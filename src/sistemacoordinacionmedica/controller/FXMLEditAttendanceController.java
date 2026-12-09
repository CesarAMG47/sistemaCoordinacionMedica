/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sistemacoordinacionmedica.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author estud
 */
public class FXMLEditAttendanceController implements Initializable {

    @FXML
    private Button btnGoBack;
    @FXML
    private Label lblUser;
    @FXML
    private Button btnCancel;
    @FXML
    private Button btnInsert;
    @FXML
    private Button btnInsertAndInsertScheduleIncident;
    @FXML
    private Label lblIsLateEntry;
    @FXML
    private ComboBox<?> cbxInputTime;
    @FXML
    private ComboBox<?> cbxOutputTime;
    @FXML
    private Label lblDate;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    @FXML
    private void handleGoToBack(ActionEvent event) {
        
        try {
            URL fxmlUrl = getClass().getResource("/sistemacoordinacionmedica/ui/FXMLMainAttendance.fxml");
            if (fxmlUrl == null) {
                throw new IllegalStateException("No se encontro FXMLMainDocument.fxml");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent vista = loader.load();

            FXMLMainDocumentController controller = loader.getController();
            
            Scene escena = new Scene(vista);
            Stage secondaryStage = new Stage();
            secondaryStage.setScene(escena);
            secondaryStage.initModality(Modality.APPLICATION_MODAL);
            secondaryStage.setTitle("Gestion de Documentos");
            secondaryStage.showAndWait();
        } catch (IOException | IllegalStateException ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void hadleCancel(ActionEvent event) {
    }

    @FXML
    private void hadleAccept(ActionEvent event) {
    }

    @FXML
    private void hadleInsertAndInsertScheduleIncident(ActionEvent event) {
    }
    
}
