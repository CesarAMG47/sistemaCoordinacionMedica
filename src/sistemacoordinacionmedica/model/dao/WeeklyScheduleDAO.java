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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import sistemacoordinacionmedica.domain.pojo.StudentScheduleView;
import sistemacoordinacionmedica.model.ConnectionToDB;
import sistemacoordinacionmedica.domain.interfaces.IWeeklyScheduleRepository;
import sistemacoordinacionmedica.domain.pojo.AssignedCourse;
import sistemacoordinacionmedica.domain.pojo.Course;
import sistemacoordinacionmedica.domain.pojo.CourseSchedule;
import sistemacoordinacionmedica.domain.pojo.MethodResult;

/**
 *
 * @author estud
 */
public class WeeklyScheduleDAO implements IWeeklyScheduleRepository {

    @Override
    public List<StudentScheduleView> getStudentSchedule(int studentId, int periodId) throws RuntimeException {
            List<StudentScheduleView> list = new ArrayList<>();
    String query = "SELECT m.nombre AS nombreMateria, dhc.diaSemana, dhc.horaEntrada, dhc.horaSalida " +
                   "FROM horariosemanal hs " +
                   "INNER JOIN detallehorariosemanal dhs ON hs.idHorario = dhs.idHorario " +
                   "INNER JOIN detallehorariocurso dhc ON dhs.idDetalleHorarioCurso = dhc.idDetalleHorario " +
                   "INNER JOIN curso c ON dhc.idCurso = c.idCurso " +
                   "INNER JOIN materia m ON c.idMateria = m.idMateria " +
                   "WHERE hs.idEstudiante = ? AND hs.idPeriodo = ? " +
                   "AND hs.estaActivo = 1 AND dhs.estaActivo = 1 AND c.estaActivo = 1 " +
                   "ORDER BY dhc.horaEntrada, dhc.diaSemana";
                   
    try (Connection conn = ConnectionToDB.establishConnection();
         PreparedStatement ps = conn.prepareStatement(query)) {
         
        ps.setInt(1, studentId);
        ps.setInt(2, periodId); // Se debe obtener el periodo actual
        
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                StudentScheduleView view = new StudentScheduleView();
                view.setSubjectName(rs.getString("nombreMateria"));
                view.setWeekDay(rs.getString("diaSemana"));
                view.setEntryTime(rs.getTime("horaEntrada").toLocalTime());
                view.setExitTime(rs.getTime("horaSalida").toLocalTime());
                list.add(view);
            }
        }
    } catch (SQLException ex) {
        throw new RuntimeException("Error al consultar el horario del estudiante.", ex);
    }
    return list;
    }
    
    @Override
    public int findActivePeriodId() throws RuntimeException {
        String QUERY =
            "SELECT idPeriodoEscolar FROM periodoescolar "
            + "WHERE CURDATE() BETWEEN vigenciaDesde AND vigenciaHasta "
            + "ORDER BY vigenciaDesde DESC LIMIT 1";
        try (Connection conn = ConnectionToDB.establishConnection();
             PreparedStatement ps = conn.prepareStatement(QUERY);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt("idPeriodoEscolar") : 0;
        } catch (SQLException ex) {
            throw new RuntimeException("Error al consultar el periodo activo.", ex);
        }
    }

    @Override
    public List<StudentScheduleView> getCourseDetailsByCourseId(int courseId) throws RuntimeException {
        List<StudentScheduleView> list = new ArrayList<>();
        String query = "SELECT m.nombre AS nombreMateria, dhc.diaSemana, dhc.horaEntrada, dhc.horaSalida, dhc.idCurso " +
                       "FROM detallehorariocurso dhc " +
                       "INNER JOIN curso c ON dhc.idCurso = c.idCurso " +
                       "INNER JOIN materia m ON c.idMateria = m.idMateria " +
                       "WHERE dhc.idCurso = ? AND c.estaActivo = 1";

        try (Connection conn = ConnectionToDB.establishConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StudentScheduleView view = new StudentScheduleView();
                    view.setSubjectName(rs.getString("nombreMateria"));
                    view.setWeekDay(rs.getString("diaSemana"));
                    view.setEntryTime(rs.getTime("horaEntrada").toLocalTime());
                    view.setExitTime(rs.getTime("horaSalida").toLocalTime());
                    list.add(view);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al consultar los detalles del curso.", ex);
        }
        return list;
    }

    @Override
    public boolean isCourseAlreadyAssigned(int studentId, int periodId, int courseId) throws RuntimeException {
        String query = "SELECT 1 FROM horariosemanal hs " +
                       "INNER JOIN detallehorariosemanal dhs ON hs.idHorario = dhs.idHorario " +
                       "INNER JOIN detallehorariocurso dhc ON dhs.idDetalleHorarioCurso = dhc.idDetalleHorario " +
                       "WHERE hs.idEstudiante = ? AND hs.idPeriodo = ? AND dhc.idCurso = ? " +
                       "LIMIT 1";

        try (Connection conn = ConnectionToDB.establishConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, studentId);
            ps.setInt(2, periodId);
            ps.setInt(3, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al verificar la asignación previa del curso.", ex);
        }
    }

    @Override
    public MethodResult assignCoursesToStudent(int studentId, int periodId, List<Integer> courseIds) throws RuntimeException {
        MethodResult result = new MethodResult();

        String selectHorario = "SELECT idHorario FROM horariosemanal WHERE idEstudiante = ? AND idPeriodo = ? LIMIT 1";
        String insertHorario = "INSERT INTO horariosemanal (idEstudiante, idPeriodo, estaActivo) VALUES (?, ?, 1)";
        String selectDetails = "SELECT idDetalleHorario FROM detallehorariocurso WHERE idCurso = ?";
        String insertBridge = "INSERT INTO detallehorariosemanal (idHorario, idDetalleHorarioCurso, estaActivo) VALUES (?, ?, 1)";

        try (Connection conn = ConnectionToDB.establishConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Obtener/Crear el idHorario del estudiante
                int weeklyScheduleId = getOrCreateWeeklySchedule(conn, studentId, periodId);

                // 2. Validar y descontar cupo por cada curso
                String checkCapacityQuery = "SELECT cupo FROM curso WHERE idCurso = ? FOR UPDATE";
                String updateCapacityQuery = "UPDATE curso SET cupo = cupo - 1 WHERE idCurso = ?";

                try (PreparedStatement psCheck = conn.prepareStatement(checkCapacityQuery);
                     PreparedStatement psUpdate = conn.prepareStatement(updateCapacityQuery)) {

                    for (Integer courseId : courseIds) {
                        // Bloqueamos la fila del curso para evitar que otro hilo lo modifique
                        psCheck.setInt(1, courseId);
                        try (ResultSet rs = psCheck.executeQuery()) {
                            if (rs.next()) {
                                int currentCapacity = rs.getInt("cupo");
                                if (currentCapacity <= 0) {
                                    conn.rollback();
                                    result.setError(true);
                                    result.setMensaje("El curso con ID " + courseId + " ya no tiene cupo disponible.");
                                    return result;
                                }
                            } else {
                                conn.rollback();
                                result.setError(true);
                                result.setMensaje("El curso con ID " + courseId + " no existe.");
                                return result;
                            }
                        }

                        // Descontamos el cupo
                        psUpdate.setInt(1, courseId);
                        psUpdate.executeUpdate();
                    }
                }

                // 3. Insertar las relaciones en detallehorariosemanal (El código que ya tenías)
                try (PreparedStatement psInsertBridge = conn.prepareStatement(insertBridge);
                     PreparedStatement psDetails = conn.prepareStatement(selectDetails)) {

                    for (Integer courseId : courseIds) {
                        psDetails.setInt(1, courseId);
                        try (ResultSet rs = psDetails.executeQuery()) {
                            while (rs.next()) {
                                psInsertBridge.setInt(1, weeklyScheduleId);
                                psInsertBridge.setInt(2, rs.getInt("idDetalleHorario"));
                                psInsertBridge.addBatch();
                            }
                        }
                    }
                    psInsertBridge.executeBatch();
                }

                conn.commit(); // CONFIRMAMOS TRANSACCIÓN
                result.setError(false);
                result.setMensaje("Cursos asignados y cupos actualizados correctamente.");
                return result;

            } catch (SQLException ex) {
                conn.rollback(); // REVERTIMOS SI HAY ERROR
                throw new RuntimeException("Error al guardar la asignación. Se revirtieron los cambios.", ex);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error de conexión al asignar cursos.", ex);
        }
    }
    
    @Override
    public List<CourseSchedule> getAvailableCoursesWithCapacity() throws RuntimeException {
        List<CourseSchedule> list = new ArrayList<>();
        Map<Integer, CourseSchedule> uniqueCourses = new LinkedHashMap<>();

        String query = "SELECT c.idCurso, c.clave, c.cupo, c.idMateria, m.nombre AS nombreMateria, " +
                       "dhc.diaSemana, dhc.horaEntrada, dhc.horaSalida " +
                       "FROM curso c " +
                       "INNER JOIN materia m ON c.idMateria = m.idMateria " +
                       "INNER JOIN detallehorariocurso dhc ON c.idCurso = dhc.idCurso " +
                       "WHERE c.estaActivo = 1 AND c.cupo > 0 " +
                       "ORDER BY c.idCurso, dhc.horaEntrada";

        try (Connection conn = ConnectionToDB.establishConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int courseId = rs.getInt("idCurso");
                if (!uniqueCourses.containsKey(courseId)) {
                    CourseSchedule c = new CourseSchedule();
                    c.setCourseId(courseId);
                    c.setCode(rs.getString("clave"));
                    c.setCapacity(rs.getInt("cupo"));
                    c.setSubjectId(rs.getInt("idMateria"));
                    c.setSubjectName(rs.getString("nombreMateria"));
                    c.setWeekDay(rs.getString("diaSemana"));
                    c.setEntryTime(rs.getTime("horaEntrada").toLocalTime());
                    c.setExitTime(rs.getTime("horaSalida").toLocalTime());
                    uniqueCourses.put(courseId, c);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al consultar los cursos disponibles.", ex);
        }
        return new ArrayList<>(uniqueCourses.values());
    }
    
    private int getOrCreateWeeklySchedule(Connection conn, int studentId, int periodId) throws SQLException {
        String selectQuery = "SELECT idHorario FROM horariosemanal WHERE idEstudiante = ? AND idPeriodo = ? LIMIT 1";
        String insertQuery = "INSERT INTO horariosemanal (idEstudiante, idPeriodo, estaActivo) VALUES (?, ?, 1)";

        // 1. Intentar buscar el horario existente
        try (PreparedStatement psSelect = conn.prepareStatement(selectQuery)) {
            psSelect.setInt(1, studentId);
            psSelect.setInt(2, periodId);

            try (ResultSet rs = psSelect.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("idHorario");
                }
            }
        }

        // 2. Si no existe, crearlo y recuperar el ID generado
        try (PreparedStatement psInsert = conn.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS)) {
            psInsert.setInt(1, studentId);
            psInsert.setInt(2, periodId);

            int affectedRows = psInsert.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("No se pudo crear el horario semanal del estudiante.");
            }

            try (ResultSet generatedKeys = psInsert.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                } else {
                    throw new SQLException("No se obtuvo el ID del horario semanal generado.");
                }
            }
        }
    }
    
    @Override
    public List<AssignedCourse> getAssignedCoursesByStudent(int studentId, int periodId) throws RuntimeException {
        List<AssignedCourse> list = new ArrayList<>();
        // Agrupamos por curso para traer solo una fila por curso asignado
        String query = "SELECT c.idCurso, c.clave, c.cupo, c.idMateria, m.nombre AS nombreMateria, m.descripcion " +
                       "FROM horariosemanal hs " +
                       "INNER JOIN detallehorariosemanal dhs ON hs.idHorario = dhs.idHorario " +
                       "INNER JOIN detallehorariocurso dhc ON dhs.idDetalleHorarioCurso = dhc.idDetalleHorario " +
                       "INNER JOIN curso c ON dhc.idCurso = c.idCurso " +
                       "INNER JOIN materia m ON c.idMateria = m.idMateria " +
                       "WHERE hs.idEstudiante = ? AND hs.idPeriodo = ? " +
                       "AND hs.estaActivo = 1 AND dhs.estaActivo = 1 AND c.estaActivo = 1 " +
                       "GROUP BY c.idCurso";

        try (Connection conn = ConnectionToDB.establishConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, studentId);
            ps.setInt(2, periodId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AssignedCourse c = new AssignedCourse();
                    c.setCourseId(rs.getInt("idCurso"));
                    c.setCode(rs.getString("clave"));
                    c.setRoom(rs.getInt("cupo"));
                    c.setSubjectId(rs.getInt("idMateria"));
                    c.setSubjectName(rs.getString("nombreMateria"));
                    c.setSubjectDescription(rs.getString("descripcion"));
                    list.add(c);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al consultar los cursos asignados al estudiante.", ex);
        }
        return list;
    }

    @Override
    public MethodResult disableCourseFromStudentSchedule(int studentId, int periodId, int courseId) throws RuntimeException {
        MethodResult result = new MethodResult();

        // 1. Desactivar relaciones en detallehorariosemanal
        String updateBridge = "UPDATE detallehorariosemanal dhs " +
                              "INNER JOIN horariosemanal hs ON dhs.idHorario = hs.idHorario " +
                              "INNER JOIN detallehorariocurso dhc ON dhs.idDetalleHorarioCurso = dhc.idDetalleHorario " +
                              "SET dhs.estaActivo = 0 " +
                              "WHERE hs.idEstudiante = ? AND hs.idPeriodo = ? AND dhc.idCurso = ?";

        // 2. Devolver el cupo al curso
        String updateCapacity = "UPDATE curso SET cupo = cupo + 1 WHERE idCurso = ?";

        try (Connection conn = ConnectionToDB.establishConnection()) {
            conn.setAutoCommit(false); // Transacción
            try {
                int affectedRows;
                try (PreparedStatement ps = conn.prepareStatement(updateBridge)) {
                    ps.setInt(1, studentId);
                    ps.setInt(2, periodId);
                    ps.setInt(3, courseId);
                    affectedRows = ps.executeUpdate();
                }

                if (affectedRows == 0) {
                    conn.rollback();
                    result.setError(true);
                    result.setMensaje("No se encontró una asignación activa de este curso para el estudiante.");
                    return result;
                }

                // Devolver cupo
                try (PreparedStatement psCap = conn.prepareStatement(updateCapacity)) {
                    psCap.setInt(1, courseId);
                    psCap.executeUpdate();
                }

                conn.commit();
                result.setError(false);
                result.setMensaje("El curso ha sido dado de baja del horario del estudiante y el cupo ha sido liberado.");
                return result;

            } catch (SQLException ex) {
                conn.rollback();
                throw new RuntimeException("Error al dar de baja el curso. Se revirtieron los cambios.", ex);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error de conexión al dar de baja el curso.", ex);
        }
    }
    
    
}
