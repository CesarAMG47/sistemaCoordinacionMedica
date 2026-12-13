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
import sistemacoordinacionmedica.domain.pojo.Attendance;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.ConnectionToDB;

/**
 *
 * @author estud
 */
public class AttendanceDAO {

    private static final int INVALID_ID = 0;

    public List<Attendance> listAllAttendances() throws RuntimeException {
        List<Attendance> attendances = new ArrayList<>();
        String sqlQuery = "SELECT idAsistencia, idEstudiante, fecha, horaEntrada, horaSalida, esExtemporanea, estaActiva "
                + "FROM asistencia "
                + "ORDER BY fecha DESC, idAsistencia DESC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery);
                ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                attendances.add(mapResultSetToAttendance(resultSet));
            }

            return attendances;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al consultar la lista de asistencias.", ex);
        }
    }

    public List<Attendance> selectAttendancesByStudent(int studentId) throws RuntimeException {
        List<Attendance> attendances = new ArrayList<>();

        if (studentId <= INVALID_ID) {
            return attendances;
        }

        String sqlQuery = "SELECT idAsistencia, idEstudiante, fecha, horaEntrada, horaSalida, esExtemporanea, estaActiva "
                + "FROM asistencia "
                + "WHERE idEstudiante = ? "
                + "ORDER BY fecha DESC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, studentId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    attendances.add(mapResultSetToAttendance(resultSet));
                }
            }

            return attendances;
        } catch (SQLException ex) {
            throw new RuntimeException(
                    "Ocurrió un error al consultar las asistencias del estudiante en la base de datos.",
                    ex);
        }
    }

    public MethodResult insertAttendance(Attendance attendance) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (attendance == null || attendance.getStudentId() <= INVALID_ID || attendance.getDate() == null) {
            methodResult.setError(true);
            methodResult.setMensaje("Los datos de la asistencia son obligatorios.");
            return methodResult;
        }

        String sqlQuery = "INSERT INTO asistencia (idEstudiante, fecha, horaEntrada, horaSalida, esExtemporanea, estaActiva) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery, Statement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setInt(1, attendance.getStudentId());
            preparedStatement.setDate(2, Date.valueOf(attendance.getDate()));

            if (attendance.getEntryTime() != null) {
                preparedStatement.setTime(3, Time.valueOf(attendance.getEntryTime()));
            } else {
                preparedStatement.setNull(3, Types.TIME);
            }

            if (attendance.getExitTime() != null) {
                preparedStatement.setTime(4, Time.valueOf(attendance.getExitTime()));
            } else {
                preparedStatement.setNull(4, Types.TIME);
            }

            preparedStatement.setBoolean(5, attendance.isIsLateEntry());
            preparedStatement.setBoolean(6, attendance.isActive());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        attendance.setAttendanceId(generatedKeys.getInt(1));
                    }
                }
                methodResult.setError(false);
                methodResult.setMensaje("La asistencia se registró correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible registrar la asistencia.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al registrar la asistencia en la base de datos.", ex);
        }
    }

    public MethodResult editAttendance(Attendance attendance) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (attendance == null || attendance.getAttendanceId() <= INVALID_ID || attendance.getDate() == null) {
            methodResult.setError(true);
            methodResult.setMensaje("No se encontró un identificador válido para actualizar la asistencia.");
            return methodResult;
        }

        String sqlQuery = "UPDATE asistencia SET "
                + "idEstudiante = ?, "
                + "fecha = ?, "
                + "horaEntrada = ?, "
                + "horaSalida = ?, "
                + "esExtemporanea = ?, "
                + "estaActiva = ? "
                + "WHERE idAsistencia = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, attendance.getStudentId());
            preparedStatement.setDate(2, Date.valueOf(attendance.getDate()));

            if (attendance.getEntryTime() != null) {
                preparedStatement.setTime(3, Time.valueOf(attendance.getEntryTime()));
            } else {
                preparedStatement.setNull(3, Types.TIME);
            }

            if (attendance.getExitTime() != null) {
                preparedStatement.setTime(4, Time.valueOf(attendance.getExitTime()));
            } else {
                preparedStatement.setNull(4, Types.TIME);
            }

            preparedStatement.setBoolean(5, attendance.isIsLateEntry());
            preparedStatement.setBoolean(6, attendance.isActive());
            preparedStatement.setInt(7, attendance.getAttendanceId());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("La asistencia se actualizó correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible actualizar la asistencia seleccionada.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al actualizar la asistencia en la base de datos.", ex);
        }
    }

    public MethodResult deleteAttendance(int attendanceId) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (attendanceId <= INVALID_ID) {
            methodResult.setError(true);
            methodResult.setMensaje("No se encontró un identificador válido para eliminar la asistencia.");
            return methodResult;
        }

        String sqlQuery = "UPDATE asistencia SET estaActiva = ? WHERE idAsistencia = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setBoolean(1, false);
            preparedStatement.setInt(2, attendanceId);

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("La asistencia se eliminó correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible eliminar la asistencia seleccionada.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al eliminar la asistencia en la base de datos.", ex);
        }
    }

    private Attendance mapResultSetToAttendance(ResultSet resultSet) throws SQLException {
        Attendance attendance = new Attendance();
        attendance.setAttendanceId(resultSet.getInt("idAsistencia"));
        attendance.setStudentId(resultSet.getInt("idEstudiante"));

        Date dateSql = resultSet.getDate("fecha");
        if (dateSql != null) {
            attendance.setDate(dateSql.toLocalDate());
        }

        Time entryTimeSql = resultSet.getTime("horaEntrada");
        if (entryTimeSql != null) {
            attendance.setEntryTime(entryTimeSql.toLocalTime());
        }

        Time exitTimeSql = resultSet.getTime("horaSalida");
        if (exitTimeSql != null) {
            attendance.setExitTime(exitTimeSql.toLocalTime());
        }

        attendance.setIsLateEntry(resultSet.getBoolean("esExtemporanea"));
        attendance.setActive(resultSet.getBoolean("estaActiva"));
        return attendance;
    }
}