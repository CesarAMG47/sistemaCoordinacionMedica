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
import java.util.ArrayList;
import java.util.List;
import sistemacoordinacionmedica.domain.interfaces.ICourseRepository;
import sistemacoordinacionmedica.domain.pojo.Course;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.ConnectionToDB;

/**
 *
 * @author zerol
 */
public class CourseDAO implements ICourseRepository{

    private static final int FIRST_COLUMN_INDEX = 1;
    private static final int ACTIVE_COURSE = 1;
    private static final int INACTIVE_COURSE = 0;

    @Override
    public List<Course> listAllCourses() throws RuntimeException {
        List<Course> courses = new ArrayList<>();
        String sqlQuery = "SELECT idCurso, clave, nombre, cupo, descripcion, idPeriodo, idMateria, estaActivo "
                + "FROM curso ORDER BY idCurso ASC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery);
                ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                Course course = new Course();
                course.setCourseId(resultSet.getInt("idCurso"));
                course.setCode(resultSet.getString("clave"));
                course.setName(resultSet.getString("nombre"));
                course.setRoom(resultSet.getInt("cupo"));
                course.setDescription(resultSet.getString("descripcion"));
                course.setPeriodId(resultSet.getInt("idPeriodo"));
                course.setSubjectId(resultSet.getInt("idMateria"));
                course.setIsActive(resultSet.getInt("estaActivo") == ACTIVE_COURSE);
                courses.add(course);
            }

            return courses;
        } catch (SQLException sqlException) {
            throw new RuntimeException("Ocurrió un error al consultar los cursos en la base de datos.", sqlException);
        }
    }

    @Override
    public MethodResult insertCourse(Course course) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (course == null) {
            methodResult.setError(true);
            methodResult.setMensaje("Los datos del curso son obligatorios.");
            return methodResult;
        }

        String sqlQuery = "INSERT INTO curso (clave, nombre, cupo, descripcion, idPeriodo, idMateria, estaActivo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(
                        sqlQuery, Statement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setString(1, course.getCode());
            preparedStatement.setString(2, course.getName());
            preparedStatement.setInt(3, course.getRoom());
            preparedStatement.setString(4, course.getDescription());
            preparedStatement.setInt(5, course.getPeriodId());
            preparedStatement.setInt(6, course.getSubjectId());
            preparedStatement.setInt(7, ACTIVE_COURSE);

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                course.setIsActive(true);
                try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        course.setCourseId(generatedKeys.getInt(FIRST_COLUMN_INDEX));
                    }
                }
                methodResult.setError(false);
                methodResult.setMensaje("El curso se registró correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible registrar el curso.");
            }

            return methodResult;
        } catch (SQLException sqlException) {
            throw new RuntimeException("Ocurrió un error al registrar el curso en la base de datos.", sqlException);
        }
    }

    @Override
    public MethodResult editCourse(Course course) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (course == null) {
            methodResult.setError(true);
            methodResult.setMensaje("Los datos del curso son obligatorios.");
            return methodResult;
        }

        int activeStatusValue = course.isIsActive() ? ACTIVE_COURSE : INACTIVE_COURSE;
        String sqlQuery = "UPDATE curso SET clave = ?, nombre = ?, cupo = ?, descripcion = ?, "
                + "idPeriodo = ?, idMateria = ?, estaActivo = ? WHERE idCurso = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setString(1, course.getCode());
            preparedStatement.setString(2, course.getName());
            preparedStatement.setInt(3, course.getRoom());
            preparedStatement.setString(4, course.getDescription());
            preparedStatement.setInt(5, course.getPeriodId());
            preparedStatement.setInt(6, course.getSubjectId());
            preparedStatement.setInt(7, activeStatusValue);
            preparedStatement.setInt(8, course.getCourseId());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("El curso se actualizó correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No se encontró el curso indicado para actualizar.");
            }

            return methodResult;
        } catch (SQLException sqlException) {
            throw new RuntimeException("Ocurrió un error al actualizar el curso en la base de datos.", sqlException);
        }
    }

    @Override
    public MethodResult disableCourse(int idSubject) throws RuntimeException {
        MethodResult methodResult = new MethodResult();
        String sqlQuery = "UPDATE curso SET estaActivo = ? WHERE idCurso = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, INACTIVE_COURSE);
            preparedStatement.setInt(2, idSubject);

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("El curso se desactivó correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No se encontró el curso indicado para desactivar.");
            }

            return methodResult;
        } catch (SQLException sqlException) {
            throw new RuntimeException("Ocurrió un error al desactivar el curso en la base de datos.", sqlException);
        }
    }
    
}
