package sistemacoordinacionmedica.domain;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import sistemacoordinacionmedica.domain.pojo.Attendance;
import sistemacoordinacionmedica.model.dao.AttendanceDAO;

public class AttendanceDomain {

    public LocalTime parsearHoraTexto(String valorTexto) {
        if (valorTexto == null || valorTexto.trim().isEmpty()) {
            return null;
        }
        String texto = valorTexto.trim();
        if (texto.length() == 4 && texto.charAt(1) == ':') {
            texto = "0" + texto;
        }
        try {
            return LocalTime.parse(texto);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    public boolean validarEstudiante(int studentId) {
        return studentId > 0;
    }

    public LocalDate resolverFechaAsistencia(LocalDate attendanceDate) {
        return attendanceDate != null ? attendanceDate : LocalDate.now();
    }

    public boolean validarFechaAsistencia(LocalDate attendanceDate) {
        return resolverFechaAsistencia(attendanceDate) != null;
    }

    public boolean validarOrdenHoras(LocalTime entrada, LocalTime salida) {
        return entrada != null && salida != null && salida.isAfter(entrada);
    }

    public boolean tieneTraslapeHorario(int studentId, LocalDate fechaValidar, LocalTime entrada, LocalTime salida) {
        if (studentId <= 0 || fechaValidar == null || entrada == null || salida == null || !salida.isAfter(entrada)) {
            return false;
        }
        AttendanceDAO attendanceDAO = new AttendanceDAO();
        List<Attendance> asistenciasAlumno = attendanceDAO.selectAttendancesByStudent(studentId);
        if (asistenciasAlumno != null) {
            for (Attendance registro : asistenciasAlumno) {
                if (registro != null
                        && registro.isActive()
                        && registro.getDate() != null
                        && registro.getDate().equals(fechaValidar)
                        && registro.getEntryTime() != null
                        && registro.getExitTime() != null) {
                    boolean seTraslapa = entrada.isBefore(registro.getExitTime())
                            && salida.isAfter(registro.getEntryTime());
                    if (seTraslapa) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean esEntradaExtemporanea(LocalTime horaEntrada) {
        return false;
    }

    public List<String> validarInsercion(int studentId, LocalDate attendanceDate,
            String textoHoraEntrada, String textoHoraSalida) {
        List<String> faltantes = new ArrayList<>();

        if (studentId <= 0) {
            faltantes.add("Identificador de estudiante (studentId) faltante o no válido.");
        }
        LocalDate fechaValidar = resolverFechaAsistencia(attendanceDate);
        if (fechaValidar == null) {
            faltantes.add("Fecha de asistencia faltante.");
        }
        LocalTime entrada = parsearHoraTexto(textoHoraEntrada);
        LocalTime salida = parsearHoraTexto(textoHoraSalida);
        if (entrada == null) {
            faltantes.add("Hora de inicio (cbxInputTime) faltante o con formato inválido.");
        }
        if (salida == null) {
            faltantes.add("Hora final (cbxOutputTime) faltante o con formato inválido.");
        }
        if (entrada != null && salida != null && !salida.isAfter(entrada)) {
            faltantes.add("La hora final debe ser posterior a la hora de inicio.");
        }
        if (studentId > 0 && fechaValidar != null && entrada != null && salida != null && salida.isAfter(entrada)) {
            try {
                if (tieneTraslapeHorario(studentId, fechaValidar, entrada, salida)) {
                    faltantes.add("Ya existe una asistencia activa para el alumno en esa fecha que coincide o se traslapa con el horario indicado.");
                }
            } catch (RuntimeException ex) {
                faltantes.add("No fue posible verificar horarios existentes: " + ex.getMessage());
            }
        }

        return faltantes;
    }
}