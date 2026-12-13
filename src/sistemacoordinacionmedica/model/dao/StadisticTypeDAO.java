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
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.StatisticType;
import sistemacoordinacionmedica.model.ConnectionToDB;

/**
 *
 * @author estud
 */
public class StadisticTypeDAO {

    private static final int INVALID_ID = 0;

   public List<StatisticType> listAllStatisticTypes() throws RuntimeException {
        List<StatisticType> statisticTypes = new ArrayList<>();
        String sqlQuery = "SELECT idEstadisticaTipo, nombreTipoEstadistica, estaActivo "
                + "FROM estadisticatipo "
                + "WHERE estaActivo = 1 "
                + "ORDER BY idEstadisticaTipo ASC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery);
                ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                statisticTypes.add(mapResultSetToStatisticType(resultSet));
            }

            return statisticTypes;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al consultar los tipos de estadística.", ex);
        }
    }

    public StatisticType getStatisticTypeById(int statisticTypeId) throws RuntimeException {
        if (statisticTypeId <= INVALID_ID) {
            return null;
        }

        String sqlQuery = "SELECT idEstadisticaTipo, nombreTipoEstadistica, estaActivo "
                + "FROM estadisticatipo "
                + "WHERE idEstadisticaTipo = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, statisticTypeId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToStatisticType(resultSet);
                }
            }

            return null;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al consultar el tipo de estadística por identificador.", ex);
        }
    }

    public MethodResult insertStatisticType(StatisticType statisticType) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (statisticType == null
                || statisticType.getNameStadisticType() == null
                || statisticType.getNameStadisticType().trim().isEmpty()) {
            methodResult.setError(true);
            methodResult.setMensaje("El nombre del tipo de estadística es obligatorio.");
            return methodResult;
        }

        String sqlQuery = "INSERT INTO estadisticatipo (nombreTipoEstadistica, estaActivo) VALUES (?, ?)";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setString(1, statisticType.getNameStadisticType().trim());
            preparedStatement.setBoolean(2, statisticType.isActive());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("El tipo de estadística se registró correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible registrar el tipo de estadística.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al registrar el tipo de estadística en la base de datos.", ex);
        }
    }

    public MethodResult editStatisticType(StatisticType statisticType) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (statisticType == null || statisticType.getIdStadisticType() <= INVALID_ID) {
            methodResult.setError(true);
            methodResult.setMensaje("No se encontró un identificador válido para actualizar el tipo de estadística.");
            return methodResult;
        }

        if (statisticType.getNameStadisticType() == null
                || statisticType.getNameStadisticType().trim().isEmpty()) {
            methodResult.setError(true);
            methodResult.setMensaje("El nombre del tipo de estadística es obligatorio.");
            return methodResult;
        }

        String sqlQuery = "UPDATE estadisticatipo SET nombreTipoEstadistica = ?, estaActivo = ? WHERE idEstadisticaTipo = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setString(1, statisticType.getNameStadisticType().trim());
            preparedStatement.setBoolean(2, statisticType.isActive());
            preparedStatement.setInt(3, statisticType.getIdStadisticType());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("El tipo de estadística se actualizó correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible actualizar el tipo de estadística seleccionado.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al actualizar el tipo de estadística en la base de datos.", ex);
        }
    }

    public MethodResult deleteStatisticType(int statisticTypeId) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (statisticTypeId <= INVALID_ID) {
            methodResult.setError(true);
            methodResult.setMensaje("No se encontró un identificador válido para eliminar el tipo de estadística.");
            return methodResult;
        }

        String sqlQuery = "UPDATE estadisticatipo SET estaActivo = ? WHERE idEstadisticaTipo = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setBoolean(1, false);
            preparedStatement.setInt(2, statisticTypeId);

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("El tipo de estadística se eliminó correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible eliminar el tipo de estadística seleccionado.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al eliminar el tipo de estadística en la base de datos.", ex);
        }
    }

    private StatisticType mapResultSetToStatisticType(ResultSet resultSet) throws SQLException {
        StatisticType statisticType = new StatisticType();
        statisticType.setIdStadisticType(resultSet.getInt("idEstadisticaTipo"));
        statisticType.setNameStadisticType(resultSet.getString("nombreTipoEstadistica"));
        statisticType.setActive(resultSet.getBoolean("estaActivo"));
        return statisticType;
    }
}