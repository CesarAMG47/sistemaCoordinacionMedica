package sistemacoordinacionmedica.domain;

import java.util.ArrayList;
import java.util.List;

public class DocumentTypeDomain {

    public static final int MAX_NAME_LENGTH = 15;

    public boolean validarNombreTipoDocumento(String nombreTexto) {
        if (nombreTexto == null) {
            return false;
        }
        return !nombreTexto.trim().isEmpty();
    }

    public boolean validarIdTipoDocumento(int documentTypeId) {
        return documentTypeId > 0;
    }

    public boolean validarNombreRequerido(String nombreTexto) {
        if (nombreTexto == null) {
            return false;
        }
        return !nombreTexto.trim().isEmpty();
    }

    public boolean validarLongitudNombre(String nombreTexto) {
        if (nombreTexto == null) {
            return false;
        }
        return nombreTexto.trim().length() <= MAX_NAME_LENGTH;
    }

    public boolean validarSoloTexto(String nombreTexto) {
        if (nombreTexto == null) {
            return false;
        }
        return nombreTexto.trim().matches("^[\\p{L}\\s]+$");
    }

    public List<String> validarInsercion(String nombreTexto) {
        List<String> faltantes = new ArrayList<>();

        if (validarNombreTipoDocumento(nombreTexto) == false) {
            faltantes.add("Nombre del tipo de documento (nombreTipoOficio) faltante o vacío.");
        }

        return faltantes;
    }

    public List<String> validarEdicion(int documentTypeId, String nombreTexto) {
        List<String> faltantes = new ArrayList<>();

        if (validarIdTipoDocumento(documentTypeId) == false) {
            faltantes.add("Identificador del tipo de documento (documentTypeId) no válido.");
        }
        if (validarNombreRequerido(nombreTexto) == false) {
            faltantes.add("Nombre del tipo de documento (documentTypeName) faltante o vacío.");
        }
        if (validarNombreRequerido(nombreTexto) == true && validarLongitudNombre(nombreTexto) == false) {
            faltantes.add("El nombre del tipo de documento no debe superar " + MAX_NAME_LENGTH + " caracteres.");
        }
        if (validarNombreRequerido(nombreTexto) == true && validarSoloTexto(nombreTexto) == false) {
            faltantes.add("El nombre del tipo de documento solo debe contener texto (sin números ni símbolos).");
        }

        return faltantes;
    }
}