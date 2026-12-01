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
import sistemacoordinacionmedica.domain.interfaces.ILoginAuthentication;
import sistemacoordinacionmedica.domain.pojo.User;
import sistemacoordinacionmedica.domain.pojo.UserStatus;
import sistemacoordinacionmedica.model.ConnectionToDB;

/**
 *
 * @author zerol
 */
public class AuthenticationDAO implements ILoginAuthentication{
    
    @Override
    public int verifyCredentials(String userCode, String password) throws RuntimeException {
        int userId = -1;
        String SQL_QUERY = "SELECT u.idUsuario "
                + "FROM usuario u "
                + "LEFT JOIN estudiante e ON u.idUsuario = e.idEstudiante "
                + "LEFT JOIN medico m ON u.idUsuario = m.idMedico "
                + "LEFT JOIN personaladministrativo pa ON u.idUsuario = pa.idPersonal "
                + "WHERE u.contrasena = ? "
                + "AND (u.correoElectronico = ? OR e.matricula = ? OR m.claveMedico = ? OR pa.clavePersonal = ?) "
                + "LIMIT 1";

        try (Connection connection = ConnectionToDB.establishConnection();
                PreparedStatement statement = connection.prepareStatement(SQL_QUERY)) {
            statement.setString(1, password);
            statement.setString(2, userCode);
            statement.setString(3, userCode);
            statement.setString(4, userCode);
            statement.setString(5, userCode);
            
            ResultSet resultSet = statement.executeQuery();
            if(resultSet.next()){
                userId = resultSet.getInt("idUsuario");
            }
            resultSet.close();
            
            return userId;
        } catch (SQLException ex) {
            throw new RuntimeException("Error al verificar las credenciales del usuario.");
        }
    }

    @Override
    public UserStatus verifyUserStatus(int userId) throws RuntimeException {
        String sqlQuery = "SELECT u.idEstado, u.ultimoCambioContrasena, e.estado "
                + "FROM usuario u "
                + "INNER JOIN estadousuario e ON e.idEstadoUsuario = u.idEstado "
                + "WHERE idUsuario = ?";

        try (Connection connection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sqlQuery)) {
            preparedStatement.setInt(1, userId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new RuntimeException("Error en la integridad de los datos. Intente más tarde");
                }
                UserStatus userStatus = new UserStatus();
                userStatus.setStatusId(resultSet.getInt("idEstado"));
                Date lastPasswordChangeSqlDate = resultSet.getDate("ultimoCambioContrasena");
                LocalDate lastPasswordChangeDate = lastPasswordChangeSqlDate != null
                        ? lastPasswordChangeSqlDate.toLocalDate()
                        : null;
                userStatus.setLastPasswordChange(lastPasswordChangeDate);
                userStatus.setStatus(resultSet.getString("estado"));
                return userStatus;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al consultar el estado del usuario en la base de datos.", ex);
        }
    }

    @Override
    public User obtainUserInfo(int userId) throws RuntimeException {
        String sqlQuery = "SELECT u.idUsuario, "
                + "u.nombre, "
                + "u.apellidoPaterno, "
                + "u.apellidoMaterno, "
                + "u.correoElectronico, "
                + "u.ultimoCambioContrasena, "
                + "u.idEstado, "
                + "e.estado, "
                + "u.idRol, "
                + "r.nombreRol "
                + "FROM usuario u "
                + "INNER JOIN rolusuario r ON u.idRol = r.idRol "
                + "INNER JOIN estadousuario e ON u.idEstado = e.idEstadoUsuario "
                + "WHERE u.idUsuario = ?";

        try (Connection connection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sqlQuery)) {
            preparedStatement.setInt(1, userId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }

                User userProfile = new User();
                userProfile.setUserId(resultSet.getInt("idUsuario"));
                userProfile.setFirstName(resultSet.getString("nombre"));
                userProfile.setLastNameFirst(resultSet.getString("apellidoPaterno"));
                userProfile.setLastNameSecond(
                            (resultSet.getString("apellidoMaterno") != null) ? resultSet.getString("apellidoMaterno") : "");
                userProfile.setEmail(resultSet.getString("correoElectronico"));

                Date lastChangeSqlDate = resultSet.getDate("ultimoCambioContrasena");
                if (lastChangeSqlDate != null) {
                    userProfile.setLastPasswordChange(lastChangeSqlDate.toLocalDate());
                }
                userProfile.setStatusId(resultSet.getInt("idEstado"));
                userProfile.setStatus(resultSet.getString("estado"));
                userProfile.setRoleId(resultSet.getInt("idRol"));
                userProfile.setRole(resultSet.getString("nombreRol"));
                return userProfile;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al obtener la información del usuario: ", ex);
        }
    }
    
    @Override
    public boolean existsStudentByCode(int userId, String studentCode) throws RuntimeException {
        String sqlQuery = "SELECT 1 "
                + "FROM estudiante "
                + "WHERE idEstudiante = ? AND matricula = ? "
                + "LIMIT 1";

        return existsByUserAndCode(sqlQuery, userId, studentCode);
    }

    @Override
    public boolean existsDoctorByCode(int userId, String doctorCode) throws RuntimeException {
        String sqlQuery = "SELECT 1 "
                + "FROM medico "
                + "WHERE idMedico = ? AND claveMedico = ? "
                + "LIMIT 1";

        return existsByUserAndCode(sqlQuery, userId, doctorCode);
    }

    @Override
    public boolean existsAdministrativeStaffByCode(int userId, String staffCode) throws RuntimeException {
        String sqlQuery = "SELECT 1 "
                + "FROM personaladministrativo "
                + "WHERE idPersonal = ? AND clavePersonal = ? "
                + "LIMIT 1";

        return existsByUserAndCode(sqlQuery, userId, staffCode);
    }

    private boolean existsByUserAndCode(String sqlQuery, int userId, String code) throws RuntimeException {
        try (Connection connection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sqlQuery)) {
            preparedStatement.setInt(1, userId);
            preparedStatement.setString(2, code);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException sqlException) {
            throw new RuntimeException("Error al consultar el código del usuario en la base de datos.", sqlException);
        }
    }
    
    
}
