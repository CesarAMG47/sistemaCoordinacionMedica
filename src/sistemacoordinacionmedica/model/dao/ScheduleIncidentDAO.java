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
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.ScheduleIncident;
import sistemacoordinacionmedica.model.ConnectionToDB;

/**
 *
 * @author estud
 */
public class ScheduleIncidentDAO {

    private static final int INVALID_ID = 0;

    public List<ScheduleIncident> listAllScheduleIncidents() throws RuntimeException {
        List<ScheduleIncident> incidents = new ArrayList<>();
        String sqlQuery = "SELECT idIncidencia, idEstudiante, idAsistencia, asunto, cuerpo, tipoIncidencia, fechaRealizado, estaActiva "
                + "FROM incidenciahorario "
                + "ORDER BY fechaRealizado DESC, idIncidencia DESC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery);
                ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                incidents.add(mapResultSetToScheduleIncident(resultSet));
            }

            return incidents;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al consultar las incidencias de horario.", ex);
        }
    }

    public List<ScheduleIncident> selectScheduleIncidentsByStudent(int studentId) throws RuntimeException {
        List<ScheduleIncident> incidents = new ArrayList<>();

        if (studentId <= INVALID_ID) {
            return incidents;
        }

        String sqlQuery = "SELECT idIncidencia, idEstudiante, idAsistencia, asunto, cuerpo, tipoIncidencia, fechaRealizado, estaActiva "
                + "FROM incidenciahorario "
                + "WHERE idEstudiante = ? "
                + "ORDER BY fechaRealizado DESC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, studentId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    incidents.add(mapResultSetToScheduleIncident(resultSet));
                }
            }

            return incidents;
        } catch (SQLException ex) {
            throw new RuntimeException(
                    "Ocurrió un error al consultar las incidencias de horario del estudiante.",
                    ex);
        }
    }

    public MethodResult insertScheduleIncident(ScheduleIncident incident) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (incident == null
                || incident.getStudentId() <= INVALID_ID
                || incident.getSubject() == null
                || incident.getSubject().trim().isEmpty()
                || incident.getBody() == null
                || incident.getBody().trim().isEmpty()
                || incident.getIncidentType() == null
                || incident.getIncidentType().trim().isEmpty()) {
            methodResult.setError(true);
            methodResult.setMensaje("Los datos de la incidencia de horario son obligatorios.");
            return methodResult;
        }

        LocalDate dateDone = incident.getDateDone() != null
                ? incident.getDateDone()
                : LocalDate.now();

        String sqlQuery = "INSERT INTO incidenciahorario "
                + "(idEstudiante, idAsistencia, asunto, cuerpo, tipoIncidencia, fechaRealizado, estaActiva) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, incident.getStudentId());
            if (incident.getAttendanceId() > INVALID_ID) {
                preparedStatement.setInt(2, incident.getAttendanceId());
            } else {
                preparedStatement.setNull(2, Types.INTEGER);
            }
            preparedStatement.setString(3, incident.getSubject().trim());
            preparedStatement.setString(4, incident.getBody().trim());
            preparedStatement.setString(5, incident.getIncidentType().trim());
            preparedStatement.setDate(6, Date.valueOf(dateDone));
            preparedStatement.setBoolean(7, incident.isActive());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("La incidencia de horario se registró correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible registrar la incidencia de horario.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException(
                    "Ocurrió un error al registrar la incidencia de horario en la base de datos.",
                    ex);
        }
    }

    public MethodResult editScheduleIncident(ScheduleIncident incident) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (incident == null || incident.getIncidentId() <= INVALID_ID) {
            methodResult.setError(true);
            methodResult.setMensaje("No se encontró un identificador válido para actualizar la incidencia.");
            return methodResult;
        }

        if (incident.getStudentId() <= INVALID_ID
                || incident.getDateDone() == null
                || incident.getSubject() == null
                || incident.getSubject().trim().isEmpty()
                || incident.getBody() == null
                || incident.getBody().trim().isEmpty()
                || incident.getIncidentType() == null
                || incident.getIncidentType().trim().isEmpty()) {
            methodResult.setError(true);
            methodResult.setMensaje("Los datos de la incidencia de horario son obligatorios para actualizar.");
            return methodResult;
        }

        String sqlQuery = "UPDATE incidenciahorario SET "
                + "idEstudiante = ?, "
                + "idAsistencia = ?, "
                + "asunto = ?, "
                + "cuerpo = ?, "
                + "tipoIncidencia = ?, "
                + "fechaRealizado = ?, "
                + "estaActiva = ? "
                + "WHERE idIncidencia = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, incident.getStudentId());
            if (incident.getAttendanceId() > INVALID_ID) {
                preparedStatement.setInt(2, incident.getAttendanceId());
            } else {
                preparedStatement.setNull(2, Types.INTEGER);
            }
            preparedStatement.setString(3, incident.getSubject().trim());
            preparedStatement.setString(4, incident.getBody().trim());
            preparedStatement.setString(5, incident.getIncidentType().trim());
            preparedStatement.setDate(6, Date.valueOf(incident.getDateDone()));
            preparedStatement.setBoolean(7, incident.isActive());
            preparedStatement.setInt(8, incident.getIncidentId());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("La incidencia de horario se actualizó correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible actualizar la incidencia seleccionada.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException(
                    "Ocurrió un error al actualizar la incidencia de horario en la base de datos.",
                    ex);
        }
    }

    public MethodResult deleteScheduleIncident(int incidentId) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (incidentId <= INVALID_ID) {
            methodResult.setError(true);
            methodResult.setMensaje("No se encontró un identificador válido para eliminar la incidencia.");
            return methodResult;
        }

        String sqlQuery = "UPDATE incidenciahorario SET estaActiva = ? WHERE idIncidencia = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setBoolean(1, false);
            preparedStatement.setInt(2, incidentId);

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("La incidencia de horario se eliminó correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible eliminar la incidencia seleccionada.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException(
                    "Ocurrió un error al eliminar la incidencia de horario en la base de datos.",
                    ex);
        }
    }

    private ScheduleIncident mapResultSetToScheduleIncident(ResultSet resultSet) throws SQLException {
        ScheduleIncident incident = new ScheduleIncident();
        incident.setIncidentId(resultSet.getInt("idIncidencia"));
        incident.setStudentId(resultSet.getInt("idEstudiante"));
        incident.setAttendanceId(resultSet.getInt("idAsistencia"));
        incident.setSubject(resultSet.getString("asunto"));
        incident.setBody(resultSet.getString("cuerpo"));
        incident.setIncidentType(resultSet.getString("tipoIncidencia"));

        Date dateDoneSql = resultSet.getDate("fechaRealizado");
        if (dateDoneSql != null) {
            incident.setDateDone(dateDoneSql.toLocalDate());
        }

        incident.setActive(resultSet.getBoolean("estaActiva"));
        return incident;
    }
}