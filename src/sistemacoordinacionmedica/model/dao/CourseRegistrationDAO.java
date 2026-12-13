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
import sistemacoordinacionmedica.domain.pojo.Course;
import sistemacoordinacionmedica.domain.pojo.CourseRegistration;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.ConnectionToDB;

/**
 *
 * @author estud
 */
public class CourseRegistrationDAO {

    private static final int INVALID_ID = 0;

    public List<Course> listActiveCoursesWithActiveSubject() throws RuntimeException {
        List<Course> courses = new ArrayList<>();
        String sqlQuery = "SELECT c.idCurso, c.clave, c.cupo, c.estaActivo, c.idPeriodo, c.idMateria "
                + "FROM curso c "
                + "INNER JOIN materia m ON c.idMateria = m.idMateria "
                + "WHERE c.estaActivo = 1 "
                + "ORDER BY m.nombre ASC, c.clave ASC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery);
                ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                Course course = new Course();
                course.setCourseId(resultSet.getInt("idCurso"));
                course.setCode(resultSet.getString("clave"));
                course.setRoom(resultSet.getInt("cupo"));
                course.setIsActive(resultSet.getBoolean("estaActivo"));
                course.setPeriodId(resultSet.getInt("idPeriodo"));
                course.setSubjectId(resultSet.getInt("idMateria"));
                courses.add(course);
            }

            return courses;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al consultar los cursos activos.", ex);
        }
    }

    public String getActiveSubjectNameById(int subjectId) throws RuntimeException {
        if (subjectId <= INVALID_ID) {
            return null;
        }

        String sqlQuery = "SELECT nombre FROM materia WHERE idMateria = ? LIMIT 1";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, subjectId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString("nombre");
                }
            }

            return null;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al consultar el nombre de la materia.", ex);
        }
    }
    public List<CourseRegistration> listAllCourseRegistrations() throws RuntimeException {
        List<CourseRegistration> registrations = new ArrayList<>();
        String sqlQuery = "SELECT idInscripcion, idEstudiante, idCurso, fechaInscripcion, estaActivo "
                + "FROM inscripcioncurso "
                + "ORDER BY fechaInscripcion DESC, idInscripcion DESC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery);
                ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                registrations.add(mapResultSetToCourseRegistration(resultSet));
            }

            return registrations;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al consultar las inscripciones a cursos.", ex);
        }
    }

    public List<CourseRegistration> selectCourseRegistrationsByStudent(int studentId) throws RuntimeException {
        List<CourseRegistration> registrations = new ArrayList<>();

        if (studentId <= INVALID_ID) {
            return registrations;
        }

        String sqlQuery = "SELECT idInscripcion, idEstudiante, idCurso, fechaInscripcion, estaActivo "
                + "FROM inscripcioncurso "
                + "WHERE idEstudiante = ? "
                + "ORDER BY fechaInscripcion DESC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, studentId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    registrations.add(mapResultSetToCourseRegistration(resultSet));
                }
            }

            return registrations;
        } catch (SQLException ex) {
            throw new RuntimeException(
                    "Ocurrió un error al consultar las inscripciones del estudiante.",
                    ex);
        }
    }

    public MethodResult insertCourseRegistration(CourseRegistration registration) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (registration == null
                || registration.getStudentId() <= INVALID_ID
                || registration.getCourseId() <= INVALID_ID) {
            methodResult.setError(true);
            methodResult.setMensaje("Los datos de la inscripción son obligatorios.");
            return methodResult;
        }

        LocalDate registrationDate = registration.getRegistrationDate() != null
                ? registration.getRegistrationDate()
                : LocalDate.now();

        String sqlQuery = "INSERT INTO inscripcioncurso (idEstudiante, idCurso, fechaInscripcion, estaActivo) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, registration.getStudentId());
            preparedStatement.setInt(2, registration.getCourseId());
            preparedStatement.setDate(3, Date.valueOf(registrationDate));
            preparedStatement.setBoolean(4, registration.isActive());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("La inscripción al curso se registró correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible registrar la inscripción al curso.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException(
                    "Ocurrió un error al registrar la inscripción al curso en la base de datos.",
                    ex);
        }
    }

    public MethodResult editCourseRegistration(CourseRegistration registration) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (registration == null || registration.getCourseRegistrationId() <= INVALID_ID) {
            methodResult.setError(true);
            methodResult.setMensaje("No se encontró un identificador válido para actualizar la inscripción.");
            return methodResult;
        }

        if (registration.getStudentId() <= INVALID_ID
                || registration.getCourseId() <= INVALID_ID
                || registration.getRegistrationDate() == null) {
            methodResult.setError(true);
            methodResult.setMensaje("Los datos de la inscripción son obligatorios para actualizar.");
            return methodResult;
        }

        String sqlQuery = "UPDATE inscripcioncurso SET "
                + "idEstudiante = ?, "
                + "idCurso = ?, "
                + "fechaInscripcion = ?, "
                + "estaActivo = ? "
                + "WHERE idInscripcion = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, registration.getStudentId());
            preparedStatement.setInt(2, registration.getCourseId());
            preparedStatement.setDate(3, Date.valueOf(registration.getRegistrationDate()));
            preparedStatement.setBoolean(4, registration.isActive());
            preparedStatement.setInt(5, registration.getCourseRegistrationId());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("La inscripción al curso se actualizó correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible actualizar la inscripción seleccionada.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException(
                    "Ocurrió un error al actualizar la inscripción al curso en la base de datos.",
                    ex);
        }
    }

    public MethodResult deleteCourseRegistration(int courseRegistrationId) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (courseRegistrationId <= INVALID_ID) {
            methodResult.setError(true);
            methodResult.setMensaje("No se encontró un identificador válido para eliminar la inscripción.");
            return methodResult;
        }

        String sqlQuery = "UPDATE inscripcioncurso SET estaActivo = ? WHERE idInscripcion = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setBoolean(1, false);
            preparedStatement.setInt(2, courseRegistrationId);

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("La inscripción al curso se eliminó correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible eliminar la inscripción seleccionada.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException(
                    "Ocurrió un error al eliminar la inscripción al curso en la base de datos.",
                    ex);
        }
    }

    private CourseRegistration mapResultSetToCourseRegistration(ResultSet resultSet) throws SQLException {
        CourseRegistration registration = new CourseRegistration();
        registration.setCourseRegistrationId(resultSet.getInt("idInscripcion"));
        registration.setStudentId(resultSet.getInt("idEstudiante"));
        registration.setCourseId(resultSet.getInt("idCurso"));

        Date registrationDateSql = resultSet.getDate("fechaInscripcion");
        if (registrationDateSql != null) {
            registration.setRegistrationDate(registrationDateSql.toLocalDate());
        }

        registration.setActive(resultSet.getBoolean("estaActivo"));
        return registration;
    }
}