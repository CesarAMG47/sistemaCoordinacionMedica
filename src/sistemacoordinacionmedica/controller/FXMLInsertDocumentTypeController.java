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
import sistemacoordinacionmedica.domain.DocumentTypeDomain;
import sistemacoordinacionmedica.domain.pojo.DocumentType;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.dao.DocumentTypeDAO;

public class FXMLInsertDocumentTypeController implements Initializable {

    @FXML
    private Label lblUser;
    @FXML
    private Button btnGoBack;
    @FXML
    private Button btnCancel;
    @FXML
    private Button btnInsert;
    @FXML
    private TextField tfName;

    private final DocumentTypeDomain documentTypeDomain = new DocumentTypeDomain();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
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
    private void handleCancel(ActionEvent event) {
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
    private void handleAccept(ActionEvent event) {
        if (insert(event) == true) {
            cerrar(event);
        }
    }

    private boolean insert(ActionEvent event) {
        if (validacion() == false) {
            return false;
        }

        String nombreTipoOficio = tfName.getText().trim();
        boolean activo = true;

        DocumentType documentType = new DocumentType();
        documentType.setDocumentTypeName(nombreTipoOficio);
        documentType.setActive(activo);

        try {
            DocumentTypeDAO documentTypeDAO = new DocumentTypeDAO();
            MethodResult result = documentTypeDAO.insertDocumentType(documentType);
            if (result != null && !result.isError()) {
                return true;
            }
            String mensajeError = (result != null && result.getMensaje() != null)
                    ? result.getMensaje()
                    : "No fue posible registrar el tipo de documento.";
            mostrarConfirmacionFaltantes(Collections.singletonList(mensajeError));
            return false;
        } catch (RuntimeException ex) {
            mostrarConfirmacionFaltantes(
                    Collections.singletonList("Error al registrar tipo de documento: " + ex.getMessage())
            );
            return false;
        }
    }

    private boolean validacion() {
        String textoNombre = (tfName != null) ? tfName.getText() : null;
        List<String> faltantes = documentTypeDomain.validarInsercion(textoNombre);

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
        alert.setHeaderText("Revisa los datos del tipo de documento");
        alert.setContentText(detalle.toString());
        alert.showAndWait();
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
}