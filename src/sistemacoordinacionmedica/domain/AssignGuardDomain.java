package sistemacoordinacionmedica.domain;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import sistemacoordinacionmedica.domain.pojo.Guard;
import sistemacoordinacionmedica.domain.pojo.StudentUser;
import sistemacoordinacionmedica.model.ConnectionToDB;

public class AssignGuardDomain {

    public int resolverStudentId(StudentUser student) {
        if (student == null) {
            return 0;
        }
        return student.getStudentId() > 0 ? student.getStudentId() : student.getUserId();
    }

    public int obtenerScheduleIdPorEstudiante(int studentId) {
        if (studentId <= 0) {
            return 0;
        }

        String sqlQuery = "SELECT idHorario FROM horariosemanal WHERE idEstudiante = ? AND estaActivo = 1 ORDER BY idHorario DESC LIMIT 1";
        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(sqlQuery)) {

            preparedStatement.setInt(1, studentId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("idHorario");
                }
            }
            return 0;
        } catch (SQLException ex) {
            return 0;
        }
    }

    public boolean validarGuardia(int guardId, Guard currentGuard) {
        return guardId > 0 || (currentGuard != null && currentGuard.getGuardId() > 0);
    }

    public boolean validarEstudianteSeleccionado(StudentUser student) {
        if (student == null) {
            return false;
        }
        return resolverStudentId(student) > 0;
    }

    public boolean validarHorarioConector(StudentUser student) {
        int id = resolverStudentId(student);
        return obtenerScheduleIdPorEstudiante(id) > 0;
    }

    public List<String> validarAsignacion(int guardId, Guard currentGuard, StudentUser student) {
        List<String> faltantes = new ArrayList<>();

        if (validarGuardia(guardId, currentGuard) == false) {
            faltantes.add("Guardia (guardId) no válida o faltante.");
        }
        if (validarEstudianteSeleccionado(student) == false) {
            faltantes.add("Estudiante (cbxStudent) no seleccionado.");
        }
        if (validarEstudianteSeleccionado(student) == true && validarHorarioConector(student) == false) {
            faltantes.add("Horario semanal conectado (idHorario en horariosemanal) no encontrado para el estudiante seleccionado.");
        }

        return faltantes;
    }
}