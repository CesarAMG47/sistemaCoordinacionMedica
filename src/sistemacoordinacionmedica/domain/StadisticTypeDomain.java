/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/**
 *
 * @author estud
 */
package sistemacoordinacionmedica.domain;

import java.util.ArrayList;
import java.util.List;
import sistemacoordinacionmedica.domain.pojo.StatisticType;
import sistemacoordinacionmedica.model.dao.StadisticTypeDAO;

public class StadisticTypeDomain {

    public static final int MAX_INSERT_NAME_LENGTH = 100;
    public static final int MAX_EDIT_NAME_LENGTH = 15;

    public List<String> validarInsercion(String nombreTexto) {
        List<String> faltantes = new ArrayList<>();

        if (validarNombreRequerido(nombreTexto) == false) {
            faltantes.add("Nombre del tipo de estadística (nameStadisticType) faltante o vacío.");
        }
        if (validarNombreRequerido(nombreTexto) == true && validarLongitudNombre(nombreTexto, MAX_INSERT_NAME_LENGTH) == false) {
            faltantes.add("El nombre del tipo de estadística no debe superar " + MAX_INSERT_NAME_LENGTH + " caracteres.");
        }
        if (validarNombreRequerido(nombreTexto) == true && validarSinNumeros(nombreTexto) == false) {
            faltantes.add("El nombre del tipo de estadística no debe contener números ni caracteres no válidos.");
        }
        if (validarNombreRequerido(nombreTexto) == true && validarNoRepetidoInsercion(nombreTexto) == false) {
            faltantes.add("Ya existe un tipo de estadística registrado con ese nombre.");
        }

        return faltantes;
    }

    public List<String> validarEdicion(int idStadisticType, String nombreTexto) {
        List<String> faltantes = new ArrayList<>();

        if (validarIdTipoEstadistica(idStadisticType) == false) {
            faltantes.add("Identificador del tipo de estadística (idStadisticType) no válido o nulo.");
        }
        if (validarNombreNulo(nombreTexto) == false) {
            faltantes.add("Nombre del tipo de estadística (nameStadisticType) nulo.");
        }
        if (validarNombreNulo(nombreTexto) == true && validarNombreNoVacio(nombreTexto) == false) {
            faltantes.add("Nombre del tipo de estadística (nameStadisticType) vacío.");
        }
        if (validarNombreNulo(nombreTexto) == true && validarNombreNoVacio(nombreTexto) == true
                && validarLongitudNombre(nombreTexto, MAX_EDIT_NAME_LENGTH) == false) {
            faltantes.add("El nombre del tipo de estadística no debe superar " + MAX_EDIT_NAME_LENGTH + " caracteres.");
        }
        if (validarNombreNulo(nombreTexto) == true && validarNombreNoVacio(nombreTexto) == true
                && validarSoloTexto(nombreTexto) == false) {
            faltantes.add("El nombre del tipo de estadística solo debe contener texto.");
        }
        if (validarNombreNulo(nombreTexto) == true && validarNombreNoVacio(nombreTexto) == true
                && validarNoRepetidoEdicion(idStadisticType, nombreTexto) == false) {
            faltantes.add("Ya existe otro tipo de estadística registrado con ese nombre.");
        }

        return faltantes;
    }

    public boolean validarIdTipoEstadistica(int idStadisticType) {
        return idStadisticType > 0;
    }

    public boolean validarNombreNulo(String nombreTexto) {
        return nombreTexto != null;
    }

    public boolean validarNombreNoVacio(String nombreTexto) {
        if (!validarNombreNulo(nombreTexto)) {
            return false;
        }
        return !nombreTexto.trim().isEmpty();
    }

    public boolean validarNombreRequerido(String nombreTexto) {
        if (nombreTexto == null) {
            return false;
        }
        return !nombreTexto.trim().isEmpty();
    }

    public boolean validarLongitudNombre(String nombreTexto, int maxLength) {
        if (nombreTexto == null) {
            return false;
        }
        return nombreTexto.trim().length() <= maxLength;
    }

    public boolean validarSinNumeros(String nombreTexto) {
        if (nombreTexto == null) {
            return false;
        }
        String texto = nombreTexto.trim();
        return texto.matches("^[\\p{L}\\s]+$");
    }

    public boolean validarSoloTexto(String nombreTexto) {
        if (!validarNombreNulo(nombreTexto)) {
            return false;
        }
        return nombreTexto.trim().matches("^[\\p{L}\\s]+$");
    }

    public boolean validarNoRepetidoInsercion(String nombreTexto) {
        if (nombreTexto == null) {
            return false;
        }
        String nombreBuscado = nombreTexto.trim();
        try {
            StadisticTypeDAO stadisticTypeDAO = new StadisticTypeDAO();
            List<StatisticType> existentes = stadisticTypeDAO.listAllStatisticTypes();
            for (StatisticType item : existentes) {
                if (item != null && item.getNameStadisticType() != null
                        && item.getNameStadisticType().trim().equalsIgnoreCase(nombreBuscado)) {
                    return false;
                }
            }
            return true;
        } catch (RuntimeException ex) {
            return false;
        }
    }

    public boolean validarNoRepetidoEdicion(int idStadisticType, String nombreTexto) {
        if (!validarNombreNulo(nombreTexto)) {
            return false;
        }
        String nombreBuscado = nombreTexto.trim();
        try {
            StadisticTypeDAO stadisticTypeDAO = new StadisticTypeDAO();
            List<StatisticType> existentes = stadisticTypeDAO.listAllStatisticTypes();
            for (StatisticType item : existentes) {
                if (item != null && item.getIdStadisticType() != idStadisticType
                        && item.getNameStadisticType() != null
                        && item.getNameStadisticType().trim().equalsIgnoreCase(nombreBuscado)) {
                    return false;
                }
            }
            return true;
        } catch (RuntimeException ex) {
            return false;
        }
    }
}