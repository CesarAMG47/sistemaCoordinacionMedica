package sistemacoordinacionmedica.domain;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class GuardDomain {

    public static final int MAX_DESCRIPTION_LENGTH = 200;

    public List<String> validarInsercion(LocalDate fechaGuardia, Object valorHoraEntrada,
            Object valorHoraSalida, String textoDescripcion) {
        List<String> faltantes = new ArrayList<>();

        if (validarFechaGuardia(fechaGuardia) == false) {
            faltantes.add("Fecha de guardia (guardDate) faltante o inválida.");
        }
        if (validarHoraEntrada(valorHoraEntrada) == false) {
            faltantes.add("Hora de entrada (inputTime) faltante o con formato inválido.");
        }
        if (validarHoraSalida(valorHoraSalida) == false) {
            faltantes.add("Hora de salida (outputTime) faltante o con formato inválido.");
        }
        if (validarHoraEntrada(valorHoraEntrada) == true && validarHoraSalida(valorHoraSalida) == true
                && validarOrdenHoras(valorHoraEntrada, valorHoraSalida) == false) {
            faltantes.add("La hora de entrada debe ser anterior a la hora de salida.");
        }
        if (validarDescripcion(textoDescripcion) == false) {
            faltantes.add("Descripción de guardia (description) faltante, con caracteres inválidos o mayor a " + MAX_DESCRIPTION_LENGTH + " caracteres.");
        }

        return faltantes;
    }

    public List<String> validarEdicion(int guardId, LocalDate fechaGuardia, Object valorHoraEntrada,
            Object valorHoraSalida, String textoDescripcion) {
        List<String> faltantes = new ArrayList<>();

        if (validarIdGuardia(guardId) == false) {
            faltantes.add("Identificador de guardia (guardId) no válido.");
        }
        if (validarFechaGuardia(fechaGuardia) == false) {
            faltantes.add("Fecha de guardia (guardDate) faltante o inválida.");
        }
        if (validarHoraEntrada(valorHoraEntrada) == false) {
            faltantes.add("Hora de entrada (inputTime) faltante o con formato inválido.");
        }
        if (validarHoraSalida(valorHoraSalida) == false) {
            faltantes.add("Hora de salida (outputTime) faltante o con formato inválido.");
        }
        if (validarHoraEntrada(valorHoraEntrada) == true && validarHoraSalida(valorHoraSalida) == true
                && validarOrdenHoras(valorHoraEntrada, valorHoraSalida) == false) {
            faltantes.add("La hora de entrada debe ser anterior a la hora de salida.");
        }
        if (validarDescripcion(textoDescripcion) == false) {
            faltantes.add("Descripción de guardia (description) faltante, con caracteres inválidos o mayor a " + MAX_DESCRIPTION_LENGTH + " caracteres.");
        }

        return faltantes;
    }

    public boolean validarIdGuardia(int guardId) {
        return guardId > 0;
    }

    public boolean validarFechaGuardia(LocalDate fechaGuardia) {
        return fechaGuardia != null;
    }

    public boolean validarHoraEntrada(Object valorHoraEntrada) {
        return parsearHora(valorHoraEntrada) != null;
    }

    public boolean validarHoraSalida(Object valorHoraSalida) {
        return parsearHora(valorHoraSalida) != null;
    }

    public boolean validarOrdenHoras(Object valorHoraEntrada, Object valorHoraSalida) {
        LocalTime entrada = parsearHora(valorHoraEntrada);
        LocalTime salida = parsearHora(valorHoraSalida);
        if (entrada == null || salida == null) {
            return false;
        }
        return entrada.isBefore(salida);
    }

    public boolean validarDescripcion(String textoDescripcion) {
        if (textoDescripcion == null) {
            return false;
        }
        String texto = textoDescripcion.trim();
        if (texto.isEmpty() || texto.length() > MAX_DESCRIPTION_LENGTH) {
            return false;
        }
        return texto.matches("^[\\p{L}\\d\\s.,;:¿?¡!()-]+$");
    }

    public LocalTime parsearHora(Object valor) {
        if (valor == null) {
            return null;
        }

        String textoHora = valor.toString().trim();
        if (textoHora.isEmpty() || textoHora.length() < 4 || textoHora.length() > 5) {
            return null;
        }

        if (!textoHora.matches("^(?:[01]?\\d|2[0-3]):[0-5]\\d$")) {
            return null;
        }

        try {
            String horaNormalizada = textoHora.length() == 4 ? "0" + textoHora : textoHora;
            return LocalTime.parse(horaNormalizada);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}