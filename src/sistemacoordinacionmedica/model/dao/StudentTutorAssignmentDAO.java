/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import sistemacoordinacionmedica.domain.DoctorUserDomain;
import sistemacoordinacionmedica.domain.interfaces.IStudentTutorAssignment;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.ConnectionToDB;

/**
 *
 * @author zerol
 */
public class StudentTutorAssignmentDAO implements IStudentTutorAssignment {
    
    private static final int INVALID_ID = 0;
    
    public StudentTutorAssignmentDAO() {
        
    }
    
    @Override
    public MethodResult assignStudentToTutor(int studentId, int doctorId) throws RuntimeException {
        MethodResult methodResult = new MethodResult();

        if (studentId <= INVALID_ID || doctorId <= INVALID_ID) {
            methodResult.setError(true);
            methodResult.setMensaje("Los identificadores del estudiante y del médico son obligatorios.");
            return methodResult;
        }

        try (Connection dbConnection = ConnectionToDB.establishConnection()) {
            int activePeriodId = findActivePeriodId(dbConnection);
            if (activePeriodId <= INVALID_ID) {
                methodResult.setError(true);
                methodResult.setMensaje("No existe un periodo escolar activo para la fecha actual.");
                return methodResult;
            }

            if (studentAlreadyAssignedInPeriod(dbConnection, studentId, activePeriodId)) {
                methodResult.setError(true);
                methodResult.setMensaje(
                        "El estudiante seleccionado ya cuenta con una asignación en el periodo escolar activo.");
                return methodResult;
            }
            
            /*
            Si el tutor debe tener solo un tutorado por periodo escolar:
            
            if (doctorAlreadyHasMentoredInPeriod(dbConnection, doctorId, activePeriodId)) {
                methodResult.setError(true);
                methodResult.setMensaje(
                        "El médico seleccionado ya tiene un tutorado asignado en el periodo escolar activo.");
                return methodResult;
            }
            */
            
            String INSERT_ASSIGNMENT_QUERY = "INSERT INTO asignacionestudiantetutor "
                    + "(idEstudiante, idMedico, idPeriodo) "
                    + "VALUES (?, ?, ?)";

            try (PreparedStatement insertStatement = dbConnection.prepareStatement(INSERT_ASSIGNMENT_QUERY)) {
                insertStatement.setInt(1, studentId);
                insertStatement.setInt(2, doctorId);
                insertStatement.setInt(3, activePeriodId);

                int affectedRows = insertStatement.executeUpdate();
                if (affectedRows <= 0) {
                    methodResult.setError(true);
                    methodResult.setMensaje("No fue posible registrar la asignación del tutorado.");
                    return methodResult;
                }
            }

            methodResult.setError(false);
            methodResult.setMensaje("El estudiante fue asignado al tutor correctamente.");
            return methodResult;
        } catch (SQLException sqlException) {
            throw new RuntimeException(
                    "Ocurrió un error al registrar la asignación del tutorado en la base de datos.",
                    sqlException);
        }
    }
    
    @Override
    public boolean markDoctorAsTutor(int doctorId) throws RuntimeException {
        String UPDATE_QUERY = "UPDATE medico SET esTutor = 1 WHERE idMedico = ?";
        try (Connection conn = ConnectionToDB.establishConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_QUERY)) {
            ps.setInt(1, doctorId);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new RuntimeException("Error al marcar al médico como tutor.", ex);
        }
    }

    private int findActivePeriodId(Connection dbConnection) throws SQLException {
        
        String SELECT_ACTIVE_PERIOD_QUERY =
            "SELECT idPeriodoEscolar FROM periodoescolar "
            + "WHERE CURDATE() BETWEEN vigenciaDesde AND vigenciaHasta "
            + "ORDER BY vigenciaDesde DESC LIMIT 1";
        
        try (PreparedStatement periodStatement = dbConnection.prepareStatement(SELECT_ACTIVE_PERIOD_QUERY);
                ResultSet resultSet = periodStatement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt("idPeriodoEscolar");
            }
            return INVALID_ID;
        }
    }

    private boolean studentAlreadyAssignedInPeriod(Connection dbConnection, int studentId, int periodId)
            throws SQLException {
        
        String EXISTS_ASSIGNMENT_IN_PERIOD_QUERY =
            "SELECT idAsignacion FROM asignacionestudiantetutor "
            + "WHERE idEstudiante = ? AND idPeriodo = ? LIMIT 1";
        
        try (PreparedStatement checkStatement =
                dbConnection.prepareStatement(EXISTS_ASSIGNMENT_IN_PERIOD_QUERY)) {
            checkStatement.setInt(1, studentId);
            checkStatement.setInt(2, periodId);
            try (ResultSet resultSet = checkStatement.executeQuery()) {
                return resultSet.next();
            }
        }
    }
    
    /*
    Si el tutor debe tener solo un tutorado por periodo escolar:
    
    private boolean doctorAlreadyHasMentoredInPeriod(Connection dbConnection, int doctorId, int periodId)
        throws SQLException {
    
        String EXISTS_ASSIGNMENT_FOR_DOCTOR_IN_PERIOD_QUERY =
        "SELECT idAsignacion FROM asignacionestudiantetutor "
        + "WHERE idMedico = ? AND idPeriodo = ? AND estaActivo = 1 LIMIT 1";
    
        try (PreparedStatement checkStatement =
                dbConnection.prepareStatement(EXISTS_ASSIGNMENT_FOR_DOCTOR_IN_PERIOD_QUERY)) {
            checkStatement.setInt(1, doctorId);
            checkStatement.setInt(2, periodId);
            try (ResultSet resultSet = checkStatement.executeQuery()) {
                return resultSet.next();
            }
        }
    }
    */
}
