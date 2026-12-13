/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.model.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import sistemacoordinacionmedica.domain.pojo.Guard;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.ConnectionToDB;
/**
 *
 * @author estud
 */



public class GuardDAO {

    private static final int INVALID_ID = 0;

    public List<Guard> listAllGuards() throws RuntimeException {
        List<Guard> guards = new ArrayList<>();
        String sqlQuery = "SELECT idGuardia, idHorario, fechaGuardia, horaEntrada, horaSalida, descripcion, estaActiva "
                + "FROM guardia "
                + "ORDER BY fechaGuardia DESC, idGuardia DESC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery);
                ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                guards.add(mapResultSetToGuard(resultSet));
            }

            return guards;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al consultar la lista de guardias.", ex);
        }
    }

    public List<Guard> selectGuardsBySchedule(int scheduleId) throws RuntimeException {
        List<Guard> guards = new ArrayList<>();

        if (scheduleId <= INVALID_ID) {
            return guards;
        }

        String sqlQuery = "SELECT idGuardia, idHorario, fechaGuardia, horaEntrada, horaSalida, descripcion, estaActiva "
                + "FROM guardia "
                + "WHERE idHorario = ? "
                + "ORDER BY fechaGuardia DESC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, scheduleId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    guards.add(mapResultSetToGuard(resultSet));
                }
            }

            return guards;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al consultar las guardias del horario.", ex);
        }
    }

    public MethodResult insertGuard(Guard guard) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (guard == null
                || guard.getGuardDate() == null
                || guard.getInputTime() == null
                || guard.getOutputTime() == null
                || guard.getDescription() == null
                || guard.getDescription().trim().isEmpty()) {
            methodResult.setError(true);
            methodResult.setMensaje("Los datos de la guardia son obligatorios.");
            return methodResult;
        }

        String sqlQuery = "INSERT INTO guardia (idHorario, fechaGuardia, horaEntrada, horaSalida, descripcion, estaActiva) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery, Statement.RETURN_GENERATED_KEYS)) {

            if (guard.getScheduleId() > INVALID_ID) {
                preparedStatement.setInt(1, guard.getScheduleId());
            } else {
                preparedStatement.setNull(1, Types.INTEGER);
            }

            preparedStatement.setDate(2, Date.valueOf(guard.getGuardDate()));
            preparedStatement.setTime(3, Time.valueOf(guard.getInputTime()));
            preparedStatement.setTime(4, Time.valueOf(guard.getOutputTime()));
            preparedStatement.setString(5, guard.getDescription().trim());
            preparedStatement.setBoolean(6, guard.isActive());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        guard.setGuardId(generatedKeys.getInt(1));
                    }
                }
                methodResult.setError(false);
                methodResult.setMensaje("La guardia se registró correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible registrar la guardia.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al registrar la guardia en la base de datos.", ex);
        }
    }

    public MethodResult editGuard(Guard guard) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (guard == null || guard.getGuardId() <= INVALID_ID) {
            methodResult.setError(true);
            methodResult.setMensaje("No se encontró un identificador válido para actualizar la guardia.");
            return methodResult;
        }

        if (guard.getGuardDate() == null
                || guard.getInputTime() == null
                || guard.getOutputTime() == null
                || guard.getDescription() == null
                || guard.getDescription().trim().isEmpty()) {
            methodResult.setError(true);
            methodResult.setMensaje("Los datos de la guardia son obligatorios para actualizar.");
            return methodResult;
        }

        String sqlQuery = "UPDATE guardia SET "
                + "idHorario = ?, "
                + "fechaGuardia = ?, "
                + "horaEntrada = ?, "
                + "horaSalida = ?, "
                + "descripcion = ?, "
                + "estaActiva = ? "
                + "WHERE idGuardia = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            if (guard.getScheduleId() > INVALID_ID) {
                preparedStatement.setInt(1, guard.getScheduleId());
            } else {
                preparedStatement.setNull(1, Types.INTEGER);
            }

            preparedStatement.setDate(2, Date.valueOf(guard.getGuardDate()));
            preparedStatement.setTime(3, Time.valueOf(guard.getInputTime()));
            preparedStatement.setTime(4, Time.valueOf(guard.getOutputTime()));
            preparedStatement.setString(5, guard.getDescription().trim());
            preparedStatement.setBoolean(6, guard.isActive());
            preparedStatement.setInt(7, guard.getGuardId());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("La guardia se actualizó correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible actualizar la guardia seleccionada.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al actualizar la guardia en la base de datos.", ex);
        }
    }

    public MethodResult deleteGuard(int guardId) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (guardId <= INVALID_ID) {
            methodResult.setError(true);
            methodResult.setMensaje("No se encontró un identificador válido para eliminar la guardia.");
            return methodResult;
        }

        String sqlQuery = "UPDATE guardia SET estaActiva = ? WHERE idGuardia = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setBoolean(1, false);
            preparedStatement.setInt(2, guardId);

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("La guardia se eliminó correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible eliminar la guardia seleccionada.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al eliminar la guardia en la base de datos.", ex);
        }
    }

    private Guard mapResultSetToGuard(ResultSet resultSet) throws SQLException {
        Guard guard = new Guard();
        guard.setGuardId(resultSet.getInt("idGuardia"));

        int scheduleIdValue = resultSet.getInt("idHorario");
        guard.setScheduleId(resultSet.wasNull() ? INVALID_ID : scheduleIdValue);

        Date guardDateSql = resultSet.getDate("fechaGuardia");
        if (guardDateSql != null) {
            guard.setGuardDate(guardDateSql.toLocalDate());
        }

        Time inputTimeSql = resultSet.getTime("horaEntrada");
        if (inputTimeSql != null) {
            guard.setInputTime(inputTimeSql.toLocalTime());
        }

        Time outputTimeSql = resultSet.getTime("horaSalida");
        if (outputTimeSql != null) {
            guard.setOutputTime(outputTimeSql.toLocalTime());
        }

        guard.setDescription(resultSet.getString("descripcion"));
        guard.setActive(resultSet.getBoolean("estaActiva"));
        return guard;
    }
}
