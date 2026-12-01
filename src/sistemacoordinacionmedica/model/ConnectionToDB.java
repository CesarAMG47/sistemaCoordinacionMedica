/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.model;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 *
 * @author zerol
 */
public class ConnectionToDB {
    
    private static final Properties properties = new Properties();
    
    // Método estático: 
    static {
        try{
            InputStream input = ConnectionToDB.class.getResourceAsStream("database.properties");
            if(input == null){
                throw new RuntimeException("Error: No se localizó el archivo propiedades de la base de datos");
            }
            properties.load(input);
            
        }catch(IOException ex){
            ex.printStackTrace();
        }
    }
    
    public static Connection establishConnection() throws SQLException{
        try{
            Class.forName(properties.getProperty("db.driver"));
            return DriverManager.getConnection(
                    properties.getProperty("db.url"), 
                    properties.getProperty("db.user"), 
                    properties.getProperty("db.password"));
        }catch(ClassNotFoundException ex){
            // Este tipo de mensajes son para la siguiente capa
            throw new SQLException("Error. No se encontro el driver de MySQL: "+ex.getMessage());
        }
        
    }
    
}
