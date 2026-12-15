package sistemacoordinacionmedica.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CourseInscriptionDomain {

    public boolean validarEstudiante(int studentId) {
        return studentId > 0;
    }

    public boolean validarCurso(int courseId) {
        return courseId > 0;
    }

    public LocalDate resolverFechaInscripcion(LocalDate registrationDate) {
        return registrationDate != null ? registrationDate : LocalDate.now();
    }

    public boolean validarFechaInscripcion(LocalDate registrationDate) {
        return resolverFechaInscripcion(registrationDate) != null;
    }

    public boolean validarEstado(String state) {
        return state != null && !state.trim().isEmpty();
    }

    public List<String> validarInsercion(int studentId, int courseId,
            LocalDate registrationDate, String state) {
        List<String> faltantes = new ArrayList<>();

        if (validarEstudiante(studentId) == false) {
            faltantes.add("Identificador de estudiante (studentId) faltante o no válido.");
        }
        if (validarCurso(courseId) == false) {
            faltantes.add("Materia o curso (cbxCourse) faltante o no válido.");
        }
        LocalDate fechaValidar = resolverFechaInscripcion(registrationDate);
        if (fechaValidar == null) {
            faltantes.add("Fecha de inscripción faltante.");
        }
        if (validarEstado(state) == false) {
            faltantes.add("Estado de inscripción faltante.");
        }

        return faltantes;
    }
}