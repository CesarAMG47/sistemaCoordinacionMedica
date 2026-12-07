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
import java.time.LocalDate;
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
    
    public List<Attendance> listAllAttendance() throws RuntimeException {
        List<Attendance> attendance = new ArrayList<>();
        String sqlQuery = "SELECT idAsistencia, "
                + "idEstudiante, "
                + "fecha, "
                + "horaEntrada, "
                + "horaSalida, "
                + "esExtemporanea "
                + "FROM asistencia "
                + "ORDER BY fecha DESC, horaEntrada DESC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery);
                ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                attendance.add(mapResultSetToAttendance(resultSet));
            }

            return attendance;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al consultar la lista de asistencias.", ex);
        }
    }

    public List<Attendance> listAttendanceByStudent(int studentId) throws RuntimeException {
        List<Attendance> attendance = new ArrayList<>();
        String sqlQuery = "SELECT idAsistencia, "
                + "idEstudiante, "
                + "fecha, "
                + "horaEntrada, "
                + "horaSalida, "
                + "esExtemporanea "
                + "FROM asistencia "
                + "WHERE idEstudiante = ? "
                + "ORDER BY fecha DESC, horaEntrada DESC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, studentId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    attendance.add(mapResultSetToAttendance(resultSet));
                }
            }

            return attendance;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al consultar las asistencias del estudiante.", ex);
        }
    }

    public MethodResult insertAttendance(Attendance attendance) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (attendance == null || attendance.getIdEstudiante() <= INVALID_ID) {
            methodResult.setError(true);
            methodResult.setMensaje("Los datos del estudiante para la asistencia no son válidos.");
            return methodResult;
        }

        String sqlQuery = "INSERT INTO asistencia (idEstudiante, fecha, horaEntrada, horaSalida, esExtemporanea) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, attendance.getIdEstudiante());

            if (attendance.getFecha() != null) {
                preparedStatement.setDate(2, Date.valueOf(attendance.getFecha()));
            } else {
                preparedStatement.setDate(2, Date.valueOf(LocalDate.now()));
            }

            if (attendance.getHoraEntrada() != null) {
                preparedStatement.setTime(3, Time.valueOf(attendance.getHoraEntrada()));
            } else {
                preparedStatement.setNull(3, Types.TIME);
            }

            if (attendance.getHoraSalida() != null) {
                preparedStatement.setTime(4, Time.valueOf(attendance.getHoraSalida()));
            } else {
                preparedStatement.setNull(4, Types.TIME);
            }

            preparedStatement.setBoolean(5, attendance.isEsExtemporanea());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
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

    private Attendance mapResultSetToAttendance(ResultSet resultSet) throws SQLException {
        Attendance attendance = new Attendance();
        attendance.setIdAsistencia(resultSet.getInt("idAsistencia"));
        attendance.setIdEstudiante(resultSet.getInt("idEstudiante"));

        Date dateValue = resultSet.getDate("fecha");
        if (dateValue != null) {
            attendance.setFecha(dateValue.toLocalDate());
        }

        Time entryTimeValue = resultSet.getTime("horaEntrada");
        if (entryTimeValue != null) {
            attendance.setHoraEntrada(entryTimeValue.toLocalTime());
        }

        Time exitTimeValue = resultSet.getTime("horaSalida");
        if (exitTimeValue != null) {
            attendance.setHoraSalida(exitTimeValue.toLocalTime());
        }

        attendance.setEsExtemporanea(resultSet.getBoolean("esExtemporanea"));
        return attendance;
    }
}
