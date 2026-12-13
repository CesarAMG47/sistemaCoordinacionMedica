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
import java.util.ArrayList;
import java.util.List;
import sistemacoordinacionmedica.domain.interfaces.IDoctorUserRepository;
import sistemacoordinacionmedica.domain.interfaces.IUserRepository;
import sistemacoordinacionmedica.domain.pojo.DoctorUser;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.ConnectionToDB;

/**
 *
 * @author estud
 */
public class DoctorUserDAO implements IDoctorUserRepository {

    private static final int NO_GENERATED_ID = 0;
    private static final int INVALID_ID = 0;
    private static final int STATUS_DISABLED_ID = 3;
    private static final int DEFAULT_IS_TUTOR_FALSE = 0;
    private static final int TUTOR_ENABLED_FLAG = 1;
    
    private final IUserRepository userRepository;

    public DoctorUserDAO() {
        this.userRepository = new UserDAO();
    }

    @Override
    public List<DoctorUser> listAllDoctors() throws RuntimeException {
        List<DoctorUser> doctors = new ArrayList<>();
        String sqlQuery = "SELECT u.idUsuario, u.nombre, u.apellidoPaterno, u.apellidoMaterno, "
                + "u.correoElectronico, u.ultimoCambioContrasena, u.idEstado, u.idRol, "
                + "m.claveMedico, m.especialidad, m.esTutor, m.idAreaMedica, a.nombre AS nombreArea "
                + "FROM usuario u "
                + "INNER JOIN medico m ON u.idUsuario = m.idMedico "
                + "INNER JOIN areamedica a ON m.idAreaMedica = a.idArea "
                + "ORDER BY u.idUsuario ASC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery);
                ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                doctors.add(mapDoctorFromResultSet(resultSet));
            }

