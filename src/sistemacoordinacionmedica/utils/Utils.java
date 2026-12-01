/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.utils;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import javafx.scene.control.Alert;

/**
 *
 * @author zerol
 */
public class Utils {
    
    public static String encodeToSHA256(String data) 
            throws RuntimeException {
        
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();
            
            for(byte b : hash){
                String hexadecimal = Integer.toHexString(0xff & b);
                if(hexadecimal.length() == 1){
                    hexString.append('0');
                }
                
                hexString.append(hexadecimal);
            }
            
            return hexString.toString();
        // Multicatch: Tiene sentido hacerlo cuando dos catch diferentes hacen la misma acción
        } catch (NoSuchAlgorithmException | UnsupportedEncodingException ex) {
            throw new RuntimeException("Error al cifrar la información.");
        }
    }
    
    public static void showSimpleAlert(String titulo, String contenido, 
            Alert.AlertType tipoAlerta){
        Alert alerta = new Alert(tipoAlerta);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(contenido);
        alerta.showAndWait();    
    }
    
}
