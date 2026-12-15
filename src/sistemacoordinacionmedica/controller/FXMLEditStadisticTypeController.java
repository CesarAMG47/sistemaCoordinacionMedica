package sistemacoordinacionmedica.controller;

import java.net.URL;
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
import sistemacoordinacionmedica.domain.StadisticTypeDomain;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.StatisticType;
import sistemacoordinacionmedica.model.dao.StadisticTypeDAO;

public class FXMLEditStadisticTypeController implements Initializable {

    @FXML
    private Label lblUser;
    @FXML
    private Button btnGoBack;
    @FXML
    private TextField tfName;
    @FXML
    private Button btnCancel;
    @FXML
    private Button btnAccept;

    private int idStadisticType;
    private StatisticType currentStatisticType;
    private final StadisticTypeDomain stadisticTypeDomain = new StadisticTypeDomain();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }

    public void setStatisticType(StatisticType statisticType) {
        this.currentStatisticType = statisticType;
        if (statisticType != null) {
            this.idStadisticType = statisticType.getIdStadisticType();
            if (tfName != null && statisticType.getNameStadisticType() != null) {
                tfName.setText(statisticType.getNameStadisticType());
            }
        }
    }

    public void setIdStadisticType(int idStadisticType) {
        this.idStadisticType = idStadisticType;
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
    private void hadleCancel(ActionEvent event) {
        cerrar(event);
    }

    @FXML
    private void hadleAccept(ActionEvent event) {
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
        statisticType.setIdStadisticType(this.idStadisticType);
        statisticType.setNameStadisticType(nombreTipoEstadistica);
        statisticType.setActive(activo);

        try {
            StadisticTypeDAO stadisticTypeDAO = new StadisticTypeDAO();
            MethodResult result = stadisticTypeDAO.editStatisticType(statisticType);
            if (result != null && !result.isError()) {
                this.currentStatisticType = statisticType;
                return true;
            }
            String mensajeError = (result != null && result.getMensaje() != null)
                    ? result.getMensaje()
                    : "No fue posible actualizar el tipo de estadística.";
            mostrarConfirmacionFaltantes(Collections.singletonList(mensajeError));
            return false;
        } catch (RuntimeException ex) {
            mostrarConfirmacionFaltantes(
                    Collections.singletonList("Error al actualizar tipo de estadística: " + ex.getMessage())
            );
            return false;
        }
    }

    private boolean validacion() {
        String textoNombre = (tfName != null) ? tfName.getText() : null;
        List<String> faltantes = stadisticTypeDomain.validarEdicion(this.idStadisticType, textoNombre);

        if (!faltantes.isEmpty()) {
            mostrarConfirmacionFaltantes(faltantes);
            return false;
        }

        return true;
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