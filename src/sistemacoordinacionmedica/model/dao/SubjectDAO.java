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
import sistemacoordinacionmedica.domain.interfaces.ISubjectRepository;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.Subject;
import sistemacoordinacionmedica.model.ConnectionToDB;

/**
 *
 * @author zerol
 */
public class SubjectDAO implements ISubjectRepository{

    private static final int FIRST_COLUMN_INDEX = 1;

    @Override
    public List<Subject> listAllSubjects() throws RuntimeException {
        List<Subject> subjects = new ArrayList<>();
        String sqlQuery = "SELECT idMateria, nombre, descripcion FROM materia ORDER BY idMateria ASC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery);
                ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                Subject subject = new Subject();
                subject.setSubjectId(resultSet.getInt("idMateria"));
                subject.setName(resultSet.getString("nombre"));
                subject.setDescription(resultSet.getString("descripcion"));
                subjects.add(subject);
            }

            return subjects;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al consultar "
                    + "las materias en la base de datos.", ex);
        }
    }
    
    @Override
    public List<Subject> searchSubjectsByName(String name) throws RuntimeException {
        List<Subject> subjects = new ArrayList<>();
        String normalizedName = name == null ? "" : name.trim();
        String searchPattern = "%" + normalizedName + "%";
        String sqlQuery = "SELECT idMateria, nombre, descripcion FROM materia "
                + "WHERE nombre LIKE ? ORDER BY idMateria ASC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setString(1, searchPattern);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    Subject subject = new Subject();
                    subject.setSubjectId(resultSet.getInt("idMateria"));
                    subject.setName(resultSet.getString("nombre"));
                    subject.setDescription(resultSet.getString("descripcion"));
                    subjects.add(subject);
                }
            }

            return subjects;
        } catch (SQLException ex) {
            throw new RuntimeException(
                    "Ocurrió un error al buscar materias por nombre en la base de datos.",
                    ex);
        }
    }

    @Override
    public MethodResult insertSubject(Subject subject) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (subject == null) {
            methodResult.setError(true);
            methodResult.setMensaje("Los datos de la materia son obligatorios.");
            return methodResult;
        }

        String sqlQuery = "INSERT INTO materia (nombre, descripcion) VALUES (?, ?)";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(
                        sqlQuery, Statement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setString(1, subject.getName());
            preparedStatement.setString(2, subject.getDescription());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        subject.setSubjectId(generatedKeys.getInt(FIRST_COLUMN_INDEX));
                    }
                }
                methodResult.setError(false);
                methodResult.setMensaje("La materia se registró correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible registrar la materia.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al registrar "
                    + "la materia en la base de datos.", ex);
        }
    }

    @Override
    public MethodResult editSubject(Subject subject) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (subject == null) {
            methodResult.setError(true);
            methodResult.setMensaje("Los datos de la materia son obligatorios.");
            return methodResult;
        }

        String sqlQuery = "UPDATE materia SET nombre = ?, descripcion = ? WHERE idMateria = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setString(1, subject.getName());
            preparedStatement.setString(2, subject.getDescription());
            preparedStatement.setInt(3, subject.getSubjectId());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("La materia se actualizó correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No se encontró la materia indicada para actualizar.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al actualizar la materia en la base de datos.", ex);
        }
    }

    @Override
    public MethodResult deleteSubject(int idSubject) throws RuntimeException {
        MethodResult methodResult = new MethodResult();
        String sqlQuery = "DELETE FROM materia WHERE idMateria = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, idSubject);

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("La materia se eliminó correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No se encontró la materia indicada para eliminar.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al eliminar la materia en la base de datos.", ex);
        }
    }
}
