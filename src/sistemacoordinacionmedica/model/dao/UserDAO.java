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
import java.sql.Types;
import sistemacoordinacionmedica.domain.interfaces.IUserRepository;
import sistemacoordinacionmedica.domain.pojo.User;
import sistemacoordinacionmedica.model.ConnectionToDB;

/**
 *
 * @author zerol
 */
public class UserDAO implements IUserRepository{

    private static final int FIRST_COLUMN_INDEX = 1;
    private static final int NO_GENERATED_ID = 0;
    private static final int INVALID_ID = 0;

    @Override
    public int insertUser(User user, String hashedPassword) throws RuntimeException {
        if (user == null) {
            throw new IllegalArgumentException("Los datos del usuario son obligatorios.");
        }

        if (hashedPassword == null || hashedPassword.isEmpty()) {
            throw new IllegalArgumentException("La contraseña del usuario es obligatoria.");
        }

        String sqlQuery = "INSERT INTO usuario (nombre, apellidoPaterno, apellidoMaterno, "
                + "correoElectronico, contrasena, ultimoCambioContrasena, idRol, idEstado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(
                        sqlQuery, Statement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setString(1, user.getFirstName());
            preparedStatement.setString(2, user.getLastNameFirst());
            preparedStatement.setString(3, user.getLastNameSecond());
            preparedStatement.setString(4, user.getEmail());
            preparedStatement.setString(5, hashedPassword);

            if (user.getLastPasswordChange() != null) {
                preparedStatement.setDate(6, Date.valueOf(user.getLastPasswordChange()));
            } else {
                preparedStatement.setNull(6, Types.DATE);
            }

            preparedStatement.setInt(7, user.getRoleId());
            preparedStatement.setInt(8, user.getStatusId());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int generatedUserId = generatedKeys.getInt(FIRST_COLUMN_INDEX);
                        user.setUserId(generatedUserId);
                        return generatedUserId;
                    }
                }
            }

            return NO_GENERATED_ID;
        } catch (SQLException sqlException) {
            throw new RuntimeException("Ocurrió un error al registrar el usuario en la base de datos.", sqlException);
        }
    }

    @Override
    public boolean updateUser(User user) throws RuntimeException {
        int targetUserId = user.getUserId();
        String sqlQuery = "UPDATE usuario SET "
                + "nombre = ?, "
                + "apellidoPaterno = ?, "
                + "apellidoMaterno = ?, "
                + "correoElectronico = ? "
                + "WHERE idUsuario = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setString(1, user.getFirstName());
            preparedStatement.setString(2, user.getLastNameFirst());
            preparedStatement.setString(3, user.getLastNameSecond());
            preparedStatement.setString(4, user.getEmail());
            preparedStatement.setInt(5, targetUserId);

            int affectedRows = preparedStatement.executeUpdate();
            return targetUserId > INVALID_ID && affectedRows > 0;
        } catch (SQLException sqlException) {
            throw new RuntimeException(
                    "Ocurrió un error al actualizar los datos del usuario en la base de datos.",
                    sqlException);
        }
    }
    
    
    
}
