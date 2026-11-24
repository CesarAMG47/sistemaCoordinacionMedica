/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sistemacoordinacionmedica.controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

/**
 * FXML Controller class
 *
 * @author zerol
 */
public class FXMLLoginController implements Initializable {

    @FXML
    private ImageView imgGato1;
    @FXML
    private ImageView imgGato2;
    @FXML
    private TextField txtNoPersonal;
    @FXML
    private PasswordField txtContrasena;
    @FXML
    private Label lblNoPersonalError;
    @FXML
    private Label lblContrasenaError;
    @FXML
    private Button btnIniciarSesion;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        imgGato1.setOpacity(0.0);
        imgGato2.setOpacity(1.0);
        
        Duration duracionTransicionImagen = Duration.seconds(10);
        Duration duracionTiempoPausa = Duration.seconds(3);
        
        FadeTransition aparecerImagenUno = new FadeTransition(
                duracionTransicionImagen, imgGato1);
        aparecerImagenUno.setFromValue(0.0);
        aparecerImagenUno.setToValue(1.0);
        
        FadeTransition ocultarImagenDos = new FadeTransition(
                duracionTransicionImagen, imgGato2);
        ocultarImagenDos.setFromValue(1.0);
        ocultarImagenDos.setToValue(0.0);
        
        FadeTransition ocultarImagenUno = new FadeTransition(
                duracionTransicionImagen, imgGato1);
        ocultarImagenUno.setFromValue(1.0);
        ocultarImagenUno.setToValue(0.0);
        
        FadeTransition aparecerImagenDos = new FadeTransition(
                duracionTransicionImagen, imgGato2);
        aparecerImagenDos.setFromValue(0.0);
        aparecerImagenDos.setToValue(1.0);
        
        PauseTransition pausaImagen1Visible = new PauseTransition(duracionTiempoPausa);
        PauseTransition pausaImagen2Visible = new PauseTransition(duracionTiempoPausa);
        
        SequentialTransition secuenciaInfinita = new SequentialTransition(
            pausaImagen2Visible,
            
            new javafx.animation.ParallelTransition(aparecerImagenUno, ocultarImagenDos), pausaImagen1Visible,
            
            new javafx.animation.ParallelTransition(ocultarImagenUno, aparecerImagenDos)
        );
        
        secuenciaInfinita.setCycleCount(Animation.INDEFINITE);
        secuenciaInfinita.play();
        
    }    

    @FXML
    private void handleBtnIngresar(ActionEvent event) {
        
    }
    
}
