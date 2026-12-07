/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import sistemacoordinacionmedica.domain.interfaces.IEventLogRepository;
import sistemacoordinacionmedica.domain.pojo.ActionLog;
import sistemacoordinacionmedica.domain.pojo.EventLog;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.ConnectionToDB;

/**
 *
 * @author zerol
 */
public class EventLogDAO implements IEventLogRepository{
    private static final int INVALID_ID = 0;

    private static final String SELECT_ALL_EVENT_LOGS_QUERY =
            "SELECT b.idBitacora, b.idUsuario, b.idEvento, e.tipoEvento, e.descripcion, b.fechaHora "
            + "FROM bitacoraacciones b "
            + "INNER JOIN evento e ON b.idEvento = e.idEvento "
            + "ORDER BY b.fechaHora DESC, b.idBitacora DESC";

    private static final String SELECT_EVENT_LOGS_BY_USER_QUERY =
            "SELECT b.idBitacora, b.idUsuario, b.idEvento, e.tipoEvento, e.descripcion, b.fechaHora "
            + "FROM bitacoraacciones b "
            + "INNER JOIN evento e ON b.idEvento = e.idEvento "
            + "WHERE b.idUsuario = ? "
            + "ORDER BY b.fechaHora DESC, b.idBitacora DESC";

    private static final String SELECT_EVENT_LOG_BY_ID_QUERY =
            "SELECT b.idBitacora, b.idUsuario, b.idEvento, e.tipoEvento, e.descripcion, b.fechaHora "
            + "FROM bitacoraacciones b "
            + "INNER JOIN evento e ON b.idEvento = e.idEvento "
            + "WHERE b.idBitacora = ?";

    private static final String INSERT_EVENT_LOG_QUERY =
            "INSERT INTO bitacoraacciones (idUsuario, idEvento, fechaHora) "
            + "VALUES (?, ?, ?)";

    @Override
    public List<EventLog> listAllEventLogs() throws RuntimeException {
        List<EventLog> eventLogs = new ArrayList<>();

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement statement = dbConnection.prepareStatement(SELECT_ALL_EVENT_LOGS_QUERY);
                ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                eventLogs.add(mapResultSetToEventLog(resultSet));
            }

            return eventLogs;
        } catch (SQLException sqlException) {
            throw new RuntimeException(
                    "Ocurrió un error al consultar la bitácora completa de acciones.",
                    sqlException);
        }
    }

    @Override
    public List<EventLog> listAllEventLogsById(int userId) throws RuntimeException {
        List<EventLog> eventLogs = new ArrayList<>();

        if (userId <= INVALID_ID) {
            return eventLogs;
        }

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement statement = dbConnection.prepareStatement(SELECT_EVENT_LOGS_BY_USER_QUERY)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    eventLogs.add(mapResultSetToEventLog(resultSet));
                }
            }

            return eventLogs;
        } catch (SQLException sqlException) {
            throw new RuntimeException(
                    "Ocurrió un error al consultar la bitácora de acciones del usuario.",
                    sqlException);
        }
    }

    @Override
    public EventLog selectEventLog(int eventLogId) throws RuntimeException {
        if (eventLogId <= INVALID_ID) {
            return null;
        }

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement statement = dbConnection.prepareStatement(SELECT_EVENT_LOG_BY_ID_QUERY)) {

            statement.setInt(1, eventLogId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToEventLog(resultSet);
                }
            }

            return null;
        } catch (SQLException sqlException) {
            throw new RuntimeException(
                    "Ocurrió un error al consultar el detalle del registro de bitácora.",
                    sqlException);
        }
    }

    @Override
    public MethodResult registerEventLog(EventLog eventLog) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (eventLog == null) {
            methodResult.setError(true);
            methodResult.setMensaje("Los datos del evento a registrar son obligatorios.");
            return methodResult;
        }

        if (eventLog.getUserId() <= INVALID_ID || eventLog.getEventId() <= INVALID_ID) {
            methodResult.setError(true);
            methodResult.setMensaje("El usuario y el evento son obligatorios para registrar en la bitácora.");
            return methodResult;
        }

        LocalDateTime logDateTime = eventLog.getEventDateTime() != null
                ? eventLog.getEventDateTime()
                : LocalDateTime.now();

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement statement = dbConnection.prepareStatement(INSERT_EVENT_LOG_QUERY)) {

            statement.setInt(1, eventLog.getUserId());
            statement.setInt(2, eventLog.getEventId());
            statement.setTimestamp(3, Timestamp.valueOf(logDateTime));

            int affectedRows = statement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("La acción se registró correctamente en la bitácora.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible registrar la acción en la bitácora.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException(
                    "Ocurrió un error al registrar el evento en la bitácora de acciones.",
                    ex);
        }
    }

    private EventLog mapResultSetToEventLog(ResultSet resultSet) throws SQLException {
        EventLog eventLog = new EventLog();
        eventLog.setEventLogId(resultSet.getInt("idBitacora"));
        eventLog.setUserId(resultSet.getInt("idUsuario"));
        eventLog.setEventId(resultSet.getInt("idEvento"));
        eventLog.setEventType(resultSet.getString("tipoEvento"));
        eventLog.setEventDescription(resultSet.getString("descripcion"));

        Timestamp timestamp = resultSet.getTimestamp("fechaHora");
        if (timestamp != null) {
            eventLog.setEventDateTime(timestamp.toLocalDateTime());
        }

        return eventLog;
    }
}