            return doctors;
        } catch (SQLException ex) {
            throw new RuntimeException(
                    "Ocurrió un error al consultar los médicos en la base de datos.",
                    ex);
        }
    }

    @Override
    public List<DoctorUser> selectDoctorsByName(String name) throws RuntimeException {
        List<DoctorUser> doctors = new ArrayList<>();
        String normalizedName = name == null ? "" : name.trim();
        String searchPattern = "%" + normalizedName + "%";

        String sqlQuery = "SELECT u.idUsuario, u.nombre, u.apellidoPaterno, u.apellidoMaterno, "
                + "u.correoElectronico, u.ultimoCambioContrasena, u.idEstado, u.idRol, "
                + "m.claveMedico, m.especialidad, m.esTutor, m.idAreaMedica, a.nombre AS nombreArea "
                + "FROM usuario u "
                + "INNER JOIN medico m ON u.idUsuario = m.idMedico "
                + "INNER JOIN areamedica a ON m.idAreaMedica = a.idArea "
                + "WHERE u.nombre LIKE ? OR u.apellidoPaterno LIKE ? OR u.apellidoMaterno LIKE ? "
                + "ORDER BY u.idUsuario ASC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setString(1, searchPattern);
            preparedStatement.setString(2, searchPattern);
            preparedStatement.setString(3, searchPattern);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    doctors.add(mapDoctorFromResultSet(resultSet));
                }
            }

            return doctors;
        } catch (SQLException ex) {
            throw new RuntimeException(
                    "Ocurrió un error al buscar médicos por nombre en la base de datos.",
                    ex);
        }
    }

    @Override
    public MethodResult insertDoctors(DoctorUser user, String passwordHash) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (user == null) {
            methodResult.setError(true);
            methodResult.setMensaje("Los datos del médico son obligatorios.");
            return methodResult;
        }

        int generatedUserId = userRepository.insertUser(user, passwordHash);
        if (generatedUserId <= NO_GENERATED_ID) {
            methodResult.setError(true);
            methodResult.setMensaje("No fue posible registrar los datos de usuario del médico.");
            return methodResult;
        }

        user.setUserId(generatedUserId);
        user.setIsTutor(false);

        String SQL_INSERT_DOCTOR_QUERY = "INSERT INTO medico (idMedico, claveMedico, especialidad, "
                + "esTutor, idAreaMedica) VALUES (?, ?, ?, ?, ?)";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement doctorStatement = dbConnection.prepareStatement(SQL_INSERT_DOCTOR_QUERY)) {

            doctorStatement.setInt(1, generatedUserId);
            doctorStatement.setString(2, user.getMedicalCode());
            doctorStatement.setString(3, user.getSpecialField());
            doctorStatement.setInt(4, DEFAULT_IS_TUTOR_FALSE);
            doctorStatement.setInt(5, user.getAreaId());

            int doctorRows = doctorStatement.executeUpdate();
            if (doctorRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("El médico se registró correctamente.");
                return methodResult;
            }

            deleteOrphanUser(generatedUserId);
            methodResult.setError(true);
            methodResult.setMensaje("No fue posible registrar el perfil médico.");
            return methodResult;
        } catch (SQLException sqlException) {
            deleteOrphanUser(generatedUserId);
            throw new RuntimeException(
                    "Ocurrió un error al registrar al médico en la base de datos.",
                    sqlException);
        }
    }

    @Override
    public MethodResult editDoctor(DoctorUser user) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (user == null) {
            methodResult.setError(true);
            methodResult.setMensaje("Los datos del médico son obligatorios.");
            return methodResult;
        }

        if (user.getUserId() <= INVALID_ID) {
            methodResult.setError(true);
            methodResult.setMensaje("El identificador del médico no es válido.");
            return methodResult;
        }

        boolean userUpdated = userRepository.updateUser(user);
        if (!userUpdated) {
            methodResult.setError(true);
            methodResult.setMensaje("No fue posible actualizar los datos de usuario del médico.");
            return methodResult;
        }

        String updateDoctorQuery = "UPDATE medico SET claveMedico = ?, especialidad = ?, "
                + "idAreaMedica = ? WHERE idMedico = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement doctorStatement = dbConnection.prepareStatement(updateDoctorQuery)) {

            doctorStatement.setString(1, user.getMedicalCode());
            doctorStatement.setString(2, user.getSpecialField());
            doctorStatement.setInt(3, user.getAreaId());
            doctorStatement.setInt(4, user.getUserId());

            int doctorRows = doctorStatement.executeUpdate();
            if (doctorRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("Los datos del médico se actualizaron correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No se encontró el registro médico para actualizar.");
            }

            return methodResult;
        } catch (SQLException sqlException) {
            throw new RuntimeException(
                    "Ocurrió un error al actualizar al médico en la base de datos.",
                    sqlException);
        }
    }

    @Override
    public MethodResult disableDoctor(DoctorUser user) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (user == null || user.getMedicalCode() == null || user.getMedicalCode().trim().isEmpty()) {
            methodResult.setError(true);
            methodResult.setMensaje("No se encontró una clave de médico válida para desactivarlo.");
            return methodResult;
        }

        String SQL_QUERY = "UPDATE usuario u "
                + "INNER JOIN medico m ON u.idUsuario = m.idMedico "
                + "SET u.idEstado = ? "
                + "WHERE m.claveMedico = ?";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(SQL_QUERY)) {

            preparedStatement.setInt(1, STATUS_DISABLED_ID);
            preparedStatement.setString(2, user.getMedicalCode().trim());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                methodResult.setError(false);
                methodResult.setMensaje("El médico ha sido desactivado correctamente.");
            } else {
                methodResult.setError(true);
                methodResult.setMensaje("No fue posible desactivar al médico seleccionado.");
            }

            return methodResult;
        } catch (SQLException ex) {
            throw new RuntimeException(
                    "Ocurrió un error al desactivar al médico en la base de datos.",
                    ex);
        }
    }
    
    
    private DoctorUser mapDoctorFromResultSet(ResultSet resultSet) throws SQLException {
        DoctorUser doctor = new DoctorUser();
        doctor.setUserId(resultSet.getInt("idUsuario"));
        doctor.setFirstName(resultSet.getString("nombre"));
        doctor.setLastNameFirst(resultSet.getString("apellidoPaterno"));
        doctor.setLastNameSecond(resultSet.getString("apellidoMaterno"));
        doctor.setEmail(resultSet.getString("correoElectronico"));
        doctor.setStatusId(resultSet.getInt("idEstado"));
        doctor.setRoleId(resultSet.getInt("idRol"));
        doctor.setMedicalCode(resultSet.getString("claveMedico"));
        doctor.setSpecialField(resultSet.getString("especialidad"));
        doctor.setIsTutor(resultSet.getInt("esTutor") == 1);
        doctor.setAreaId(resultSet.getInt("idAreaMedica"));
        doctor.setAreaName(resultSet.getString("nombreArea"));

        Date lastChangeDate = resultSet.getDate("ultimoCambioContrasena");
        if (lastChangeDate != null) {
            doctor.setLastPasswordChange(lastChangeDate.toLocalDate());
        }

        return doctor;
    }
    
    private void deleteOrphanUser(int userId) {
        if (userId <= INVALID_ID) {
            return;
        }
        String DELETE_USER_QUERY = "DELETE FROM usuario WHERE idUsuario = ?";
        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement deleteStatement = dbConnection.prepareStatement(DELETE_USER_QUERY)) {
            deleteStatement.setInt(1, userId);
            deleteStatement.executeUpdate();
        } catch (SQLException ignored) {
            // Se evita ocultar la excepción principal si la compensación falla
        }
    }

    @Override
    public boolean markDoctorAsTutor(int doctorId) throws RuntimeException {
        if (doctorId <= INVALID_ID) {
            return false;
        }

        String MARK_DOCTOR_AS_TUTOR_QUERY = "UPDATE medico SET esTutor = ? WHERE idMedico = ?";
        
        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement updateStatement = dbConnection.prepareStatement(MARK_DOCTOR_AS_TUTOR_QUERY)) {

            updateStatement.setInt(1, TUTOR_ENABLED_FLAG);
            updateStatement.setInt(2, doctorId);

            int affectedRows = updateStatement.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException sqlException) {
            throw new RuntimeException(
                    "Ocurrió un error al actualizar el estado de tutor del médico en la base de datos.",
                    sqlException);
        }
    }
    
}
