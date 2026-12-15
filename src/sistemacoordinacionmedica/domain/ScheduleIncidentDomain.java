package sistemacoordinacionmedica.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ScheduleIncidentDomain {

    public static final int MAX_TEXT_LENGTH = 150;
    public static final String TEXT_PATTERN = "^[\\p{L}\\s.,;:¿?¡!()-]+$";

    public boolean isValidTextField(String value) {
        if (value == null) {
            return false;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_TEXT_LENGTH) {
            return false;
        }
        return trimmed.matches(TEXT_PATTERN);
    }

    public boolean isValidIncidentType(String incidentType) {
        if (incidentType == null) {
            return false;
        }
        return !incidentType.trim().isEmpty();
    }

    public boolean validarIdIncidencia(int incidentId) {
        return incidentId > 0;
    }

    public boolean validarIdEstudiante(int studentUserId) {
        return studentUserId > 0;
    }

    public boolean validarAsunto(String subject) {
        return isValidTextField(subject);
    }

    public boolean validarCuerpo(String body) {
        return isValidTextField(body);
    }

    public boolean validarTipoIncidencia(String incidentType) {
        return isValidIncidentType(incidentType);
    }

    public boolean validarFechaRealizacion(LocalDate currentDateDone) {
        LocalDate fecha = currentDateDone != null ? currentDateDone : LocalDate.now();
        return fecha != null;
    }

    public List<String> validarEdicion(int incidentId, int studentUserId, String subject,
            String body, String incidentType, LocalDate currentDateDone) {
        List<String> faltantes = new ArrayList<>();

        if (validarIdIncidencia(incidentId) == false) {
            faltantes.add("Identificador de incidencia (incidentId) no válido.");
        }
        if (validarIdEstudiante(studentUserId) == false) {
            faltantes.add("Identificador de estudiante (studentId) no válido.");
        }
        if (validarAsunto(subject) == false) {
            faltantes.add("Asunto (subject) faltante, con caracteres inválidos o mayor a " + MAX_TEXT_LENGTH + " caracteres.");
        }
        if (validarCuerpo(body) == false) {
            faltantes.add("Cuerpo (body) faltante, con caracteres inválidos o mayor a " + MAX_TEXT_LENGTH + " caracteres.");
        }
        if (validarTipoIncidencia(incidentType) == false) {
            faltantes.add("Tipo de incidencia (incidentType) no seleccionado o vacío.");
        }
        if (validarFechaRealizacion(currentDateDone) == false) {
            faltantes.add("Fecha de realización (dateDone) faltante o inválida.");
        }

        return faltantes;
    }
}