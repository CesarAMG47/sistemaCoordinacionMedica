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
    private static final int FIRST_COLUMN_INDEX = 1;

    @Override
    public List<EventLog> listAllEventLogs() throws RuntimeException {
        List<EventLog> eventLogs = new ArrayList<>();
        String sqlQuery = "SELECT b.idBitacora, "
                + "b.idUsuario, "
                + "b.idEvento, "
                + "e.tipoEvento, "
                + "e.descripcion, "
                + "b.fechaHora "
                + "FROM bitacoraacciones b "
                + "INNER JOIN evento e ON b.idEvento = e.idEvento "
                + "ORDER BY b.fechaHora DESC, b.idBitacora DESC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery);
                ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                eventLogs.add(mapEventLog(resultSet));
            }

            return eventLogs;
        } catch (SQLException sqlException) {
            throw new RuntimeException("Ocurrió un error al consultar la bitácora de acciones.", sqlException);
        }
    }

    @Override
    public List<EventLog> listAllEventLogsById(int userId) throws RuntimeException {
        List<EventLog> eventLogs = new ArrayList<>();
        String sqlQuery = "SELECT b.idBitacora, "
                + "b.idUsuario, "
                + "b.idEvento, "
                + "e.tipoEvento, "
                + "e.descripcion, "
                + "b.fechaHora "
                + "FROM bitacoraacciones b "
                + "INNER JOIN evento e ON b.idEvento = e.idEvento "
                + "WHERE b.idUsuario = ? "
                + "ORDER BY b.fechaHora DESC, b.idBitacora DESC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, userId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    eventLogs.add(mapEventLog(resultSet));
                }
            }

            return eventLogs;
        } catch (SQLException sqlException) {
            throw new RuntimeException("Ocurrió un error al consultar la bitácora del usuario.", sqlException);
        }
    }

    @Override
    public EventLog selectEventLog(int eventLogId) throws RuntimeException {
        String sqlQuery = "SELECT b.idBitacora, "
                + "b.idUsuario, "
                + "b.idEvento, "
                + "e.tipoEvento, "
                + "e.descripcion, "
                + "b.fechaHora "
                + "FROM bitacoraacciones b "
                + "INNER JOIN evento e ON b.idEvento = e.idEvento "
                + "WHERE b.idBitacora = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, eventLogId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return mapEventLog(resultSet);
                }
            }

            return null;
        } catch (SQLException sqlException) {
            throw new RuntimeException("Ocurrió un error al consultar el detalle del registro de bitácora.", sqlException);
        }
    }

    @Override
    public MethodResult registerEventLog(EventLog eventLog) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (eventLog == null) {
            methodResult.setError(true);
            methodResult.setMensaje("Los datos del evento de bitácora son obligatorios.");
            return methodResult;
        }

        ActionLog actionLog = new ActionLog();
        actionLog.setUserId(eventLog.getUserId());
        actionLog.setEventId(eventLog.getEventId());
        actionLog.setDateTimeLog(eventLog.getEventDateTime() != null
                ? eventLog.getEventDateTime()
                : LocalDateTime.now());

        String sqlQuery = "INSERT INTO bitacoraacciones (idUsuario, idEvento, fechaHora) VALUES (?, ?, ?)";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(
                        sqlQuery, Statement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setInt(1, actionLog.getUserId());
            preparedStatement.setInt(2, actionLog.getEventId());
            preparedStatement.setTimestamp(3, Timestamp.valueOf(actionLog.getDateTimeLog()));

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int generatedLogId = generatedKeys.getInt(FIRST_COLUMN_INDEX);
                        actionLog.setLogId(generatedLogId);
                        eventLog.setEventLogId(generatedLogId);
                    }
                }
                eventLog.setEventDateTime(actionLog.getDateTimeLog());
                methodResult.setError(false);
                methodResult.setMensaje("El evento se registró correctamente en la bitácora.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible registrar el evento en la bitácora.");
            }

            return methodResult;
        } catch (SQLException sqlException) {
            throw new RuntimeException("Ocurrió un error al registrar el evento en la bitácora.", sqlException);
        }
    }

    private EventLog mapEventLog(ResultSet resultSet) throws SQLException {
        EventLog eventLog = new EventLog();
        eventLog.setEventLogId(resultSet.getInt("idBitacora"));
        eventLog.setUserId(resultSet.getInt("idUsuario"));
        eventLog.setEventId(resultSet.getInt("idEvento"));
        eventLog.setEventType(resultSet.getString("tipoEvento"));
        eventLog.setEventDescription(resultSet.getString("descripcion"));

        Timestamp eventTimestamp = resultSet.getTimestamp("fechaHora");
        if (eventTimestamp != null) {
            eventLog.setEventDateTime(eventTimestamp.toLocalDateTime());
        }

        return eventLog;
    }
}
