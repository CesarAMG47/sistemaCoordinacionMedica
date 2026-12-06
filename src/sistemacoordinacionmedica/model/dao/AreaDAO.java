/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import sistemacoordinacionmedica.domain.interfaces.IAreaRepository;
import sistemacoordinacionmedica.domain.pojo.Area;
import sistemacoordinacionmedica.model.ConnectionToDB;

/**
 *
 * @author estud
 */
public class AreaDAO implements IAreaRepository{

    @Override
    public List<Area> listAllAreas() throws RuntimeException {
        List<Area> areas = new ArrayList<>();
        String SQL_QUERY = "SELECT idArea, nombre, descripcion, estaActiva "
                + "FROM areamedica "
                + "ORDER BY nombre ASC";

        try (Connection dbConnection = ConnectionToDB.establishConnection();
                PreparedStatement preparedStatement = dbConnection.prepareStatement(SQL_QUERY);
                ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                Area area = new Area();
                area.setAreaId(resultSet.getInt("idArea"));
                area.setName(resultSet.getString("nombre"));
                area.setDescription(resultSet.getString("descripcion"));
                area.setIsActive(resultSet.getBoolean("estaActiva"));
                areas.add(area);
            }

            return areas;
        } catch (SQLException sqlException) {
            throw new RuntimeException("Ocurrió un error al consultar las áreas médicas.", sqlException);
        }
    }
    
}
