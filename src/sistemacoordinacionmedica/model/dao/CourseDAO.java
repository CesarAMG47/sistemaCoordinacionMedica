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
import sistemacoordinacionmedica.domain.pojo.CourseSchedule;
import sistemacoordinacionmedica.domain.pojo.DetailsCourse;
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
    public List<CourseSchedule> listAllCoursesWithSchedule() throws RuntimeException {
        List<CourseSchedule> results = new ArrayList<>();
        String SELECT_ALL_WITH_SCHEDULE_QUERY =
        "SELECT c.idCurso, c.clave, c.cupo, c.estaActivo, c.idPeriodo, c.idMateria, "
        + "m.nombre AS nombreMateria, m.descripcion AS descripcionMateria, "
        + "p.nombrePeriodoEscolar, "
        + "d.idDetalleHorario, d.diaSemana, d.horaEntrada, d.horaSalida "
        + "FROM curso c "
        + "INNER JOIN materia m ON c.idMateria = m.idMateria "
        + "INNER JOIN periodoescolar p ON c.idPeriodo = p.idPeriodoEscolar "
        + "INNER JOIN detallehorariocurso d ON c.idCurso = d.idCurso "
        + "WHERE c.estaActivo = 1 "
        + "ORDER BY p.vigenciaDesde DESC, c.clave, d.diaSemana, d.horaEntrada";
        
        try (Connection conn = ConnectionToDB.establishConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL_WITH_SCHEDULE_QUERY);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                results.add(mapResultSetToCourseSchedule(rs));
            }
            return results;
        } catch (SQLException ex) {
            throw new RuntimeException("Error al consultar los cursos con horario.", ex);
        }
    }

    @Override
    public List<CourseSchedule> searchCourses(String filter) throws RuntimeException {
        List<CourseSchedule> results = new ArrayList<>();
        if (filter == null || filter.trim().isEmpty()) {
            return listAllCoursesWithSchedule();
        }
        
        String SEARCH_QUERY =
        "SELECT c.idCurso, c.clave, c.cupo, c.estaActivo, c.idPeriodo, c.idMateria, "
        + "m.nombre AS nombreMateria, m.descripcion AS descripcionMateria, "
        + "p.nombrePeriodoEscolar, "
        + "d.idDetalleHorario, d.diaSemana, d.horaEntrada, d.horaSalida "
        + "FROM curso c "
        + "INNER JOIN materia m ON c.idMateria = m.idMateria "
        + "INNER JOIN periodoescolar p ON c.idPeriodo = p.idPeriodoEscolar "
        + "INNER JOIN detallehorariocurso d ON c.idCurso = d.idCurso "
        + "WHERE c.estaActivo = 1 AND (c.clave LIKE ? OR m.nombre LIKE ?) "
        + "ORDER BY p.vigenciaDesde DESC, c.clave, d.diaSemana, d.horaEntrada";
        
        String like = "%" + filter.trim() + "%";
        try (Connection conn = ConnectionToDB.establishConnection();
             PreparedStatement ps = conn.prepareStatement(SEARCH_QUERY)) {
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapResultSetToCourseSchedule(rs));
                }
            }
            return results;
        } catch (SQLException ex) {
            throw new RuntimeException("Error al buscar cursos.", ex);
        }
    }

    private CourseSchedule mapResultSetToCourseSchedule(ResultSet rs) throws SQLException {
        CourseSchedule cs = new CourseSchedule();
        cs.setCourseId(rs.getInt("idCurso"));
        cs.setCode(rs.getString("clave"));
        cs.setCapacity(rs.getInt("cupo"));
        cs.setActive(rs.getBoolean("estaActivo"));
        cs.setPeriodId(rs.getInt("idPeriodo"));
        cs.setSubjectId(rs.getInt("idMateria"));
        cs.setSubjectName(rs.getString("nombreMateria"));
        cs.setSubjectDescription(rs.getString("descripcionMateria"));
        cs.setPeriodName(rs.getString("nombrePeriodoEscolar"));
        cs.setScheduleDetailId(rs.getInt("idDetalleHorario"));
        cs.setWeekDay(rs.getString("diaSemana"));

        java.sql.Time entry = rs.getTime("horaEntrada");
        if (entry != null) cs.setEntryTime(entry.toLocalTime());
        java.sql.Time exit = rs.getTime("horaSalida");
        if (exit != null) cs.setExitTime(exit.toLocalTime());

        return cs;
    }
    
    @Override
    public MethodResult insertCourseWithSchedule(Course course, List<DetailsCourse> details) throws RuntimeException {
            MethodResult result = new MethodResult();

        String INSERT_COURSE_QUERY =
            "INSERT INTO curso (clave, cupo, estaActivo, idPeriodo, idMateria) "
            + "VALUES (?, ?, 1, ?, ?)";

        String INSERT_DETAIL_QUERY =
            "INSERT INTO detallehorariocurso (idCurso, diaSemana, horaEntrada, horaSalida) "
            + "VALUES (?, ?, ?, ?)";

        try (Connection conn = ConnectionToDB.establishConnection()) {
            conn.setAutoCommit(false);

            try {
                int courseId;

                // 1) Insertar curso y obtener idCurso generado
                try (PreparedStatement ps = conn.prepareStatement(
                        INSERT_COURSE_QUERY, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, course.getCode());
                    ps.setInt(2, course.getRoom());
                    ps.setInt(3, course.getPeriodId());
                    ps.setInt(4, course.getSubjectId());

                    int affected = ps.executeUpdate();
                    if (affected <= 0) {
                        conn.rollback();
                        result.setError(true);
                        result.setMensaje("No fue posible registrar el curso.");
                        return result;
                    }

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            conn.rollback();
                            result.setError(true);
                            result.setMensaje("No se obtuvo el identificador del curso generado.");
                            return result;
                        }
                        courseId = keys.getInt(1);
                    }
                }

                // 2) Insertar detalles de horario
                try (PreparedStatement ps = conn.prepareStatement(INSERT_DETAIL_QUERY)) {
                    for (DetailsCourse detail : details) {
                        ps.setInt(1, courseId);
                        ps.setString(2, detail.getWeekDay());
                        ps.setTime(3, java.sql.Time.valueOf(detail.getEntryTime()));
                        ps.setTime(4, java.sql.Time.valueOf(detail.getExitTime()));
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                conn.commit();
                result.setError(false);
                result.setMensaje("El curso y sus horarios se registraron correctamente.");
                return result;

            } catch (SQLException ex) {
                conn.rollback();
                throw new RuntimeException("Error al registrar el curso y sus horarios.", ex);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error de conexión al registrar el curso.", ex);
        }
    }
    
    @Override
    public boolean existsCourseByCode(String code) throws RuntimeException {
        String QUERY = "SELECT 1 FROM curso WHERE clave = ? LIMIT 1";
        try (Connection conn = ConnectionToDB.establishConnection();
             PreparedStatement ps = conn.prepareStatement(QUERY)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al verificar la clave del curso.", ex);
        }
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
    public List<String> getOccupiedWeekDaysByCourse(int courseId, int excludeDetailId) throws RuntimeException {
        List<String> occupiedDays = new ArrayList<>();
        String query = "SELECT diaSemana FROM detallehorariocurso "
                     + "WHERE idCurso = ? AND idDetalleHorario != ?";

        try (Connection conn = ConnectionToDB.establishConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, courseId);
            ps.setInt(2, excludeDetailId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    occupiedDays.add(rs.getString("diaSemana"));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al consultar los días ocupados del curso.", ex);
        }
        return occupiedDays;
    }
    
    @Override
    public Course getCourseById(int courseId) throws RuntimeException {
        String query = "SELECT idCurso, clave, cupo, estaActivo, idPeriodo, idMateria FROM curso WHERE idCurso = ?";
        try (Connection conn = ConnectionToDB.establishConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Course c = new Course();
                    c.setCourseId(rs.getInt("idCurso"));
                    c.setCode(rs.getString("clave"));
                    c.setRoom(rs.getInt("cupo"));
                    c.setIsActive(rs.getBoolean("estaActivo"));
                    c.setPeriodId(rs.getInt("idPeriodo"));
                    c.setSubjectId(rs.getInt("idMateria"));
                    return c;
                }
                return null;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al obtener el curso por ID.", ex);
        }
    }

    @Override
    public MethodResult updateCourse(Course course) throws RuntimeException {
        String query = "UPDATE curso SET clave = ?, cupo = ?, idMateria = ? WHERE idCurso = ?";
        MethodResult result = new MethodResult();
        try (Connection conn = ConnectionToDB.establishConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, course.getCode());
            ps.setInt(2, course.getRoom());
            ps.setInt(3, course.getSubjectId());
            ps.setInt(4, course.getCourseId());

            int affected = ps.executeUpdate();
            result.setError(affected <= 0);
            result.setMensaje(affected > 0 ? "Curso actualizado correctamente." : "No se pudo actualizar el curso.");
            return result;
        } catch (SQLException ex) {
            throw new RuntimeException("Error al actualizar el curso.", ex);
        }
    }

    @Override
    public MethodResult updateCourseDetail(DetailsCourse detail) throws RuntimeException {
        String query = "UPDATE detallehorariocurso SET diaSemana = ?, horaEntrada = ?, horaSalida = ? WHERE idDetalleHorario = ?";
        MethodResult result = new MethodResult();
        try (Connection conn = ConnectionToDB.establishConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, detail.getWeekDay());
            ps.setTime(2, java.sql.Time.valueOf(detail.getEntryTime()));
            ps.setTime(3, java.sql.Time.valueOf(detail.getExitTime()));
            ps.setInt(4, detail.getDetailCourseId());

            int affected = ps.executeUpdate();
            result.setError(affected <= 0);
            result.setMensaje(affected > 0 ? "Horario del curso actualizado correctamente." : "No se pudo actualizar el horario.");
            return result;
        } catch (SQLException ex) {
            throw new RuntimeException("Error al actualizar el detalle del curso.", ex);
        }
    }
    
    @Override
    public MethodResult disableCourse(int courseId) throws RuntimeException {
        String query = "UPDATE curso SET estaActivo = 0 WHERE idCurso = ?";
        MethodResult result = new MethodResult();

        try (Connection conn = ConnectionToDB.establishConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, courseId);
            int affected = ps.executeUpdate();

            if (affected > 0) {
                result.setError(false);
                result.setMensaje("El curso y todos sus horarios asociados han sido dados de baja correctamente.");
            } else {
                result.setError(true);
                result.setMensaje("No se pudo dar de baja el curso. Es posible que ya esté inactivo o no exista.");
            }
            return result;

        } catch (SQLException ex) {
            throw new RuntimeException("Error al intentar dar de baja el curso.", ex);
        }
    }
    
}










/*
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
    */
