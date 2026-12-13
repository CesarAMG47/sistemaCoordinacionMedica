/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sistemacoordinacionmedica.controller;

import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.StatisticType;
import sistemacoordinacionmedica.model.dao.StadisticTypeDAO;

/**
 * FXML Controller class
 *
 * @author estud
 */
public class FXMLInsertStadisticTypeController implements Initializable {

    private static final int MAX_NAME_LENGTH = 100;

    @FXML
    private Button btnGoBack;
    @FXML
    private Label lblUser;
    @FXML
    private Button btnCancel;
    @FXML
    private Button btnAccept;
    @FXML
    private TextField tfName;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }

    private void cerrar(ActionEvent event) {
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
    private void handleGoToBack(ActionEvent event) {
        cerrar(event);
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        cerrar(event);
    }

    @FXML
    private void handleAccept(ActionEvent event) {
        if (insert(event) == true) {
            cerrar(event);
        }
    }

    private boolean insert(ActionEvent event) {
        if (validacion() == false) {
            return false;
        }

        String nombreTipoEstadistica = tfName.getText().trim();
        boolean activo = true;

        StatisticType statisticType = new StatisticType();
        statisticType.setNameStadisticType(nombreTipoEstadistica);
        statisticType.setActive(activo);

        try {
            StadisticTypeDAO stadisticTypeDAO = new StadisticTypeDAO();
            MethodResult result = stadisticTypeDAO.insertStatisticType(statisticType);
            if (result != null && !result.isError()) {
                return true;
            }
            String mensajeError = (result != null && result.getMensaje() != null)
                    ? result.getMensaje()
                    : "No fue posible registrar el tipo de estadística.";
            mostrarConfirmacionFaltantes(Collections.singletonList(mensajeError));
            return false;
        } catch (RuntimeException ex) {
            mostrarConfirmacionFaltantes(
                    Collections.singletonList("Error al registrar tipo de estadística: " + ex.getMessage())
            );
            return false;
        }
    }

    private boolean validacion() {
        List<String> faltantes = new ArrayList<>();

        if (validarNombreRequerido() == false) {
            faltantes.add("Nombre del tipo de estadística (nameStadisticType) faltante o vacío.");
        }
        if (validarNombreRequerido() == true && validarLongitudNombre() == false) {
            faltantes.add("El nombre del tipo de estadística no debe superar " + MAX_NAME_LENGTH + " caracteres.");
        }
        if (validarNombreRequerido() == true && validarSinNumeros() == false) {
            faltantes.add("El nombre del tipo de estadística no debe contener números ni caracteres no válidos.");
        }
        if (validarNombreRequerido() == true && validarNoRepetido() == false) {
            faltantes.add("Ya existe un tipo de estadística registrado con ese nombre.");
        }

        if (!faltantes.isEmpty()) {
            mostrarConfirmacionFaltantes(faltantes);
            return false;
        }

        return true;
    }

    private boolean validarNombreRequerido() {
        if (tfName == null || tfName.getText() == null) {
            return false;
        }
        return !tfName.getText().trim().isEmpty();
    }

    private boolean validarLongitudNombre() {
        if (tfName == null || tfName.getText() == null) {
            return false;
        }
        return tfName.getText().trim().length() <= MAX_NAME_LENGTH;
    }

    private boolean validarSinNumeros() {
        if (tfName == null || tfName.getText() == null) {
            return false;
        }
        String texto = tfName.getText().trim();
        return texto.matches("^[\\p{L}\\s]+$");
    }

    private boolean validarNoRepetido() {
        if (tfName == null || tfName.getText() == null) {
            return false;
        }
        String nombreBuscado = tfName.getText().trim();
        try {
            StadisticTypeDAO stadisticTypeDAO = new StadisticTypeDAO();
            List<StatisticType> existentes = stadisticTypeDAO.listAllStatisticTypes();
            for (StatisticType item : existentes) {
                if (item != null && item.getNameStadisticType() != null
                        && item.getNameStadisticType().trim().equalsIgnoreCase(nombreBuscado)) {
                    return false;
                }
            }
            return true;
        } catch (RuntimeException ex) {
            return false;
        }
    }

    private void mostrarConfirmacionFaltantes(List<String> faltantes) {
        StringBuilder detalle = new StringBuilder("Faltaron o no pasaron las siguientes validaciones:\n\n");
        for (String item : faltantes) {
            detalle.append("- ").append(item).append("\n");
        }
        detalle.append("\n¿Deseas continuar revisando el formulario?");

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Validación incompleta");
        alert.setHeaderText("Revisa los datos del tipo de estadística");
        alert.setContentText(detalle.toString());
        alert.showAndWait();
    }
}