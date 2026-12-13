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
import sistemacoordinacionmedica.domain.pojo.DocumentType;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.dao.DocumentTypeDAO;

/**
 * FXML Controller class
 *
 * @author estud
 */
public class FXMLEditDocumentTypeController implements Initializable {

    private static final int MAX_NAME_LENGTH = 15;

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

    private int documentTypeId;
    private DocumentType currentDocumentType;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }

    public void setDocumentType(DocumentType documentType) {
        this.currentDocumentType = documentType;
        if (documentType != null) {
            this.documentTypeId = documentType.getDocumentTypeId();
            if (tfName != null && documentType.getDocumentTypeName() != null) {
                tfName.setText(documentType.getDocumentTypeName());
            }
        }
    }

    public void setDocumentTypeId(int documentTypeId) {
        this.documentTypeId = documentTypeId;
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

        String nombreTipoDocumento = tfName.getText().trim();
        boolean activo = true;

        DocumentType documentType = new DocumentType();
        documentType.setDocumentTypeId(this.documentTypeId);
        documentType.setDocumentTypeName(nombreTipoDocumento);
        documentType.setActive(activo);

        try {
            DocumentTypeDAO documentTypeDAO = new DocumentTypeDAO();
            MethodResult result = documentTypeDAO.editDocumentType(documentType);
            if (result != null && !result.isError()) {
                this.currentDocumentType = documentType;
                return true;
            }
            String mensajeError = (result != null && result.getMensaje() != null)
                    ? result.getMensaje()
                    : "No fue posible actualizar el tipo de documento.";
            mostrarConfirmacionFaltantes(Collections.singletonList(mensajeError));
            return false;
        } catch (RuntimeException ex) {
            mostrarConfirmacionFaltantes(
                    Collections.singletonList("Error al actualizar tipo de documento: " + ex.getMessage())
            );
            return false;
        }
    }

    private boolean validacion() {
        List<String> faltantes = new ArrayList<>();

        if (validarIdTipoDocumento() == false) {
            faltantes.add("Identificador del tipo de documento (documentTypeId) no válido.");
        }
        if (validarNombreRequerido() == false) {
            faltantes.add("Nombre del tipo de documento (documentTypeName) faltante o vacío.");
        }
        if (validarNombreRequerido() == true && validarLongitudNombre() == false) {
            faltantes.add("El nombre del tipo de documento no debe superar " + MAX_NAME_LENGTH + " caracteres.");
        }
        if (validarNombreRequerido() == true && validarSoloTexto() == false) {
            faltantes.add("El nombre del tipo de documento solo debe contener texto (sin números ni símbolos).");
        }

        if (!faltantes.isEmpty()) {
            mostrarConfirmacionFaltantes(faltantes);
            return false;
        }

        return true;
    }

    private boolean validarIdTipoDocumento() {
        return this.documentTypeId > 0;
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

    private boolean validarSoloTexto() {
        if (tfName == null || tfName.getText() == null) {
            return false;
        }
        return tfName.getText().trim().matches("^[\\p{L}\\s]+$");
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
}