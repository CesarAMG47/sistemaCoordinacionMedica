/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import sistemacoordinacionmedica.domain.pojo.DocumentType;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.ConnectionToDB;

/**
 *
 * @author estud
 */
public class DocumentTypeDAO {

    private static final int INVALID_ID = 0;

public List<DocumentType> listActiveDocumentTypes() throws RuntimeException {
        List<DocumentType> documentTypes = new ArrayList<>();
        String sqlQuery = "SELECT idTipoOficio, nombreTipoOficio, estaActivo "
                + "FROM tipooficio "
                + "WHERE estaActivo = 1 "
                + "ORDER BY idTipoOficio ASC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery);
                ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                documentTypes.add(mapResultSetToDocumentType(resultSet));
            }

            return documentTypes;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al consultar los tipos de oficio activos.", ex);
        }
    }

    public List<DocumentType> listAllDocumentTypes() throws RuntimeException {
        List<DocumentType> documentTypes = new ArrayList<>();
        String sqlQuery = "SELECT idTipoOficio, nombreTipoOficio, estaActivo "
                + "FROM tipooficio "
                + "ORDER BY idTipoOficio ASC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery);
                ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                documentTypes.add(mapResultSetToDocumentType(resultSet));
            }

            return documentTypes;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al consultar los tipos de oficio.", ex);
        }
    }

    public DocumentType getDocumentTypeById(int documentTypeId) throws RuntimeException {
        if (documentTypeId <= INVALID_ID) {
            return null;
        }

        String sqlQuery = "SELECT idTipoOficio, nombreTipoOficio, estaActivo "
                + "FROM tipooficio "
                + "WHERE idTipoOficio = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, documentTypeId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToDocumentType(resultSet);
                }
            }

            return null;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al consultar el tipo de oficio por identificador.", ex);
        }
    }

    public MethodResult insertDocumentType(DocumentType documentType) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (documentType == null
                || documentType.getDocumentTypeName() == null
                || documentType.getDocumentTypeName().trim().isEmpty()) {
            methodResult.setError(true);
            methodResult.setMensaje("El nombre del tipo de oficio es obligatorio.");
            return methodResult;
        }

        String sqlQuery = "INSERT INTO tipooficio (nombreTipoOficio, estaActivo) VALUES (?, ?)";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setString(1, documentType.getDocumentTypeName().trim());
            preparedStatement.setBoolean(2, documentType.isActive());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("El tipo de oficio se registró correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible registrar el tipo de oficio.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al registrar el tipo de oficio en la base de datos.", ex);
        }
    }

    public MethodResult editDocumentType(DocumentType documentType) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (documentType == null || documentType.getDocumentTypeId() <= INVALID_ID) {
            methodResult.setError(true);
            methodResult.setMensaje("No se encontró un identificador válido para actualizar el tipo de oficio.");
            return methodResult;
        }

        if (documentType.getDocumentTypeName() == null
                || documentType.getDocumentTypeName().trim().isEmpty()) {
            methodResult.setError(true);
            methodResult.setMensaje("El nombre del tipo de oficio es obligatorio.");
            return methodResult;
        }

        String sqlQuery = "UPDATE tipooficio SET nombreTipoOficio = ?, estaActivo = ? WHERE idTipoOficio = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setString(1, documentType.getDocumentTypeName().trim());
            preparedStatement.setBoolean(2, documentType.isActive());
            preparedStatement.setInt(3, documentType.getDocumentTypeId());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("El tipo de oficio se actualizó correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible actualizar el tipo de oficio seleccionado.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al actualizar el tipo de oficio en la base de datos.", ex);
        }
    }

    public MethodResult deleteDocumentType(int documentTypeId) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (documentTypeId <= INVALID_ID) {
            methodResult.setError(true);
            methodResult.setMensaje("No se encontró un identificador válido para eliminar el tipo de oficio.");
            return methodResult;
        }

        String sqlQuery = "UPDATE tipooficio SET estaActivo = ? WHERE idTipoOficio = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setBoolean(1, false);
            preparedStatement.setInt(2, documentTypeId);

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("El tipo de oficio se eliminó correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible eliminar el tipo de oficio seleccionado.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al eliminar el tipo de oficio en la base de datos.", ex);
        }
    }

    private DocumentType mapResultSetToDocumentType(ResultSet resultSet) throws SQLException {
        DocumentType documentType = new DocumentType();
        documentType.setDocumentTypeId(resultSet.getInt("idTipoOficio"));
        documentType.setDocumentTypeName(resultSet.getString("nombreTipoOficio"));
        documentType.setActive(resultSet.getBoolean("estaActivo"));
        return documentType;
    }
}