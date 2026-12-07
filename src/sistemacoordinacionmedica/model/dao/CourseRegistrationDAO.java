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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import sistemacoordinacionmedica.domain.pojo.CourseRegistration;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.ConnectionToDB;
/**
 *
 * @author estud
 */
public class CourseRegistrationDAO {
    private static final int INVALID_ID = 0;

    public List<CourseRegistration> listAllCourseRegistrations() throws RuntimeException {
        List<CourseRegistration> registrations = new ArrayList<>();
        String sqlQuery = "SELECT idInscripcion, "
                + "idEstudiante, "
                + "idCurso, "
                + "fechaInscripcion, "
                + "estado "
                + "FROM inscripcion "
                + "ORDER BY fechaInscripcion DESC, idInscripcion DESC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery);
                ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                registrations.add(mapResultSetToCourseRegistration(resultSet));
            }

            return registrations;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al consultar la lista de inscripciones.", ex);
        }
    }

    public MethodResult insertCourseRegistration(CourseRegistration registration) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (registration == null
                || registration.getIdEstudiante() <= INVALID_ID
                || registration.getIdCurso() <= INVALID_ID) {
            methodResult.setError(true);
            methodResult.setMensaje("Los datos del estudiante o del curso para la inscripción no son válidos.");
            return methodResult;
        }

        LocalDate registrationDate = LocalDate.now();
        registration.setFechaInscripcion(registrationDate);

        String sqlQuery = "INSERT INTO inscripcion (idEstudiante, idCurso, fechaInscripcion, estado) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, registration.getIdEstudiante());
            preparedStatement.setInt(2, registration.getIdCurso());
            preparedStatement.setDate(3, Date.valueOf(registrationDate));
            preparedStatement.setString(4, registration.getEstado());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("La inscripción se registró correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible registrar la inscripción.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al registrar la inscripción en la base de datos.", ex);
        }
    }

    private CourseRegistration mapResultSetToCourseRegistration(ResultSet resultSet) throws SQLException {
        CourseRegistration registration = new CourseRegistration();
        registration.setIdInscripcion(resultSet.getInt("idInscripcion"));
        registration.setIdEstudiante(resultSet.getInt("idEstudiante"));
        registration.setIdCurso(resultSet.getInt("idCurso"));

        Date registrationDateValue = resultSet.getDate("fechaInscripcion");
        if (registrationDateValue != null) {
            registration.setFechaInscripcion(registrationDateValue.toLocalDate());
        }

        registration.setEstado(resultSet.getString("estado"));
        return registration;
    }
}
