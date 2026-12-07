/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.model.dao;

/**
 *
 * @author estud
 */
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import sistemacoordinacionmedica.domain.pojo.ScheduleIncident;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.ConnectionToDB;
public class ScheduleIncidentDAO {

    private static final int INVALID_ID = 0;

    public List<ScheduleIncident> listAllIncidents() throws RuntimeException {
        List<ScheduleIncident> incidents = new ArrayList<>();
        String sqlQuery = "SELECT idIncidencia, "
                + "idEstudiante, "
                + "asunto, "
                + "cuerpo, "
                + "tipoIncidencia, "
                + "fechaRealizado, "
                + "idOficio "
                + "FROM incidencia "
                + "ORDER BY fechaRealizado DESC, idIncidencia DESC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery);
                ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                incidents.add(mapResultSetToIncident(resultSet));
            }

            return incidents;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al consultar la lista de incidencias.", ex);
        }
    }

    public List<ScheduleIncident> listIncidentsByStudent(int studentId) throws RuntimeException {
        List<ScheduleIncident> incidents = new ArrayList<>();
        String sqlQuery = "SELECT idIncidencia, "
                + "idEstudiante, "
                + "asunto, "
                + "cuerpo, "
                + "tipoIncidencia, "
                + "fechaRealizado, "
                + "idOficio "
                + "FROM incidencia "
                + "WHERE idEstudiante = ? "
                + "ORDER BY fechaRealizado DESC, idIncidencia DESC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, studentId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    incidents.add(mapResultSetToIncident(resultSet));
                }
            }

            return incidents;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al consultar las incidencias del estudiante.", ex);
        }
    }

    public MethodResult insertIncident(ScheduleIncident scheduleincident) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (scheduleincident == null || scheduleincident.getIdEstudiante() <= INVALID_ID) {
            methodResult.setError(true);
            methodResult.setMensaje("Los datos del estudiante para la incidencia no son válidos.");
            return methodResult;
        }

        LocalDate executionDate = scheduleincident.getFechaRealizado() != null
                ? scheduleincident.getFechaRealizado()
                : LocalDate.now();
        scheduleincident.setFechaRealizado(executionDate);

        String sqlQuery = "INSERT INTO incidencia (idEstudiante, asunto, cuerpo, tipoIncidencia, fechaRealizado, idOficio) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, scheduleincident.getIdEstudiante());
            preparedStatement.setString(2, scheduleincident.getAsunto());
            preparedStatement.setString(3, scheduleincident.getCuerpo());
            preparedStatement.setString(4, scheduleincident.getTipoIncidencia());
            preparedStatement.setDate(5, Date.valueOf(executionDate));

            if (scheduleincident.getIdOficio() > INVALID_ID) {
                preparedStatement.setInt(6, scheduleincident.getIdOficio());
            } else {
                preparedStatement.setNull(6, Types.INTEGER);
            }

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("La incidencia se registró correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible registrar la incidencia.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al registrar la incidencia en la base de datos.", ex);
        }
    }

    public MethodResult editIncident(ScheduleIncident scheduleincident) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (scheduleincident == null || scheduleincident.getIdIncidencia() <= INVALID_ID) {
            methodResult.setError(true);
            methodResult.setMensaje("El identificador de la incidencia no es válido.");
            return methodResult;
        }

        String sqlQuery = "UPDATE incidencia SET "
                + "idEstudiante = ?, "
                + "asunto = ?, "
                + "cuerpo = ?, "
                + "tipoIncidencia = ?, "
                + "fechaRealizado = ?, "
                + "idOficio = ? "
                + "WHERE idIncidencia = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, scheduleincident.getIdEstudiante());
            preparedStatement.setString(2, scheduleincident.getAsunto());
            preparedStatement.setString(3, scheduleincident.getCuerpo());
            preparedStatement.setString(4, scheduleincident.getTipoIncidencia());

            if (scheduleincident.getFechaRealizado() != null) {
                preparedStatement.setDate(5, Date.valueOf(scheduleincident.getFechaRealizado()));
            } else {
                preparedStatement.setNull(5, Types.DATE);
            }

            if (scheduleincident.getIdOficio() > INVALID_ID) {
                preparedStatement.setInt(6, scheduleincident.getIdOficio());
            } else {
                preparedStatement.setNull(6, Types.INTEGER);
            }

            preparedStatement.setInt(7, scheduleincident.getIdIncidencia());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("La incidencia se actualizó correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible actualizar la incidencia.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al actualizar la incidencia en la base de datos.", ex);
        }
    }

    private ScheduleIncident mapResultSetToIncident(ResultSet resultSet) throws SQLException {
        ScheduleIncident scheduleincident = new ScheduleIncident();
        scheduleincident.setIdIncidencia(resultSet.getInt("idIncidencia"));
        scheduleincident.setIdEstudiante(resultSet.getInt("idEstudiante"));
        scheduleincident.setAsunto(resultSet.getString("asunto"));
        scheduleincident.setCuerpo(resultSet.getString("cuerpo"));
        scheduleincident.setTipoIncidencia(resultSet.getString("tipoIncidencia"));

        Date executionDateValue = resultSet.getDate("fechaRealizado");
        if (executionDateValue != null) {
            scheduleincident.setFechaRealizado(executionDateValue.toLocalDate());
        }

        int oficioId = resultSet.getInt("idOficio");
        scheduleincident.setIdOficio(resultSet.wasNull() ? INVALID_ID : oficioId);

        return scheduleincident;
    }
}
