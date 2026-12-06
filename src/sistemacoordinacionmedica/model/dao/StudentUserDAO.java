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
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import sistemacoordinacionmedica.domain.interfaces.IStudentUserRepository;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.domain.pojo.StudentUser;
import sistemacoordinacionmedica.model.ConnectionToDB;

/**
 *
 * @author estud
 */
public class StudentUserDAO implements IStudentUserRepository {

    private static final int INVALID_ID = 0;

    @Override
    public List<StudentUser> listAllStudents() throws RuntimeException {
        List<StudentUser> students = new ArrayList<>();
        String sqlQuery = "SELECT u.idUsuario, "
                + "u.nombre, "
                + "u.apellidoPaterno, "
                + "u.apellidoMaterno, "
                + "u.correoElectronico, "
                + "u.ultimoCambioContrasena, "
                + "u.idRol, "
                + "r.nombreRol, "
                + "u.idEstado, "
                + "eu.estado, "
                + "e.matricula, "
                + "e.anioResidencia, "
                + "e.idArea "
                + "FROM estudiante e "
                + "INNER JOIN usuario u ON e.idEstudiante = u.idUsuario "
                + "INNER JOIN rolusuario r ON u.idRol = r.idRol "
                + "INNER JOIN estadousuario eu ON u.idEstado = eu.idEstadoUsuario "
                + "LEFT JOIN areamedica a ON e.idArea = a.idArea "
                + "ORDER BY u.idUsuario ASC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery);
                ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                StudentUser student = new StudentUser();
                int userId = resultSet.getInt("idUsuario");

                student.setUserId(userId);
                student.setStudentId(userId);
                student.setFirstName(resultSet.getString("nombre"));
                student.setLastNameFirst(resultSet.getString("apellidoPaterno"));
                student.setLastNameSecond(resultSet.getString("apellidoMaterno"));
                student.setEmail(resultSet.getString("correoElectronico"));

                Date lastPasswordChangeDate = resultSet.getDate("ultimoCambioContrasena");
                if (lastPasswordChangeDate != null) {
                    student.setLastPasswordChange(lastPasswordChangeDate.toLocalDate());
                }

                student.setRoleId(resultSet.getInt("idRol"));
                student.setRole(resultSet.getString("nombreRol"));
                student.setStatusId(resultSet.getInt("idEstado"));
                student.setStatus(resultSet.getString("estado"));

                student.setStudentCode(resultSet.getString("matricula"));

                Date entryDateValue = resultSet.getDate("anioResidencia");
                if (entryDateValue != null) {
                    student.setEntryDate(entryDateValue.toLocalDate());
                }

                int areaId = resultSet.getInt("idArea");
                student.setAreaId(resultSet.wasNull() ? INVALID_ID : areaId);

                students.add(student);
            }

            return students;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al consultar la lista de estudiantes.", ex);
        }
    }

    @Override
    public MethodResult insertStudent(StudentUser user, String hashedPassword) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        UserDAO userDao = new UserDAO();
        int generatedUserId = userDao.insertUser(user, hashedPassword);

        if (generatedUserId <= INVALID_ID) {
            methodResult.setError(true);
            methodResult.setMensaje("No fue posible registrar los datos base del usuario.");
            return methodResult;
        }

        user.setStudentId(generatedUserId);

        String sqlQuery = "INSERT INTO estudiante (idEstudiante, matricula, anioResidencia, idArea) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, generatedUserId);
            preparedStatement.setString(2, user.getStudentCode());
            preparedStatement.setDate(3, Date.valueOf(user.getEntryDate()));

            if (user.getAreaId() > INVALID_ID) {
                preparedStatement.setInt(4, user.getAreaId());
            } else {
                preparedStatement.setNull(4, Types.INTEGER);
            }

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("El estudiante se registró correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible registrar los datos del estudiante.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException("Ocurrió un error al registrar el estudiante en la base de datos.", ex);
        }
    }

    @Override
    public MethodResult editStudent(StudentUser student) throws RuntimeException {
        MethodResult methodResult = new MethodResult();
        int targetId = student.getStudentId() > INVALID_ID
                ? student.getStudentId()
                : student.getUserId();

        UserDAO userDao = new UserDAO();
        boolean userUpdated = userDao.updateUser(student);

        if (!userUpdated) {
            methodResult.setError(true);
            methodResult.setMensaje("No fue posible actualizar los datos base del usuario.");
            return methodResult;
        }

        String sqlQuery = "UPDATE estudiante SET "
                + "matricula = ?, "
                + "anioResidencia = ?, "
                + "idArea = ? "
                + "WHERE idEstudiante = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
            PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setString(1, student.getStudentCode());
        
            if (student.getEntryDate() != null) {
                preparedStatement.setDate(2, Date.valueOf(student.getEntryDate()));
            } else {
                preparedStatement.setNull(2, Types.DATE);
            }

            if (student.getAreaId() > INVALID_ID) {
                preparedStatement.setInt(3, student.getAreaId());
            } else {
                preparedStatement.setNull(3, Types.INTEGER);
            }

            preparedStatement.setInt(4, targetId);

            int affectedRows = preparedStatement.executeUpdate();
            if (targetId > INVALID_ID && affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("Los datos del estudiante se actualizaron correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible actualizar los datos del estudiante.");
            }
        
            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException(
                    "Ocurrió un error al actualizar los datos del estudiante "
                            + "en la base de datos.", ex);
        }
    }

    @Override
    public MethodResult disableStudent(int userId) throws RuntimeException {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
    
}
