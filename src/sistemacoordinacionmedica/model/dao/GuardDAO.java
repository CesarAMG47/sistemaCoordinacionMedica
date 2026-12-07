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
        String sqlQuery = "SELECT idGuardia, "
                + "idHorario, "
                + "fechaGuardia, "
                + "horaEntrada, "
                + "horaSalida, "
                + "descripcion "
                + "FROM guardia "
                + "ORDER BY fechaGuardia DESC, horaEntrada DESC";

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

    public Guard getGuardById(int guardId) throws RuntimeException {
        if (guardId <= INVALID_ID) {
            return null;
        }

        String sqlQuery = "SELECT idGuardia, "
                + "idHorario, "
                + "fechaGuardia, "
                + "horaEntrada, "
                + "horaSalida, "
                + "descripcion "
                + "FROM guardia "
                + "WHERE idGuardia = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, guardId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToGuard(resultSet);
                }
            }

            return null;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al consultar la guardia por identificador.", ex);
        }
    }

    public List<Guard> listGuardsBySchedule(int scheduleId) throws RuntimeException {
        List<Guard> guards = new ArrayList<>();
        String sqlQuery = "SELECT idGuardia, "
                + "idHorario, "
                + "fechaGuardia, "
                + "horaEntrada, "
                + "horaSalida, "
                + "descripcion "
                + "FROM guardia "
                + "WHERE idHorario = ? "
                + "ORDER BY fechaGuardia DESC, horaEntrada DESC";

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

        if (guard == null || guard.getIdHorario() <= INVALID_ID) {
            methodResult.setError(true);
            methodResult.setMensaje("Los datos del horario para la guardia no son válidos.");
            return methodResult;
        }

        String sqlQuery = "INSERT INTO guardia (idHorario, fechaGuardia, horaEntrada, horaSalida, descripcion) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, guard.getIdHorario());

            if (guard.getFechaGuardia() != null) {
                preparedStatement.setDate(2, Date.valueOf(guard.getFechaGuardia()));
            } else {
                preparedStatement.setNull(2, Types.DATE);
            }

            if (guard.getHoraEntrada() != null) {
                preparedStatement.setTime(3, Time.valueOf(guard.getHoraEntrada()));
            } else {
                preparedStatement.setNull(3, Types.TIME);
            }

            if (guard.getHoraSalida() != null) {
                preparedStatement.setTime(4, Time.valueOf(guard.getHoraSalida()));
            } else {
                preparedStatement.setNull(4, Types.TIME);
            }

            preparedStatement.setString(5, guard.getDescripcion());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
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

        if (guard == null || guard.getIdGuardia() <= INVALID_ID || guard.getIdHorario() <= INVALID_ID) {
            methodResult.setError(true);
            methodResult.setMensaje("Los datos de la guardia para actualizar no son válidos.");
            return methodResult;
        }

        String sqlQuery = "UPDATE guardia SET "
                + "idHorario = ?, "
                + "fechaGuardia = ?, "
                + "horaEntrada = ?, "
                + "horaSalida = ?, "
                + "descripcion = ? "
                + "WHERE idGuardia = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, guard.getIdHorario());

            if (guard.getFechaGuardia() != null) {
                preparedStatement.setDate(2, Date.valueOf(guard.getFechaGuardia()));
            } else {
                preparedStatement.setNull(2, Types.DATE);
            }

            if (guard.getHoraEntrada() != null) {
                preparedStatement.setTime(3, Time.valueOf(guard.getHoraEntrada()));
            } else {
                preparedStatement.setNull(3, Types.TIME);
            }

            if (guard.getHoraSalida() != null) {
                preparedStatement.setTime(4, Time.valueOf(guard.getHoraSalida()));
            } else {
                preparedStatement.setNull(4, Types.TIME);
            }

            preparedStatement.setString(5, guard.getDescripcion());
            preparedStatement.setInt(6, guard.getIdGuardia());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("La guardia se actualizó correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible actualizar la guardia.");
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
            methodResult.setMensaje("El identificador de la guardia no es válido.");
            return methodResult;
        }

        String sqlQuery = "DELETE FROM guardia WHERE idGuardia = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, guardId);

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("La guardia se eliminó correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible eliminar la guardia.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al eliminar la guardia en la base de datos.", ex);
        }
    }

    private Guard mapResultSetToGuard(ResultSet resultSet) throws SQLException {
        Guard guard = new Guard();
        guard.setIdGuardia(resultSet.getInt("idGuardia"));
        guard.setIdHorario(resultSet.getInt("idHorario"));

        Date guardDateValue = resultSet.getDate("fechaGuardia");
        if (guardDateValue != null) {
            guard.setFechaGuardia(guardDateValue.toLocalDate());
        }

        Time entryTimeValue = resultSet.getTime("horaEntrada");
        if (entryTimeValue != null) {
            guard.setHoraEntrada(entryTimeValue.toLocalTime());
        }

        Time exitTimeValue = resultSet.getTime("horaSalida");
        if (exitTimeValue != null) {
            guard.setHoraSalida(exitTimeValue.toLocalTime());
        }

        guard.setDescripcion(resultSet.getString("descripcion"));
        return guard;
    }
}